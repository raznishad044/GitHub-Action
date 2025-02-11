package com.mct.dms.controller;

import com.mct.dms.dto.FolderDto;
import com.mct.dms.dto.FolderRequest;
import com.mct.dms.dto.SubfolderRequest;
import com.mct.dms.entities.Folder;
import com.mct.dms.entities.Subfolder;
import com.mct.dms.services.FolderService;
import org.springframework.beans.factory.annotation.Autowired;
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
    public ResponseEntity<Folder> createFolder(@RequestBody FolderRequest folderRequest) throws IOException {
        return ResponseEntity.ok(folderService.createFolder(folderRequest));
    }

    @PostMapping("/{folderId}/subfolder/create")
    public ResponseEntity<SubfolderRequest> createSubfolder(@PathVariable Long folderId,
                                                            @RequestBody SubfolderRequest subfolderRequest) throws IOException {
        subfolderRequest.setParentFolderId(folderId); // ✅ Ensuring parent folder ID is set
        return ResponseEntity.ok(folderService.createSubfolder(subfolderRequest));
    }

    @GetMapping("/GetById&ByFolderName")
    public Optional<Folder> getFolder(@RequestParam(required = false) Long id,
                                      @RequestParam(required = false) String name) {
        return folderService.getFolder(id, name);
    }

//    @GetMapping("/all")
//    public ResponseEntity<List<FolderDto>> getAllFolder() {
//        List<FolderDto> folders = folderService.getAllFolders();
//        return ResponseEntity.ok(folders);
//    }

    @PutMapping("/{folderId}")
    public ResponseEntity<Folder> updateFolder(@PathVariable Long folderId, @RequestBody FolderRequest request) {
        return ResponseEntity.ok(folderService.updateFolder(folderId, request));
    }

    @PutMapping("/subfolder/{subfolderId}")
    public ResponseEntity<Subfolder> updateSubfolder(@PathVariable Long subfolderId, @RequestBody SubfolderRequest request) {
        return ResponseEntity.ok(folderService.updateSubfolder(subfolderId, request));
    }

}
