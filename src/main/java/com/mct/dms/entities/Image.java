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
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
public class Image {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
     private String imageKey;


    @Size(min = 3, max = 50, message = "Image title  must be between 3 and 50 characters.")
    private String imageTitle;

    private String filePath;

    private String originalFileName;

     @Transient
    private List<MultipartFile> imageFile; // This will not be persisted in the database but will handle file uploads.

    
    @ManyToOne
    @JoinColumn(name = "section_id")
    private SectionEntity section;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getImageKey() {
        return imageKey;
    }

    public void setImageKey(String imageKey) {
        this.imageKey = imageKey;
    }

    public String getImageTitle() {
        return imageTitle;
    }

    public void setImageTitle(String imageTitle) {
        this.imageTitle = imageTitle;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public List<MultipartFile> getImageFile() {
        return imageFile;
    }

    public void setImageFile(List<MultipartFile> imageFile) {
        this.imageFile = imageFile;
    }

    public SectionEntity getSection() {
        return section;
    }

    public void setSection(SectionEntity section) {
        this.section = section;
    }

    public Image(Long id, String imageKey, String imageTitle, String filePath, String originalFileName, List<MultipartFile> imageFile, SectionEntity section) {
        this.id = id;
        this.imageKey = imageKey;
        this.imageTitle = imageTitle;
        this.filePath = filePath;
        this.originalFileName = originalFileName;
        this.imageFile = imageFile;
        this.section = section;
    }

    public Image() {
    }

    @Override
    public String toString() {
        return "Image{" +
                "id=" + id +
                ", imageKey='" + imageKey + '\'' +
                ", imageTitle='" + imageTitle + '\'' +
                ", filePath='" + filePath + '\'' +
                ", originalFileName='" + originalFileName + '\'' +
                ", imageFile=" + imageFile +
                ", section=" + section +
                '}';
    }
}
