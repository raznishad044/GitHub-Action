package com.mct.dms.controller;

import com.mct.dms.entities.Notification;
import com.mct.dms.repositories.NotificationRepository;
import com.mct.dms.requestDto.NotificationRequestDto;
import com.mct.dms.services.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/notify")
@Slf4j
public class NotificationController {

    

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private NotificationService service;

    @GetMapping("/notifications")
    public ResponseEntity<List<NotificationRequestDto>> getAllNotifications() {
        try {
            List<Notification> notifications = service.getAllNotifications();
            List<NotificationRequestDto> dtos = notifications.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            log.error("Error fetching all notifications: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }


    @GetMapping("/{userId}")
    public ResponseEntity<List<NotificationRequestDto>> getUserNotifications(@PathVariable Long userId) {
        try {
            List<Notification> notifications = service.getByUserId(userId);
            List<NotificationRequestDto> dtos = notifications.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            log.error("Error fetching notifications for user ID {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }



    public NotificationRequestDto convertToDTO(Notification notification) {
        NotificationRequestDto dto = new NotificationRequestDto();
        dto.setId(notification.getId());
        dto.setMessage(notification.getMessage());

        // Check if the user is null
        if (notification.getUser() != null) {
            dto.setUserId(notification.getUser().getId());
        } else {
            // Handle the case where user is null
            log.warn("Notification with ID {} has a null user", notification.getId());
            dto.setUserId(null); // or handle it according to your business logic
        }

        dto.setTimeStamp(notification.getTimestamp()); // Ensure this is LocalDateTime
        return dto;
    }
}
