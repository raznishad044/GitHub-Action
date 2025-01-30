package com.mct.dms.entities;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Image {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
     private String imageKey;
    private String imageTitle;
    private String filePath;
    private String originalFileName;

     @Transient
    private List<MultipartFile> imageFile; // This will not be persisted in the database but will handle file uploads.

    
    @ManyToOne
    @JoinColumn(name = "section_id")
    private SectionEntity section;
}
