package com.mct.dms.services;

import com.mct.dms.dto.FolderRequest;
import com.mct.dms.dto.SubfolderRequest;
import com.mct.dms.entities.Folder;
import com.mct.dms.entities.FolderSubPermission;
import com.mct.dms.entities.Permission;
import com.mct.dms.entities.Subfolder;
import com.mct.dms.repositories.FolderRepository;
import com.mct.dms.repositories.FolderSubPermissionRepository;
import com.mct.dms.repositories.SubfolderRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class FolderService {

    @Autowired
    private FolderRepository folderRepository;

    @Autowired
    private SubfolderRepository subfolderRepository;

//    @Autowired
//    private FolderSubPermissionRepository folderSubPermissionRepository;

    @Autowired
    private FolderPermissionService permissionService;

    private static final String LOCAL_DIRECTORY = "D:/Folders"; // Set your local directory path

    @Autowired
    private FolderSubPermissionRepository folderSubPermissionRepository;

    @Transactional
    public Folder createFolder(FolderRequest folderRequest) throws IOException {
        Folder folder = new Folder();
        folder.setName(folderRequest.getName());
        folder.setDescription(folderRequest.getDescription());

        // Create folder in local directory
        File folderDir = new File(LOCAL_DIRECTORY, folderRequest.getName());
        if (!folderDir.exists() && !folderDir.mkdirs()) {
            throw new IOException("Failed to create folder: " + folderRequest.getName());
        }

        // Save the local directory path in Folder entity
        folder.setLocalPath(folderDir.getAbsolutePath());

        // Process permissions
        if (folderRequest.getPermissions() != null && !folderRequest.getPermissions().isEmpty()) {
            String[] permissionArray = folderRequest.getPermissions().split(",");
            List<FolderSubPermission> folderSubPermissions = new ArrayList<>();
            for (String permissionType : permissionArray) {
                FolderSubPermission folderSubPermission = new FolderSubPermission();
                folderSubPermission.setPermission(permissionType.trim());
                folderSubPermissions.add(folderSubPermission); // Add permission without linking folder yet
            }
            folder.setPermissions(folderSubPermissions);
        }

        // Save the folder in the database (including local path)
        folder = folderRepository.save(folder);

        // Link permissions to the folder after saving to avoid recursion
        if (folder.getPermissions() != null) {
            for (FolderSubPermission folderSubPermission : folder.getPermissions()) {
                folderSubPermission.setFolder(folder);
            }
            folderSubPermissionRepository.saveAll(folder.getPermissions());
        }

        return folder;
    }

    @Transactional
    public void createSubfolder(String folderName, SubfolderRequest subfolderRequest) throws IOException {
        // Get the parent folder's directory
        File parentFolderDir = new File(LOCAL_DIRECTORY + "/" + folderName);
        if (!parentFolderDir.exists()) {
            throw new IOException("Parent folder not found: " + folderName);
        }

        // Create subfolder in local directory under the parent folder
        File subfolderDir = new File(parentFolderDir, subfolderRequest.getName());
        if (!subfolderDir.exists() && !subfolderDir.mkdirs()) {
            throw new IOException("Failed to create subfolder: " + subfolderRequest.getName());
        }

        // Now create and save subfolder details in the database
        Subfolder subfolder = new Subfolder();
        subfolder.setName(subfolderRequest.getName());
        subfolder.setDescription(subfolderRequest.getDescription());
        subfolder.setLocalPath(subfolderDir.getAbsolutePath());

        // Fetch the parent folder ID and link it to subfolder
        Folder parentFolder = folderRepository.findByName(folderName);
        if (parentFolder != null) {
            subfolder.setParentFolder(parentFolder); // Link the parent folder
        } else {
            throw new IOException("Parent folder not found in the database.");
        }

        // Save the subfolder first to avoid recursion in permission linkage
        subfolder = subfolderRepository.save(subfolder);

        // Process permissions for the subfolder
        if (subfolderRequest.getPermission() != null && !subfolderRequest.getPermission().isEmpty()) {
            String[] permissionArray = subfolderRequest.getPermission().split(",");
            List<FolderSubPermission> folderSubPermissions = new ArrayList<>();
            for (String permissionType : permissionArray) {
                FolderSubPermission folderSubPermission = new FolderSubPermission();
                folderSubPermission.setPermission(permissionType.trim());
                folderSubPermission.setSubfolder(subfolder); // Link permission to subfolder after saving
                folderSubPermissions.add(folderSubPermission);
            }
            folderSubPermissionRepository.saveAll(folderSubPermissions);
            subfolder.setPermissions(folderSubPermissions);
        }
    }

}


