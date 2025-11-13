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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Unit-тест BookService: изолирован от базы и сети
@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock private BookRepository bookRepository;
    @Mock private AuthorRepository authorRepository;
    @Mock private GenreRepository genreRepository;
    @Mock private ElasticsearchClient elasticsearchClient;
    @Mock private RestTemplate restTemplate;

    @InjectMocks private BookService bookService;

    private BookRequest request;

    @BeforeEach
    void setup() {
        request = new BookRequest();
        request.setTitle("The Hobbit");
        request.setAuthorName("Tolkien");
        request.setGenreName("Fantasy");
    }

    @Test
    void addBook_ShouldCreateBook_AndSyncWithAdminService() {
        // given
        when(authorRepository.findByName("Tolkien")).thenReturn(Optional.empty());
        when(genreRepository.findByName("Fantasy")).thenReturn(Optional.empty());
        when(bookRepository.save(any(Book.class))).thenAnswer(i -> {
            Book b = i.getArgument(0);
            b.setId(1L);
            return b;
        });

        // when
        BookResponse response = bookService.addBook(request);

        // then
        assertNotNull(response);
        assertEquals("The Hobbit", response.getTitle());
        verify(bookRepository, times(1)).save(any(Book.class));
        verify(restTemplate, times(1))
                .postForObject(eq("http://admin-service:8084/api/admin/sync-book"),
                        any(AdminBookUpdateRequest.class),
                        eq(String.class));
        verify(elasticsearchClient, times(1))
                .indexBook(anyLong(), eq("The Hobbit"));
    }

    @Test
    void addBook_ShouldThrow_WhenTitleMissing() {
        // given
        request.setTitle(null);

        // then
        assertThrows(BookException.class, () -> bookService.addBook(request));
    }

    @Test
    void getAllBooks_ShouldReturnListOfBookResponses() {
        // given
        Author author = new Author("Tolkien");
        Genre genre = new Genre("Fantasy");
        Book book = new Book();
        book.setId(1L);
        book.setTitle("The Hobbit");
        book.setAuthor(author);
        book.setGenre(genre);

        when(bookRepository.findAll()).thenReturn(List.of(book));

        // when
        List<BookResponse> books = bookService.getAllBooks();
        // then
        assertEquals(1, books.size());
        assertEquals("The Hobbit", books.get(0).getTitle());
        verify(bookRepository, times(1)).findAll();
    }
}
