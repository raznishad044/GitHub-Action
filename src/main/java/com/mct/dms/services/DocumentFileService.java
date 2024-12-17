package com.mct.dms.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.entities.Department;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.User;
import com.mct.dms.impl.EmailServiceImpl;
import com.mct.dms.repositories.DepartmentRepository;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.NormalUserRepository;
import com.mct.dms.validator.FileFormatValidator;

@Service
public class DocumentFileService {

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private DepartmentRepository departmentRepository; // Added repository to fetch department details

    @Autowired
    private NormalUserRepository userRepository;

    @Autowired
    private EmailServiceImpl emailService;

    /**
     * Save multiple files with validation.
     * 
     * @param files list of files to save
     * @return list of saved DocumentEntity objects
     */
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
        documentEntity.setCreatedDate(LocalDateTime.now());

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

    /**
     * Custom exception for when a user is not found
     */
    public static class UserNotFoundException extends RuntimeException {
        public UserNotFoundException(String message) {
            super(message);
        }
    }

    // public List<DocumentEntity> searchFiles(String searchTerm) {
    //             return documentRepository.searchFiles(searchTerm);
    //         }

                public Optional<DocumentEntity> getById(Long id)
    {
        return documentRepository.findById(id);
    }

    public List<DocumentEntity> getAll()
    {
        return documentRepository.findAll();
    }

    public List<DocumentEntity> findByKeyword(String keyword)
    {
        return documentRepository.findByKeyword(keyword);
    }


    public  void deleteById(Long id)
    {
        documentRepository.deleteById(id);
    }



    public DocumentEntity updateDocumentDetails(Long id, List<Long> departmentIds, Long assignToOwnerId, DocumentEntity documentEntity) {
        
        // Retrieve the existing document
        DocumentEntity existingDocument = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));

                List<Department> departments = departmentRepository.findAllById(departmentIds);
                if (departments.isEmpty()) {
                    throw new IllegalArgumentException("No departments found for the provided IDs");
                }
        // Fetch the user to be assigned as owner
        User owner = userRepository.findById(assignToOwnerId)
                .orElseThrow(() -> new IllegalArgumentException("User with ID " + assignToOwnerId + " not found"));

                // Set the owner to the document
        existingDocument.setAssignToOwner(owner);
        // Update the document details
        existingDocument.setAssignToDepartments(departments);
        existingDocument.setKeyword(documentEntity.getKeyword());
        existingDocument.setComment(documentEntity.getComment());
        existingDocument.setDescription(documentEntity.getDescription());
        existingDocument.setNotifyUsers(documentEntity.getNotifyUsers());

        // Save the updated document
        DocumentEntity updatedDocument = documentRepository.save(existingDocument);

        // Send email notifications to users in the notifyUsers list
        sendNotificationEmails(updatedDocument);

        return updatedDocument;
    }

    /**
     * Method to send notification emails to users listed in the document's notifyUsers field.
     *
     * @param documentEntity the updated document entity
     */
    private void sendNotificationEmails(DocumentEntity documentEntity) {
        for (String email : documentEntity.getNotifyUsers()) {
            String subject = "Document created successfully: " + documentEntity.getFileName();
            String body = "The document " + documentEntity.getFileName() + " has been updated.\n" +
                          "Details:\n" + documentEntity.getDescription();
            emailService.sendEmail(email, subject, body);
        }
    }
}