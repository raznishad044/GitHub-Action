package com.mct.dms.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mct.dms.entities.User;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface DocumentEditUserRepo extends JpaRepository<User, Integer> {

    @Query("SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email) AND u.passwordRedirect = true")
    Optional<User> findByEmail(String email);


}
