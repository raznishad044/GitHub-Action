package com.mct.dms.controller;


import com.mct.dms.dto.MetadataAssignmentDTO;
import com.mct.dms.dto.MetadataGroupDTO;
import com.mct.dms.dto.MetadataSearchDTO;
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




    @PostMapping("/create-group")
    public ResponseEntity<MetadataGroupDTO> createMetadataGroup(@RequestBody MetadataGroupDTO requestDTO) {
        MetadataGroupDTO createdGroup = metadataService.createMetadataGroup(requestDTO);
        return ResponseEntity.ok(createdGroup);
    }

//    @PostMapping("/assign/{documentId}")
//    public ResponseEntity<Void> addMetadataToDocument(@PathVariable Long documentId, @RequestBody MetadataAssignmentDTO requestDTO) {
//        metadataService.addMetadataToDocument(documentId, requestDTO);
//        return ResponseEntity.ok().build();
//    }

//    @GetMapping("/search")
//    public ResponseEntity<List<DocumentEntity>> searchDocumentsByMetadata(@RequestBody MetadataSearchDTO searchDTO) {
//        List<DocumentEntity> documents = metadataService.searchDocumentsByMetadata(searchDTO);
//        return ResponseEntity.ok(documents);
//    }

//    @PutMapping("/update/{documentId}")
//    public ResponseEntity<Void> updateDocumentMetadata(@PathVariable Long documentId, @RequestBody MetadataAssignmentDTO updatedMetadata) {
//        metadataService.updateDocumentMetadata(documentId, updatedMetadata);
//        return ResponseEntity.ok().build();
//    }

    @GetMapping("/groups")
    public ResponseEntity<List<MetadataGroup>> getAllMetadataGroups() {
        List<MetadataGroup> groups = metadataService.getAllMetadataGroups();
        return ResponseEntity.ok(groups);
    }

    @DeleteMapping("/delete/{groupId}")
    public ResponseEntity<Void> deleteMetadataGroup(@PathVariable Long groupId) {
        metadataService.deleteMetadataGroup(groupId);
        return ResponseEntity.ok().build();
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


