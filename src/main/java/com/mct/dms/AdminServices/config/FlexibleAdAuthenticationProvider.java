package com.mct.dms.AdminServices.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.ldap.authentication.ad.ActiveDirectoryLdapAuthenticationProvider;
import org.springframework.security.ldap.userdetails.LdapUserDetailsMapper;

public class FlexibleAdAuthenticationProvider implements AuthenticationProvider {

    private final ActiveDirectoryLdapAuthenticationProvider delegate;


//    @Value("${ad.domain}")
    private final String  adDomain;

    public FlexibleAdAuthenticationProvider(String adDomain, String adUrl) {
        this.adDomain = adDomain;
        this.delegate = new ActiveDirectoryLdapAuthenticationProvider(adDomain, adUrl);
        this.delegate.setConvertSubErrorCodesToExceptions(true);
        this.delegate.setUseAuthenticationRequestCredentials(true);
        this.delegate.setUserDetailsContextMapper(new LdapUserDetailsMapper());
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();

        // If username does not contain '@', treat it as sAMAccountName and append domain
        if (!username.contains("@")) {
            username = username + "@" + adDomain;
        }

        // Use modified username for AD authentication
        UsernamePasswordAuthenticationToken updatedAuth = new UsernamePasswordAuthenticationToken(
                username, authentication.getCredentials());

        return delegate.authenticate(updatedAuth);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}