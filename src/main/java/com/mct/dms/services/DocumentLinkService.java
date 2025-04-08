package com.mct.dms.services;

import java.util.List;
import java.util.stream.Collectors;

import com.mct.dms.entities.User;
import com.mct.dms.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.mct.dms.dto.DocumentLinkDTO;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.DocumentLinkEntity;
import com.mct.dms.repositories.DocumentLinkRepository;
import com.mct.dms.repositories.DocumentRepository;


@Service
public class DocumentLinkService {

     @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private DocumentLinkRepository documentLinkRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private UserRepository userRepository;

    public void linkDocuments(Long docId1, Long docId2) {
        DocumentEntity doc1 = documentRepository.findById(docId1)
                .orElseThrow(() -> new RuntimeException("Document not found: " + docId1));
        DocumentEntity doc2 = documentRepository.findById(docId2)
                .orElseThrow(() -> new RuntimeException("Document not found: " + docId2));

        boolean alreadyLinked = documentLinkRepository.findByDocumentId(docId1).stream()
                .anyMatch(link -> link.getLinkedDocument().getId().equals(docId2));

        if (alreadyLinked) {
            throw new RuntimeException("Documents are already linked: " + docId1 + " and " + docId2);
        }
        DocumentLinkEntity link = new DocumentLinkEntity(doc1, doc2);
        auditLogService.logAction("Document linked successfully", "Document", doc1.getId(), getLoggedInUserEmail());
        documentLinkRepository.save(link);
    }



    // ✅ Kisi Document ke linked documents ko DTO ke sath fetch karna
    public List<DocumentLinkDTO> getLinkedDocuments(Long documentId) {
        // Fetch direct linked documents
        List<DocumentLinkEntity> directLinks = documentLinkRepository.findByDocumentId(documentId);
        
        // Fetch reverse linked documents
        List<DocumentLinkEntity> reverseLinks = documentLinkRepository.findByLinkedDocumentId(documentId);
    
        // Combine both lists
        List<DocumentEntity> linkedDocuments = directLinks.stream()
                .map(DocumentLinkEntity::getLinkedDocument)
                .collect(Collectors.toList());
    
        linkedDocuments.addAll(reverseLinks.stream()
                .map(DocumentLinkEntity::getDocument)
                .collect(Collectors.toList()));
    
        // Convert to DTO
        return linkedDocuments.stream()
                .map(doc -> new DocumentLinkDTO(
                        doc.getId(),
                        doc.getFileName(),
                        doc.getFilePath(),
                        doc.getCreatedBy(),
                        doc.getCreatedDate(),
                        doc.getVersion(),
                        doc.getDescription(),
                        doc.getComment()
                ))
                .collect(Collectors.toList());
    }
    
    // ✅ Document Unlink karna
    public void unlinkDocuments(Long docId1, Long docId2) {
        List<DocumentLinkEntity> links = documentLinkRepository.findByDocumentId(docId1);

        links.stream()
             .filter(link -> link.getLinkedDocument().getId().equals(docId2))
             .forEach(documentLinkRepository::delete);
        auditLogService.logAction("Document unlinked successfully", "Document", null, getLoggedInUserEmail());
    }

    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getEmail) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
    }

}
