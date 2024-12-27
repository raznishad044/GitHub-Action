package com.mct.dms.AdminServices;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mct.dms.entities.User;
import com.mct.dms.repositories.UserRepository;

@Service
public class RegistrationService {

    private static final Logger log = LoggerFactory.getLogger(RegistrationService.class);

    @Autowired
    private UserRepository userRepository;

    public Optional<User> getByEmail(String email)
    {

        return userRepository.findByEmail(email);
    }


    public void deleteByid(Long id)
    {
        userRepository.deleteById(id);
    }

    public List<User> getAll()
    {
        return userRepository.findAll();
    }

    public boolean existsByEmail(String email) {
        return false;
    }
}
