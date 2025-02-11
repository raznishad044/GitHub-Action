package com.mct.dms.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FolderCustomDTO {
    private String name;
    private String description;
    private String localPath;
}
