package com.mct.dms.AdminServices;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mct.dms.entities.AdminRegistration;
import com.mct.dms.repositories.AdminRegistrationRepository;

@Service
public class RegistrationService {

    private static final Logger log = LoggerFactory.getLogger(RegistrationService.class);

    @Autowired
    private AdminRegistrationRepository registrationRepository;

    public Optional<AdminRegistration> getByEmail(String email)
    {

        return registrationRepository.findByEmail(email);
    }


    public void deleteByid(Long id)
    {
        registrationRepository.deleteById(id);
    }

    public List<AdminRegistration> getAll()
    {
        return registrationRepository.findAll();
    }

    public boolean existsByEmail(String email) {
        return false;
    }
}
