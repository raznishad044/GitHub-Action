//package com.mct.dms.AdminServices.config;
//
//import com.mct.dms.entities.User;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.ldap.core.AttributesMapper;
//import org.springframework.ldap.core.LdapTemplate;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//
//import static org.springframework.ldap.query.LdapQueryBuilder.query;
//
//public class CustomUserDetailsService implements  UserDetailsService {
//
//
//    @Autowired
//    private LdapTemplate ldapTemplate;
//
//    @Override
//    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//        return ldapTemplate.search(
//                query().where("sAMAccountName").is(username),
//                (AttributesMapper<UserDetails>) attrs -> {
//                    String dn = attrs.get("distinguishedName").get().toString();
//                    String password = attrs.get("userPassword") != null ? attrs.get("userPassword").get().toString() : "";
//
//                    return User.withUsername(username)
//                            .password(password)
//                            .roles("USER") // Assign default role
//                            .build();
//                }
//        ).stream().findFirst().orElseThrow(() -> new UsernameNotFoundException("User not found"));
//    }
//}
