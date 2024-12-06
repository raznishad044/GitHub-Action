package com.mct.dms.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mct.dms.entities.User;
import com.mct.dms.repositories.UserRepository;

@Service
public class AdminUserService {

    @Autowired
    private UserRepository userRepository;

    public List<User> getAllUser()
    {
        return userRepository.findAll();
    }

}
