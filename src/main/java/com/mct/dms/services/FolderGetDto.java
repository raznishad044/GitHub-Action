package com.mct.dms.services;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FolderGetDto {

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
        private String createdBy;
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
        private Date createdDate;
        @JsonSerialize(using = BigDecimalCustomDeserializer.class)
        private BigDecimal version;
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
      //  @JsonIgnore
        private Date modifiedDate;
        private String keyword;
        private String description;
        private String comment;


    }

}
