package com.mct.dms.services;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.mct.dms.entities.Folder;
import com.mct.dms.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.dto.DocumentGetDto;
import com.mct.dms.entities.Department;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.impl.EmailServiceImpl;
import com.mct.dms.validators.FileFormatValidator;

@Service
public class DocumentFileService {

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailServiceImpl emailService;

    @Autowired
    private PermissionRepo permissionRepo;

    @Autowired
    private FolderRepository folderRepository;

    /**
     * Save multiple files with validation.
     *
     * @param files list of files to save
     * @return list of saved DocumentEntity objects
     */


    @Value("${dms.base-folder-path}")
    private String baseFolderPath;
    public List<DocumentEntity> saveFilesWithValidation(List<MultipartFile> files) {
        List<DocumentEntity> savedDocuments = new ArrayList<>();

        // Validate all files' formats and process them
        for (MultipartFile file : files) {
            // Validate file format
            if (!FileFormatValidator.isSupportedFileType(file)) {
                throw new IllegalArgumentException("File type of '" + file.getOriginalFilename() + "' is not supported.");
            }

            // Save file and add the document entity to the list
            DocumentEntity documentEntity = saveFile(file);
            savedDocuments.add(documentEntity);
        }

        return savedDocuments;
    }

    /**
     * Saves a single file and returns the document details.
     *
     * @param file the file to be saved
     * @return the saved DocumentEntity with file details
     */
    private DocumentEntity saveFile(MultipartFile file) {
        // Check if file format is supported (optional, as already validated in saveFilesWithValidation)
        if (!FileFormatValidator.isSupportedFileType(file)) {
            throw new IllegalArgumentException("File type is not supported.");
        }

        DocumentEntity documentEntity = new DocumentEntity();
        String fileName = file.getOriginalFilename();

        // Check if the file already exists in the repository
        if (documentRepository.existsByFileName(fileName)) {
            Optional<DocumentEntity> existingFile = documentRepository.findByFileName(fileName);
            if (existingFile.isPresent()) {
                documentEntity = existingFile.get();
                documentEntity.setVersion(incrementVersion(documentEntity.getVersion()));
            }
        } else {
            documentEntity.setVersion(1.0);
        }

        // **Get the current logged-in user's username**
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUsername = authentication.getName();

        // Set document details
        documentEntity.setCreatedBy(loggedInUsername); // Automatically set the createdBy field
        documentEntity.setFileName(fileName);
        documentEntity.setCreatedDate(new Date());

        try {
            Path directoryPath = Paths.get(baseFolderPath);
            if (!Files.exists(directoryPath)) {
                Files.createDirectories(directoryPath);
            }

            // Save the file to the specified directory
            Path filePath = Paths.get(baseFolderPath, fileName);
            Files.write(filePath, file.getBytes());

            // Set the file path in the document entity
            documentEntity.setFilePath(filePath.toString());


           // documentEntity.setFileData(filePath.toString());
        } catch (Exception e) {
            throw new RuntimeException("Failed to read file content: " + fileName, e);
        }

        // Save the document in the repository and return the saved document
        return documentRepository.save(documentEntity);
    }

    /**
     * Increments the version of a document.
     *
     * @param currentVersion the current version of the document
     * @return the incremented version
     */
    private Double incrementVersion(Double currentVersion) {
        BigDecimal newVersion = new BigDecimal(currentVersion).add(BigDecimal.valueOf(0.1));
        return newVersion.doubleValue();
    }

    public Optional<DocumentEntity> getById(Long id) {

        return documentRepository.findById(id);
    }

    public List<DocumentEntity> getAll() {

        return documentRepository.findAll();
    }

    public List<DocumentGetDto> getAllDocuments() {
        List<DocumentEntity> entities = documentRepository.findAll();
        //  List<User> users=userRepository.findAll();

        // Map entities to DTOs
        return entities.stream().map(entity -> {
            DocumentGetDto dto = new DocumentGetDto();
            dto.setId(entity.getId());
            dto.setFileName(entity.getFileName());
            dto.setAssignToDepartmentIds(entity.getAssignToDepartments()
                    .stream()
                    .map(Department::getId)
                    .toList());
            dto.setCreatedBy(entity.getCreatedBy());
            dto.setCreatedDate(new java.sql.Date(entity.getCreatedDate().getTime()));
            dto.setAssignToOwnerId(entity.getAssignToOwner() != null ? entity.getAssignToOwner().getId() : null);
            dto.setKeyword(entity.getKeyword());
            dto.setDescription(entity.getDescription());
            dto.setVersion(entity.getVersion());
            dto.setFilePath(entity.getFilePath());
            dto.setModifiedDate(entity.getModifiedDate());
            return dto;
        }).collect(Collectors.toList());
    }

    public List<DocumentEntity> findByKeyword(String keyword) {

        return documentRepository.findByKeyword(keyword);
    }

    public void deleteById(Long id) {

        documentRepository.deleteById(id);
    }


    public DocumentEntity moveDocumentToFolder(Long documentId, Long folderId) {
        DocumentEntity documentEntity = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("Folder not found with ID: " + folderId));

        Path currentFilePath = Paths.get(documentEntity.getFilePath());
        Path newDirectoryPath = Paths.get(folder.getLocalPath());

        try {
            if (!Files.exists(newDirectoryPath)) {
                Files.createDirectories(newDirectoryPath);
            }

            Path newFilePath = newDirectoryPath.resolve(currentFilePath.getFileName());
            Files.move(currentFilePath, newFilePath, StandardCopyOption.REPLACE_EXISTING);

            documentEntity.setFilePath(newFilePath.toString());
            return documentRepository.save(documentEntity);
        } catch (IOException e) {
            throw new RuntimeException("Failed to move document: " + documentEntity.getFileName(), e);
        }
    }



}
