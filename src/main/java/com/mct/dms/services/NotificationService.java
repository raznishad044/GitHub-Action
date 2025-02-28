package com.mct.dms.services;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.Notification;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.NotificationRepository;
import com.mct.dms.repositories.UserRepository;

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

    public void sendNotificationToUsers(List<Long> userIds, Long documentId, String message) {
        try {
            // Fetch the document object
            DocumentEntity document = documentRepository.findById(documentId)
                    .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

            for (Long userId : userIds) {
                // Fetch the user object
                User user = userRepository.findById(Math.toIntExact(userId))
                        .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

                // Create a new Notification
                Notification notification = new Notification();
                notification.setUser(user); // Set the user object
                notification.setDocument(document);
                notification.setMessage(message);
                notification.setTimestamp(new Date());

                notificationRepository.save(notification);

                messagingTemplate.convertAndSend("/topic/user/" + userId, message);
            }
        } catch (Exception e) {
            // Log the error and rethrow if necessary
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


