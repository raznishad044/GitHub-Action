package com.mct.dms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.dto.DocumentRequestDto;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.services.DocumentDataWithPermissionService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

@RestController
@RequestMapping("/controller")
public class DocumentPermissionWithDataController {

@Autowired
private DocumentDataWithPermissionService documentFileService;

@PostMapping("/save")
public ResponseEntity<DocumentEntity> saveDocumentWithFileAndData(
        @RequestBody DocumentRequestDto documentRequestDto,   // Binding DocumentRequestDto from request body
        @RequestParam("file") MultipartFile file) {            // Binding file from request param
    try {
        // Call the service to save document and file
        DocumentEntity savedDocument = documentFileService.saveOrUpdateDocument(documentRequestDto, file);
        return new ResponseEntity<>(savedDocument, HttpStatus.CREATED); // Return saved document with HTTP 201
    } catch (IllegalArgumentException e) {
        // Return bad request if an error occurs
        return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
    } catch (Exception e) {
        // Return internal server error for unexpected errors
        return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

}

//     @Autowired
//     private DocumentFileService documentFileService;

//     @Autowired
//     private PermissionForDocumentService permissionForDocumentService;

//     @PostMapping("/process")
//     public ResponseEntity<?> processDocument(@RequestBody DocumentRequestDto request) {
//         try {
//             // Step 1: Validate Roles
//             if (request.getRoles().size() != (request.getDepartmentIds().size() + request.getUserIds().size())) {
//                 return ResponseEntity.badRequest().body("The number of roles must match the total number of departments and users.");
//             }

//             // Step 2: Upload Documents
//             List<DocumentEntity> uploadedDocuments = documentFileService.saveFilesWithValidation(request.getFiles());

//             // Step 3: Update Document Details
//             for (DocumentEntity document : uploadedDocuments) {
//               //  document.setTitle(request.getTitle());
//                 document.setDescription(request.getDescription());
//                 document.setAssignToOwner(request.getAssignToOwner());
//                 documentFileService.updateDocument(document.getId(), document);
//             }

//             // Step 4: Assign Permissions
//             for (DocumentEntity document : uploadedDocuments) {
//                 permissionForDocumentService.assignPermission(
//                         document.getId(),
//                         request.getDepartmentIds(),
//                         request.getUserIds(),
//                         request.getRoles()
//                 );
//             }

//             return ResponseEntity.status(HttpStatus.OK).body("Documents processed successfully.");

//         } catch (IllegalArgumentException e) {
//             return ResponseEntity.badRequest().body(e.getMessage());
//         } catch (Exception e) {
//             e.printStackTrace();
//             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                                  .body("An unexpected error occurred. Please contact support.");
//         }
 


//     }

