package com.mct.dms.controller;

import com.mct.dms.services.DeleteFolderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("deleteApi")
public class DeleteFolderController {

    @Autowired
    private DeleteFolderService deleteFolderService;


    @DeleteMapping("/{folderId}")
    public ResponseEntity<String> deleteFolder(@PathVariable Long folderId) {
        deleteFolderService.deleteFolder(folderId);
        return ResponseEntity.ok("Folder and its subfolders deleted & archived successfully.");
    }


    @DeleteMapping("/subfolder/{subfolderId}")
    public ResponseEntity<String> deleteSubfolder(@PathVariable Long subfolderId) {
        deleteFolderService.deleteSubfolder(subfolderId);
        return ResponseEntity.ok("Subfolder deleted & archived successfully.");
    }


    @PutMapping("/restore/{folderId}")
    public ResponseEntity<String> restoreFolder(@PathVariable Long folderId) {
        deleteFolderService.restoreFolder(folderId);
        return ResponseEntity.ok("Folder and its subfolders restored successfully.");
    }


    @PutMapping("/restore/subfolder/{subfolderId}")
    public ResponseEntity<String> restoreSubfolder(@PathVariable Long subfolderId) {
        deleteFolderService.restoreSubfolder(subfolderId);
        return ResponseEntity.ok("Subfolder restored successfully.");
    }

}
