package com.mct.dms.AdminServices;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.mct.dms.entities.User;
import com.mct.dms.repositories.UserRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(UserDetailsService.class);

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        System.out.println("Loading user by email: " + email);  // Add debug print
        Optional<User> user = userRepository.findByEmailIgnoreCase(email);
        if (user.isPresent()) {
            return UserDetailsImpl.build(user.get());

        }

        Optional<User> User = userRepository.findByEmailIgnoreCase(email);

        if (User.isPresent()) {

            return UserDetailsImpl.build(User.get());
        }

        throw new UsernameNotFoundException("user not found with this email:" + email);

    }

}
