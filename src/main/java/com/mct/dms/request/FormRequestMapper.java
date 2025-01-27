package com.mct.dms.request;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.entities.Field;
import com.mct.dms.entities.Form;
import com.mct.dms.entities.Image;
import com.mct.dms.entities.SectionEntity;

public class FormRequestMapper {

    public static Form toFormEntity(FormRequest formRequest) {
        Form formEntity = new Form();
        formEntity.setFormName(formRequest.getFormName());
        
        // Convert SectionRequest to SectionEntity
        List<SectionEntity> sectionEntities = formRequest.getSections().stream()
                .map(FormRequestMapper::toSectionEntity)
                .collect(Collectors.toList());

        formEntity.setSections(sectionEntities);
        return formEntity;
    }

    private static SectionEntity toSectionEntity(FormRequest.SectionRequest sectionRequest) {
        SectionEntity sectionEntity = new SectionEntity();
        sectionEntity.setTitle(sectionRequest.getTitle());
        sectionEntity.setHeading(sectionRequest.getHeading());
        sectionEntity.setDescription(sectionRequest.getDescription());
        
        // Convert fields
        sectionEntity.setFields(sectionRequest.getFields().stream()
                .map(FormRequestMapper::toFieldEntity)
                .collect(Collectors.toList()));

        // Convert images
        sectionEntity.setImages(sectionRequest.getImages().stream()
                .map(FormRequestMapper::toImageEntity)
                .collect(Collectors.toList()));

        return sectionEntity;
    }

    private static Field toFieldEntity(FormRequest.SectionRequest.FieldRequest fieldRequest) {
        Field fieldEntity = new Field();
        fieldEntity.setQuestion(fieldRequest.getQuestion());
        fieldEntity.setType(fieldRequest.getType());
        fieldEntity.setOptions(fieldRequest.getOptions());
        return fieldEntity;
    }

    private static Image toImageEntity(FormRequest.SectionRequest.ImageRequest imageRequest) {
        Image imageEntity = new Image();
        imageEntity.setImageKey(imageRequest.getImageKey());
        imageEntity.setImageTitle(imageRequest.getImageTitle());
        
        // Assuming you want to store the file paths or URLs, not the files themselves
        List<String> imagePaths = imageRequest.getImageFiles().stream()
                .map(multipartFile -> {
                    // Implement file storage logic here (e.g., save to file system or cloud)
                    return saveFile(multipartFile);  // This method would return the file path or URL
                })
                .collect(Collectors.toList());
    
      //  imageEntity.setImagePaths(imagePaths);
        return imageEntity;
    }
    private static String saveFile(MultipartFile file) {
    // Implement your file saving logic (e.g., saving to file system, database, or cloud storage)
    // For example, saving it locally in a specific directory
    try {
        String fileName = file.getOriginalFilename();
        Path path = Paths.get("D:\\DMS\\Files" + fileName);
        Files.write(path, file.getBytes());
        return path.toString();  // Return the file path or URL
    } catch (IOException e) {
        e.printStackTrace();
        // Handle error properly, e.g., throw a custom exception
        return null;
    }
}
}