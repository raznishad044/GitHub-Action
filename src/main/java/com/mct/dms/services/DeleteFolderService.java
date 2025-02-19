package com.mct.dms.services;

import com.mct.dms.entities.ArchiveEntity;
import com.mct.dms.entities.Folder;
import com.mct.dms.entities.Subfolder;
import com.mct.dms.repositories.ArchiveRepository;
import com.mct.dms.repositories.FolderRepository;
import com.mct.dms.repositories.SubfolderRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;

@Service
public class DeleteFolderService {

    @Autowired
    private ArchiveRepository archiveRepository;

    @Autowired
    private FolderRepository folderRepository;

    @Autowired
    private SubfolderRepository subfolderRepository;

    @org.springframework.beans.factory.annotation.Value("${app.local.directory:/D/Folders}")
    private String LOCAL_DIRECTORY = "D:/Folders";



    @Transactional
    public void deleteFolder(Long folderId) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new EntityNotFoundException("Folder not found"));

        List<Subfolder> subfolders = subfolderRepository.findByParentFolder(folder);


        ArchiveEntity archivedFolder = new ArchiveEntity();
        archivedFolder.setName(folder.getName());
       // archivedFolder.setDescription(folder.getDescription());
        archivedFolder.setLocalPath(folder.getLocalPath());
        archivedFolder.setType("Folder");
        archivedFolder.setParentFolderId(null); // Root folder ka parent null hoga
        archivedFolder.setRestored(false);
        archiveRepository.save(archivedFolder);


        for (Subfolder sub : subfolders) {
            ArchiveEntity archivedSubfolder = new ArchiveEntity();
            archivedSubfolder.setName(sub.getName());
            archivedSubfolder.setDescription(sub.getDescription());
            archivedSubfolder.setLocalPath(sub.getLocalPath());
            archivedSubfolder.setType("Subfolder");
            archivedSubfolder.setParentFolderId(archivedFolder.getId()); // Fix: Parent archivedFolder ka ID use karo
            archivedSubfolder.setRestored(false);
            archiveRepository.save(archivedSubfolder);
        }


        deleteFolderFromDisk(folder.getLocalPath());


        subfolderRepository.deleteAll(subfolders);
        folderRepository.delete(folder);
    }

    @Transactional
    public void deleteSubfolder(Long subfolderId) {
        Subfolder subfolder = subfolderRepository.findById(subfolderId)
                .orElseThrow(() -> new EntityNotFoundException("Subfolder not found"));


        ArchiveEntity archivedSubfolder = new ArchiveEntity();
        archivedSubfolder.setName(subfolder.getName());
        archivedSubfolder.setDescription(subfolder.getDescription());
        archivedSubfolder.setLocalPath(subfolder.getLocalPath());
        archivedSubfolder.setType("Subfolder");

        // 🛠 FIX: Parent Folder ID Null Ho Raha Tha, Ab Set Karo
        if (subfolder.getParentFolder() != null) {
            archivedSubfolder.setParentFolderId(subfolder.getParentFolder().getId());
        } else {
            throw new EntityNotFoundException("Subfolder ka Parent Folder NULL hai!");
        }

        archivedSubfolder.setRestored(false);
        archiveRepository.save(archivedSubfolder);
        System.out.println("✅ Subfolder Archived: " + archivedSubfolder);
    }
    @Transactional
    public void restoreFolder(Long folderId) {
        List<ArchiveEntity> archivedData = archiveRepository.findByParentFolderIdOrId(folderId, folderId);

        if (archivedData.isEmpty()) {
            throw new EntityNotFoundException("No archived folder found for ID: " + folderId);
        }

        for (ArchiveEntity archive : archivedData) {
            restoreEntity(archive);
        }
    }

    @Transactional
    public void restoreSubfolder(Long subfolderId) {
        ArchiveEntity archive = archiveRepository.findById(subfolderId)
                .orElseThrow(() -> new EntityNotFoundException("No archived subfolder found"));

        restoreEntity(archive);
    }

    private void restoreEntity(ArchiveEntity archive) {
        File restoredFolder = new File(archive.getLocalPath());
        restoredFolder.mkdirs();

        if ("Folder".equals(archive.getType())) {
            Folder folder = new Folder();
            folder.setName(archive.getName());
         //   folder.setDescription(archive.getDescription());
            folder.setLocalPath(archive.getLocalPath());
            Folder savedFolder = folderRepository.save(folder);

            List<ArchiveEntity> archivedSubfolders = archiveRepository.findByParentFolderId(archive.getId());
            for (ArchiveEntity subfolderArchive : archivedSubfolders) {
                subfolderArchive.setParentFolderId(savedFolder.getId()); // Fix: Parent ID update karein
                restoreEntity(subfolderArchive);
            }
        } else {
            if (archive.getParentFolderId() == null) {
                throw new EntityNotFoundException("Parent folder ID is null for subfolder: " + archive.getName());
            }

            Folder parentFolder = folderRepository.findById(archive.getParentFolderId())
                    .orElseThrow(() -> new EntityNotFoundException("Parent folder not found"));

            Subfolder subfolder = new Subfolder();
            subfolder.setName(archive.getName());
            subfolder.setDescription(archive.getDescription());
            subfolder.setLocalPath(archive.getLocalPath());
            subfolder.setParentFolder(parentFolder);
            subfolderRepository.save(subfolder);
        }

        archiveRepository.delete(archive);
    }


    private void deleteFolderFromDisk(String path) {
        File folder = new File(path);
        if (folder.exists()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File f : files) {
                    f.delete();
                }
            }
            folder.delete();
        }
    }

}
