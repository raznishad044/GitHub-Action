package com.mct.dms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.entities.DocumentFolder;
import com.mct.dms.services.DocumentFolderService;

@RestController
@RequestMapping("/folder")
public class DocumentFolderController {

    @Autowired
    private DocumentFolderService folderService;


    @PostMapping("/create")
    public ResponseEntity<DocumentFolder> createFolder(
            @RequestParam String name,
            @RequestParam(required = false) Long parentId) {
        DocumentFolder folder = folderService.createFolder(name, parentId);
        return ResponseEntity.status(HttpStatus.CREATED).body(folder);
    }


}
