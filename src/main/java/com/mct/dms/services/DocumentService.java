package com.mct.dms.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.validator.FileFormatValidator;

@Service
public class DocumentService {

             private static final Logger log = LoggerFactory.getLogger(DocumentService.class);


     @Autowired
    private DocumentRepository documentRepository;

    // Method to save file data
    public String saveFile(MultipartFile file,  String assignToOwner, String notifyUser,
                           String assignToDepartment, String keyword, String comment, String description, Long version) {

        // Validate the file format using FileFormatValidator
        if (!FileFormatValidator.isSupportedFileType(file)) {
            return "File type is not supported.";
        }

        // Check if the file already exists in the repository (for edit scenario)
        DocumentEntity documentEntity = new DocumentEntity();
        if (documentRepository.existsByFileName(file.getOriginalFilename())) {
            // Get the existing file and increment its version
            Optional<DocumentEntity> existingFile = documentRepository.findByFileName(file.getOriginalFilename());
            if (existingFile.isPresent()) {
                documentEntity = existingFile.get();
                // Increment the version (e.g., 1.0 -> 1.1)
                documentEntity.setVersion(incrementVersion(documentEntity.getVersion()));
            }
        } else {
            // Set initial version as 1.0 if this is a new file
            documentEntity.setVersion(1.0);
        }

        // Create a new FileEntity and set its properties
        documentEntity.setFileName(file.getOriginalFilename());
        documentEntity.setAssignToOwner(assignToOwner);
        documentEntity.setNotifyUsers(notifyUser);
        documentEntity.setAssignToDepartment(assignToDepartment);

         // Get the current logged-in user's username
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserName = authentication.getName();
        documentEntity.setCreatedBy(currentUserName);
       // documentEntity.setCreatedBy(createdBy);
      
       documentEntity.setCreatedDate(LocalDateTime.now());
       documentEntity.setKeyword(keyword);
       documentEntity.setComment(comment);
       documentEntity.setDescription(description);

        // Save the file entity in the database
        documentRepository.save(documentEntity);

        return "File saved successfully!";
    }

    // Method to increment version (e.g., 1.0 -> 1.1, 1.1 -> 1.2)
    private Long incrementVersion(double currentVersion) {
        // Increment the version by 1 (e.g., 1.0 -> 1.1, 1.1 -> 1.2)
        BigDecimal newVersion = new BigDecimal(currentVersion).add(BigDecimal.valueOf(0.1));
        return newVersion.longValue();
    }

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

    public List<DocumentEntity> findByDepartment(String assignToDepartment)
    {
        return documentRepository.findByAssignToDepartment(assignToDepartment);
    }


    public  void deleteById(Long id)
    {
        documentRepository.deleteById(id);
    }

    public List<DocumentEntity> searchFiles(String searchTerm) {
        return documentRepository.searchFiles(searchTerm);
    }


    // Method to get only the file name by document ID
    public String getFileNameById(Long id) {
        return documentRepository.findFileNameById(id);
    }

}