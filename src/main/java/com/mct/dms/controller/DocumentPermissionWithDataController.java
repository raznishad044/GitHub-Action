package com.mct.dms.controller;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.dto.DocumentRequestDto;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.services.DocumentDataWithPermissionService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/documents")
public class DocumentPermissionWithDataController {

    @Autowired
    private DocumentDataWithPermissionService documentFileService;

    private static final Logger log = LoggerFactory.getLogger(DocumentDataWithPermissionService.class);
    
        
    
  /**
     * API to save or update a document along with its file.
     *
     * @param id                   the document ID (optional for updates)
     * @param fileName             the name of the file
     * @param assignToDepartmentIds IDs of departments to assign the document to
     * @param createdBy            the user who created the document
     * @param createdDate          the date the document was created
     * @param assignToOwnerId      the owner of the document
     * @param keyword              keywords for the document
     * @param comment              comments for the document
     * @param description          description of the document
     * @param version              version of the document
     * @param notifyUsers          user IDs to notify about the document
     * @param file                 the file to be uploaded
     * @return ResponseEntity containing the saved or updated document
     */
    @PostMapping("/save")
    public ResponseEntity<DocumentEntity> saveDocumentWithFileAndData(
            @RequestParam("assignToDepartmentIds") List<Long> assignToDepartmentIds,
            @RequestParam("assignToOwnerId") Long assignToOwnerId,
            @RequestParam("keyword") String keyword,
            @RequestParam("comment") String comment,
            @RequestParam("notifyUsers") List<Long> notifyUsers,
            @RequestPart("file") MultipartFile file,
            @RequestParam("description") String description,
            @RequestParam("departmentRoles") List<String> departmentRoles,
            @RequestParam("notifiedUserRoles") List<String> notifiedUserRoles
    ) 
    
    {

        log.debug("Received assignToDepartmentIds: {}", assignToDepartmentIds);
        log.debug("Received assignToOwnerId: {}", assignToOwnerId);
        log.debug("Received notifyUsers: {}", notifyUsers);
        try {
            // Automatically set the fields
            String createdBy = getLoggedInUsername(); // Get the current logged-in user
            LocalDate createdDate = LocalDate.now(); // Set current date
            Double version = 1.0; // Set initial version for new documents

            // Create the DTO and set values from user input
            DocumentRequestDto documentRequestDto = new DocumentRequestDto();
            documentRequestDto.setId(null); // Create a new document, so id is null
            documentRequestDto.setAssignToDepartmentIds(assignToDepartmentIds);
            documentRequestDto.setCreatedBy(createdBy);
            documentRequestDto.setCreatedDate(java.sql.Date.valueOf(createdDate)); // Convert LocalDate to Date
            documentRequestDto.setAssignToOwnerId(assignToOwnerId);
            documentRequestDto.setKeyword(keyword);
            documentRequestDto.setComment(comment);
            documentRequestDto.setVersion(version); // Initial version
            documentRequestDto.setNotifyUsers(notifyUsers);
            documentRequestDto.setDescription(description);
            documentRequestDto.setDepartmentRoles(departmentRoles);
            documentRequestDto.setNotifiedUserRoles(notifiedUserRoles);

            // Call the service to save the document
            DocumentEntity savedDocument = documentFileService.saveOrUpdateDocument(documentRequestDto, file);
            return new ResponseEntity<>(savedDocument, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private String getLoggedInUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName(); // Get the logged-in user name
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

