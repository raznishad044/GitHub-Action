package com.mct.dms.dto;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ImageDto {

    private Long id;
    private String imageKey;
    private String imageTitle;
    private String filePath;
    private String originalFileName;
   // private MultipartFile imageFile; 

}
