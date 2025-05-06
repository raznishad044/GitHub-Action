package com.mct.dms.repositories;

import com.mct.dms.entities.User;
import com.mct.dms.enumerator.ERole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    @Query("SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email) AND u.passwordRedirect = true")
  // @Query("SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email)")
    Optional<User> findByEmailIgnoreCase(@Param("email") String email);

    boolean existsByEmail(String email); // No need to modify this, as it only checks existence.

    @Query("SELECT u FROM User u WHERE u.department.id = :departmentId AND u.passwordRedirect = true")
    List<User> findByDepartmentId(@Param("departmentId") Long departmentId);

    @Query("SELECT u FROM User u WHERE u.role IN :roles AND u.passwordRedirect = true")
    List<User> findUsersWithRoles(@Param("roles") List<ERole> roles);

    @Query("SELECT u FROM User u WHERE u.email = :email AND u.passwordRedirect = true")
    User getByEmail(@Param("email") String email);

    @Query("SELECT u FROM User u WHERE u.id IN :ids AND u.passwordRedirect = true")
    List<User> findByIdIn(@Param("ids") List<Long> ids);

    @Query("SELECT u FROM User u WHERE u.id = :id AND u.passwordRedirect = true")
    Optional<User> findUserById(@Param("id") int i);

   // @Query("SELECT u FROM User u WHERE u.token = :token AND u.active = false")
    Optional<User> findByToken(@Param("token") String token);

    @Query("SELECT u FROM User u WHERE u.department.id = :id AND u.passwordRedirect = true")
    Collection<Object> findAllByDepartmentId(@Param("id") Long id);

    @Query("SELECT u FROM User u WHERE u.passwordRedirect = true")
    List<User> findAllWithPasswordSet();


    Optional<User> findByAdUserPrincipalName(String adUserPrincipalName); // NEW METHOD to find users by AD username


    Optional<User> findById(Long userId);

    User findByEmail(String loggedInUserEmail);


    @Query("SELECT u FROM User u WHERE LOWER(u.userEmail) = LOWER(:userEmail) AND u.passwordRedirect = true")
        // @Query("SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email)")
    Optional<User> findByUserEmailIgnoreCase(@Param("userEmail") String userEmail);

    List<User> findByPasswordRedirectFalse();

    @Query("SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email)")
        // @Query("SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email)")
    Optional<User> findByEmailIgnoreCases(@Param("email") String email);



    @Query("SELECT u FROM User u WHERE u.userEmail = :userEmail AND u.passwordRedirect = true")
    User getByUserEmail(@Param("userEmail") String userEmail);
}
