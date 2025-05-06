package com.mct.dms.entities.digitalSignature;

import com.mct.dms.entities.User;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;


@Entity
public class KeyPairEntity {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String privateKey;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String publicKey;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private User user;

    @Column(unique = true)
    private String userEmail;

    public User getUser() {
        return user;
    }

    public KeyPairEntity(Long id, String privateKey, String publicKey, User user, String userEmail) {
        this.id = id;
        this.privateKey = privateKey;
        this.publicKey = publicKey;
        this.user = user;
        this.userEmail = userEmail;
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

    public String getPrivateKey() {
        return privateKey;
    }

    public void setPrivateKey(String privateKey) {
        this.privateKey = privateKey;
    }

    public String getPublicKey() {
        return publicKey;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }



    public void setPublicKey(String publicKey) {
        this.publicKey = publicKey;
    }

    public KeyPairEntity() {
    }

    @Override
    public String toString() {
        return "KeyPairEntity{" +
                "id=" + id +
                ", privateKey='" + privateKey + '\'' +
                ", publicKey='" + publicKey + '\'' +
                ", user=" + user +
                ", userEmail='" + userEmail + '\'' +
                '}';
    }
}


