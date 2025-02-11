package com.mct.dms.controller;

import com.mct.dms.dto.FolderDto;
import com.mct.dms.dto.FolderRequest;
import com.mct.dms.dto.SubfolderRequest;
import com.mct.dms.entities.Folder;
import com.mct.dms.entities.Subfolder;
import com.mct.dms.services.FolderService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/folder")
public class CreateFolderController {


    @Autowired
    private FolderService folderService;

    @PostMapping("/create")
    public ResponseEntity<?> createFolder(@RequestBody FolderRequest folderRequest) {
        try {
            Folder folder = folderService.createFolder(folderRequest,folderRequest.getParentId());
            return ResponseEntity.status(HttpStatus.CREATED).body(folder);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating folder: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid request: " + e.getMessage());
        }
    }

    @GetMapping("/getById")
    public ResponseEntity<?> getFolderByIdAndName(@RequestParam Long id) {
        try {
            Optional<Folder> folderOptional = folderService.findById(id);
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

//    @GetMapping("/all")
//    public ResponseEntity<List<FolderDto>> getAllFolder() {
//        List<FolderDto> folders = folderService.getAllFolders();
//        return ResponseEntity.ok(folders);
//    }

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
        return folderService.getAllfolderWithDocument();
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



}
