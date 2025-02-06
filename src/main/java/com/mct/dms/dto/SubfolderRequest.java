package com.mct.dms.dto;

public class SubfolderRequest {
    private String name;
    private String description;
    private Long parentFolderId;



    public Long getParentFolderId() {
        return parentFolderId;
    }
    public void setParentFolderId(Long parentFolderId) {
        this.parentFolderId = parentFolderId;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public SubfolderRequest(String name, String description, Long parentFolderId) {
        super();
        this.name = name;
        this.description = description;
        this.parentFolderId = parentFolderId;
    }


}
