package com.mct.dms.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mct.dms.entities.Image;

public interface ImageRepository extends JpaRepository<Image, Long> {


    boolean existsByImageKey(String imageKey);
}
