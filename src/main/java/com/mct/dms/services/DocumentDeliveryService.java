package com.mct.dms.services;

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.repositories.DocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;

@Service
public class DocumentDeliveryService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private DocumentRepository documentRepository;

    @Value("${spring.mail.username}")
    private String senderAddress;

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
    }

    private String buildEmailContent(String message, String senderName, String companyName) {
        return "<html><body>" +
                "<p>" + message + "</p>" +
                "<p>Best regards,</p>" +
                "<p>" + senderName + "</p>" +
                "<p>" + companyName + "</p>" +
                "</body></html>";
    }




}
