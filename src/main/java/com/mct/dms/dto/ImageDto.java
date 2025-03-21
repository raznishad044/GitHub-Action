package com.mct.dms.dto;



public class ImageDto {

    private Long id;
    private String imageKey;
    private String imageTitle;
    private String filePath;
    private String originalFileName;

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

    public ImageDto(Long id, String imageKey, String imageTitle, String filePath, String originalFileName) {
        this.id = id;
        this.imageKey = imageKey;
        this.imageTitle = imageTitle;
        this.filePath = filePath;
        this.originalFileName = originalFileName;
    }

    public ImageDto() {
    }

    @Override
    public String toString() {
        return "ImageDto{" +
                "id=" + id +
                ", imageKey='" + imageKey + '\'' +
                ", imageTitle='" + imageTitle + '\'' +
                ", filePath='" + filePath + '\'' +
                ", originalFileName='" + originalFileName + '\'' +
                '}';
    }

    public void setImageBase64(String s) {
    }
}
