package com.mct.dms.AdminServices;

import com.mct.dms.entities.AdminRegistration;
import com.mct.dms.entities.NormalUsers;
import com.mct.dms.repositories.AdminRegistrationRepository;
import com.mct.dms.repositories.NormalUserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(UserDetailsService.class);

    @Autowired
    private AdminRegistrationRepository adminRegistrationRepository;

    @Autowired
    private NormalUserRepository normalUserRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        System.out.println("Loading user by email: " + email);  // Add debug print
        Optional<AdminRegistration> user = adminRegistrationRepository.findByEmail(email);
        if (user.isPresent()) {
            return UserDetailsImpl.build(user.get());


        }

        Optional<NormalUsers> normalUsers = normalUserRepository.findByEmail(email);


        if (normalUsers.isPresent()) {

            return UserDetailsImpl.build(normalUsers.get());
        }

        throw new UsernameNotFoundException("user not found with this email:" + email);


    }


}
