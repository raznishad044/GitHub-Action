package com.mct.dms.AdminServices;

import com.mct.dms.dto.LoginRequestDTO;
import com.mct.dms.dto.LoginResponse;
import com.mct.dms.entities.User;
import com.mct.dms.entities.UserPassword;
import com.mct.dms.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LoginService {

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UserRepository userRepository;

    public LoginResponse loginEmployee(LoginRequestDTO loginRequestDTO) {
        String msg;
        boolean status = false;
        User registrationEntity = null;

        Optional<User> optionalUser = userRepository.findByEmailIgnoreCase(loginRequestDTO.getEmail());

        // Check if the user exists
        if (optionalUser.isPresent()) {
            registrationEntity = optionalUser.get();


            User user = optionalUser.get();

            // Get the UserPassword object
            UserPassword userPassword = user.getPassword();

            if (userPassword == null) {
                throw new IllegalArgumentException("Password not set for user");
            }

            // Get the actual password string
            String storedPasswordHash = userPassword.getUserPassword();

            boolean isPasswordValid = passwordEncoder.matches(loginRequestDTO.getPassword(), storedPasswordHash);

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

        Optional<User> optionalUser = userRepository.findByEmailIgnoreCase(loginRequestDTO.getEmail());
        return true;
    }
}
