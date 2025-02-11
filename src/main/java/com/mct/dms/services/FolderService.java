package com.mct.dms.services;

import com.mct.dms.dto.FolderDto;
import com.mct.dms.dto.FolderRequest;
import com.mct.dms.dto.SubfolderRequest;
import com.mct.dms.entities.Folder;
import com.mct.dms.entities.Subfolder;
import com.mct.dms.repositories.FolderRepository;
import com.mct.dms.repositories.SubfolderRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FolderService {

    @Autowired
    private FolderRepository folderRepository;

    @Autowired
    private SubfolderRepository subfolderRepository;

    private static final String LOCAL_DIRECTORY = "D:/Folders"; // Set your local directory path


    @Transactional
    public Folder createFolder(FolderRequest folderRequest) throws IOException {
        Folder folder = new Folder();
        folder.setName(folderRequest.getName());
        folder.setDescription(folderRequest.getDescription());

        File folderDir = new File(LOCAL_DIRECTORY, folderRequest.getName());
        if (!folderDir.exists() && !folderDir.mkdirs()) {
            throw new IOException("Failed to create folder: " + folderRequest.getName());
        }

        folder.setLocalPath(folderDir.getAbsolutePath());
        return folderRepository.save(folder);
    }

    @Transactional
    public SubfolderRequest createSubfolder(SubfolderRequest subfolderRequest) throws IOException {
        Folder parentFolder = folderRepository.findById(subfolderRequest.getParentFolderId())
                .orElseThrow(() -> new IOException("Parent folder not found in the database."));

        File parentFolderDir = new File(LOCAL_DIRECTORY + "/" + parentFolder.getName());
        if (!parentFolderDir.exists()) {
            throw new IOException("Parent folder not found in local storage: " + parentFolder.getName());
        }

        File subfolderDir = new File(parentFolderDir, subfolderRequest.getName());
        if (!subfolderDir.exists() && !subfolderDir.mkdirs()) {
            throw new IOException("Failed to create subfolder: " + subfolderRequest.getName());
        }

        Subfolder subfolder = new Subfolder();
        subfolder.setName(subfolderRequest.getName());
        subfolder.setDescription(subfolderRequest.getDescription());
        subfolder.setLocalPath(subfolderDir.getAbsolutePath());

        subfolder.setParentFolder(parentFolder);

        subfolder = subfolderRepository.save(subfolder);

        parentFolder.getSubFolders().add(subfolder);
        folderRepository.save(parentFolder);

        return new SubfolderRequest(
                subfolder.getName(),
                subfolder.getDescription(),
                parentFolder.getId());
    }

    public FolderRequest getFolder(Long folderId) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new EntityNotFoundException("Folder not found with id: " + folderId));

        List<Subfolder> subfolders = subfolderRepository.findByParentFolder(folder);

        return new FolderRequest(
                folder.getId(),
                folder.getName(),
                folder.getDescription(),
                folder.getLocalPath(),
                subfolders);
    }

    public Optional<Folder> getFolder(Long id, String name) {
        if (id != null) {
            return folderRepository.findById(id);
        } else if (name != null) {
            return folderRepository.findByName(name);
        }
        return Optional.empty();  // Return empty if both id and name are null
    }


//    public List<FolderDto> getAllFolders() {
//        return folderRepository.findAll().stream()
//                .map(folder -> new FolderDto(
//                        folder.getId(),
//                        folder.getName(),
//                        folder.getLocalPath(),
//                        folder.getSubfolders().stream()
//                                .map(subfolder -> new FolderDto.SubfolderDto(
//                                        subfolder.getId(),
//                                        subfolder.getName(),
//                                        subfolder.getLocalPath()))
//                                .collect(Collectors.toList()),
//                        folder.getDocuments().stream()
//                                .map(document -> new FolderDto.DocumentFolderDto(
//                                        document.getId(),
//                                        document.getFileName(),
//                                        document.getFilePath()))
//                                .collect(Collectors.toList())
//                ))
//                .collect(Collectors.toList());
//    }

    @Transactional
    public Folder updateFolder(Long folderId, FolderRequest folderRequest) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));

        folder.setName(folderRequest.getName());
        folder.setDescription(folderRequest.getDescription());
        return folderRepository.save(folder);
    }


    @Transactional
    public Subfolder updateSubfolder(Long subfolderId, SubfolderRequest subfolderRequest) {
        Subfolder subfolder = subfolderRepository.findById(subfolderId)
                .orElseThrow(() -> new IllegalArgumentException("Subfolder not found"));

        subfolder.setName(subfolderRequest.getName());
        subfolder.setDescription(subfolderRequest.getDescription());
        return subfolderRepository.save(subfolder);
    }


    @Transactional
    public void deleteFolder(Long folderId) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new EntityNotFoundException("Folder not found with id: " + folderId));


        List<Subfolder> subfolders = subfolderRepository.findByParentFolder(folder);
        subfolderRepository.deleteAll(subfolders);
        folderRepository.delete(folder);
    }


    @Transactional
    public void deleteSubfolder(Long subfolderId) {
        subfolderRepository.deleteById(subfolderId);
    }

}


