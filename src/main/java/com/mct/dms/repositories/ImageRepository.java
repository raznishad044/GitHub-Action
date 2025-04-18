package com.mct.dms.repositories;

import com.mct.dms.entities.Image;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImageRepository extends JpaRepository<Image, Long> {


    boolean existsByImageKey(String imageKey);
}
