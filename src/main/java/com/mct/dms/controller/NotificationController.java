package com.mct.dms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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

     @GetMapping("/{userId}")
    public List<Notification> getUserNotifications(@PathVariable Long userId) {
        return notificationRepository.findByUserId(userId);
    }

}
