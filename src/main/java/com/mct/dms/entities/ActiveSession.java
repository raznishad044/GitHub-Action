package com.mct.dms.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;

@Entity
public class ActiveSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private User user;

    @Column(name = "jwt_token", unique = true, length = 500)
    private String jwtToken;

    @Column(name = "created_at", updatable = false)
//    @CreationTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime createdAt;

    @Column(name = "last_activity_at")
    @UpdateTimestamp
    private LocalDateTime lastActivityAt;

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getJwtToken() {
        return jwtToken;
    }

    public void setJwtToken(String jwtToken) {
        this.jwtToken = jwtToken;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public long getLastActivityAtMillis() {
        return lastActivityAt.toInstant(ZoneOffset.UTC).toEpochMilli();
    }

    public void setLastActivityAt(LocalDateTime lastActivityAt) {
        this.lastActivityAt = lastActivityAt;
    }



    @Override
    public String toString() {
        return "ActiveSession{" +
                "id=" + id +
                ", user=" + user +
                ", jwtToken='" + jwtToken + '\'' +
                ", createdAt=" + createdAt +
                ", lastActivityAt=" + lastActivityAt +
                '}';
    }

    public ActiveSession() {
    }

    public ActiveSession(Long id, User user, String jwtToken, LocalDateTime createdAt) {
        this.id = id;
        this.user = user;
        this.jwtToken = jwtToken;
        this.createdAt = createdAt;
    }
}