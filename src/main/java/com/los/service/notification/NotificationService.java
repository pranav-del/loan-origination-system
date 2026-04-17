package com.los.service.notification;

public interface NotificationService {

    void sendPushNotification(String recipientName, String message, String loanId);

    void sendSms(String phoneNumber, String message, String loanId);
}
