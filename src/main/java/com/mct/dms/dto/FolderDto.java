package com.mct.dms.dto;

import lombok.*;

import java.util.List;


@AllArgsConstructor
@NoArgsConstructor
@Data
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
    @Data
    public static class SubfolderDto {
        private Long id;
        private String name;
        private String localPath;
    }
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    @Data
    public static class DocumentFolderDto {
        private Long id;
        private String fileName;
        private String filePath;
    }


}
