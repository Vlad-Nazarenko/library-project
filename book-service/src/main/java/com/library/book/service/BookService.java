package com.library.book.service;

import com.library.book.dto.BookRequest;
import com.library.book.dto.BookResponse;
import com.library.book.dto.AdminBookUpdateRequest;
import com.library.book.exception.BookException;
import com.library.book.model.Author;
import com.library.book.model.Book;
import com.library.book.model.Genre;
import com.library.book.repository.AuthorRepository;
import com.library.book.repository.BookRepository;
import com.library.book.repository.GenreRepository;
import com.library.book.util.ElasticsearchClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;
    private final ElasticsearchClient elasticsearchClient;
    private final RestTemplate restTemplate;

    //  Добавление книги
    public BookResponse addBook(BookRequest request) {
        if (request.getTitle() == null || request.getAuthorName() == null) {
            throw new BookException("Title and author are required");
        }

        Author author = authorRepository.findByName(request.getAuthorName())
                .orElseGet(() -> authorRepository.save(new Author(request.getAuthorName())));

        Genre genre = genreRepository.findByName(request.getGenreName())
                .orElseGet(() -> genreRepository.save(new Genre(request.getGenreName())));

        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setAuthor(author);
        book.setGenre(genre);
        bookRepository.save(book);

        //  Отправка данных в admin-service
         try {
            AdminBookUpdateRequest updateRequest =
                    new AdminBookUpdateRequest(book.getId(), book.getTitle(), author.getName());
            restTemplate.postForObject("http://admin-service:8084/api/admin/sync-book",
                    updateRequest, String.class);
        } catch (Exception ex) {
            System.out.println(" Не удалось синхронизировать с admin-service: " + ex.getMessage());
        }

        //  Индексация книги в Elasticsearch
        elasticsearchClient.indexBook(book.getId(), book.getTitle());

        //  Возвращаем DTO наружу
        return new BookResponse(book.getId(), book.getTitle(),
                author.getName(), genre.getName());
    }

    //  Метод для получения всех книг
     public List<BookResponse> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(book -> new BookResponse(
                        book.getId(),
                        book.getTitle(),
                        book.getAuthor().getName(),
                        book.getGenre().getName()
                ))
                .collect(Collectors.toList());
    }
}
