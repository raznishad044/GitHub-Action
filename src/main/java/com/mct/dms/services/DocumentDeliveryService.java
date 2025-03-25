package com.mct.dms.services;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.PermissionForDocument;
import com.mct.dms.entities.User;
import com.mct.dms.enumerator.Roles;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.PermissionRepo;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.requestDto.ForwordDocumentRequest;

import jakarta.mail.internet.MimeMessage;

@Service
public class
DocumentDeliveryService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private DocumentRepository documentRepository;

    @Value("${spring.mail.username}")
    private String senderAddress;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Autowired
    private AuditLogService auditLogService;

    @Value("${app.base-url-backend}")
    private String baseUrl;

    @Autowired
    private PermissionRepo permissionRepo;

    @Autowired
    private UserRepository userRepository;



    public void sendDocuments(List<Long> documentIds, List<String> recipientEmails, String subject, String message, String senderName, String companyName) {
        for (String recipientEmail : recipientEmails) {
            MimeMessagePreparator messagePreparator = mimeMessage -> {
                MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true);
                messageHelper.setFrom(senderAddress);
                messageHelper.setTo(recipientEmail);
                messageHelper.setSubject(subject);
                messageHelper.setText(buildEmailContent(message, senderName, companyName), true);

                for (Long documentId : documentIds) {
                    DocumentEntity documentEntity = documentRepository.findById(documentId)
                            .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

                    auditLogService.logAction("Document retrieved for sending", "Document", documentId, senderName);
                    String documentPath = documentEntity.getFilePath();
                    if (documentPath == null || documentPath.isEmpty()) {
                        throw new IllegalArgumentException("File path is not set for document ID: " + documentId);
                    }

                    FileSystemResource file = new FileSystemResource(new File(documentPath));
                    messageHelper.addAttachment(file.getFilename(), file);
                }
            };

            try {
                mailSender.send(messagePreparator);
                System.out.println("Email sent successfully to " + recipientEmail);
            } catch (Exception e) {
                System.err.println("Error sending email to " + recipientEmail + ": " + e.getMessage());
            }
        }
        auditLogService.logAction("Document sent through email", "DocumentDelivery", null, senderName);
    }

    private String buildEmailContent(String message, String senderName, String companyName) {
        return "<html><body>" +
                "<p>" + message + "</p>" +
                "<p>Best regards,</p>" +
                "<p>" + senderName + "</p>" +
                "<p>" + companyName + "</p>" +
                "</body></html>";
    }


        public String generateDocumentLink(Long documentId) {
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

            // Assuming the document retrieval endpoint is set up as /api/documents/{documentId}/download
            return baseUrl + "/delivery/" + documentId + "/download";

        }


    public String generateDirectDownloadLink(Long documentId) throws IOException {
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found with ID: " + documentId));

        Path filePath = Paths.get(document.getFilePath());
        if (!Files.exists(filePath)) {
            throw new FileNotFoundException("File not found at path: " + document.getFilePath());
        }

        byte[] fileBytes = Files.readAllBytes(filePath);
        String base64Content = Base64.getEncoder().encodeToString(fileBytes);
        String fileName = URLEncoder.encode(document.getFileName(), StandardCharsets.UTF_8);

        // Return an HTML anchor tag with the data URL
        return String.format(
                "<a href='data:application/octet-stream;base64,%s' download='%s'>Download %s</a>",
                base64Content, fileName, document.getFileName()
        );
    }


    public void sendDownloadLink(String toEmail, String downloadLink) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Your Download Link");
            helper.setText("Here is your download link: " + downloadLink);

            mailSender.send(message);
        } catch (Exception e) {
            System.out.println("An error occurred while sending email: " + e.getMessage());
        }
    }

    public String forwardDocument(ForwordDocumentRequest request) {
        // Step 1: Check if sender and receiver exist
        User sender = userRepository.findById(Math.toIntExact(request.getSenderUserId()))
                .orElseThrow(() -> new RuntimeException("Sender user not found"));

        User receiver = userRepository.findById(Math.toIntExact(request.getReceiverUserId()))
                .orElseThrow(() -> new RuntimeException("Receiver user not found"));

        // Step 2: Check if the document exists
        DocumentEntity document = documentRepository.findById(request.getDocumentId())
                .orElseThrow(() -> new RuntimeException("Document not found"));

        // Step 4: Grant permission to receiver
        PermissionForDocument newPermission = new PermissionForDocument();
        newPermission.setUser(receiver);
        newPermission.setDocument(document);
        newPermission.setRoles(Roles.valueOf("VIEW")); // You can customize roles (VIEWER, EDITOR, etc.)

        permissionRepo.save(newPermission);

        auditLogService.logAction("Document forwarded successfully","Document",null,getLoggedInUserEmail());
        return "Document forwarded successfully to " + receiver.getEmail();
    }

    public String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName(); // Returns the email if it's set as username
        }
        return "Unknown User"; // Fallback in case authentication is null
    }
}

