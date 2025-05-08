package com.mct.dms.controller;

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.requestDto.ForwordDocumentRequest;
import com.mct.dms.services.DocumentDeliveryService;
import com.mct.dms.util.urlutils.UrlUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.*;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/delivery")
public class DocumentDeliveryController {


    @Autowired
    private DocumentDeliveryService documentDeliveryService;

    @Autowired
    private DocumentRepository documentRepository;

//    @Value("${app.base-url-backend}")
//    private String baseUrl;

    // Inject HttpServletRequest for accessing the current request
    @Autowired
    private HttpServletRequest request;

    // Use the utility method to get frontend base URL dynamically
    private String getBackendBaseUrl() {
        return UrlUtils.getFrontendBaseUrl(request);  // You can create a similar utility for backend if needed
    }


    @PostMapping("/send")
    public ResponseEntity<String> sendDocument(
            @RequestParam List<Long> documentIds,
            @RequestParam List<String> recipientEmails,
            @RequestParam String subject,
            @RequestParam String message,
            @RequestParam String senderName,
            @RequestParam String companyName) {


        try {
            documentDeliveryService.sendDocuments(documentIds, recipientEmails, subject, message, senderName, companyName);
            return ResponseEntity.ok("Document sent successfully to all receipients");
        } catch (Exception e) {
            log.error("Error sending for document with email  : {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("Error sending document: " + e.getMessage());
        }
    }

    @GetMapping("/{documentId}/download")
    public ResponseEntity<InputStreamResource> downloadDocument(@PathVariable Long documentId) {
        try {
            // Find document by ID
            DocumentEntity documentEntity = documentRepository.findById(documentId)
                    .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

            // Get file path from database
            String documentPath = documentEntity.getFilePath();
            if (documentPath == null || documentPath.isEmpty()) {
                throw new IllegalArgumentException("File path is not set for document ID: " + documentId);
            }

            // Check if file exists
            File file = new File(documentPath);
            if (!file.exists()) {
                throw new IllegalArgumentException("File does not exist at path: " + documentPath);
            }

            // Detect file's MIME type dynamically
            String contentType = Files.probeContentType(file.toPath());
            if (contentType == null) {
                contentType = "application/octet-stream"; // Default to binary stream if MIME type cannot be determined
            }

            // Create InputStreamResource from the file
            InputStreamResource resource = new InputStreamResource(new FileInputStream(file));

            // Return response with appropriate headers
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"")
                    .contentType(MediaType.parseMediaType(contentType)) // Dynamic content type
                    .contentLength(file.length())
                    .body(resource);

        } catch (IllegalArgumentException e) {
            // Handle specific errors (like file not found)
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            // General error handling
            return ResponseEntity.status(500).body(null);
        }
    }


    @GetMapping("/{documentId}/link")
    public ResponseEntity<String> generateDocumentLink(@PathVariable Long documentId) {
        try {
            DocumentEntity documentEntity = documentRepository.findById(documentId)
                    .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

            String documentPath = documentEntity.getFilePath();
            if (documentPath == null || documentPath.isEmpty()) {
                throw new IllegalArgumentException("File path is not set for document ID: " + documentId);
            }

            // Copy the document content to a temporary location
            File originalFile = new File(documentPath);
            File tempFile = new File(System.getProperty("java.io.tmpdir"), originalFile.getName());

            try (InputStream in = new FileInputStream(originalFile);
                 OutputStream out = new FileOutputStream(tempFile)) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to copy document content", e);
            }

            // Generate a link to the temporary file
//            String documentLink = baseUrl + "/delivery/temp/" + tempFile.getName();

            String documentLink = getBackendBaseUrl() + "/delivery/temp/" + tempFile.getName();

            return ResponseEntity.ok(documentLink);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("An error occurred while generating the document link.");
        }
    }

    @GetMapping("/temp/{fileName}")
    public ResponseEntity<InputStreamResource> downloadTempDocument(@PathVariable String fileName) {
        try {
            File tempFile = new File(System.getProperty("java.io.tmpdir"), fileName);
            if (!tempFile.exists()) {
                throw new IllegalArgumentException("File does not exist at path: " + tempFile.getPath());
            }

            InputStreamResource resource = new InputStreamResource(new FileInputStream(tempFile));

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + tempFile.getName())
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(tempFile.length())
                    .body(resource);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }


    @GetMapping("/generate-direct-download-link/{documentId}")
    public ResponseEntity<String> generateDirectDownloadLink(@PathVariable Long documentId) {
        try {
            String downloadLink = documentDeliveryService.generateDirectDownloadLink(documentId);
            return ResponseEntity.ok(downloadLink);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error generating direct download link: " + e.getMessage());
        }
    }


    @PostMapping("/send-download-link/{documentId}")
    public ResponseEntity<String> sendDownloadLink(@PathVariable Long documentId, @RequestParam String email) {
        try {
            DocumentEntity document = documentRepository.findById(documentId)
                    .orElseThrow(() -> new RuntimeException("Document not found"));

//            String downloadLink = baseUrl + "/delivery/download/" + documentId;

            String downloadLink = getBackendBaseUrl() + "/delivery/download/" + documentId;
            documentDeliveryService.sendDownloadLink(email, downloadLink);



            return ResponseEntity.ok("Download link sent to " + email);
        } catch (Exception e) {
            log.error("Error sending download link to email : {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("Error sending download link: " + e.getMessage());
        }
    }

    // 2️⃣ Download File with Token
    @GetMapping("/download/{documentId}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long documentId) {
        try {
            DocumentEntity document = documentRepository.findById(documentId)
                    .orElseThrow(() -> new RuntimeException("Document not found"));

            Path filePath = Paths.get(document.getFilePath());
            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new UrlResource(filePath.toUri());
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filePath.getFileName() + "\"")
                    .body(resource);
        } catch (MalformedURLException e) {
            return ResponseEntity.status(500).body(null);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }


    @PostMapping("/forward")
    public ResponseEntity<String> forwardDocument(@RequestBody ForwordDocumentRequest request) {
        try {
            documentDeliveryService.forwardDocument(request);
            return ResponseEntity.ok("Document forwarded successfully.");
        } catch (Exception e) {
            log.error("Error forwarding document : {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("Error forwarding document: " + e.getMessage());
        }
    }

}