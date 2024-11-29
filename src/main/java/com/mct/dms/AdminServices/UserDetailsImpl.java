package com.mct.dms.AdminServices;

import com.mct.dms.entities.AdminRegistration;
import com.mct.dms.entities.NormalUsers;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Setter
@Getter
@NoArgsConstructor
@Builder
public class UserDetailsImpl implements UserDetails {

    private static final Logger log = LoggerFactory.getLogger(UserDetailsImpl.class);

    private Long id;
    private String email;  // Using email instead of username
    private String password;
    private String displayName;
    private Collection<? extends GrantedAuthority> authorities;

    

    public UserDetailsImpl(Long id, String email, String password, String displayName,
            Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.displayName = displayName;
        this.authorities = authorities;
    }

    public static UserDetailsImpl build(AdminRegistration adminRegistration) {
        // Convert user role to a SimpleGrantedAuthority
        List<GrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority(adminRegistration.getUserRole().name())
        );


        return new UserDetailsImpl(
                adminRegistration.getId(),
                adminRegistration.getEmail(),  // Ensure email is used here
                adminRegistration.getPassword(),
                adminRegistration.getDisplayName(),
                authorities
        );
    }

    public static UserDetailsImpl build(NormalUsers normalUsers) {
        List<GrantedAuthority> authorities1 = normalUsers.getUserRole().stream()
                .map(role -> new SimpleGrantedAuthority(role.name()))
                .collect(Collectors.toList());
        return new UserDetailsImpl(
                normalUsers.getId(),
                normalUsers.getEmail(),
                normalUsers.getPassword(),
                normalUsers.getDisplayName(),
                authorities1
        );
    }

    @Override
    public String getUsername() {
        return email;  // Return email as the "username"
    }


    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
