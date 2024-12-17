// package com.mct.dms.services;

// import java.util.ArrayList;
// import java.util.List;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Service;

// import com.mct.dms.entities.Department;
// import com.mct.dms.entities.DocumentEntity;
// import com.mct.dms.entities.PermissionForDocument;
// import com.mct.dms.entities.Roles;
// import com.mct.dms.entities.User;
// import com.mct.dms.repositories.PermissionRepo;

// @Service
// public class PermissionForDocumentService {

//     @Autowired
//     private PermissionRepo permissionForDocumentRepository; // Assuming you have a repository

//     /**
//      * Assign permissions to multiple departments and users for a single document.
//      *
//      * @param document   The document for which permissions are assigned.
//      * @param departments The list of departments to which permissions are assigned.
//      * @param users       The list of users to which permissions are assigned.
//      * @param roles       The list of roles for departments and users. Each department/user gets the corresponding role.
//      * @return List of created PermissionForDocument objects.
//      */
//     public List<PermissionForDocument> assignPermission(
//             DocumentEntity document, 
//             List<Department> departments, 
//             List<User> users, 
//             List<String> roles) 
//     {
//         // Validate input for departments and roles
//         if (roles == null || roles.size() != departments.size() + users.size()) {
//             throw new IllegalArgumentException("The number of roles must match the total number of departments and users.");
//         }

//         List<PermissionForDocument> permissions = new ArrayList<>();

//         // Assign permissions to departments
//         if (departments != null && !departments.isEmpty()) {
//             for (int i = 0; i < departments.size(); i++) {
//                 Department department = departments.get(i);
//                 String role = roles.get(i); // Get corresponding role for this department
//                 PermissionForDocument permission = createPermission(document, department, null, role);
//                 permissions.add(permission);
//                 permissionForDocumentRepository.save(permission);
//             }
//         }

//         // Assign permissions to users
//         if (users != null && !users.isEmpty()) {
//             for (int i = 0; i < users.size(); i++) {
//                 User user = users.get(i);
//                 String role = roles.get(departments.size() + i); // Get corresponding role for this user
//                 PermissionForDocument permission = createPermission(document, null, user, role);
//                 permissions.add(permission);
//                 permissionForDocumentRepository.save(permission);
//             }
//         }

//         return permissions;
//     }

//     /**
//      * Creates a permission object based on the role.
//      *
//      * @param document   The document to which the permission applies.
//      * @param department The department to which the permission applies (can be null).
//      * @param user       The user to which the permission applies (can be null).
//      * @param role       The role that determines the permissions.
//      * @return A PermissionForDocument object.
//      */
//     private PermissionForDocument createPermission(DocumentEntity document, Department department, User user, String role) {
//         // Create a new permission object
//         PermissionForDocument permission = new PermissionForDocument();
//         permission.setDocument(document);
//         permission.setDepartment(department);
//         permission.setUser(user);

//         // Convert role string to Role enum
//         Roles roleEnum = Roles.valueOf(role.toUpperCase());

//         permission.setRoles(roleEnum);

//         // Set permissions based on the role
//         switch (roleEnum) {
//             case ADMIN:
//                 permission.setCanRead(true);
//                 permission.setCanWrite(true);
//                 permission.setCanEdit(true);
//                 permission.setCanDownload(true);
//                 permission.setCanDelete(true);
//                 break;
//             case WRITE:
//                 permission.setCanRead(true);
//                 permission.setCanWrite(true);
//                 permission.setCanEdit(false);
//                 permission.setCanDownload(true);
//                 permission.setCanDelete(false);
//                 break;
//             case READ:
//                 permission.setCanRead(true);
//                 permission.setCanWrite(false);
//                 permission.setCanEdit(false);
//                 permission.setCanDownload(true);
//                 permission.setCanDelete(false);
//                 break;
//             case VIEW:
//                 permission.setCanRead(true);
//                 permission.setCanWrite(false);
//                 permission.setCanEdit(false);
//                 permission.setCanDownload(false);
//                 permission.setCanDelete(false);
//                 break;
//             case FORBIDDEN:
//                 permission.setCanRead(false);
//                 permission.setCanWrite(false);
//                 permission.setCanEdit(false);
//                 permission.setCanDownload(false);
//                 permission.setCanDelete(false);
//                 break;
//             default:
//                 throw new IllegalArgumentException("Invalid role provided.");
//         }

//         return permission;
//     }
// }
