package com.mct.dms.adminController;

import java.util.Map;
import java.util.Optional;

import com.mct.dms.entities.User;
import com.mct.dms.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.mct.dms.AdminServices.SummarizationService;
import com.mct.dms.AdminServices.TextExtractorService;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.services.AuditLogService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/extractor")
@RequiredArgsConstructor
public class AutosummaryOFPdfFiles {

    private static final Logger log = LoggerFactory.getLogger(AutosummaryOFPdfFiles.class);

    @Autowired
    private  DocumentRepository documentRepository;
    @Autowired
    private  TextExtractorService textExtractorService;
    @Autowired
    private  SummarizationService summarizationService;

    @Autowired
    private UserRepository userRepository;


    @Autowired
    private AuditLogService auditLogService;

    @GetMapping("/autosummary/{id}")
    public ResponseEntity<Map<String, String>> getDocumentSummary(@PathVariable Long id) {
        try {
            // Fetch the document entity from the database
            log.debug("Fetching document summary for ID: {}", id);
            Optional<DocumentEntity> optionalDocument = documentRepository.findById(id);

            if (optionalDocument.isEmpty()) {
                log.error("Document not found with ID: {}", id);
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found with ID: " + id);
            }
            DocumentEntity document = optionalDocument.get();
            String filePath = document.getFilePath();


            // Extract text from the document
            String extractedText = textExtractorService.extractTextFromFilePath(filePath);

            // Generate summary
            String summary = summarizationService.summarize(extractedText);

            // Log the action
            auditLogService.logAction("SUMMARIZED_DOCUMENT", "Document", id, getLoggedInUserEmail());

            // Respond with the summary
            return ResponseEntity.ok(Map.of(
                    "documentId", id.toString(),
                    "summary", summary
            ));
        } catch (IllegalArgumentException e) {
            log.error("Invalid argument: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error summarizing document with ID: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error processing document: " + e.getMessage()));
        }
    }

    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getEmail) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
    }
}
