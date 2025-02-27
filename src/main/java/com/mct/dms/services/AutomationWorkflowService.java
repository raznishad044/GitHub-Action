package com.mct.dms.services;

import com.mct.dms.dto.DocumentGetDto;
import com.mct.dms.dto.UserAssignAutomationDto;
import com.mct.dms.entities.*;
import com.mct.dms.enumerator.WorkflowProcessType;
import com.mct.dms.enumerator.WorkflowType;
import com.mct.dms.exceptions.DuplicateDocumentException;
import com.mct.dms.repositories.*;
import com.mct.dms.requestDto.AutomationAssignWorkflowRequest;
import com.mct.dms.requestDto.AutomationWorkflowRequest;
import com.mct.dms.requestDto.AutomationHandleUserActionRequest;
import com.mct.dms.responseDto.AutomaticUserHandleResponse;
import com.mct.dms.responseDto.AutomationWorkflowResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AutomationWorkflowService {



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

    @Value("${dms.base-folder-path}") // Base folder path from application.properties
    private String baseFolderPath;

    @Value("${dms.base-downloaded-file-path}")
    private String baseDownloadedFilePath;

    @Autowired
    private FolderRepository folderRepository;


    private String generateDocumentUrl(DocumentEntity document) {
        return "http://192.168.100.167:3000/view_workflow_requests/" + document.getId();
    }


    public AutomationWorkflowResponse createWorkflowTemplate(AutomationWorkflowRequest request) {
        if (!isValidWorkflowType(request.getWorkflowType())) {
            throw new IllegalArgumentException("Invalid workflow type: " + request.getWorkflowType());
        }

        // Validate workflowProcessType
        if (!isValidWorkflowProcessType(request.getWorkflowProcessType())) {
            throw new IllegalArgumentException("Invalid workflow process type: " + request.getWorkflowProcessType());
        }

        AutomationWorkflowTemplate template = new AutomationWorkflowTemplate();
        template.setRuleName(request.getRuleName());
        template.setWorkflowType(request.getWorkflowType());
        template.setWorkflowProcessType(request.getWorkflowProcessType());
        // Fetch User entities based on userIds
        List<User> users = userRepository.findByIdIn(request.getUserIds());
        template.setUsers(users);
        String loggedInUserEmail = getLoggedInUserEmail();
        template.setCreatedBy(loggedInUserEmail);
        template.setCreateDate(LocalDateTime.now()); // Set the createDate to the current date and time

        workflowTemplateRepository.save(template);
        auditLogService.logAction("Workflow assigned to document", "Document", null, template.getCreatedBy());
        return new AutomationWorkflowResponse("Workflow template created successfully", "Pending");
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

    public AutomationWorkflowResponse assignWorkflowToDocument(AutomationAssignWorkflowRequest request) throws IOException {
        StringBuilder statusBuilder = new StringBuilder();
        if (request.getDocumentId() == null && (request.getFile() == null || request.getFile().isEmpty())) {
            throw new IllegalArgumentException("Either documentId or file must be provided");
        }
        DocumentEntity document;

        if (request.getDocumentId() != null) {
            // Use existing document
            document = documentRepository.findById(request.getDocumentId())
                    .orElseThrow(() -> new RuntimeException("Document not found"));
        } else if (request.getFile() != null && !request.getFile().isEmpty()) {

            String fileName = request.getFile().getOriginalFilename();
            String folderPath = getFolderPathById(request.getFolderId());

            // Check if the file already exists in the repository
            if (documentRepository.existsByFileNameAndFilePathAndCreatedBy(fileName, folderPath, getLoggedInUserEmail())) {
                log.warn("File with name '{}' already exists in folder '{}'. Skipping upload.", fileName, folderPath);
                throw new DuplicateDocumentException("Document with the same name already exists in the specified folder.");
            }
            // Upload new document
            document = new DocumentEntity();
            String fileNames = request.getFile().getOriginalFilename();
            String filePath = saveFile(request.getFile(),request.getFolderId());
            document.setFileName(fileName);
            document.setFilePath(filePath);
            document.setCreatedBy(getLoggedInUserEmail());
            document.setCreatedDate(new Date());
            documentRepository.save(document);

            auditLogService.logAction("New document uploaded", "Document", document.getId(), document.getCreatedBy());
        } else {
            throw new IllegalArgumentException("Either documentId or file must be provided");
        }

        AutomationWorkflowTemplate template = workflowTemplateRepository.findById(request.getWorkflowTemplateId())
                .orElseThrow(() -> new RuntimeException("Workflow template not found"));

        User initiator = userRepository.findById(Math.toIntExact(request.getInitiatorUserId()))
                .orElseThrow(() -> new RuntimeException("Initiator not found"));
        document.setInitiator(initiator);
        document.setWorkflowTemplate(template);

        String loggedInUserEmail = getLoggedInUserEmail();
        template.setAssignedBy(loggedInUserEmail);

        documentRepository.save(document);
        workflowTemplateRepository.save(template);

        auditLogService.logAction("Workflow assigned to document", "Document", document.getId(), loggedInUserEmail);

        String documentUrl = generateDocumentUrl(document);

        notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                "You have initiated the workflow for approval of document '" + document.getFileName() + "'. You can view the document here: " + documentUrl);


        processWorkflow(document, template);


        for (User user : template.getUsers()) {

            String userStatus = "Pending";
            statusBuilder.append(userStatus);

            AutomationUserAssignWorkflow assignment = new AutomationUserAssignWorkflow();
            assignment.setUser(user);
            assignment.setWorkflowName(template.getRuleName());
            assignment.setDocumentId(document.getId());
            assignment.setInitiatedBy(document.getInitiator().getFullName());
            assignment.setRequestDate(LocalDateTime.now());
            assignment.setStatus(userStatus);
            automationUserAssignWorkflowRepository.save(assignment);
        }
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
                    processApprovalWorkflowForSerial(document, userIds);
                } else {
                    processApprovalWorkflowForParallel(document, userIds);
                }
                break;
            case REVIEWER:
                saveReviewWorkflow(document, userIds);
                if (processType == WorkflowProcessType.SERIAL) {
                    processReviewWorkflowForSerial(document, userIds);
                } else {
                    processReviewWorkflowForParallel(document, userIds);
                }
                break;
            case ACKNOWLEDGER:
                saveAcknowledgeWorkflow(document, userIds);
                if (processType == WorkflowProcessType.SERIAL) {
                    processAcknowledgeWorkflowForSerial(document, userIds);
                } else {
                    processAcknowledgeWorkflowForParallel(document, userIds);
                }
                break;
            default:
                throw new IllegalArgumentException("Invalid workflow type");
        }
        auditLogService.logAction("Workflow processed", "Document", document.getId(), loggedInUserEmail);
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
    private void processApprovalWorkflowForSerial(DocumentEntity document, List<Long> userIds) {
        // Implement approval workflow logic
        // Notify the first approver
        if (!userIds.isEmpty()) {
            Long firstApproverId = userIds.get(0);
            document.setStatus("Pending for approval");
            String documentUrl = generateDocumentUrl(document);
            notificationService.sendNotificationToUsers(List.of(firstApproverId), document.getId(),
                    "Document '" + document.getFileName() + "' is pending for your approval. You can view the document here: " + documentUrl);
        }
    }

    private void processApprovalWorkflowForParallel(DocumentEntity document, List<Long> userIds) {
        document.setStatus("Pending for approval");
        String documentUrl = generateDocumentUrl(document);
        notificationService.sendNotificationToUsers(userIds, document.getId(),
                "Document '" + document.getFileName() + "' is pending for your review. You can view the document here: " + documentUrl);
    }

    private void processReviewWorkflowForSerial(DocumentEntity document, List<Long> userIds) {
        if (!userIds.isEmpty()) {
            Long firstApproverId = userIds.get(0);
            document.setStatus("Pending for reviewer");
            String documentUrl = generateDocumentUrl(document);
            notificationService.sendNotificationToUsers(List.of(firstApproverId), document.getId(),
                    "Document '" + document.getFileName() + "' is pending for your approval. You can view the document here: " + documentUrl);
        }
    }

    private void processReviewWorkflowForParallel(DocumentEntity document, List<Long> userIds) {
        document.setStatus("Pending for reviewer");
        String documentUrl = generateDocumentUrl(document);
        notificationService.sendNotificationToUsers(userIds, document.getId(),
                "Document '" + document.getFileName() + "' is pending for your review. You can view the document here: " + documentUrl);
    }

    private void processAcknowledgeWorkflowForSerial(DocumentEntity document, List<Long> userIds) {
        if (!userIds.isEmpty()) {
            Long firstApproverId = userIds.get(0);
            document.setStatus("Pending for acknowledger");
            String documentUrl = generateDocumentUrl(document);
            notificationService.sendNotificationToUsers(List.of(firstApproverId), document.getId(),
                    "Document '" + document.getFileName() + "' is pending for your approval. You can view the document here: " + documentUrl);
        }
    }


    private void processAcknowledgeWorkflowForParallel(DocumentEntity document, List<Long> userIds) {
        document.setStatus("Pending for acknowledger");
        String documentUrl = generateDocumentUrl(document);
        notificationService.sendNotificationToUsers(userIds, document.getId(),
                "Document '" + document.getFileName() + "' is pending for your review. You can view the document here: " + documentUrl);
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
        automationUserAssignWorkflowRepository.save(assignment);
        switch (workflowType) {
            case APPROVAL:
                handleApproval(document, request.getUserId(), request.getAction(), processType);
                break;
            case REVIEWER:
                handleReview(document,  request.getUserId(), request.getAction(), processType);
                break;
            case ACKNOWLEDGER:
                handleAcknowledgment(document,  request.getUserId(), request.getAction(), processType);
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
                        .allMatch(r -> "Approved".equalsIgnoreCase(r.getReviewStatus()))) {
                    document.setStatus("Reviewed");
                } else {
                    document.setStatus("Rejected");
                }
                break;
            case ACKNOWLEDGER:
                if (acknowledgerRepository.findByDocument(document).stream()
                        .allMatch(a -> "Approved".equalsIgnoreCase(a.getAcknowledgeStatus()))) {
                    document.setStatus("Acknowledged");
                } else {
                    document.setStatus("Rejected");
                }
                break;
        }
    }


    private void handleApproval(DocumentEntity document, Long userId, String action, WorkflowProcessType processType) {
        if (processType == WorkflowProcessType.SERIAL) {
            handleSerialApproval(document, userId, action);
        } else {
            handleParallelApproval(document, userId, action);
        }
    }

    private void handleSerialApproval(DocumentEntity document, Long userId, String action) {
        AutomationApproval approval = approvalRepository.getByDocumentAndApprover(document, userRepository.findById(Math.toIntExact(userId)).orElseThrow(() -> new RuntimeException("User not found")));
        approval.setApprovalStatus(action);
        approvalRepository.save(approval);

        if ("rejected".equalsIgnoreCase(action)) {
            document.setStatus("Rejected");
        } else if ("approved".equalsIgnoreCase(action)) {
            List<AutomationApproval> approvals = approvalRepository.findByDocument(document);
            boolean allApproved = approvals.stream().allMatch(a -> "approved".equalsIgnoreCase(a.getApprovalStatus()));
            if (allApproved) {
                document.setStatus("Approved");
            } else {
                // Move to the next approver
                Long nextApproverId = getNextApproverId(approvals, userId);
                if (nextApproverId != null) {
                    String documentUrl = generateDocumentUrl(document);
                    notificationService.sendNotificationToUsers(List.of(nextApproverId), document.getId(),
                            "Document '" + document.getFileName() + "' is pending for your approval. You can view the document here: " + documentUrl);
                }
            }
        }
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

    private void handleParallelApproval(DocumentEntity document, Long userId, String action) {
        AutomationApproval approval = approvalRepository.getByDocumentAndApprover(document, userRepository.findById(Math.toIntExact(userId)).orElseThrow(() -> new RuntimeException("User not found")));
        approval.setApprovalStatus(action);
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

    private void handleReview(DocumentEntity document, Long userId, String action, WorkflowProcessType processType) {
        if (processType == WorkflowProcessType.SERIAL) {
            handleSerialReview(document, userId, action);
        } else {
            handleParallelReview(document, userId, action);
        }
    }

    private void handleSerialReview(DocumentEntity document, Long userId, String action) {
        AutomationReviewer reviewer = reviewerRepository.getByDocumentAndReviewer(document, userRepository.findById(Math.toIntExact(userId)).orElseThrow(() -> new RuntimeException("User not found")));
        reviewer.setReviewStatus(action);
        reviewerRepository.save(reviewer);

        if ("rejected".equalsIgnoreCase(action)) {
            document.setStatus("Rejected");
        } else if ("approved".equalsIgnoreCase(action)) {
            List<AutomationReviewer> reviewers = reviewerRepository.findByDocument(document);
            boolean allApproved = reviewers.stream().allMatch(r -> "approved".equalsIgnoreCase(r.getReviewStatus()));
            if (allApproved) {
                document.setStatus("Reviewed");
            } else {
                Long nextReviewerId = getNextReviewerId(reviewers, userId);
                if (nextReviewerId != null) {
                    String documentUrl = generateDocumentUrl(document);
                    notificationService.sendNotificationToUsers(List.of(nextReviewerId), document.getId(),
                            "Document '" + document.getFileName() + "' is pending for your review. You can view the document here: " + documentUrl);
                }
            }
        }
        documentRepository.save(document);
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

    private void handleParallelReview(DocumentEntity document, Long userId, String action) {
        AutomationReviewer reviewer = reviewerRepository.getByDocumentAndReviewer(document, userRepository.findById(Math.toIntExact(userId)).orElseThrow(() -> new RuntimeException("User not found")));
        reviewer.setReviewStatus(action);
        reviewerRepository.save(reviewer);

        List<AutomationReviewer> reviewers = reviewerRepository.findByDocument(document);
        long approvedCount = reviewers.stream().filter(r -> "approved".equalsIgnoreCase(r.getReviewStatus())).count();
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

    private void handleAcknowledgment(DocumentEntity document, Long userId, String action, WorkflowProcessType processType) {
        if (processType == WorkflowProcessType.SERIAL) {
            handleSerialAcknowledgment(document, userId, action);
        } else {
            handleParallelAcknowledgment(document, userId, action);
        }
    }

    private void handleSerialAcknowledgment(DocumentEntity document, Long userId, String action) {
        AutomationAcknowledge acknowledge = acknowledgerRepository.getByDocumentAndAcknowledger(document, userRepository.findById(Math.toIntExact(userId)).orElseThrow(() -> new RuntimeException("User not found")));
        acknowledge.setAcknowledgeStatus(action);
        acknowledgerRepository.save(acknowledge);

        if ("rejected".equalsIgnoreCase(action)) {
            document.setStatus("Rejected");
        } else if ("approved".equalsIgnoreCase(action)) {
            List<AutomationAcknowledge> acknowledgers = acknowledgerRepository.findByDocument(document);
            boolean allApproved = acknowledgers.stream().allMatch(a -> "approved".equalsIgnoreCase(a.getAcknowledgeStatus()));
            if (allApproved) {
                document.setStatus("Acknowledged");
            } else {
                Long nextAcknowledgerId = getNextAcknowledgerId(acknowledgers, userId);
                if (nextAcknowledgerId != null) {
                    String documentUrl = generateDocumentUrl(document);
                    notificationService.sendNotificationToUsers(List.of(nextAcknowledgerId), document.getId(),
                            "Document '" + document.getFileName() + "' is pending for your acknowledgment. You can view the document here: " + documentUrl);
                }
            }
        }
        documentRepository.save(document);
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

    private void handleParallelAcknowledgment(DocumentEntity document, Long userId, String action) {
        AutomationAcknowledge acknowledge = acknowledgerRepository.getByDocumentAndAcknowledger(document, userRepository.findById(Math.toIntExact(userId)).orElseThrow(() -> new RuntimeException("User not found")));
        acknowledge.setAcknowledgeStatus(action);
        acknowledgerRepository.save(acknowledge);

        List<AutomationAcknowledge> acknowledgers = acknowledgerRepository.findByDocument(document);
        long approvedCount = acknowledgers.stream().filter(a -> "approved".equalsIgnoreCase(a.getAcknowledgeStatus())).count();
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


    public List<AutomationWorkflowTemplate> getAllWorkflowTemplates() {
        // Directly return the list of templates without validating the enum values
        return workflowTemplateRepository.findAllTemplates();
    }

    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName(); // Assuming the username is the email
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
        AutomationWorkflowTemplate template = workflowTemplateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));

        workflowTemplateRepository.delete(template);
        auditLogService.logAction("Workflow template deleted", "Template", templateId, getLoggedInUserEmail());
        return new AutomationWorkflowResponse("Workflow template deleted successfully", "Deleted");
    }

    public AutomationWorkflowTemplate getWorkflowTemplateById(Long workflowTemplateId) {
        return workflowTemplateRepository.findById(workflowTemplateId)
                .orElseThrow(() -> new RuntimeException("Workflow template not found"));
    }

    public List<UserAssignAutomationDto> getUserAssignments(Long userId) {
        List<AutomationUserAssignWorkflow> assignments = automationUserAssignWorkflowRepository.findByUserId(userId);

        return assignments.stream().map(assignment -> {
            DocumentGetDto document = documentFileService.getDocumentById(assignment.getDocumentId());
            return new UserAssignAutomationDto(
                    assignment.getId(),
                    assignment.getWorkflowName(),
                    assignment.getDocumentId(),
                    document.getFileName(), // Fetch the document name
                    assignment.getInitiatedBy(),
                    assignment.getStatus()
            );
        }).collect(Collectors.toList());
    }

}