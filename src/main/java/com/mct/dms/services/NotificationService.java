package com.mct.dms.services;

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.Notification;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.NotificationRepository;
import com.mct.dms.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotificationService {

     private final SimpMessagingTemplate messagingTemplate;

     @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    public NotificationService(SimpMessagingTemplate messagingTemplate) {

        this.messagingTemplate = messagingTemplate;
    }

    public void sendNotificationToUsers(List<Long> userIds, Long documentId, String message, String link) {
        try {
            DocumentEntity document = documentRepository.findById(documentId)
                    .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

            for (Long userId : userIds) {
                User user = userRepository.findById(Math.toIntExact(userId))
                        .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

                Notification notification = new Notification();
                notification.setUser(user);
                notification.setDocument(document);
                notification.setMessage(message);
                notification.setLink(link);
                notification.setTimestamp(LocalDateTime.now());

                notificationRepository.save(notification);

                Map<String, String> payload = new HashMap<>();
                payload.put("message", message);
                payload.put("link", link);

                messagingTemplate.convertAndSend("/topic/user/" + userId, payload);
            }
        } catch (Exception e) {
            System.err.println("Error occurred while sending notifications: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error while processing notifications.", e);
        }
    }
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    public List<Notification> getByUserId(Long userId) {
        return notificationRepository.findByUserId(userId);
    }
}


