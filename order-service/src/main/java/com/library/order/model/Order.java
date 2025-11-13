package com.library.order.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

// Сущность заказа книги пользователем.
// Содержит ссылки на bookId и userId, а также статус и даты.

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ID пользователя, оформившего заказ
    @Column(nullable = false)
    private Long userId;

    // ID книги
    @Column(nullable = false)
    private Long bookId;

    // Дата начала аренды
    @Column(nullable = false)
    private LocalDate startDate;

    // Дата окончания аренды
    @Column(nullable = false)
    private LocalDate endDate;

    // Текущий статус заказа
    @Column(nullable = false)
    private String status;
}
