package com.mct.dms.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Date;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mct.dms.entities.DocumentFolder;
import com.mct.dms.repositories.DocumentFolderRepository;

@Service
public class DocumentFolderService {

    @Value("${dms.base-folder-path}") // Base path defined in application.properties
    private String baseFolderPath;

  @Autowired
  private DocumentFolderRepository documentFolderRepository;

    public DocumentFolder createFolder(String name, Long parentId) {
        DocumentFolder folder = new DocumentFolder();
        folder.setName(name);
        folder.setCreatedAt(new Date(0));

        String localPath;

        if (parentId != null) {
            // If parent folder exists, use its path
            DocumentFolder parent = documentFolderRepository.findById(parentId)
                .orElseThrow(() -> new RuntimeException("Parent folder not found"));
            folder.setParent(parent);

            // Create subfolder path
            localPath = Paths.get(parent.getLocalPath(), name).toString();
        } else {
            // Root folder created at base path
            localPath = Paths.get(baseFolderPath, name).toString();
        }

        // Create the directory in the filesystem
        Path path = Paths.get(localPath);
        try {
            Files.createDirectories(path);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create folder in filesystem", e);
        }

        // Save the local path to the database
        folder.setLocalPath(path.toString());

        return documentFolderRepository.save(folder);
    }


    
}
