package com.mct.dms.dto;



public class FolderCustomDTO {
    private String name;
    private String localPath;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocalPath() {
        return localPath;
    }

    public void setLocalPath(String localPath) {
        this.localPath = localPath;
    }

    public FolderCustomDTO(String name, String localPath) {
        this.name = name;
        this.localPath = localPath;
    }

    public FolderCustomDTO() {
    }

    @Override
    public String toString() {
        return "FolderCustomDTO{" +
                "name='" + name + '\'' +
                ", localPath='" + localPath + '\'' +
                '}';
    }
}
