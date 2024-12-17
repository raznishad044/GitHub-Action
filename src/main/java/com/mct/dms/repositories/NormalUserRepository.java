package com.mct.dms.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mct.dms.entities.NormalUsers;
import com.mct.dms.enumerator.ERole;

@Repository
public interface NormalUserRepository  extends JpaRepository<NormalUsers, Long> {

    Optional<NormalUsers> findByEmail(String email);
    boolean existsByEmail(String email);




    List<NormalUsers> findByUserRole(ERole userRole);


    Optional<NormalUsers> findBySetPasswordToken(String token);

    List<NormalUsers> findByUserRoleContaining(ERole userRole);

    @Query("SELECT u FROM User u WHERE u.department.id = :departmentId")
    List<NormalUsers> findByDepartmentId(@Param("departmentId") Long departmentId);
}
