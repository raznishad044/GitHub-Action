package com.mct.dms.AdminServices;

import com.mct.dms.dto.LoginRequestDTO;
import com.mct.dms.dto.LoginResponse;
import com.mct.dms.entities.AdminRegistration;
import com.mct.dms.entities.UserLogin;
import com.mct.dms.repositories.AdminRegistrationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LoginService {


    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AdminRegistrationRepository registrationRepository;

    public LoginResponse loginEmployee(LoginRequestDTO loginRequestDTO) {
        String msg;
        boolean status = false;
        AdminRegistration registrationEntity = null;

        Optional<AdminRegistration> optionalUser = registrationRepository.findByEmail(loginRequestDTO.getEmail());

        // Check if the user exists
        if (optionalUser.isPresent()) {
            registrationEntity = optionalUser.get();

            // Validate password using password encoder
            boolean isPasswordValid = passwordEncoder.matches(loginRequestDTO.getPassword(), registrationEntity.getPassword());

            if (isPasswordValid) {
                msg = "Login success";
                status = true;
            } else {
                msg = "Password is incorrect";
            }
        } else {
            msg = "User does not exist";
        }

        // Return LoginResponse with status and user details if login was successful
        return new LoginResponse(msg, status, status ? registrationEntity : null);
    }


    public boolean validateLogin(LoginRequestDTO loginRequestDTO) {

        Optional<AdminRegistration> optionalUser= registrationRepository.findByEmail(loginRequestDTO.getEmail());
        return true;
    }
}
