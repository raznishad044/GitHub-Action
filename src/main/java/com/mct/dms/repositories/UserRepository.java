package com.mct.dms.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mct.dms.entities.User;

public interface UserRepository extends JpaRepository<User, Long>{

 Optional<User> findByEmail(String email);

 @Query("SELECT u FROM User u WHERE u.department.id = :departmentId")
List<User> findByDepartmentId(@Param("departmentId") Long departmentId);

    
}