package com.mct.dms.dto;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ImageDto {

    private Long id;
    private String imageKey;
    private String imageTitle;
    private String filePath;
    private String originalFileName;
   // private MultipartFile imageFile; 

}
