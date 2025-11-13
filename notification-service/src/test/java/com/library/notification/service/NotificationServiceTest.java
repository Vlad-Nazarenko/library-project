package com.library.notification.service;

import com.library.notification.dto.RegisterNotificationRequest;
import com.library.notification.dto.OrderCreatedRequest;
import com.library.notification.dto.OrderReturnedRequest;
import com.library.notification.exception.NotificationException;
import com.library.notification.model.NotificationLog;
import com.library.notification.repository.NotificationLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Unit-тест NotificationService — без Spring, с моками
@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock private NotificationLogRepository logRepository;
    @InjectMocks private NotificationService notificationService;

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceTest.class);

    private RegisterNotificationRequest registerReq;
    private OrderCreatedRequest createdReq;
    private OrderReturnedRequest returnedReq;

    @BeforeEach
    void setup() {
        registerReq = new RegisterNotificationRequest();
        registerReq.setUserId(1L);
        registerReq.setPhone("+31123456789");

        createdReq = new OrderCreatedRequest();
        createdReq.setOrderId(100L);
        createdReq.setUserId(1L);
        createdReq.setBookId(10L);
        createdReq.setBookTitle("The Hobbit");

        returnedReq = new OrderReturnedRequest();
        returnedReq.setOrderId(100L);
        returnedReq.setUserId(1L);
    }

    @Test
    void notifyUserRegistered_ShouldSaveLog() {
        // when
        notificationService.notifyUserRegistered(registerReq);

        // then
        verify(logRepository, times(1)).save(any(NotificationLog.class));
    }

    @Test
    void notifyOrderCreated_ShouldSaveLogAndNotThrow() {
        // when / then
        assertDoesNotThrow(() -> notificationService.notifyOrderCreated(createdReq));
        verify(logRepository, times(1)).save(any(NotificationLog.class));
    }

    @Test
    void notifyOrderReturned_ShouldSaveLog() {
        // when
        notificationService.notifyOrderReturned(returnedReq);

        // then
        verify(logRepository, times(1)).save(any(NotificationLog.class));
    }

    @Test
    void notifyOrderCreated_ShouldThrowNotificationException_WhenSaveFails() {
        // given
        doThrow(new RuntimeException("DB down")).when(logRepository).save(any(NotificationLog.class));

        // then
        assertThrows(NotificationException.class,
                () -> notificationService.notifyOrderCreated(createdReq));

        // и логирование всё равно должно произойти
        log.warn("Expected NotificationException due to simulated DB failure.");
    }
}
