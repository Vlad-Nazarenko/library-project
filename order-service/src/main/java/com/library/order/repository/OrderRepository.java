package com.library.order.repository;

import com.library.order.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserIdAndReturnedFalse(Long userId);

    List<Order> findByBookIdAndReturnedFalse(Long bookId);
}
