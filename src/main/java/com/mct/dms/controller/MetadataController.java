package com.mct.dms.controller;


import com.mct.dms.dto.MetadataGroupDTO;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.MetadataGroup;
import com.mct.dms.services.MetadataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/metadata")
public class MetadataController {

    @Autowired
    private MetadataService metadataService;


    @PostMapping("/groups")
    public ResponseEntity<MetadataGroup> createMetadataGroup(@RequestBody MetadataGroupDTO requestDTO) {
        try {
            MetadataGroup createdGroup = metadataService.createMetadataGroup(requestDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdGroup);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/documents/{documentId}/metadata")
    public ResponseEntity<String> addMetadataToDocument(
            @PathVariable Long documentId,
            @RequestBody MetadataGroupDTO requestDTO) {
        try {
            metadataService.addMetadataToDocument(documentId, requestDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Metadata successfully added to document");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error adding metadata: " + e.getMessage());
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<DocumentEntity>> searchDocuments(
            @RequestParam String groupName,
            @RequestParam String labelName,
            @RequestParam String value) {
        try {
            List<DocumentEntity> documents = metadataService.searchDocumentsByMetadata(groupName, labelName, value);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/documents/{documentId}/metadata")
    public ResponseEntity<String> updateDocumentMetadata(
            @PathVariable Long documentId,
            @RequestBody MetadataGroupDTO updatedMetadata) {
        try {
            metadataService.updateDocumentMetadata(documentId, updatedMetadata);
            return ResponseEntity.ok("Document metadata updated successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating metadata: " + e.getMessage());
        }
    }

    @GetMapping("/groups")
    public ResponseEntity<List<MetadataGroup>> getAllMetadataGroups() {
        try {
            List<MetadataGroup> groups = metadataService.getAllMetadataGroups();
            return ResponseEntity.ok(groups);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/groups/{groupId}")
    public ResponseEntity<String> deleteMetadataGroup(@PathVariable Long groupId) {
        try {
            metadataService.deleteMetadataGroup(groupId);
            return ResponseEntity.ok("Metadata group deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting metadata group: " + e.getMessage());
        }
    }
//    @PostMapping("/group")
//    public ResponseEntity<MetadataGroup> addMetadataGroup(@RequestBody MetadataGroup metadataGroup){
//        MetadataGroup createGroup = metadataService.createMetadataGroup(metadataGroup);
//
//        return ResponseEntity.status(HttpStatus.CREATED).body(createGroup);
//    }
//
//
//    @PostMapping("/label")
//    public ResponseEntity<MetadataLabel> addMetaDataLabel(MetadataLabel metadataLabel){
//        MetadataLabel createLabel = metadataService.addMetadataLabel(metadataLabel);
//
//        return ResponseEntity.status(HttpStatus.CREATED).body(createLabel);
//    }
//
//    @PostMapping("/value")
//
//    public ResponseEntity<MetadataValue> addMetadataValue(MetadataValue metadataValue){
//
//        MetadataValue createValue=metadataService.addMetadataValue(metadataValue);
//
//        return ResponseEntity.status(HttpStatus.CREATED).body(metadataValue);
//    }
//
//    public ResponseEntity<List<DocumentEntity>>  searchDocument(@RequestBody String groupName, String labelName, String value){
//
//
//        List<DocumentEntity> documentEntities = metadataService.searchMetadata(groupName,labelName,value);
//        return ResponseEntity.ok(documentEntities);
//    }


}
