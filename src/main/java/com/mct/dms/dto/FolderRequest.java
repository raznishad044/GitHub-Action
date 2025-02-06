package com.mct.dms.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.mct.dms.entities.Subfolder;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.List;


public class FolderRequest {
    private String name;
    private String description;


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
    @JsonCreator
    public FolderRequest(String name, String description) {
        super();
        this.name = name;
        this.description = description;
    }
    public FolderRequest(Long id, String name2) {
        // TODO Auto-generated constructor stub
    }
    public FolderRequest(Long id) {
        // TODO Auto-generated constructor stub
    }
    public FolderRequest(Long id, String name2, String description2, String localPath, List<Subfolder> subfolders) {
        // TODO Auto-generated constructor stub
    }

}
