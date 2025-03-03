package com.mct.dms.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Data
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
        private String keyword;
        private String description;
        @JsonSerialize(using = BigDecimalCustomDeserializer.class)
        private BigDecimal version;
        private String comment;

    }
}
