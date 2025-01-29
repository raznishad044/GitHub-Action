package com.mct.dms.services;

import com.mct.dms.entities.Folder;
import com.mct.dms.entities.FolderSubPermission;
import com.mct.dms.entities.Subfolder;
import com.mct.dms.repositories.FolderSubPermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FolderPermissionService {

    @Autowired
    private FolderSubPermissionRepository folderSubPermissionRepository;



    // Create permission for folders and subfolders
    public void createFolderPermission(Object folder, String permissionType) {
        FolderSubPermission folderSubPermission = new FolderSubPermission();
        folderSubPermission.setPermission(permissionType);

        // If folder is instance of Folder, then link it to the Folder
        if (folder instanceof Folder) {
            folderSubPermission.setFolder((Folder) folder);
        }
        // If folder is instance of Subfolder, then link it to the Subfolder
        else if (folder instanceof Subfolder) {
            folderSubPermission.setSubfolder((Subfolder) folder);
        }

        // Save permission in the database
        folderSubPermissionRepository.save(folderSubPermission);
    }

}
