package com.hotel.notificationservice.service;

import com.hotel.notificationservice.dto.NotificationRequest;
import com.hotel.notificationservice.dto.NotificationResponse;
import com.hotel.notificationservice.entity.Notification;
import com.hotel.notificationservice.entity.NotificationStatus;
import com.hotel.notificationservice.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public NotificationResponse sendNotification(NotificationRequest request) {
        Notification notification = new Notification();
        notification.setUserId(request.getUserId());
        notification.setBookingId(request.getBookingId());
        notification.setNotificationType(request.getNotificationType());
        notification.setRecipient(request.getRecipient());
        notification.setSubject(request.getSubject());
        notification.setMessage(request.getMessage());

        // Simulating sending — here is where real Email/SMS API would go later
        notification.setStatus(NotificationStatus.SENT);

        notificationRepository.save(notification);

        System.out.println("=================================");
        System.out.println("NOTIFICATION SENT");
        System.out.println("To: " + notification.getRecipient());
        System.out.println("Subject: " + notification.getSubject());
        System.out.println("Message: " + notification.getMessage());
        System.out.println("=================================");

        return mapToResponse(notification, "Notification sent successfully!");
    }

    public List<Notification> getNotificationsByUser(Long userId) {
        return notificationRepository.findByUserId(userId);
    }

    public List<Notification> getNotificationsByBooking(Long bookingId) {
        return notificationRepository.findByBookingId(bookingId);
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    private NotificationResponse mapToResponse(Notification notification, String responseMessage) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setUserId(notification.getUserId());
        response.setBookingId(notification.getBookingId());
        response.setNotificationType(notification.getNotificationType());
        response.setRecipient(notification.getRecipient());
        response.setSubject(notification.getSubject());
        response.setMessage(notification.getMessage());
        response.setStatus(notification.getStatus());
        response.setCreatedAt(notification.getCreatedAt());
        response.setResponseMessage(responseMessage);
        return response;
    }
}