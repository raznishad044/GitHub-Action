package com.mct.dms.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mct.dms.entities.User;

public interface UserRepository extends JpaRepository<User, Long>{

    
    
}