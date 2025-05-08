package com.mct.dms.services;

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.PermissionForDocument;
import com.mct.dms.entities.User;
import com.mct.dms.enumerator.Roles;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.PermissionRepo;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.requestDto.ForwordDocumentRequest;
import com.mct.dms.util.urlutils.UrlUtils;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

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

//    @Value("${app.base-url-backend}")
//    private String baseUrl;

    @Autowired
    private PermissionRepo permissionRepo;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailNotificationService emailNotificationService;

    // Inject HttpServletRequest for accessing the current request
    @Autowired
    private HttpServletRequest request;

    // Use the utility method to get frontend base URL dynamically
    private String getBackendBaseUrl() {
        return UrlUtils.getFrontendBaseUrl(request);  // You can create a similar utility for backend if needed
    }




    public void sendDocuments(List<Long> documentIds, List<String> recipientEmails, String subject, String message, String senderName, String companyName) {

        if (documentIds == null || documentIds.isEmpty()) {
            throw new IllegalArgumentException("Document IDs cannot be null or empty");
        }

        if (recipientEmails == null || recipientEmails.isEmpty()) {
            throw new IllegalArgumentException("Recipient emails cannot be null or empty");
        }

        for (String recipientEmail : recipientEmails) {
            // Fetch the recipient user entity
            Optional<User> recipientUserOpt = userRepository.findByUserEmailIgnoreCase(recipientEmail);
            User recipientUser = recipientUserOpt.orElse(null);

            // Get the department email if available
            String departmentEmail = null;
            if (recipientUser != null && recipientUser.getDepartment() != null) {
                departmentEmail = recipientUser.getDepartment().getDepartmentEmail();
            }

            // Prepare the list of document names
            List<String> documentNames = new ArrayList<>();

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

                    // Collect document names
                    documentNames.add(documentEntity.getFileName());

                    FileSystemResource file = new FileSystemResource(new File(documentPath));
                    messageHelper.addAttachment(file.getFilename(), file);
                }
            };

            try {
                mailSender.send(messagePreparator);
                System.out.println("Email sent successfully to " + recipientEmail);

                // If the recipient has a department, notify the department email
                if (departmentEmail != null && !departmentEmail.isEmpty()) {
                    String documentList = String.join(", ", documentNames);
                    String departmentNotification = senderName + " has shared the following document(s) with " + recipientEmail + ": " + documentList;
                    emailNotificationService.sendEmail(departmentEmail, "Document Shared Notification", departmentNotification);
                    System.out.println("Notification email sent to department: " + departmentEmail);
                }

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
//            return baseUrl + "/delivery/" + documentId + "/download";
            return getBackendBaseUrl() + "/delivery/" + documentId + "/download";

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
            // Get the logged-in user's email
            String loggedInUserEmail = getLoggedInUserEmail();

            // Fetch the sender user entity
            User senderUser = userRepository.findByEmail(loggedInUserEmail);
            String senderName = (senderUser != null) ? senderUser.getFullName() : "Unknown User";

            // Fetch the recipient user entity
            Optional<User> recipientUser = userRepository.findByUserEmailIgnoreCase(toEmail);

            if (recipientUser.isPresent()) {
                User recipientUsers = recipientUser.get();

                // Get the department email if available
                String departmentEmail = null;
                if (recipientUsers.getDepartment() != null) {
                    departmentEmail = recipientUsers.getDepartment().getDepartmentEmail();
                }

                // Send download link email to recipient
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true);
                helper.setFrom(fromEmail);
                helper.setTo(toEmail);
                helper.setSubject("Download Link");
                helper.setText("Here is your download link: " + downloadLink);

                mailSender.send(message);
                System.out.println("Download link sent successfully to " + toEmail);

                // Notify the department if a department email exists
                if (departmentEmail != null && !departmentEmail.isEmpty()) {
                    String departmentNotification = senderName + " has shared a download link with " + toEmail + ": " + downloadLink;
                    emailNotificationService.sendEmail(departmentEmail, "Download Link Shared Notification", departmentNotification);
                    System.out.println("Notification email sent to department: " + departmentEmail);
                }

            } else {
                System.err.println("User with email " + toEmail + " not found.");
            }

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

    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getEmail) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
    }
}

