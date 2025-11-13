package com.library.notification.repository;

import com.library.notification.model.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// Позволяет сохранять и извлекать записи об отправленных уведомлениях.
@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {

// Получить все записи по получателю (телефон или telegramId).
    List<NotificationLog> findByRecipient(String recipient);
}
