package com.mct.dms.services;

import com.mct.dms.dto.AutomationWorkflowTemplateDto;
import com.mct.dms.dto.UserAssignAutomationDto;
import com.mct.dms.entities.*;
import com.mct.dms.enumerator.WorkflowProcessType;
import com.mct.dms.enumerator.WorkflowType;
import com.mct.dms.exceptions.DuplicateDocumentException;
import com.mct.dms.repositories.*;
import com.mct.dms.requestDto.AutomationAssignWorkflowRequest;
import com.mct.dms.requestDto.AutomationHandleUserActionRequest;
import com.mct.dms.requestDto.AutomationWorkflowRequest;
import com.mct.dms.responseDto.AutomaticUserHandleResponse;
import com.mct.dms.responseDto.AutomationWorkflowResponse;
import com.mct.dms.security.UrlUtil;
import com.mct.dms.validators.FileFormatValidator;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AutomationWorkflowService {

    private static final Logger log = LoggerFactory.getLogger(AutomationWorkflowService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AutomationAcknowledgeWorkflowRepository acknowledgerRepository;

    @Autowired
    private AutomationReviewWorkflowRepository reviewerRepository;

    @Autowired
    private AutomationApprovalWorkflowRepository approvalRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private AutomationUserAssignWorkflowRepository automationUserAssignWorkflowRepository;

    @Autowired
    private AutomationWorkflowTemplateRepository workflowTemplateRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private DocumentFileService documentFileService;

    @Autowired
    private AutomationWorkflowStatusRepository automationWorkflowStatusRepository;

    @Value("${files.storage}") // Base folder path from application.properties
    private String baseFolderPath;

    @Value("${dms.base-downloaded-file-path}")
    private String baseDownloadedFilePath;

    @Autowired
    private FolderRepository folderRepository;

    @Value("${app.base-url-frontend}")
    private String baseUrl;

    private String generateDocumentUrl(DocumentEntity document) {
        String dynamicBaseUrl = UrlUtil.getDynamicBaseUrl();
        return dynamicBaseUrl + "/view_workflow_requests/" + document.getId();
    }

    private String generateDocumentUrlForView(DocumentEntity document) {
        String dynamicBaseUrl = UrlUtil.getDynamicBaseUrl();
        return dynamicBaseUrl + "/view_req_notification/" + document.getId();
    }

    private String generateDocumentUrlForAcknowledge(DocumentEntity document) {
        String dynamicBaseUrl = UrlUtil.getDynamicBaseUrl();
        return dynamicBaseUrl + "/acknowledge_request/" + document.getId();
    }

    private String generateDocumentUrlForReview(DocumentEntity document) {
        String dynamicBaseUrl = UrlUtil.getDynamicBaseUrl();
        return dynamicBaseUrl + "/review_request/" + document.getId();
    }

    @Autowired
    private EmailNotificationService emailNotificationService;

    public AutomationWorkflowResponse createWorkflowTemplate(AutomationWorkflowRequest request) {
        if (!isValidWorkflowType(request.getWorkflowType())) {
            throw new IllegalArgumentException("Invalid workflow type: " + request.getWorkflowType());
        }

        if (!isValidWorkflowProcessType(request.getWorkflowProcessType())) {
            throw new IllegalArgumentException("Invalid workflow process type: " + request.getWorkflowProcessType());
        }

        // Create a new workflow template
        AutomationWorkflowTemplate template = new AutomationWorkflowTemplate();
        template.setRuleName(request.getRuleName());
        template.setWorkflowType(request.getWorkflowType());
        template.setWorkflowProcessType(request.getWorkflowProcessType());

        // Fetch User entities based on userIds
        List<User> users = userRepository.findByIdIn(request.getUserIds());
        template.setUsers(users);

        // Get the logged-in user's email and fetch their full name
        String loggedInUserEmail = getLoggedInUserEmail();
        User loggedInUser = userRepository.findByEmail(loggedInUserEmail);
        String creatorName = loggedInUser != null ? loggedInUser.getFullName() : "Unknown User"; // Fetch full name

        template.setCreatedBy(loggedInUserEmail);
        template.setCreateDate(LocalDateTime.now()); // Set the createDate to the current date and time

        workflowTemplateRepository.save(template);

        // Send email notifications to department emails
        Set<String> departmentEmails = new HashSet<>();

        for (User user : users) {
            if (user.getDepartment() != null) {
                String departmentEmail = user.getDepartment().getDepartmentEmail();
                if (departmentEmail != null && !departmentEmail.isEmpty()) {
                    departmentEmails.add(departmentEmail);
                }
            } else {
                log.info("User '{}' does not have a department, skipping email notification.", user.getEmail());
            }
        }

        // Log collected emails
        log.info("Unique department emails to send notifications: {}", departmentEmails);

        // Send email notification to each unique department email
        for (String email : departmentEmails) {
            String emailBody = "A new workflow template '" + request.getRuleName() + "' has been created and assigned.\n\n" +
                    "Created by: " + creatorName + " (" + loggedInUserEmail + ")";
            emailNotificationService.sendEmail(email, "Workflow Template Created", emailBody);
            log.info("Email sent to department: {}", email);
        }

        auditLogService.logAction("Automation workflow template created successfully", "Document", null, template.getCreatedBy());

        return new AutomationWorkflowResponse("Automation workflow template created successfully", "Pending");
    }


    private boolean isValidWorkflowType(WorkflowType workflowType) {
        for (WorkflowType type : WorkflowType.values()) {
            if (type == workflowType) {
                return true;
            }
        }
        return false;
    }

    private boolean isValidWorkflowProcessType(WorkflowProcessType workflowProcessType) {
        for (WorkflowProcessType type : WorkflowProcessType.values()) {
            if (type == workflowProcessType) {
                return true;
            }
        }
        return false;
    }

    @Transactional
    public AutomationWorkflowResponse assignWorkflowToDocument(AutomationAssignWorkflowRequest request) throws IOException {
        log.info("Starting workflow assignment for document");
        StringBuilder statusBuilder = new StringBuilder();
        if (request.getDocumentId() == null && (request.getFile() == null || request.getFile().isEmpty())) {
            log.error("Validation failed: Either documentId or file must be provided");
            throw new IllegalArgumentException("Either documentId or file must be provided");
        }
        DocumentEntity document;

        if (request.getDocumentId() != null) {
            log.info("Fetching existing document with ID: {}", request.getDocumentId());
            // Use existing document
            document = documentRepository.findById(request.getDocumentId())
                    .orElseThrow(() -> new RuntimeException("Document not found"));

            // Check if the document is already assigned to the specified workflow
            if (document.getWorkflowTemplate() != null && document.getWorkflowTemplate().getId().equals(request.getWorkflowTemplateId())) {
                throw new IllegalArgumentException("This document is already assigned to the specified workflow.");
            }
        } else if (request.getFile() != null && !request.getFile().isEmpty()) {

            if (!FileFormatValidator.isSupportedFileType(request.getFile())) {
                throw new IllegalArgumentException("File type of '" + request.getFile().getOriginalFilename() + "' is not supported.");
            }
            String fileName = request.getFile().getOriginalFilename();
            String folderPath = getFolderPathById(request.getFolderId());
            log.info("Checking if file '{}' already exists in folder '{}'", fileName, folderPath);

            // Check if the file already exists in the repository
            if (documentRepository.existsByFileNameAndFilePathAndCreatedBy(fileName, folderPath, getLoggedInUserEmail())) {
                log.warn("File with name '{}' already exists in folder '{}'. Skipping upload.", fileName, folderPath);
                throw new DuplicateDocumentException("Document with the same name already exists in the specified folder.");
            }
            // Upload new document
            log.info("Uploading new document '{}'", fileName);
            document = new DocumentEntity();
           // String fileNames = request.getFile().getOriginalFilename();
            String filePath = saveFile(request.getFile(),request.getFolderId());
            document.setFileName(fileName);
            document.setFilePath(filePath);
            document.setCreatedBy(getLoggedInUserEmail());
            document.setCreatedDate(LocalDateTime.now());
            document.setVersion(BigDecimal.valueOf(1.0));

            // Set the folder in the document entity
            Folder folder = folderRepository.findById(request.getFolderId())
                    .orElseThrow(() -> new RuntimeException("Folder not found"));
            document.setFolder(folder);

            documentRepository.save(document);
            log.info("Document '{}' saved successfully with ID {}", fileName, document.getId());
            auditLogService.logAction("New document uploaded", "Document", document.getId(), document.getCreatedBy());
        } else {
            log.error("Validation failed: Either documentId or file must be provided");
            throw new IllegalArgumentException("Either documentId or file must be provided");
        }
        log.info("Fetching workflow template with ID: {}", request.getWorkflowTemplateId());
        AutomationWorkflowTemplate template = workflowTemplateRepository.findById(request.getWorkflowTemplateId())
                .orElseThrow(() -> new RuntimeException("Workflow template not found"));

        log.info("Fetching initiator user with ID: {}", request.getInitiatorUserId());
        User initiator = userRepository.findById(Math.toIntExact(request.getInitiatorUserId()))
                .orElseThrow(() -> new RuntimeException("Initiator not found"));
        document.setInitiator(initiator);
        document.setWorkflowTemplate(template);

        String loggedInUserEmail = getLoggedInUserEmail();
        template.setAssignedBy(loggedInUserEmail);

        switch (template.getWorkflowType()) {
            case APPROVAL:
                document.setStatus("Pending for approval");
                break;
            case REVIEWER:
                document.setStatus("Pending for review");
                break;
            case ACKNOWLEDGER:
                document.setStatus("Pending for acknowledge");
                break;
            default:
                throw new IllegalArgumentException("Invalid workflow type");
        }
        documentRepository.save(document);
        workflowTemplateRepository.save(template);

        AutomationWorkflowStatus automationWorkflowStatus = new AutomationWorkflowStatus();
        automationWorkflowStatus.setWorkflowType(template.getWorkflowType().name());
        automationWorkflowStatus.setDocumentId(document.getId());
        automationWorkflowStatus.setDocumentName(document.getFileName());
        automationWorkflowStatus.setInitiatedBy(document.getInitiator().getEmail());
        automationWorkflowStatus.setStatus("Pending");
        automationWorkflowStatus.setCreatedDate(LocalDateTime.now());
        automationWorkflowStatusRepository.save(automationWorkflowStatus);

        log.info("Workflow assigned to document '{}'", document.getFileName());
        auditLogService.logAction("Automation workflow assigned to document", "Document", document.getId(), loggedInUserEmail);

        String documentUrl = generateDocumentUrlForView(document);

        log.info("Sending notification to initiator '{}'", initiator.getEmail());
        notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                "You have initiated the automation workflow for document '" + document.getFileName() + "'. You can view the document here: " + documentUrl);

        log.info("Processing workflow for document '{}'", document.getFileName());
        processWorkflow(document, template);


        for (User user : template.getUsers()) {
            log.info("Assigning user '{}' to workflow '{}'", user.getEmail(), template.getRuleName());
            String userStatus = "Pending";
            statusBuilder.append(userStatus);

//            AutomationUserAssignWorkflow assignment = new AutomationUserAssignWorkflow();
//            assignment.setUser(user);
//            assignment.setWorkflowType(template.getWorkflowType().name());
//            assignment.setWorkflowName(template.getRuleName());
//            assignment.setDocumentId(document.getId());
//            assignment.setInitiatedBy(document.getInitiator().getFullName());
//            assignment.setRequestDate(LocalDateTime.now());
//            assignment.setStatus(userStatus);
//            automationUserAssignWorkflowRepository.save(assignment);

            log.info("User '{}' assigned successfully to document '{}'", user.getEmail(), document.getFileName());
        }
        log.info("Workflow assignment completed successfully for document '{}'", document.getFileName());
        return new AutomationWorkflowResponse("Workflow assigned to document successfully", document.getStatus());
    }

    private String getFolderPathById(Long folderId) {
        if (folderId == null) {
            throw new IllegalArgumentException("Folder ID must be provided");
        }
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("Folder not found with ID: " + folderId));
        return folder.getLocalPath(); // Assuming Folder entity has a getLocalPath() method
    }

    private String saveFile(MultipartFile file,Long folderId) throws IOException {
        String fileName = file.getOriginalFilename();
        String folderPath = baseFolderPath;
        if (folderId != null) {
            // Retrieve the folder path from the database using folderId
            Folder folder = folderRepository.findById(folderId)
                    .orElseThrow(() -> new RuntimeException("Folder not found"));
            folderPath = folder.getLocalPath(); // Assuming Folder entity has a getPath() method
        } else {
            throw new IllegalArgumentException("Folder ID must be provided");
        }
            Files.createDirectories(Paths.get(folderPath));


        Path filePath = Paths.get(folderPath, fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        return filePath.toString();
    }



    private void processWorkflow(DocumentEntity document, AutomationWorkflowTemplate template) {
        List<Long> userIds = template.getUserIds();
        WorkflowType workflowType = template.getWorkflowType();
        WorkflowProcessType processType = template.getWorkflowProcessType();

        String loggedInUserEmail = getLoggedInUserEmail();
        switch (workflowType) {
            case APPROVAL:
                saveApprovalWorkflow(document, userIds);
                if (processType == WorkflowProcessType.SERIAL) {
                    processApprovalWorkflowForSerial(document, userIds,template);
                } else {
                    processApprovalWorkflowForParallel(document, userIds,template);
                }
                break;
            case REVIEWER:
                saveReviewWorkflow(document, userIds);
                if (processType == WorkflowProcessType.SERIAL) {
                    processReviewWorkflowForSerial(document, userIds,template);
                } else {
                    processReviewWorkflowForParallel(document, userIds,template);
                }
                break;
            case ACKNOWLEDGER:
                saveAcknowledgeWorkflow(document, userIds);
                if (processType == WorkflowProcessType.SERIAL) {
                    processAcknowledgeWorkflowForSerial(document, userIds,template);
                } else {
                    processAcknowledgeWorkflowForParallel(document, userIds,template);
                }
                break;
            default:
                throw new IllegalArgumentException("Invalid workflow type");
        }
        auditLogService.logAction("Automation workflow in  processed", "Document", document.getId(), loggedInUserEmail);
    }

    private void saveApprovalWorkflow(DocumentEntity document, List<Long> userIds) {
        for (Long userId : userIds) {
            AutomationApproval approval = new AutomationApproval();
            approval.setDocument(document);
          //  approval.setApprover(userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found")));
            approval.setApprover(userRepository.findById(Math.toIntExact(userId)).orElseThrow(() -> new RuntimeException("User not found")));
            approval.setApprovalStatus("Pending");
            approval.setApprovedBy(getLoggedInUserEmail());
            approvalRepository.save(approval);
        }
    }

    private void saveReviewWorkflow(DocumentEntity document, List<Long> userIds) {
        for (Long userId : userIds) {
            AutomationReviewer reviewer = new AutomationReviewer();
            reviewer.setDocument(document);
            reviewer.setReviewer(userRepository.findById(Math.toIntExact(userId)).orElseThrow(() -> new RuntimeException("User not found")));
            reviewer.setReviewStatus("Pending");
            reviewer.setReviewedBy(getLoggedInUserEmail());
            reviewerRepository.save(reviewer);
        }
    }

    private void saveAcknowledgeWorkflow(DocumentEntity document, List<Long> userIds) {
        for (Long userId : userIds) {
            AutomationAcknowledge acknowledge = new AutomationAcknowledge();
            acknowledge.setDocument(document);
            acknowledge.setAcknowledger(userRepository.findById(Math.toIntExact(userId)).orElseThrow(() -> new RuntimeException("User not found")));
            acknowledge.setAcknowledgeStatus("Pending");
            acknowledge.setAcknowledgedBy(getLoggedInUserEmail());
            acknowledgerRepository.save(acknowledge);
        }
    }
    private void processApprovalWorkflowForSerial(DocumentEntity document, List<Long> userIds,AutomationWorkflowTemplate template) {
//        List<Long> userIds = template.getUserIds();

        if (!userIds.isEmpty()) {
            Long firstApproverId = userIds.get(0);

            // Update document status
            document.setStatus("Pending for approval");

            // Save to AutomationUserAssignWorkflow
            Optional<User> optionalUser = userRepository.findById(firstApproverId);
            if (optionalUser.isPresent()) {
                User firstUser = optionalUser.get();

//                boolean alreadyAssigned = automationUserAssignWorkflowRepository
//                        .existsByDocumentIdAndUserId(document.getId(), firstUser.getId());
//                if (!alreadyAssigned) {
                    AutomationUserAssignWorkflow assignment = new AutomationUserAssignWorkflow();
                    assignment.setUser(firstUser);
                    assignment.setWorkflowType(template.getWorkflowType().name()); // or your actual type
                    assignment.setWorkflowProcessType(template.getWorkflowProcessType().name());
                    assignment.setWorkflowName(template.getRuleName()); // you can pass this dynamically
                    assignment.setDocumentId(document.getId());
                    assignment.setInitiatedBy(template.getCreatedBy()); // or actual initiator
                    assignment.setRequestDate(LocalDateTime.now());
                    assignment.setStatus("Pending");

                    automationUserAssignWorkflowRepository.save(assignment);
                }


            // Optional: Send notification (uncomment when ready)
            // String documentUrl = generateDocumentUrl(document);
            // notificationService.sendNotificationToUsers(List.of(firstApproverId), document.getId(),
            //        "Document '" + document.getFileName() + "' is pending for your approval. View: " + documentUrl);
        }
    }


    private void processApprovalWorkflowForParallel(DocumentEntity document, List<Long> userIds, AutomationWorkflowTemplate template) {
        document.setStatus("Pending for approval");
        String documentUrl = generateDocumentUrl(document);

        for (Long userId : userIds) {
            userRepository.findById(userId).ifPresent(user -> {
                AutomationUserAssignWorkflow assignment = new AutomationUserAssignWorkflow();
                assignment.setUser(user);
                assignment.setWorkflowType(template.getWorkflowType().name());
                assignment.setWorkflowProcessType(template.getWorkflowProcessType().name());
                assignment.setWorkflowName("Parallel Workflow");
                assignment.setDocumentId(document.getId());
                assignment.setInitiatedBy(template.getCreatedBy());
                assignment.setRequestDate(LocalDateTime.now());
                assignment.setStatus("Pending");

                automationUserAssignWorkflowRepository.save(assignment);
            });
        }

        // Optionally send notifications (uncomment when ready)
        // notificationService.sendNotificationToUsers(userIds, document.getId(),
        //         "In automation workflow document '" + document.getFileName() + "' is pending for your approval. You can view the document here: " + documentUrl);
    }

    private void processReviewWorkflowForSerial(DocumentEntity document, List<Long> userIds, AutomationWorkflowTemplate template) {
        if (!userIds.isEmpty()) {
            Long firstApproverId = userIds.get(0);
            document.setStatus("Pending for reviewer");
            String documentUrl = generateDocumentUrlForReview(document);

            // Save all reviewers into AutomationUserAssignWorkflow
            for (Long userId : userIds) {
                userRepository.findById(userId).ifPresent(user -> {
                    AutomationUserAssignWorkflow assignment = new AutomationUserAssignWorkflow();
                    assignment.setUser(user);
                    assignment.setWorkflowType(template.getWorkflowType().name());
                    assignment.setWorkflowProcessType(template.getWorkflowProcessType().name());
                    assignment.setWorkflowName(template.getRuleName());
                    assignment.setDocumentId(document.getId());
                    assignment.setInitiatedBy(template.getCreatedBy()); // Or "System" if applicable
                    assignment.setRequestDate(LocalDateTime.now());
                    assignment.setStatus("Pending");

                    automationUserAssignWorkflowRepository.save(assignment);
                });
            }

            // Optional notification
            // notificationService.sendNotificationToUsers(List.of(firstApproverId), document.getId(),
            //        "In automation workflow document '" + document.getFileName() + "' is pending for your review. You can view the document here: " + documentUrl);
        }
    }


    private void processReviewWorkflowForParallel(DocumentEntity document, List<Long> userIds, AutomationWorkflowTemplate template) {
        document.setStatus("Pending for reviewer");
        String documentUrl = generateDocumentUrlForReview(document);

        // Save each reviewer to AutomationUserAssignWorkflow
        for (Long userId : userIds) {
            userRepository.findById(userId).ifPresent(user -> {
                AutomationUserAssignWorkflow assignment = new AutomationUserAssignWorkflow();
                assignment.setUser(user);
                assignment.setWorkflowType(template.getWorkflowType().name());
                assignment.setWorkflowProcessType(template.getWorkflowProcessType().name());
                assignment.setWorkflowName(template.getRuleName());
                assignment.setDocumentId(document.getId());
                assignment.setInitiatedBy(template.getCreatedBy()); // Or any system/default user if needed
                assignment.setRequestDate(LocalDateTime.now());
                assignment.setStatus("Pending");

                automationUserAssignWorkflowRepository.save(assignment);
            });
        }

        // Optional notification
        // notificationService.sendNotificationToUsers(userIds, document.getId(),
        //        "In automation workflow document '" + document.getFileName() + "' is pending for your review. You can view the document here: " + documentUrl);
    }


    private void processAcknowledgeWorkflowForSerial(DocumentEntity document, List<Long> userIds, AutomationWorkflowTemplate template) {
        if (!userIds.isEmpty()) {
            Long firstApproverId = userIds.get(0);
            document.setStatus("Pending for acknowledger");
            String documentUrl = generateDocumentUrlForAcknowledge(document);

            // Save all users in AutomationUserAssignWorkflow with serial flow
            for (Long userId : userIds) {
                userRepository.findById(userId).ifPresent(user -> {
                    AutomationUserAssignWorkflow assignment = new AutomationUserAssignWorkflow();
                    assignment.setUser(user);
                    assignment.setWorkflowType(template.getWorkflowType().name());
                    assignment.setWorkflowProcessType(template.getWorkflowProcessType().name());
                    assignment.setWorkflowName(template.getRuleName());
                    assignment.setDocumentId(document.getId());
                    assignment.setInitiatedBy(template.getCreatedBy()); // or another initiator
                    assignment.setRequestDate(LocalDateTime.now());
                    assignment.setStatus("Pending");

                    automationUserAssignWorkflowRepository.save(assignment);
                });
            }

            // Optional notification
            // notificationService.sendNotificationToUsers(List.of(firstApproverId), document.getId(),
            //        "In automation workflow document '" + document.getFileName() + "' is pending for your acknowledge. You can view the document here: " + documentUrl);
        }
    }



    private void processAcknowledgeWorkflowForParallel(DocumentEntity document, List<Long> userIds, AutomationWorkflowTemplate template) {
        document.setStatus("Pending for acknowledger");
        String documentUrl = generateDocumentUrlForAcknowledge(document);

        // Save all users in AutomationUserAssignWorkflow with parallel flow
        for (Long userId : userIds) {
            userRepository.findById(userId).ifPresent(user -> {
                AutomationUserAssignWorkflow assignment = new AutomationUserAssignWorkflow();
                assignment.setUser(user);
                assignment.setWorkflowType(template.getWorkflowType().name());
                assignment.setWorkflowProcessType(template.getWorkflowProcessType().name());
                assignment.setWorkflowName(template.getRuleName());
                assignment.setDocumentId(document.getId());
                assignment.setInitiatedBy(template.getCreatedBy()); // or whoever initiates it
                assignment.setRequestDate(LocalDateTime.now());
                assignment.setStatus("Pending");

                automationUserAssignWorkflowRepository.save(assignment);
            });
        }

        // Optional: Send notifications
        // notificationService.sendNotificationToUsers(userIds, document.getId(),
        //        "In automation workflow document '" + document.getFileName() + "' is pending for your acknowledge. You can view the document here: " + documentUrl);
    }



    public AutomaticUserHandleResponse handleUserAction(AutomationHandleUserActionRequest request) {
        DocumentEntity document = documentRepository.findById(request.getDocumentId())
                .orElseThrow(() -> new RuntimeException("Document not found"));

        AutomationWorkflowTemplate template= document.getWorkflowTemplate();
        if (template == null) {
            throw new RuntimeException("Workflow template not associated with document");
        }
        WorkflowType workflowType = template.getWorkflowType();
        WorkflowProcessType processType = template.getWorkflowProcessType();

        AutomationUserAssignWorkflow assignment = automationUserAssignWorkflowRepository
                .findByDocumentIdAndUserId(document.getId(), request.getUserId())
                .orElseThrow(() -> new RuntimeException("User assignment not found"));

        assignment.setStatus(request.getAction()); // Update the status based on the user's action
        assignment.setComment(request.getComment());
        automationUserAssignWorkflowRepository.save(assignment);
        auditLogService.logAction("Updated status of document ", "Document", document.getId(), getLoggedInUserEmail());
        switch (workflowType) {
            case APPROVAL:
                handleApproval(document, request.getUserId(), request.getAction(),request.getComment(), processType,template);
                break;
            case REVIEWER:
                handleReview(document,  request.getUserId(), request.getAction(),request.getComment(), processType,template);
                break;
            case ACKNOWLEDGER:
                handleAcknowledgment(document,  request.getUserId(), request.getAction(),request.getComment(), processType,template);
                break;
            default:
                throw new IllegalArgumentException("Invalid workflow type");
        }

        // Notify the initiator about the document status change
        // Notify the initiator only when the document status changes to Approved or Rejected
//        if ("Approved".equalsIgnoreCase(document.getStatus()) || "Rejected".equalsIgnoreCase(document.getStatus())) {
//
//            document.setWorkflowTemplate(null);
//            documentRepository.save(document);
//
//            User initiator = document.getInitiator();
//            if (initiator != null) {
//                notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
//                        "Document '" + document.getFileName() + "' status changed to: " + document.getStatus());
//            }
//
//
//        // Notify all approvers if the document is approved or rejected
//        List<Long> approverIds = template.getUserIds();
//        String documentUrl = generateDocumentUrl(document);
//        notificationService.sendNotificationToUsers(approverIds, document.getId(),
//                "Document '" + document.getFileName() + "' has been " + document.getStatus() + ". You can view the document here: " + documentUrl);
//    }
//        return new AutomaticUserHandleResponse(true, "User action handled successfully", document.getStatus());

        boolean allUsersCompleted = checkAllUsersCompleted(document, workflowType);

        if (allUsersCompleted) {
            updateDocumentStatus(document, workflowType);
            updateWorkflowDetailsStatus(document.getId(), workflowType, "Completed");
            document.setWorkflowTemplate(null);
            auditLogService.logAction("Automation workflow is completed", "Document", document.getId(), getLoggedInUserEmail());
        } else {
            document.setStatus("Pending");
        }

        documentRepository.save(document);

        return new AutomaticUserHandleResponse(true, "User action handled successfully", document.getStatus());
    }

    private boolean checkAllUsersCompleted(DocumentEntity document, WorkflowType workflowType) {
        switch (workflowType) {
            case APPROVAL:
                return approvalRepository.findByDocument(document).stream()
                        .allMatch(a -> !"Pending".equalsIgnoreCase(a.getApprovalStatus()));
            case REVIEWER:
                return reviewerRepository.findByDocument(document).stream()
                        .allMatch(r -> !"Pending".equalsIgnoreCase(r.getReviewStatus()));
            case ACKNOWLEDGER:
                return acknowledgerRepository.findByDocument(document).stream()
                        .allMatch(a -> !"Pending".equalsIgnoreCase(a.getAcknowledgeStatus()));
            default:
                return false;
        }
    }

    private void updateWorkflowDetailsStatus(Long documentId, WorkflowType workflowType, String status) {
        AutomationWorkflowStatus workflowDetails = automationWorkflowStatusRepository.findByDocumentIdAndWorkflowType(documentId, workflowType.name())
                .orElseThrow(() -> new RuntimeException("WorkflowDetails not found"));

        workflowDetails.setStatus(status);
        automationWorkflowStatusRepository.save(workflowDetails);
    }

    private void updateDocumentStatus(DocumentEntity document, WorkflowType workflowType) {
        switch (workflowType) {
            case APPROVAL:
                if (approvalRepository.findByDocument(document).stream()
                        .allMatch(a -> "Approved".equalsIgnoreCase(a.getApprovalStatus()))) {
                    document.setStatus("Approved");
                } else {
                    document.setStatus("Rejected");
                }
                break;
            case REVIEWER:
                if (reviewerRepository.findByDocument(document).stream()
                        .allMatch(r -> "Reviewed".equalsIgnoreCase(r.getReviewStatus()))) {
                    document.setStatus("Reviewed");
                } else {
                    document.setStatus("Rejected");
                }
                break;
            case ACKNOWLEDGER:
                if (acknowledgerRepository.findByDocument(document).stream()
                        .allMatch(a -> "Acknowledged".equalsIgnoreCase(a.getAcknowledgeStatus()))) {
                    document.setStatus("Acknowledged");
                } else {
                    document.setStatus("Rejected");
                }
                break;
        }
    }


    private void handleApproval(DocumentEntity document, Long userId, String action, String comment, WorkflowProcessType processType,AutomationWorkflowTemplate template) {
        if (processType == WorkflowProcessType.SERIAL) {
            handleSerialApproval(document, userId, action,comment,template);
        } else {
            handleParallelApproval(document, userId, action,comment);
        }
    }

    private void handleSerialApproval(DocumentEntity document, Long userId, String action, String comment,AutomationWorkflowTemplate template) {
        // Update the approval record
        AutomationApproval approval = approvalRepository.getByDocumentAndApprover(
                document,
                userRepository.findById(Math.toIntExact(userId))
                        .orElseThrow(() -> new RuntimeException("User not found"))
        );
        approval.setApprovalStatus(action);
        approval.setComments(comment);
        approvalRepository.save(approval);

        // Handle rejection
        if ("rejected".equalsIgnoreCase(action)) {
            document.setStatus("Rejected");
        }

        // Handle approval
        else if ("approved".equalsIgnoreCase(action)) {
            List<AutomationApproval> approvals = approvalRepository.findByDocument(document);
            boolean allApproved = approvals.stream().allMatch(a -> "approved".equalsIgnoreCase(a.getApprovalStatus()));

            if (allApproved) {
                document.setStatus("Approved");
            } else {
                // Move to the next approver
                Long nextApproverId = getNextApproverId(approvals, userId);
                if (nextApproverId != null) {
                    String documentUrl = generateDocumentUrl(document);

                    // Save new AutomationUserAssignWorkflow entry
                    Optional<User> optionalUser = userRepository.findById(nextApproverId);
                    if (optionalUser.isPresent()) {
                        User nextUser = optionalUser.get();

                        AutomationUserAssignWorkflow assignment = new AutomationUserAssignWorkflow();
                        assignment.setUser(nextUser);
                        assignment.setWorkflowType(template.getWorkflowType().name());
                        assignment.setWorkflowProcessType(template.getWorkflowProcessType().name());
                        assignment.setWorkflowName(template.getRuleName());
                        assignment.setDocumentId(document.getId());
                        assignment.setInitiatedBy(template.getCreatedBy());
                        assignment.setRequestDate(LocalDateTime.now());
                        assignment.setStatus("Pending");

                        automationUserAssignWorkflowRepository.save(assignment);
                    }

                    // Notify the next approver
//                    notificationService.sendNotificationToUsers(List.of(nextApproverId), document.getId(),
//                            "In automation workflow document '" + document.getFileName() + "' is pending for your approval. You can view the document here: " + documentUrl);
                }
            }
        }

        // Save updated document status
        documentRepository.save(document);
    }


    private Long getNextApproverId(List<AutomationApproval> approvals, Long currentUserId) {
        boolean foundCurrent = false;
        for (AutomationApproval approval : approvals) {
            if (foundCurrent) {
                return approval.getApprover().getId();
            }
            if (approval.getApprover().getId().equals(currentUserId)) {
                foundCurrent = true;
            }
        }
        return null;
    }

    private void handleParallelApproval(DocumentEntity document, Long userId, String action, String comment) {
        AutomationApproval approval = approvalRepository.getByDocumentAndApprover(document, userRepository.findById(Math.toIntExact(userId)).orElseThrow(() -> new RuntimeException("User not found")));
        approval.setApprovalStatus(action);
        approval.setComments(comment);
        approvalRepository.save(approval);

        List<AutomationApproval> approvals = approvalRepository.findByDocument(document);
        long approvedCount = approvals.stream().filter(a -> "approved".equalsIgnoreCase(a.getApprovalStatus())).count();
        long rejectedCount = approvals.stream().filter(a -> "rejected".equalsIgnoreCase(a.getApprovalStatus())).count();

        if (approvedCount == approvals.size()) {
            document.setStatus("Approved");
        } else if (rejectedCount == approvals.size()) {
            document.setStatus("Rejected");
        } else {
            document.setStatus("Clarified");
        }
        documentRepository.save(document);
    }

    private void handleReview(DocumentEntity document, Long userId, String action, String comment, WorkflowProcessType processType,AutomationWorkflowTemplate template) {
        if (processType == WorkflowProcessType.SERIAL) {
            handleSerialReview(document, userId, action,comment, template);
        } else {
            handleParallelReview(document, userId, action,comment);
        }
    }

    private Long handleSerialReview(DocumentEntity document, Long userId, String action, String comment, AutomationWorkflowTemplate template) {
        // Fetch reviewer from the repository
        AutomationReviewer reviewer = reviewerRepository.getByDocumentAndReviewer(
                document,
                userRepository.findById(Math.toIntExact(userId))
                        .orElseThrow(() -> new RuntimeException("User not found"))
        );

        // Update review status and comments
        reviewer.setReviewStatus(action);
        reviewer.setComments(comment);
        reviewerRepository.save(reviewer);

        Long nextReviewerId = null;

        // Handle rejected or reviewed status
        if ("rejected".equalsIgnoreCase(action)) {
            document.setStatus("Rejected");
        } else if ("reviewed".equalsIgnoreCase(action)) {
            List<AutomationReviewer> reviewers = reviewerRepository.findByDocument(document);
            boolean allReviewed = reviewers.stream().allMatch(r -> "reviewed".equalsIgnoreCase(r.getReviewStatus()));

            if (allReviewed) {
                document.setStatus("Reviewed");
            } else {
                // Get next reviewer
                nextReviewerId = getNextReviewerId(reviewers, userId);  // Corrected the method call here
                if (nextReviewerId != null) {
                    Optional<User> optionalUser = userRepository.findById(nextReviewerId);
                    if (optionalUser.isPresent()) {
                        User nextUser = optionalUser.get();

                        // Create and save the assignment for the next reviewer
                        AutomationUserAssignWorkflow assignment = new AutomationUserAssignWorkflow();
                        assignment.setUser(nextUser);
                        assignment.setWorkflowType(template.getWorkflowType().name());
                        assignment.setWorkflowProcessType(template.getWorkflowProcessType().name());
                        assignment.setWorkflowName(template.getRuleName());
                        assignment.setDocumentId(document.getId());
                        assignment.setInitiatedBy(template.getCreatedBy());
                        assignment.setRequestDate(LocalDateTime.now());
                        assignment.setStatus("Pending");

                        automationUserAssignWorkflowRepository.save(assignment);
                    }
                }
            }
        }

        // Save document status
        documentRepository.save(document);

        return nextReviewerId; // Return only next reviewer ID
    }

    private Long getNextReviewerId(List<AutomationReviewer> reviewers, Long currentUserId) {
        boolean foundCurrent = false;
        for (AutomationReviewer reviewer : reviewers) {
            if (foundCurrent) {
                return reviewer.getReviewer().getId();
            }
            if (reviewer.getReviewer().getId().equals(currentUserId)) {
                foundCurrent = true;
            }
        }
        return null;
    }


    private void handleParallelReview(DocumentEntity document, Long userId, String action, String comment) {
        AutomationReviewer reviewer = reviewerRepository.getByDocumentAndReviewer(document, userRepository.findById(Math.toIntExact(userId)).orElseThrow(() -> new RuntimeException("User not found")));
        reviewer.setReviewStatus(action);
        reviewer.setComments(comment);
        reviewerRepository.save(reviewer);

        List<AutomationReviewer> reviewers = reviewerRepository.findByDocument(document);
        long approvedCount = reviewers.stream().filter(r -> "reviewed".equalsIgnoreCase(r.getReviewStatus())).count();
        long rejectedCount = reviewers.stream().filter(r -> "rejected".equalsIgnoreCase(r.getReviewStatus())).count();

        if (approvedCount == reviewers.size()) {
            document.setStatus("Reviewed");
        } else if (rejectedCount == reviewers.size()) {
            document.setStatus("Rejected");
        } else {
            document.setStatus("Clarified");
        }
        documentRepository.save(document);
    }

    private void handleAcknowledgment(DocumentEntity document, Long userId, String action,  String comment,WorkflowProcessType processType,AutomationWorkflowTemplate template) {
        if (processType == WorkflowProcessType.SERIAL) {
            handleSerialAcknowledgment(document, userId, action,comment,template);
        } else {
            handleParallelAcknowledgment(document, userId, action,comment);
        }
    }

    private Long handleSerialAcknowledgment(DocumentEntity document, Long userId, String action, String comment, AutomationWorkflowTemplate template) {
        // Fetch the acknowledger from the repository
        AutomationAcknowledge acknowledge = acknowledgerRepository.getByDocumentAndAcknowledger(
                document,
                userRepository.findById(Math.toIntExact(userId))
                        .orElseThrow(() -> new RuntimeException("User not found"))
        );

        // Update acknowledgment status and comments
        acknowledge.setAcknowledgeStatus(action);
        acknowledge.setComments(comment);
        acknowledgerRepository.save(acknowledge);

        Long nextAcknowledgerId = null;

        // Handle rejected or acknowledged status
        if ("rejected".equalsIgnoreCase(action)) {
            document.setStatus("Rejected");
        } else if ("acknowledged".equalsIgnoreCase(action)) {
            List<AutomationAcknowledge> acknowledgers = acknowledgerRepository.findByDocument(document);
            boolean allAcknowledged = acknowledgers.stream()
                    .allMatch(a -> "acknowledged".equalsIgnoreCase(a.getAcknowledgeStatus()));

            if (allAcknowledged) {
                document.setStatus("Acknowledged");
            } else {
                // Get next acknowledger
                nextAcknowledgerId = getNextAcknowledgerId(acknowledgers, userId);
                if (nextAcknowledgerId != null) {
                    Optional<User> optionalUser = userRepository.findById(nextAcknowledgerId);
                    if (optionalUser.isPresent()) {
                        User nextUser = optionalUser.get();

                        AutomationUserAssignWorkflow assignment = new AutomationUserAssignWorkflow();
                        assignment.setUser(nextUser);
                        assignment.setWorkflowType(template.getWorkflowType().name());
                        assignment.setWorkflowProcessType(template.getWorkflowProcessType().name());
                        assignment.setWorkflowName(template.getRuleName());
                        assignment.setDocumentId(document.getId());
                        assignment.setInitiatedBy(template.getCreatedBy());
                        assignment.setRequestDate(LocalDateTime.now());
                        assignment.setStatus("Pending");

                        automationUserAssignWorkflowRepository.save(assignment);
                    }
                }
            }
        }

        // Save updated document status
        documentRepository.save(document);

        return nextAcknowledgerId; // Return only the next acknowledger ID
    }

    private Long getNextAcknowledgerId(List<AutomationAcknowledge> acknowledgers, Long currentUserId) {
        boolean foundCurrent = false;
        for (AutomationAcknowledge acknowledge : acknowledgers) {
            if (foundCurrent) {
                return acknowledge.getAcknowledger().getId();
            }
            if (acknowledge.getAcknowledger().getId().equals(currentUserId)) {
                foundCurrent = true;
            }
        }
        return null;
    }


    private void handleParallelAcknowledgment(DocumentEntity document, Long userId, String action, String comment) {
        AutomationAcknowledge acknowledge = acknowledgerRepository.getByDocumentAndAcknowledger(document, userRepository.findById(Math.toIntExact(userId)).orElseThrow(() -> new RuntimeException("User not found")));
        acknowledge.setAcknowledgeStatus(action);
        acknowledge.setComments(comment);
        acknowledgerRepository.save(acknowledge);

        List<AutomationAcknowledge> acknowledgers = acknowledgerRepository.findByDocument(document);
        long approvedCount = acknowledgers.stream().filter(a -> "acknowledged".equalsIgnoreCase(a.getAcknowledgeStatus())).count();
        long rejectedCount = acknowledgers.stream().filter(a -> "rejected".equalsIgnoreCase(a.getAcknowledgeStatus())).count();

        if (approvedCount == acknowledgers.size()) {
            document.setStatus("Acknowledged");
        } else if (rejectedCount == acknowledgers.size()) {
            document.setStatus("Rejected");
        } else {
            document.setStatus("Clarified");
        }
        documentRepository.save(document);
    }


    public List<AutomationWorkflowTemplateDto> getAllWorkflowTemplates() {
        List<AutomationWorkflowTemplate> templates = workflowTemplateRepository.findAllTemplates();
        return templates.stream()
                .map(template -> new AutomationWorkflowTemplateDto(
                       template.getId(),
                        template.getRuleName(),
                        template.getWorkflowProcessType(),
                        template.getWorkflowType(),
                        template.getCreateDate(),
                        template.getUserIds()
                ))
                .collect(Collectors.toList());
    }

    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getEmail) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
    }

    public AutomationWorkflowResponse editWorkflowTemplate(Long templateId, AutomationWorkflowRequest request) {
        AutomationWorkflowTemplate template = workflowTemplateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));

        template.setRuleName(request.getRuleName());
        template.setLastModifiedby(getLoggedInUserEmail());
        template.setModifiedDate(LocalDateTime.now());

        workflowTemplateRepository.save(template);
        auditLogService.logAction("Workflow template edited", "Template", template.getId(), template.getLastModifiedby());
        return new AutomationWorkflowResponse("Workflow template updated successfully", "Updated");
    }

    public AutomationWorkflowResponse deleteWorkflowTemplate(Long templateId) {
        // Check if any documents are currently in the workflow
        boolean hasDocumentsInWorkflow = documentRepository.existsByWorkflowTemplateId(templateId);

        if (hasDocumentsInWorkflow) {
            // If documents are found, return a response indicating that deletion is not allowed
            throw new IllegalStateException("Cannot delete workflow template because documents are currently in the workflow.");
        }

        // Proceed with deletion if no documents are found
        workflowTemplateRepository.deleteById(templateId);

        // Return a response indicating successful deletion
        return new AutomationWorkflowResponse("Workflow template deleted successfully.","Deleted");
    }

    public AutomationWorkflowTemplate getWorkflowTemplateById(Long workflowTemplateId) {
        return workflowTemplateRepository.findById(workflowTemplateId)
                .orElseThrow(() -> new RuntimeException("Workflow template not found"));
    }

    public List<UserAssignAutomationDto> getUserAssignments(Long userId) {
        log.info("Fetching user assignments for user ID: {}", userId);
        List<AutomationUserAssignWorkflow> assignments = automationUserAssignWorkflowRepository.findByUserId(userId);

        if (assignments.isEmpty()) {
            log.warn("No assignments found for user ID: {}", userId);
        } else {
            log.info("Found {} assignments for user ID: {}", assignments.size(), userId);
        }

        return assignments.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private UserAssignAutomationDto convertToDto(AutomationUserAssignWorkflow assignment) {
        if (assignment == null) {
            log.error("Assignment is null, cannot convert to DTO.");
            return null;
        }
        return new UserAssignAutomationDto(
                assignment.getId(),
                assignment.getWorkflowName(),
                assignment.getWorkflowType(),
                assignment.getDocumentId(),
                assignment.getInitiatedBy(),
                assignment.getStatus(),
                assignment.getRequestDate()
        );
    }

    public long countDocumentsUsingWorkflow(Long workflowTemplateId) {
        log.info("Counting documents using workflow template ID: {}", workflowTemplateId);
        AutomationWorkflowTemplate template = workflowTemplateRepository.findById(workflowTemplateId)
                .orElseThrow(() -> new RuntimeException("Workflow template not found"));

        long count = documentRepository.findByWorkflowTemplate(template).size();
        log.info("Found {} documents using workflow template ID: {}", count, workflowTemplateId);
        return count;
    }

    public List<AutomationWorkflowTemplateDto> getWorkflowsByCreatedBy(String createdBy) {
        log.info("Fetching workflows created by: {}", createdBy);
        List<AutomationWorkflowTemplate> templates = workflowTemplateRepository.findByCreatedBy(createdBy);

        if (templates.isEmpty()) {
            log.warn("No workflows found created by: {}", createdBy);
        } else {
            log.info("Found {} workflows created by: {}", templates.size(), createdBy);
        }

        return templates.stream()
                .map(template -> new AutomationWorkflowTemplateDto(
                        template.getId(),
                        template.getRuleName(),
                        template.getWorkflowProcessType(),
                        template.getWorkflowType(),
                        template.getCreateDate(),
                        template.getUserIds()
                ))
                .collect(Collectors.toList());
    }

    public List<AutomationWorkflowStatus> getWorkflowsByInitiator(String initiatedBy) {
        return automationWorkflowStatusRepository.findByInitiatedBy(initiatedBy);
    }


}