package com.mct.dms.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mct.dms.entities.User;
import com.mct.dms.enumerator.ERole;

public interface UserRepository extends JpaRepository<User, Long> {

    User getByEmail(String email);

    Optional<User> findByEmail(String email);

    Optional<User> findByfullName(@Param("fullName") String fullName);

    Optional<User> findByToken(@Param("token") String token);

    boolean existsByEmail(String email);

    List<User> findByRole(ERole role);

//    Optional<User> findBySetPasswordToken(String token);
    List<User> findByRoleContaining(ERole role);

    @Query("SELECT u FROM User u WHERE u.department.id = :departmentId")
    List<User> findByDepartmentId(@Param("departmentId") Long departmentId);

    @Query("SELECT u FROM User u WHERE u.role IN :roles")
    List<User> findUsersWithRoles(@Param("roles") List<ERole> roles);

    // Custom query method to find users by department ID
    List<User> findAllByDepartmentId(Long departmentId);

}
