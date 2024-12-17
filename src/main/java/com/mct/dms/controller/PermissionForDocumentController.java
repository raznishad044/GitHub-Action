// package com.mct.dms.controller;

// import java.util.List;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RequestParam;
// import org.springframework.web.bind.annotation.RestController;

// import com.mct.dms.entities.Department;
// import com.mct.dms.entities.DocumentEntity;
// import com.mct.dms.entities.PermissionForDocument;
// import com.mct.dms.entities.User;
// import com.mct.dms.services.PermissionForDocumentService;

// @RestController
// @RequestMapping("/permission")
// public class PermissionForDocumentController {

//     @Autowired
//     private PermissionForDocumentService permissionForDocumentService;

//     /**
//      * Endpoint to assign permissions to departments and users for a single document.
//      *
//      * @param documentId The ID of the document to which permissions will be assigned.
//      * @param departments List of department IDs.
//      * @param users List of user IDs.
//      * @param roles List of roles corresponding to departments and users.
//      * @return List of created PermissionForDocument objects.
//      */
//     @PostMapping("/assign")
//     public ResponseEntity<List<PermissionForDocument>> assignPermissions(
//             @RequestParam Long documentId,
//             @RequestBody List<Department> departments,
//             @RequestBody List<User> users,
//             @RequestBody List<String> roles) {

//         try {
//             // Fetch the document by ID
//             DocumentEntity document = new DocumentEntity(); // Assuming you have a method to fetch the document by ID
//             document.setId(documentId);

//             // Call service method to assign permissions
//             List<PermissionForDocument> permissions = permissionForDocumentService.assignPermission(
//                     document, departments, users, roles
//             );

//             // Return response with the list of created permissions
//             return new ResponseEntity<>(permissions, HttpStatus.CREATED);

//         } catch (IllegalArgumentException e) {
//             // Handle invalid role count mismatch
//             return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
//         } catch (Exception e) {
//             // Handle unexpected errors
//             return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
//         }
//     }

//     // Additional methods for fetching departments, users, or handling other operations can go here
// }
