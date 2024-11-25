package com.mct.dms.AdminServices;

import com.mct.dms.entities.AdminRegistration;
import com.mct.dms.repositories.AdminRegistrationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RegistrationService {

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
