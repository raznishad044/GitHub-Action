package com.mct.dms.controller;

import com.mct.dms.dto.FolderDto;
import com.mct.dms.dto.FolderRequest;
import com.mct.dms.entities.Folder;
import com.mct.dms.services.FolderGetDto;
import com.mct.dms.services.FolderService;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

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
        try {
            FolderGetDto folderDto = folderService.findById(id);
            return ResponseEntity.ok(folderDto);
        } catch (EntityNotFoundException e) {
            log.warn("Folder not found with id: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (Exception e) {
            log.error("Error fetching folder by id: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<FolderDto>> getAllWithParentAndChild() {
        try {
            List<FolderDto> folders = folderService.getAllFolder();
            return ResponseEntity.ok(folders);
        } catch (Exception e) {
            log.error("Error fetching all folders with parent and child: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<FolderDto>> getAllFolder() {
        try {
            List<FolderDto> folders = folderService.getAllFolders();
            return ResponseEntity.ok(folders);
        } catch (Exception e) {
            log.error("Error fetching all folders: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

     @PutMapping("/{folderId}")
     public ResponseEntity<Folder> updateFolder(@PathVariable Long folderId, @RequestParam String name) {
         try {
             Folder updatedFolder = folderService.updateFolder(folderId, name);
             return ResponseEntity.ok(updatedFolder);
         } catch (EntityNotFoundException e) {
             log.warn("Folder not found with id: {}", folderId);
             return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
         } catch (Exception e) {
             log.error("Error updating folder: {}", e.getMessage(), e);
             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
         }}

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteById(@PathVariable Long id) {
        try {
            folderService.deleteFolder(id);
            return ResponseEntity.ok("Folder deleted successfully with id: " + id);
        } catch (EntityNotFoundException e) {
            log.warn("Folder not found with id: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Folder not found with id: " + id);
        } catch (Exception e) {
            log.error("Error deleting folder: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred: " + e.getMessage());
        }
    }

      @GetMapping("/getAllWithDocuments")
      public ResponseEntity<List<Folder>> getAllFolders() {
          try {
              List<Folder> folders = folderService.getAllFoldersWithDocuments();
              return ResponseEntity.ok(folders);
          } catch (Exception e) {
              log.error("Error fetching all folders with documents: {}", e.getMessage(), e);
              return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
          }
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
        try {
            folderService.archiveFolder(id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            log.warn("Folder not found with id: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Error archiving folder: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<Void> restoreFolder(@PathVariable Long id) {
        try {
            folderService.restoreFolder(id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            log.warn("Folder not found with id: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Error restoring folder: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


    @GetMapping("/archivedFolders")
    public ResponseEntity<List<FolderGetDto>> getArchivedFolders() {
        try {
            List<FolderGetDto> archivedFolders = folderService.getArchivedFolders();
            return ResponseEntity.ok(archivedFolders);
        } catch (Exception e) {
            log.error("Error fetching archived folders: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/archivedFolders/{id}")
    public ResponseEntity<FolderGetDto> getArchivedFolderById(@PathVariable Long id) {
        try {
            FolderGetDto archivedFolder = folderService.findArchivedById(id);
            return ResponseEntity.ok(archivedFolder);
        } catch (EntityNotFoundException e) {
            log.warn("Archived folder not found with id: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (Exception e) {
            log.error("Error fetching archived folder by id: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }


    @GetMapping("/userAll/{userId}")
    public ResponseEntity<List<FolderDto>> getAllFoldersByUserId(@PathVariable Long userId) {
        log.info("Fetching all folders for user ID: {}", userId);
        try {
            List<FolderDto> folders = folderService.getAllFoldersByUserId(userId);
            if (folders.isEmpty()) {
                log.warn("No folders found for user ID: {}", userId);
            } else {
                log.info("Found {} folders for user ID: {}", folders.size(), userId);
            }
            return ResponseEntity.ok(folders);
        } catch (Exception e) {
            log.error("Error fetching folders by user ID: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }


    @GetMapping("/user/{userId}/all")
    public ResponseEntity<List<FolderDto>> getAllFoldersByUserId(@PathVariable long userId) {
        try {
            List<FolderDto> folderDtos = folderService.getAllFolderBasedUserId(userId);
            return ResponseEntity.ok(folderDtos);
        } catch (Exception e) {
            log.error("Error fetching all folders by user ID: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/archived/user")
    public ResponseEntity<List<FolderDto>> getArchivedFoldersByUserId(@RequestParam Long userId) {
        try {
            List<FolderDto> archivedFolders = folderService.getArchivedFoldersByUserId(userId);
            return ResponseEntity.ok(archivedFolders);
        } catch (Exception e) {
            log.error("Error fetching archived folders by user ID: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(null);
        }
    }
}
