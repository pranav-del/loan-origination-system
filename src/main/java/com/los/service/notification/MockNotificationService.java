package com.los.service.notification;

import com.los.model.entity.Notification;
import com.los.model.enums.NotificationType;
import com.los.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MockNotificationService implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    public void sendPushNotification(String recipientName, String message, String loanId) {
        log.info("PUSH NOTIFICATION → To: {} | Message: {}", recipientName, message);
        save(NotificationType.PUSH, recipientName, message, loanId);
    }

    @Override
    public void sendSms(String phoneNumber, String message, String loanId) {
        log.info("SMS → To: {} | Message: {}", phoneNumber, message);
        save(NotificationType.SMS, phoneNumber, message, loanId);
    }

    private void save(NotificationType type, String recipient, String message, String loanId) {
        Notification n = new Notification();
        n.setType(type);
        n.setRecipient(recipient);
        n.setMessage(message);
        n.setLoanId(loanId);
        notificationRepository.save(n);
    }
}
