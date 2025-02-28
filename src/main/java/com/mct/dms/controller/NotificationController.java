package com.mct.dms.controller;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.mct.dms.requestDto.NotificationRequestDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.entities.Notification;
import com.mct.dms.repositories.NotificationRepository;
import com.mct.dms.services.NotificationService;

@RestController
@RequestMapping("/notify")
public class NotificationController {

    

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private NotificationService service;

    @GetMapping("/notifications")
    public ResponseEntity<List<NotificationRequestDto>> getAllNotifications() {
        List<Notification> notifications = service.getAllNotifications();
        List<NotificationRequestDto> dtos = notifications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

     @GetMapping("/{userId}")
    public ResponseEntity<List<NotificationRequestDto>> getUserNotifications(@PathVariable Long userId) {
      List<Notification> notifications=service.getByUserId(userId);
         List<NotificationRequestDto> dtos = notifications.stream()
                 .map(this::convertToDTO)
                 .collect(Collectors.toList());
         return ResponseEntity.ok(dtos);
    }



    public NotificationRequestDto convertToDTO(Notification notification) {
        NotificationRequestDto dto = new NotificationRequestDto();
        dto.setId(notification.getId());
        dto.setMessage(notification.getMessage());
        dto.setUserId(notification.getUser().getId());
        dto.setTimeStamp(notification.getTimestamp()); // Ensure this is LocalDateTime
        return dto;
    }
}
