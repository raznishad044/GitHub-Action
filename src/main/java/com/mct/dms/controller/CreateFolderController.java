package com.mct.dms.controller;

import com.mct.dms.dto.FolderRequest;
import com.mct.dms.dto.SubfolderRequest;
import com.mct.dms.entities.Folder;
import com.mct.dms.entities.Subfolder;
import com.mct.dms.services.FolderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/folder")
public class CreateFolderController {


    @Autowired
    private FolderService folderService;




    @PostMapping("/create")
    public ResponseEntity<Folder> createFolder(@RequestBody FolderRequest folderRequest) {
        try {
            Folder folder = folderService.createFolder(folderRequest);
            return new ResponseEntity<>(folder, HttpStatus.CREATED); // Return created folder
        } catch (IOException e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // Handle error if folder creation fails
        }
    }

    // Endpoint to create a subfolder under an existing folder
    @PostMapping("/{folderName}/create")
    public ResponseEntity<Subfolder> createSubfolder(@PathVariable String folderName, @RequestBody SubfolderRequest subfolderRequest) {
        try {
            folderService.createSubfolder(folderName, subfolderRequest);
            return new ResponseEntity<>(HttpStatus.CREATED); // Return HTTP 201 status after subfolder creation
        } catch (IOException e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // Handle error if subfolder creation fails
        }

    }

}
