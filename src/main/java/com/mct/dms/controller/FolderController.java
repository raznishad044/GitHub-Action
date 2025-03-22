package com.mct.dms.controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.dto.FolderDto;
import com.mct.dms.dto.FolderRequest;
import com.mct.dms.entities.Folder;
import com.mct.dms.services.FolderGetDto;
import com.mct.dms.services.FolderService;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
@RequestMapping("/folder")
public class FolderController {

    @Autowired
    private FolderService folderService;

    @PostMapping("/create")
    public ResponseEntity<?> createFolder(@RequestBody FolderRequest folderRequest) {
    log.info("Received request to create folder: {}", folderRequest.getName());
    
    try {
        Folder folder = folderService.createFolder(folderRequest, folderRequest.getParentId());
        log.info("Folder created successfully: {} at {}", folder.getName(), folder.getLocalPath());
        return ResponseEntity.status(HttpStatus.CREATED).body(folder);
        
    } catch (IOException e) {
        log.error("Error creating folder: {}", e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error creating folder: " + e.getMessage());
        
    } catch (IllegalArgumentException e) {
        log.warn("Invalid folder creation request: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Invalid request: " + e.getMessage());
    }
}

    @GetMapping("/getById")
    public ResponseEntity<FolderGetDto> getFolderById(@RequestParam Long id) {
        FolderGetDto folderDto = folderService.findById(id);
        return ResponseEntity.ok(folderDto);
    }

    @GetMapping("/getAll")
    public List<FolderDto> getAllWithParentAndChild()
    {
        List<FolderDto>  folderss=folderService.getAllFolder();
        return  folderss;
    }

    @GetMapping("/all")
    public ResponseEntity<List<FolderDto>> getAllFolder() {
        List<FolderDto> folders = folderService.getAllFolders();
        return ResponseEntity.ok(folders);
    }

     @PutMapping("/{folderId}")
    public ResponseEntity<Folder> updateFolder(@PathVariable Long folderId, @RequestParam String name) {
        return ResponseEntity.ok(folderService.updateFolder(folderId, name));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteById(@PathVariable Long id) {
        try {
            folderService.deleteFolder(id);
            return ResponseEntity.ok("Folder deleted successfully with id: " + id);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Folder not found with id: " + id);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred: " + e.getMessage());
        }
      }

      @GetMapping("/getAllWithDocuments")
      public List<Folder> getAllFolders()
    {
        return folderService.getAllFoldersWithDocuments();
    }

      @GetMapping("/getWithDocuments")
       public ResponseEntity<?> getFolderByIdWithDocument(@RequestParam Long id) {
          try {
            Optional<Folder> folderOptional = folderService.findByIdWithDocument(id);
            if (folderOptional.isPresent()) {
                return ResponseEntity.ok(folderOptional.get());
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Folder not found");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/archive")
    public ResponseEntity<Void> archiveFolder(@PathVariable Long id) {
        folderService.archiveFolder(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<Void> restoreFolder(@PathVariable Long id) {
        folderService.restoreFolder(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/archivedFolders")
    public ResponseEntity<List<FolderGetDto>> getArchivedFolders() {
        return ResponseEntity.ok(folderService.getArchivedFolders());
    }

    @GetMapping("/archivedFolders/{id}")
    public ResponseEntity<FolderGetDto> getArchivedFolderById(@PathVariable Long id) {
        return ResponseEntity.ok(folderService.findArchivedById(id));
    }

//    @GetMapping("/user/{userId}")
//    public ResponseEntity<List<FolderDto>> getFoldersByUserId(@PathVariable Long userId) {
//        List<FolderDto> folders = folderService.getFoldersByUserId(userId);
//        return ResponseEntity.ok(folders);
//    }

    @GetMapping("/userAll/{userId}")
    public ResponseEntity<List<FolderDto>> getAllFoldersByUserId(@PathVariable Long userId) {
        log.info("Fetching all folders for user ID: {}", userId);

        List<FolderDto> folders = folderService.getAllFoldersByUserId(userId);

        if (folders.isEmpty()) {
            log.warn("No folders found for user ID: {}", userId);
        } else {
            log.info("Found {} folders for user ID: {}", folders.size(), userId);
        }

        return ResponseEntity.ok(folders);
    }

    @GetMapping("/user/{userId}/all")
    public ResponseEntity<List<FolderDto>> getAllFoldersByUserId(@PathVariable long userId) {
        try {
            List<FolderDto> folderDtos = folderService.getAllFolderBasedUserId(userId);
            return ResponseEntity.ok(folderDtos);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/archived/user")
    public ResponseEntity<List<FolderDto>> getArchivedFoldersByUserId(@RequestParam Long userId) {
        try {
            List<FolderDto> archivedFolders = folderService.getArchivedFoldersByUserId(userId);
            return ResponseEntity.ok(archivedFolders);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }
}
