package com.mct.dms.repositories;

import com.mct.dms.entities.UserPassword;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserPasswordRepository extends JpaRepository<UserPassword,Long> {
}
