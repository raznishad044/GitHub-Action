package com.mct.dms.requestDto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.Setter;

public class ImageRequest {

    private String imageKey;
    private String imageTitle;
    private String filePath;
   private String originalFileName;
    private MultipartFile imageFile;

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

    public MultipartFile getImageFile() {
        return imageFile;
    }

    public void setImageFile(MultipartFile imageFile) {
        this.imageFile = imageFile;
    }

    public ImageRequest(String imageKey, String imageTitle, String filePath, String originalFileName, MultipartFile imageFile) {
        this.imageKey = imageKey;
        this.imageTitle = imageTitle;
        this.filePath = filePath;
        this.originalFileName = originalFileName;
        this.imageFile = imageFile;
    }

    public ImageRequest() {
    }

    @Override
    public String toString() {
        return "ImageRequest{" +
                "imageKey='" + imageKey + '\'' +
                ", imageTitle='" + imageTitle + '\'' +
                ", filePath='" + filePath + '\'' +
                ", originalFileName='" + originalFileName + '\'' +
                ", imageFile=" + imageFile +
                '}';
    }
}
