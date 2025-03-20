package com.mct.dms.dto;



import lombok.*;



public class FolderRequest {
    private String name;
    private Long parentId;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public FolderRequest(String name, Long parentId) {
        this.name = name;
        this.parentId = parentId;
    }

    public FolderRequest(String name) {
        this.name = name;
    }

    public FolderRequest() {
    }

    @Override
    public String toString() {
        return "FolderRequest{" +
                "name='" + name + '\'' +
                ", parentId=" + parentId +
                '}';
    }
}
