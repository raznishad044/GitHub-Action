package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
public class UserProfileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String imagePath; // Path to store the profile image

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @JsonIgnore
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private User user; // Map to UserEntity

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime uploadedAt; // Optional: Timestamp for upload

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public UserProfileEntity(Long id, String imagePath, User user, LocalDateTime uploadedAt) {
        this.id = id;
        this.imagePath = imagePath;
        this.user = user;
        this.uploadedAt = uploadedAt;
    }

    public UserProfileEntity() {
    }

    @Override
    public String toString() {
        return "UserProfileEntity{" +
                "id=" + id +
                ", imagePath='" + imagePath + '\'' +
                ", user=" + user +
                ", uploadedAt=" + uploadedAt +
                '}';
    }
}
