package com.mct.dms.requestDto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public class NotificationRequestDto {

    private Long id;
    private String message;
    private Long userId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timeStamp;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(LocalDateTime timeStamp) {
        this.timeStamp = timeStamp;
    }

    public NotificationRequestDto(Long id, String message, Long userId, LocalDateTime timeStamp) {
        this.id = id;
        this.message = message;
        this.userId = userId;
        this.timeStamp = timeStamp;
    }

    public NotificationRequestDto() {
    }

    @Override
    public String toString() {
        return "NotificationRequestDto{" +
                "id=" + id +
                ", message='" + message + '\'' +
                ", userId=" + userId +
                ", timeStamp=" + timeStamp +
                '}';
    }
}
