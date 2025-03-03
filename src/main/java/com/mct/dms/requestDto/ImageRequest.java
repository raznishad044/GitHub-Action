package com.mct.dms.requestDto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class ImageRequest {

    private String imageKey;
    private String imageTitle;
    private String filePath;
   private String originalFileName;
    private MultipartFile imageFile;

}
