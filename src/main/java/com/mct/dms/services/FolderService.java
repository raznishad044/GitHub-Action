package com.mct.dms.services;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.mct.dms.services.loggedInUserResolver.UserResolverService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.mct.dms.dto.FolderDto;
import com.mct.dms.dto.FolderRequest;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.Folder;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.FolderRepository;
import com.mct.dms.repositories.UserRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
@Service
public class FolderService {

    private static final Logger log = LoggerFactory.getLogger(FolderService.class);

    @Autowired
    private FolderRepository folderRepository;

    @Autowired
    private DocumentFileService documentFileService;

    @Autowired
    private UserRepository userRepository;

    @Value("${files.storage}") // Base folder path from application.properties
    private String baseFolderPath;

    @Value("${folder.default.name}")
    private String defaultFolderName;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private UserResolverService userResolverService;


    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getEmail) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
    }

    @Transactional
    public Folder createFolder(FolderRequest folderRequest, Long parentId) throws IOException {
        String loggedInUser = getLoggedInUserEmail();

        // Check if the folder with the same name already exists for the logged-in user
        boolean folderExists = folderRepository.existsByNameAndCreatedBy(folderRequest.getName(), loggedInUser);
        if (folderExists) {
            log.error("Folder with name '{}' already exists for user '{}'", folderRequest.getName(), loggedInUser);
            throw new IllegalArgumentException("Duplicate folder is not allowed. Folder with the same name already exists.");
        }

        Folder folder = new Folder();
        folder.setName(folderRequest.getName());
        folder.setCreateDate(new Date());
        folder.setCreatedBy(getLoggedInUserEmail());

//        // Retrieve the user who is creating the folder
//        log.info("Fetching user details for: {}", getLoggedInUsername());
//        User user = userRepository.findByEmailIgnoreCase(getLoggedInUsername())
//                .orElseThrow(() -> {
//                    log.error("User not found for email: {}", getLoggedInUsername());
//                    return new EntityNotFoundException("User not found");
//                });

//        User user = userResolverService.resolveLoggedInUser(loggedInUser);

        User user = userResolverService.resolveCurrentUser();


        folder.setUser(user); // Associate the folder with the user
        log.info("User associated with folder: {}", user.getEmail());

        File folderDir;
        if (parentId != null) {
            log.info("Parent folder ID provided: {}", parentId);
            // Create a subfolder under the specified parent folder
            Folder parentFolder = folderRepository.findById(parentId)
                    .orElseThrow(() -> new IOException("Parent folder not found in the database."));

            File parentFolderDir = new File( parentFolder.getLocalPath());
            if (!parentFolderDir.exists()) {
                log.error("Parent folder not found in local storage: {}", parentFolder.getName());
                throw new IOException("Parent folder not found in local storage: " + parentFolder.getName());
            }

            folderDir = new File(parentFolderDir, folderRequest.getName());
            folder.setParentFolder(parentFolder);
            log.info("Subfolder will be created under parent: {}", parentFolder.getName());
        } else {
            // Create a top-level folder
            log.info("No parent folder ID provided. Creating a top-level folder.");
            folderDir = new File(baseFolderPath, folderRequest.getName());
        }

        if (!folderDir.exists() && !folderDir.mkdirs()) {
            log.error("Failed to create folder: {}", folderRequest.getName());
            throw new IOException("Failed to create folder: " + folderRequest.getName());
        }

        folder.setLocalPath(folderDir.getAbsolutePath());
        Folder savedFolder = folderRepository.save(folder);

        log.info("Folder successfully created: {} at {}", savedFolder.getName(), savedFolder.getLocalPath());
        // Log the folder creation
        auditLogService.logAction("Folder created", "Folder", savedFolder.getId(), getLoggedInUserEmail());
        log.info("Audit log recorded for folder creation with ID: {}", savedFolder.getId());
        return savedFolder;
    }

    public FolderGetDto findById(Long id) {
        Folder folder = folderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Folder not found"));

        if (folder.isArchived()) {
            throw new IllegalStateException("Folder is archived");
        }

        return convertToFolderGetDto(folder);
    }

    private FolderGetDto convertToFolderGetDto(Folder folder) {
        List<FolderGetDto.DocumentFolderDto> documentDtos = folder.getDocuments().stream()
                .filter(document -> !document.isArchived())
                .map(this::convertToDocumentFolderDto)
                .collect(Collectors.toList());

        List<FolderGetDto.SubfolderDto> subfolderDtos = folder.getSubfolders().stream()
                .filter(subfolder -> !subfolder.isArchived())
                .map(this::convertToSubfolderDto)
                .collect(Collectors.toList());

        return new FolderGetDto(
                folder.getId(),
                folder.getName(),
                folder.getLocalPath(),
                subfolderDtos,
                documentDtos
        );
    }
    private FolderGetDto.DocumentFolderDto convertToDocumentFolderDto(DocumentEntity document) {
        return new FolderGetDto.DocumentFolderDto(
                document.getId(),
                document.getFileName(),
                document.getFilePath(),
                document.getCreatedBy(),
                document.getCreatedDate(),
                document.getVersion(),
                document.getModifiedDate(),
                document.getKeyword(),
                document.getDescription(),
                document.getComment(),
                document.isEncrypted()
        );
    }

    private FolderGetDto.SubfolderDto convertToSubfolderDto(Folder subfolder) {
        return new FolderGetDto.SubfolderDto(
                subfolder.getId(),
                subfolder.getName(),
                subfolder.getLocalPath()
        );
    }

    public Optional<Folder> findByIdWithDocument(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        return folderRepository.findById(id)
                .map(folder -> {
                    if (folder.isArchived()) {
                        return null;
                    }

                    // Filter archived subfolders and documents
                    folder.setSubfolders(folder.getSubfolders().stream()
                            .filter(subfolder -> !subfolder.isArchived())
                            .collect(Collectors.toList()));

                    folder.setDocuments(folder.getDocuments().stream()
                            .filter(doc -> !doc.isArchived())
                            .collect(Collectors.toList()));

                    return folder;
                })
                .filter(folder -> folder != null);
    }
    public List<FolderDto> getAllFolder() {
        List<FolderDto> folderDtos = folderRepository.findAll().stream()
                .map(this::convertToFolderDto)
                .collect(Collectors.toList());

        log.info("Retrieved {} folders", folderDtos.size());
        return folderDtos;
    }



    public List<FolderDto> getAllFolders() {
        List<FolderDto> folderDtos = folderRepository.findAll().stream()
                .filter(folder -> !folder.isArchived() && folder.getParentFolder() == null)
                .map(this::convertToFolderDto)
                .collect(Collectors.toList());

        log.info("Retrieved {} folders", folderDtos.size());
        return folderDtos;
    }

    private FolderDto convertToFolderDto(Folder folder) {
        List<FolderDto.SubfolderDto> subfolderDtos = folder.getSubfolders().stream()
                .filter(subfolder -> !subfolder.isArchived())
                .map(subfolder -> new FolderDto.SubfolderDto(
                        subfolder.getId(),
                        subfolder.getName(),
                        subfolder.getLocalPath(),
                        subfolder.getCreatedBy()))
                .collect(Collectors.toList());

        List<FolderDto.DocumentFolderDto> documentDtos = folder.getDocuments().stream()
                .filter(document -> !document.isArchived())
                .map(document -> new FolderDto.DocumentFolderDto(
                        document.getId(),
                        document.getFileName(),
                        document.getFilePath(),
                        document.getKeyword(),
                        document.getDescription(),
                        document.getVersion(),
                        document.getComment()))
                .collect(Collectors.toList());

        return new FolderDto(
                folder.getId(),
                folder.getName(),
                folder.getLocalPath(),
                folder.getCreatedBy(),
                subfolderDtos,
                documentDtos
        );
    }

    public List<Folder> getAllFoldersWithDocuments() {
        return folderRepository.findAll().stream()
                .filter(folder -> !folder.isArchived())
                .map(folder -> {
                    // Filter archived subfolders
                    folder.setSubfolders(folder.getSubfolders().stream()
                            .filter(subfolder -> !subfolder.isArchived())
                            .collect(Collectors.toList()));

                    // Filter archived documents
                    folder.setDocuments(folder.getDocuments().stream()
                            .filter(doc -> !doc.isArchived())
                            .collect(Collectors.toList()));

                    return folder;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public Folder updateFolder(Long folderId, String name) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));

        folder.setName(name);
        Folder updatedFolder = folderRepository.save(folder);
        auditLogService.logAction("Folder updated", "Folder", updatedFolder.getId(), getLoggedInUserEmail());

        return updatedFolder;
    }


//    @Transactional
//    public void deleteFolder(Long id) {
//        Folder folder = folderRepository.findById(id)
//                .orElseThrow(() -> new EntityNotFoundException("Folder not found with id: " + id));
//
//        // Delete the folder from the file system
//        File folderDir = new File(folder.getLocalPath());
//        if (folderDir.exists()) {
//            deleteDirectoryRecursively(folderDir);
//        }
//
//        folderRepository.delete(folder);
//    }

    private void deleteDirectoryRecursively(File directory) {
        File[] allContents = directory.listFiles();
        if (allContents != null) {
            for (File file : allContents) {
                deleteDirectoryRecursively(file);
            }
        }
        directory.delete();
    }

    @Transactional
    public void archiveFolder(Long folderId) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new EntityNotFoundException("Folder not found with id: " + folderId));

        folder.setArchived(true);
        folderRepository.save(folder);
        folder.getDocuments().forEach(document -> documentFileService.archiveDocumentAndPermissions(document.getId()));
        folder.getSubfolders().forEach(this::archiveSubfolder);

        auditLogService.logAction("Folder archived", "Folder", folderId, getLoggedInUserEmail());
    }

    private void archiveSubfolder(Folder subfolder) {
        subfolder.setArchived(true);
        subfolder.getDocuments().forEach(document -> documentFileService.archiveDocumentAndPermissions(document.getId()));
        subfolder.getSubfolders().forEach(this::archiveSubfolder);
        folderRepository.save(subfolder);
    }

    @Transactional
    public void restoreFolder(Long folderId) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new EntityNotFoundException("Folder not found with id: " + folderId));

        folder.setArchived(false);
        folder.getDocuments().forEach(document -> documentFileService.restoreArchivedDocumentById(document.getId()));
        folder.getSubfolders().forEach(this::restoreSubfolder);
        folderRepository.save(folder);
        auditLogService.logAction("Folder restored", "Folder", folderId, getLoggedInUserEmail());
    }

    private void restoreSubfolder(Folder subfolder) {
        subfolder.setArchived(false);
        subfolder.getDocuments().forEach(document -> document.setArchived(false));

        subfolder.getDocuments().forEach(document -> documentFileService.restoreArchivedDocumentById(document.getId()));
        folderRepository.save(subfolder);
    }

    @Transactional
    public void deleteFolder(Long folderId) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new EntityNotFoundException("Folder not found with id: " + folderId));

        // Check if the folder has documents or subfolders before deleting
        if (!folder.getDocuments().isEmpty() || !folder.getSubfolders().isEmpty()) {
            throw new IllegalStateException("Folder contains documents or subfolders. Delete them first.");
        }

        try {
            // Delete the folder from the local storage
            File folderDir = new File(folder.getLocalPath());
            if (folderDir.exists()) {
                deleteDirectoryRecursively(folderDir);
            }

            // Delete the folder from the database
            folderRepository.delete(folder);
            auditLogService.logAction("Folder deleted", "Folder", folderId, getLoggedInUserEmail());
            log.info("Successfully deleted folder with ID: {} and all its contents", folderId);
        } catch (Exception e) {
            log.error("Failed to delete folder with ID: {}", folderId, e);
            throw new IllegalStateException("Failed to delete folder: " + e.getMessage(), e);
        }
    }


    private void deleteDocumentsInFolder(Folder folder) {
        List<DocumentEntity> documents = new ArrayList<>(folder.getDocuments());
        for (DocumentEntity document : documents) {
            try {
                if (!document.isArchived()) {
                    documentFileService.archiveDocumentAndPermissions(document.getId());
                }
                documentFileService.deleteArchivedDocumentById(document.getId());
                folder.getDocuments().remove(document);
            } catch (Exception e) {
                log.error("Failed to delete document with ID: {} in folder: {}",
                        document.getId(), folder.getId(), e);
                throw new IllegalStateException("Failed to delete document: " + e.getMessage(), e);
            }
        }
    }


    public List<FolderGetDto> getArchivedFolders() {
        return folderRepository.findAll().stream()
                .filter(folder -> folder.isArchived() && folder.getParentFolder() == null)
                .map(this::convertToArchivedFolderDto)
                .collect(Collectors.toList());
    }


    public FolderGetDto findArchivedById(Long id) {
        Folder folder = folderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Folder not found"));

        if (!folder.isArchived()) {
            throw new IllegalStateException("Folder is not archived");
        }

        return convertToArchivedFolderDto(folder);
    }

    private FolderGetDto convertToArchivedFolderDto(Folder folder) {
        // Get archived documents
        List<FolderGetDto.DocumentFolderDto> documentDtos = folder.getDocuments().stream()
                .filter(DocumentEntity::isArchived)
                .map(document -> new FolderGetDto.DocumentFolderDto(
                        document.getId(),
                        document.getFileName(),
                        document.getFilePath(),
                        document.getCreatedBy(),
                        document.getCreatedDate(),
                        document.getVersion(),
                        document.getModifiedDate(),
                        document.getKeyword(),
                        document.getDescription(),
                        document.getComment(),
                        document.isEncrypted()
                ))
                .collect(Collectors.toList());

        // Get archived subfolders recursively
        List<FolderGetDto.SubfolderDto> subfolderDtos = folder.getSubfolders().stream()
                .filter(Folder::isArchived)
                .map(subfolder -> new FolderGetDto.SubfolderDto(
                        subfolder.getId(),
                        subfolder.getName(),
                        subfolder.getLocalPath()
                ))
                .collect(Collectors.toList());

        return new FolderGetDto(
                folder.getId(),
                folder.getName(),
                folder.getLocalPath(),
                subfolderDtos,
                documentDtos
        );
    }

//    public Folder getMyDriveByUserId(Long userId) {
//        // First get the user to get their username
//        User user = userRepository.findById(Math.toIntExact(userId))
//                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));
//
//        // Find MyDrive folder by creator's username
//        return folderRepository.findByCreatedByAndName(user.getFullName(), "MyDrive")
//                .orElseThrow(() -> new EntityNotFoundException("MyDrive not found for user"));
//    }

    public Folder createMyDriveFolder(User user) {
        // Construct the full folder path using the user's ID
        String userFolderPath = baseFolderPath + File.separator + user.getId() + File.separator + defaultFolderName;

        // Create the directory if it does not exist
        File folder = new File(userFolderPath);
        if (!folder.exists()) {
            boolean created = folder.mkdirs();
            if (!created) {
                log.error("Failed to create directory: {}", userFolderPath);
                throw new RuntimeException("Failed to create directory: " + userFolderPath);
            }
            log.info("Directory created successfully: {}", userFolderPath);
        } else {
            log.info("Directory already exists: {}", userFolderPath);
        }

        // Check if "MyDrive" folder already exists in the database for the user
        Optional<Folder> existingFolder = folderRepository.findByUserAndName(user, "MyDrive");
        if (existingFolder.isPresent()) {
            return existingFolder.get(); // Return existing folder instead of creating a new one
        }

        // Create folder entity in the database
        Folder myDrive = new Folder();
        myDrive.setName("MyDrive");
        myDrive.setLocalPath(userFolderPath);
        myDrive.setUser(user);
        myDrive.setCreatedBy(user.getEmail());
        myDrive.setCreateDate(new Date());
        myDrive.setArchived(false);

        return folderRepository.save(myDrive);
    }

    @Transactional
    public List<FolderDto> getAllFoldersByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        // Fetch all folders created by the user (including subfolders)
        Set<Folder> uniqueFolders = new HashSet<>(folderRepository.findByUserId(userId));

        return uniqueFolders.stream()
                .map(this::convertToFolderDto)
                .distinct()
                .collect(Collectors.toList());
    }




    @Transactional
    public List<FolderDto> getFoldersByUserId(Long userId) {
        log.info("Fetching all folders for user ID: {}", userId);

        // Fetch all folders created by the user (including subfolders)
        List<Folder> folders = folderRepository.findByUserId(userId).stream()
                .distinct() // Ensure uniqueness at the entity level
                .collect(Collectors.toList());

        log.info("Found {} unique folders for user ID: {}", folders.size(), userId);

        // Convert to DTOs
        List<FolderDto> folderDtos = folders.stream()
                .map(this::convertToFoldersDto)
                .distinct() // Ensure unique DTOs
                .collect(Collectors.toList());

        log.info("Converted {} unique folders to DTOs for user ID: {}", folderDtos.size(), userId);

        return folderDtos;
    }


    private FolderDto convertToFoldersDto(Folder folder) {
        List<FolderDto.SubfolderDto> subfolderDtos = folder.getSubfolders().stream()
                .filter(subfolder -> !subfolder.isArchived())
                .map(subfolder -> new FolderDto.SubfolderDto(
                        subfolder.getId(),
                        subfolder.getName(),
                        subfolder.getLocalPath(),
                        subfolder.getCreatedBy()))
                .collect(Collectors.toList());

        List<FolderDto.DocumentFolderDto> documentFolderDtos = folder.getDocuments().stream()
                .map(document -> new FolderDto.DocumentFolderDto(
                        document.getId(),
                        document.getFileName(),
                        document.getFilePath(),
                        document.getKeyword(),
                        document.getDescription(),
                        document.getVersion(),
                        document.getComment()
                ))
                .collect(Collectors.toList());

        return new FolderDto(
                folder.getId(),
                folder.getName(),
                folder.getLocalPath(),
                folder.getCreatedBy(),
                subfolderDtos,
                documentFolderDtos
        );
    }

    public List<FolderDto> getAllFolderBasedUserId(long userId) {
        Set<Folder> uniqueFolders = new HashSet<>();  // Use Set to prevent duplicates

        List<Folder> folders = folderRepository.findByUserId(userId);

        // Recursively fetch all folders and eliminate duplicates
        for (Folder folder : folders) {
            uniqueFolders.addAll(getAllFoldersRecursively(folder));
        }

        return uniqueFolders.stream()
                .map(this::convertToFolderDtos)
                .collect(Collectors.toList());
    }


    private List<Folder> getAllFoldersRecursively(Folder folder) {
        List<Folder> allFolders = folder.getSubfolders().stream()
                .flatMap(subfolder -> getAllFoldersRecursively(subfolder).stream())
                .collect(Collectors.toList());
        allFolders.add(folder);
        return allFolders;
    }

    private FolderDto convertToFolderDtos(Folder folder) {
        return new FolderDto(
                folder.getId(),
                folder.getName(),
                folder.getLocalPath(),
                folder.getCreatedBy(),
                null,
                null
        );
    }


    @Transactional
    public List<FolderDto> getArchivedFoldersByUserId(Long userId) {
        List<Folder> folders;

        if (userId == null) {
            // If userId is null, retrieve all archived folders
            folders = folderRepository.findAll().stream()
                    .filter(folder -> folder.isArchived() && folder.getParentFolder() == null)
                    .collect(Collectors.toList());
        } else {
            // Retrieve archived folders for the specific user
            folders = folderRepository.findByUserId(userId).stream()
                    .filter(folder -> folder.isArchived() && folder.getParentFolder() == null)
                    .collect(Collectors.toList());
        }

        return folders.stream()
                .map(this::convertToFolderDto)
                .collect(Collectors.toList());
    }


}


