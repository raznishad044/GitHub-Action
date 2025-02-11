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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FolderService {

    @Autowired
    private FolderRepository folderRepository;

    @Autowired
    private SubfolderRepository subfolderRepository;


    @Value("${dms.base-folder-path}") // Base folder path from application.properties
    private String baseFolderPath;

    private String getLoggedInUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName(); // Get the logged-in user name
    }

    @Transactional
    public Folder createFolder(FolderRequest folderRequest, Long parentId) throws IOException {
        Folder folder = new Folder();
        folder.setName(folderRequest.getName());
        folder.setCreateDate(LocalDateTime.now());
        folder.setCreatedBy(getLoggedInUsername());

        File folderDir;
        if (parentId != null) {
            // Create a subfolder under the specified parent folder
            Folder parentFolder = folderRepository.findById(parentId)
                    .orElseThrow(() -> new IOException("Parent folder not found in the database."));

            File parentFolderDir = new File(baseFolderPath, parentFolder.getName());
            if (!parentFolderDir.exists()) {
                throw new IOException("Parent folder not found in local storage: " + parentFolder.getName());
            }

            folderDir = new File(parentFolderDir, folderRequest.getName());
            folder.setParentFolder(parentFolder);
        } else {
            // Create a top-level folder
            folderDir = new File(baseFolderPath, folderRequest.getName());
        }

        if (!folderDir.exists() && !folderDir.mkdirs()) {
            throw new IOException("Failed to create folder: " + folderRequest.getName());
        }

        folder.setLocalPath(folderDir.getAbsolutePath());
        return folderRepository.save(folder);
    }

    public FolderGetDto findById(Long id) {
        Folder folder = folderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Folder not found"));

        List<FolderGetDto.DocumentFolderDto> documentDtos = folder.getDocuments().stream()
                .map(document -> new FolderGetDto.DocumentFolderDto(
                        document.getId(),
                        document.getFileName(),
                        document.getFilePath(),
                        document.getCreatedBy(),
                        document.getCreatedDate(),
                        document.getVersion(),
                        document.getLastModifiedBy()))
                .collect(Collectors.toList());

        List<FolderGetDto.SubfolderDto> subfolderDtos = folder.getSubfolders().stream()
                .map(subfolder -> new FolderGetDto.SubfolderDto(subfolder.getId(), subfolder.getName(), subfolder.getLocalPath()))
                .collect(Collectors.toList());

        return new FolderGetDto(folder.getId(), folder.getName(), folder.getLocalPath(), subfolderDtos, documentDtos);
    }





    public Optional<Folder> findByIdWithDocument(Long id) {
        if (id != null) {
            return folderRepository.findById(id)
                    .map(folder -> {
                        folder.getSubfolders().size(); // Trigger fetching of subfolders
                        folder.getDocuments().size();  // Trigger fetching of documents
                        return folder;
                    });
        }
        return Optional.empty();
    }


    public List<FolderDto> getAllFolders() {
        return folderRepository.findAll().stream()
                .map(folder -> new FolderDto(
                        folder.getId(),
                        folder.getName(),
                        folder.getLocalPath(),
                        folder.getSubfolders().stream()
                                .map(subfolder -> new FolderDto.SubfolderDto(
                                        subfolder.getId(),
                                        subfolder.getName(),
                                        subfolder.getLocalPath()))
                                .collect(Collectors.toList()),
                        folder.getDocuments().stream()
                                .map(document -> new FolderDto.DocumentFolderDto(
                                        document.getId(),
                                        document.getFileName(),
                                        document.getFilePath()))
                                .collect(Collectors.toList())
                ))
                .collect(Collectors.toList());
    }

    public List<Folder> getAllfolderWithDocument()
    {
        List<Folder> folders = folderRepository.findAll();
        folders.forEach(folder -> {
            folder.getSubfolders().size(); // Trigger fetching of subfolders
            folder.getDocuments().size();  // Trigger fetching of documents
        });
        return folders;
    }

    @Transactional
    public Folder updateFolder(Long folderId, String name) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));

        folder.setName(name);
        return folderRepository.save(folder);
    }


    @Transactional
    public void deleteFolder(Long id) {
        Folder folder = folderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Folder not found with id: " + id));

        // Delete the folder from the file system
        File folderDir = new File(folder.getLocalPath());
        if (folderDir.exists()) {
            deleteDirectoryRecursively(folderDir);
        }

        folderRepository.delete(folder);
    }

    private void deleteDirectoryRecursively(File directory) {
        File[] allContents = directory.listFiles();
        if (allContents != null) {
            for (File file : allContents) {
                deleteDirectoryRecursively(file);
            }
        }
        directory.delete();
    }

}


