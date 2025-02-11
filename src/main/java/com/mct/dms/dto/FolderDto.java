package com.mct.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class FolderDto {

    private Long folderId;
    private String folderName;
    private String folderPath;
    private List<SubfolderDto> subfolders;
    private List<DocumentFolderDto> documents;

    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    public static class SubfolderDto {
        private Long id;
        private String name;
        private String localPath;
    }
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    public static class DocumentFolderDto {
        private Long id;
        private String fileName;
        private String filePath;

    }
}
