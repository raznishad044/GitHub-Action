package com.mct.dms.services;

import com.mct.dms.entities.*;
import com.mct.dms.enumerator.WorkflowType;
import com.mct.dms.repositories.*;
import com.mct.dms.requestDto.UnifiedStatusUpdateRequest;
import com.mct.dms.requestDto.UnifiedWorkflowRequest;
import com.mct.dms.responseDto.ManualWorkflowResponse;
import com.mct.dms.util.urlutils.UrlUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UnifiedWorkflowService {


    private static final Logger log = LoggerFactory.getLogger(UnifiedWorkflowService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private AcknowledgeRepository acknowledgerRepository;

    @Autowired
    private ReviewerRepository reviewerRepository;

    @Autowired
    private ApprovalRepository approvalRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private BaseWorkflowRepository baseWorkflowRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private ManualWorkflowStatusRepository manualWorkflowStatusRepository;

    // Inject HttpServletRequest for accessing the current request
    @Autowired
    private HttpServletRequest request;

    // Use the utility method to get frontend base URL dynamically
    private String getFrontendBaseUrl() {
        return UrlUtils.getFrontendBaseUrl(request);
    }

    private String generateDocumentUrl(DocumentEntity document) {
        return getFrontendBaseUrl() + "/approval_request/" + document.getId();
    }

    private String generateDocumentUrlForView(DocumentEntity document) {
        return getFrontendBaseUrl() + "/view_req_notification/" + document.getId();
    }

    private String generateDocumentUrlForAcknowledge(DocumentEntity document) {
        return getFrontendBaseUrl() + "/acknowledge_request/" + document.getId();
    }

    private String generateDocumentUrlForReview(DocumentEntity document) {
        return getFrontendBaseUrl() + "/review_request/" + document.getId();
    }

//    @Value("${app.base-url-frontend}")
//    private String baseUrlFrontend;
//
//    private String generateDocumentUrl(DocumentEntity document) {
//        return baseUrlFrontend + "/approval_request/" + document.getId();
//    }
//
//    private String generateDocumentUrlForView(DocumentEntity document) {
//        return baseUrlFrontend + "/view_req_notification/" + document.getId();
//    }
//
//    private String generateDocumentUrlForAcknowledge(DocumentEntity document) {
//        return baseUrlFrontend + "/acknowledge_request/" + document.getId();
//    }
//
//    private String generateDocumentUrlForReview(DocumentEntity document) {
//        return baseUrlFrontend + "/review_request/" + document.getId();
//    }

    public ManualWorkflowResponse processWorkflow(UnifiedWorkflowRequest request) {
        log.info("Starting processWorkflow for documentId: {}", request.getDocumentId());

        if (request.getWorkflowType() == null) {
            log.error("WorkflowType is null for documentId: {}", request.getDocumentId());
            throw new IllegalArgumentException("WorkflowType must not be null");
        }

        List<ManualWorkflowStatus> existingWorkflowStatuses = manualWorkflowStatusRepository
                .findByDocumentIdAndWorkflowType(request.getDocumentId(), request.getWorkflowType().name());

        for (ManualWorkflowStatus workflowStatus : existingWorkflowStatuses) {
            if ("Pending".equalsIgnoreCase(workflowStatus.getStatus())) {
                log.warn("Workflow is already pending for documentId: {}", request.getDocumentId());
                throw new RuntimeException("Workflow is already pending for this document.");
            }
        }

        BaseWorkflow baseWorkflow = new BaseWorkflow();
        baseWorkflow.setDocumentId(request.getDocumentId());
        baseWorkflow.setInitiatorId(request.getInitiatorId());
        baseWorkflow.setComments(request.getComments());
        baseWorkflow.setWorkflowType(request.getWorkflowType().name());
        baseWorkflow.setProcessType(request.getProcessType());
        baseWorkflow.setStatus("Initiated");
        String loggedInUserEmail = getLoggedInUserEmail();
        baseWorkflow.setInitiatedBy(loggedInUserEmail);

        log.info("Creating BaseWorkflow for documentId: {}", request.getDocumentId());

        String tableName;
        switch (request.getWorkflowType()) {
            case ACKNOWLEDGER:
                tableName = "acknowledge";
                break;
            case REVIEWER:
                tableName = "review";
                break;
            case APPROVAL:
                tableName = "approval";
                break;
            default:
                throw new IllegalArgumentException("Invalid workflow type");
        }
        baseWorkflow.setTableName(tableName);

        try {
            baseWorkflowRepository.save(baseWorkflow);
            log.info("BaseWorkflow saved successfully with ID: {}", baseWorkflow.getId());
        } catch (Exception e) {
            log.error("Error saving BaseWorkflow: {}", e.getMessage(), e);
            throw new RuntimeException("Error saving BaseWorkflow", e);
        }

        auditLogService.logAction("Workflow initiated", "Document", request.getDocumentId(), loggedInUserEmail);

        DocumentEntity document = documentRepository.findById(request.getDocumentId())
                .orElseThrow(() -> new RuntimeException("Document not found"));
        document.setWorkflowId(baseWorkflow);
        document.setStatus("Pending");
        documentRepository.save(document);

        ManualWorkflowStatus manualWorkflowStatus = new ManualWorkflowStatus();
        manualWorkflowStatus.setWorkflowType(request.getWorkflowType().name());
        manualWorkflowStatus.setDocumentId(request.getDocumentId());
        manualWorkflowStatus.setDocumentName(document.getFileName());
        manualWorkflowStatus.setInitiatedBy(loggedInUserEmail);
        manualWorkflowStatus.setStatus("Pending");
        manualWorkflowStatus.setCreatedDate(LocalDateTime.now());
        manualWorkflowStatusRepository.save(manualWorkflowStatus);

        log.info("ManualWorkflowStatus created for documentId: {}", request.getDocumentId());

        switch (request.getWorkflowType()) {
            case ACKNOWLEDGER:
                if ("SERIAL".equalsIgnoreCase(request.getProcessType())) {
                    log.info("Initiating serial acknowledgment process for documentId: {}", request.getDocumentId());
                    processAcknowledgerSerial(request.getInitiatorId(), request.getDocumentId(), request.getUserIds(), request.getComments());
                } else {
                    log.info("Initiating parallel acknowledgment process for documentId: {}", request.getDocumentId());
                    processAcknowledgerParallel(request.getInitiatorId(), request.getDocumentId(), request.getUserIds(), request.getComments());
                }
                break;
            case REVIEWER:
                if ("SERIAL".equalsIgnoreCase(request.getProcessType())) {
                    log.info("Initiating serial review process for documentId: {}", request.getDocumentId());
                    processReviewerSerial(request.getInitiatorId(), request.getDocumentId(), request.getUserIds(), request.getComments());
                } else {
                    log.info("Initiating parallel review process for documentId: {}", request.getDocumentId());
                    processReviewerParallel(request.getInitiatorId(), request.getDocumentId(), request.getUserIds(), request.getComments());
                }
                break;
            case APPROVAL:
                if ("SERIAL".equalsIgnoreCase(request.getProcessType())) {
                    log.info("Initiating serial approval process for documentId: {}", request.getDocumentId());
                    processApprovalSerial(request.getInitiatorId(), request.getDocumentId(), request.getUserIds(), request.getComments());
                } else {
                    log.info("Initiating parallel approval process for documentId: {}", request.getDocumentId());
                    processApprovalParallel(request.getInitiatorId(), request.getDocumentId(), request.getUserIds(), request.getComments());
                }
                break;
            default:
                log.error("Invalid workflow type: {}", request.getWorkflowType());
                throw new IllegalArgumentException("Invalid workflow type");
        }
        log.info("Workflow process completed for documentId: {}", request.getDocumentId());
        return null;
    }

    private void processAcknowledgerSerial(Long initiatorId, Long documentId, List<Long> userIds, String comments) {
        User initiator = userRepository.findById(Math.toIntExact(initiatorId))
                .orElseThrow(() -> new RuntimeException("Initiator not found"));

        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        document.setInitiator(initiator);
        document.setStatus("Pending for acknowledgment");

        String documentUrl = generateDocumentUrlForAcknowledge(document);
        String documentUrls = generateDocumentUrlForView(document);

        for (Long userId : userIds) {
            User user = userRepository.findById(Math.toIntExact(userId))
                    .orElseThrow(() -> new RuntimeException("Acknowledger not found"));

            Acknowledge acknowledge = new Acknowledge();
            acknowledge.setDocument(document);
            acknowledge.setAcknowledger(user);
            acknowledge.setAcknowledgeStatus("Pending");
            acknowledge.setComments(comments);
            acknowledgerRepository.save(acknowledge);
        }

        Long firstUserId = userIds.get(0);
        notificationService.sendNotificationToUsers(List.of(firstUserId), documentId,
                "In manual workflow, you have been assigned to acknowledge the document: " + document.getFileName() + ". View it here: " + documentUrl);

        notificationService.sendNotificationToUsers(List.of(initiatorId), documentId,
                "In manual workflow, acknowledgment process initiated for document: " + document.getFileName() + ". View it here: " + documentUrls);

        documentRepository.save(document);
        auditLogService.logAction("Acknowledger serial process initiated", "Document", documentId, getLoggedInUserEmail());
    }

    private void processAcknowledgerParallel(Long initiatorId, Long documentId, List<Long> userIds, String comments) {
        User initiator = userRepository.findById(Math.toIntExact(initiatorId))
                .orElseThrow(() -> new RuntimeException("Initiator not found"));

        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        document.setInitiator(initiator);
        document.setStatus("Pending acknowledgment");

        String documentUrl = generateDocumentUrlForAcknowledge(document);
        String documentUrls = generateDocumentUrlForView(document);

        for (Long acknowledgerId : userIds) {
            User acknowledger = userRepository.findById(Math.toIntExact(acknowledgerId))
                    .orElseThrow(() -> new RuntimeException("Acknowledger not found"));

            Acknowledge acknowledge = new Acknowledge();
            acknowledge.setAcknowledger(acknowledger);
            acknowledge.setDocument(document);
            acknowledge.setComments(comments);
            acknowledge.setAcknowledgeStatus("Pending");
            acknowledgerRepository.save(acknowledge);

            String notificationMessage = "In manual workflow, Document '" + document.getFileName() + "' is pending for your acknowledgment. View it here: " + documentUrl;
            notificationService.sendNotificationToUsers(List.of(acknowledger.getId()), documentId, notificationMessage);
        }

        String initiationMessage = "In manual workflow, You have successfully initiated an acknowledgment process for document. " + document.getFileName() + ". To preview document click here: " + documentUrls;
        notificationService.sendNotificationToUsers(List.of(initiatorId), documentId, initiationMessage);
        documentRepository.save(document);
        auditLogService.logAction("Acknowledger parallel process initiated", "Document", documentId, getLoggedInUserEmail());
    }

    private void processReviewerSerial(Long initiatorId, Long documentId, List<Long> userIds, String comments) {
        User initiator = userRepository.findById(Math.toIntExact(initiatorId))
                .orElseThrow(() -> new RuntimeException("Initiator not found"));

        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        document.setInitiator(initiator);
        document.setStatus("Pending for review");
        String documentUrl = generateDocumentUrlForReview(document);
        String documentUrls = generateDocumentUrlForView(document);

        for (Long reviewerId : userIds) {
            User reviewer = userRepository.findById(Math.toIntExact(reviewerId))
                    .orElseThrow(() -> new RuntimeException("Reviewer not found"));

            Review review = new Review();
            review.setReviewer(reviewer);
            review.setDocument(document);
            review.setComments(comments);
            review.setReviewStatus("Pending");
            reviewerRepository.save(review);
        }

        Long firstReviewerId = userIds.get(0);
        notificationService.sendNotificationToUsers(List.of(firstReviewerId), documentId,
                "In manual workflow, Document '" + document.getFileName() + "' is pending for your review. View it here: " + documentUrl);

        notificationService.sendNotificationToUsers(List.of(initiatorId), documentId,
                "In manual workflow, Review process initiated for document: " + document.getFileName() + ". View it here: " + documentUrls);

        documentRepository.save(document);
        auditLogService.logAction("Reviewer serial process initiated", "Document", documentId, getLoggedInUserEmail());
    }

    private void processReviewerParallel(Long initiatorId, Long documentId, List<Long> userIds, String comments) {
        User initiator = userRepository.findById(Math.toIntExact(initiatorId))
                .orElseThrow(() -> new RuntimeException("Initiator not found"));

        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        document.setInitiator(initiator);
        document.setStatus("Pending for review");
        String documentUrl = generateDocumentUrlForReview(document);
        String documentUrls = generateDocumentUrlForView(document);

        for (Long reviewerId : userIds) {
            User reviewer = userRepository.findById(Math.toIntExact(reviewerId))
                    .orElseThrow(() -> new RuntimeException("Reviewer not found"));

            Review review = new Review();
            review.setReviewer(reviewer);
            review.setDocument(document);
            review.setReviewStatus("Pending");
            review.setComments(comments);
            reviewerRepository.save(review);

            String notificationMessage = "In manual workflow, Document '" + document.getFileName() + "' is pending for your review. View it here: " + documentUrl;
            notificationService.sendNotificationToUsers(List.of(reviewer.getId()), documentId, notificationMessage);
            auditLogService.logAction("Reviewer parallel process initiated", "Document", documentId, getLoggedInUserEmail());
        }

        String initiationMessage = "In manual workflow, You have successfully initiated a review process for document: " + document.getFileName() + ". View it here: " + documentUrls;
        notificationService.sendNotificationToUsers(List.of(initiatorId), documentId, initiationMessage);
        documentRepository.save(document);
    }

    private void processApprovalSerial(Long initiatorId, Long documentId, List<Long> userIds, String comments) {
        User initiator = userRepository.findById(Math.toIntExact(initiatorId))
                .orElseThrow(() -> new RuntimeException("Initiator not found"));

        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        document.setInitiator(initiator);
        document.setStatus("Pending for approval");
        String documentUrl = generateDocumentUrl(document);
        String documentUrls = generateDocumentUrlForView(document);

        for (Long approverId : userIds) {
            User approver = userRepository.findById(Math.toIntExact(approverId))
                    .orElseThrow(() -> new RuntimeException("Approver not found"));

            Approval approval = new Approval();
            approval.setApprover(approver);
            approval.setDocument(document);
            approval.setApprovalStatus("Pending");
            approval.setComments(comments);
            approvalRepository.save(approval);
        }

        Long firstApproverId = userIds.get(0);
        notificationService.sendNotificationToUsers(List.of(firstApproverId), documentId,
                "In manual workflow, Document '" + document.getFileName() + "' is pending for your approval. View it here: " + documentUrl);

        notificationService.sendNotificationToUsers(List.of(initiatorId), documentId,
                "In manual workflow, Approval process initiated for document: " + document.getFileName() + ". View it here: " + documentUrls);

        documentRepository.save(document);
        auditLogService.logAction("Approval serial process initiated", "Document", documentId, getLoggedInUserEmail());
    }

    private void processApprovalParallel(Long initiatorId, Long documentId, List<Long> userIds, String comments) {
        User initiator = userRepository.findById(Math.toIntExact(initiatorId))
                .orElseThrow(() -> new RuntimeException("Initiator not found"));

        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        document.setInitiator(initiator);
        document.setStatus("Pending for approval");
        String documentUrl = generateDocumentUrl(document);
        String documentUrls = generateDocumentUrlForView(document);

        for (Long approverId : userIds) {
            User approver = userRepository.findById(Math.toIntExact(approverId))
                    .orElseThrow(() -> new RuntimeException("Approver not found"));

            Approval approval = new Approval();
            approval.setApprover(approver);
            approval.setDocument(document);
            approval.setApprovalStatus("Pending");
            approval.setComments(comments);
            approvalRepository.save(approval);

            String notificationMessage = "In manual workflow, Document '" + document.getFileName() + "' is pending for your approval. View it here: " + documentUrl;
            notificationService.sendNotificationToUsers(List.of(approver.getId()), documentId, notificationMessage);
        }

        String initiationMessage = "In manual workflow, You have successfully initiated an approval process for document: " + document.getFileName() + ". View it here: " + documentUrls;
        notificationService.sendNotificationToUsers(List.of(initiatorId), documentId, initiationMessage);
        documentRepository.save(document);
        auditLogService.logAction("Reviewer parallel process initiated", "Document", documentId, getLoggedInUserEmail());
    }

    public ManualWorkflowResponse processStatusUpdate(UnifiedStatusUpdateRequest request) {
        DocumentEntity document = documentRepository.findById(request.getDocumentId())
                .orElseThrow(() -> new RuntimeException("Document not found"));

        User user = userRepository.findById(Math.toIntExact(request.getUserId()))
                .orElseThrow(() -> new RuntimeException("User not found"));

        WorkflowType workflowType;
        String correctedStatus = request.getStatus().toLowerCase();

        switch (correctedStatus) {
            case "acknowledged":
                workflowType = WorkflowType.ACKNOWLEDGER;
                correctedStatus = "acknowledged";
                break;
            case "reviewed":
                correctedStatus = "reviewed";
                workflowType = WorkflowType.REVIEWER;
                break;
            case "approved":
                workflowType = WorkflowType.APPROVAL;
                correctedStatus = "approved";
                break;
            case "rejected_review":
                workflowType = WorkflowType.REVIEWER;
                correctedStatus = "rejected";
                break;
            case "rejected_acknowledge":
                workflowType = WorkflowType.ACKNOWLEDGER;
                correctedStatus = "rejected";
                break;
            case "rejected_approval":
                workflowType = WorkflowType.APPROVAL;
                correctedStatus = "rejected";
                break;
            default:
                throw new IllegalArgumentException("Invalid status provided: " + request.getStatus());
        }

        List<BaseWorkflow> baseWorkflows = baseWorkflowRepository
                .findByDocumentIdAndWorkflowType(request.getDocumentId(), workflowType.name());

        if (baseWorkflows.isEmpty()) {
            throw new RuntimeException("Base workflow record not found for given document and workflow type");
        }

        BaseWorkflow baseWorkflow = baseWorkflows.get(0);

        boolean isSerial = "SERIAL".equalsIgnoreCase(baseWorkflow.getProcessType());
        String loggedInUserEmail = getLoggedInUserEmail();

        switch (workflowType) {
            case ACKNOWLEDGER:
                if (isSerial) {
                    processAcknowledgerSerialStatus(request.getDocumentId(), request.getUserId(), correctedStatus, request.getStatusComments());
                } else {
                    processAcknowledgerParallelStatus(request.getDocumentId(), request.getUserId(), correctedStatus, request.getStatusComments());
                }
                break;
            case REVIEWER:
                if (isSerial) {
                    processReviewerSerialStatus(request.getDocumentId(), request.getUserId(), correctedStatus, request.getStatusComments());
                } else {
                    processReviewerParallelStatus(request.getDocumentId(), request.getUserId(), correctedStatus, request.getStatusComments());
                }
                break;
            case APPROVAL:
                if (isSerial) {
                    processApprovalSerialStatus(request.getDocumentId(), request.getUserId(), correctedStatus, request.getStatusComments());
                } else {
                    processApprovalParallelStatus(request.getDocumentId(), request.getUserId(), correctedStatus, request.getStatusComments());
                }
                break;
            default:
                throw new IllegalArgumentException("Invalid workflow type");
        }

        updateManualWorkflowStatus(request.getDocumentId(), workflowType);

        auditLogService.logAction("Status updated", "Document", request.getDocumentId(), loggedInUserEmail);

        return new ManualWorkflowResponse(true, "Status updated successfully", document.getStatus());
    }

    private void updateManualWorkflowStatus(Long documentId, WorkflowType workflowType) {
        List<ManualWorkflowStatus> manualWorkflowStatuses = manualWorkflowStatusRepository.findByDocumentIdAndWorkflowType(documentId, workflowType.name());

        if (manualWorkflowStatuses.isEmpty()) {
            throw new RuntimeException("ManualWorkflowStatus not found");
        }

        for (ManualWorkflowStatus manualWorkflowStatus : manualWorkflowStatuses) {
            boolean allCompleted = false;
            boolean anyRejected = false;
            boolean anyApproved = false;

            switch (workflowType) {
                case ACKNOWLEDGER:
                    List<Acknowledge> acknowledgments = acknowledgerRepository.findByDocumentId(documentId);
                    allCompleted = acknowledgments.stream().allMatch(a -> "Acknowledged".equalsIgnoreCase(a.getAcknowledgeStatus()));
                    anyRejected = acknowledgments.stream().anyMatch(a -> "Rejected".equalsIgnoreCase(a.getAcknowledgeStatus()));
                    anyApproved = acknowledgments.stream().anyMatch(a -> "Acknowledged".equalsIgnoreCase(a.getAcknowledgeStatus()));
                    break;
                case REVIEWER:
                    List<Review> reviews = reviewerRepository.findByDocumentId(documentId);
                    allCompleted = reviews.stream().allMatch(r -> "Reviewed".equalsIgnoreCase(r.getReviewStatus()));
                    anyRejected = reviews.stream().anyMatch(r -> "Rejected".equalsIgnoreCase(r.getReviewStatus()));
                    anyApproved = reviews.stream().anyMatch(r -> "Reviewed".equalsIgnoreCase(r.getReviewStatus()));
                    break;
                case APPROVAL:
                    List<Approval> approvals = approvalRepository.findByDocumentId(documentId);
                    allCompleted = approvals.stream().allMatch(a -> "Approved".equalsIgnoreCase(a.getApprovalStatus()));
                    anyRejected = approvals.stream().anyMatch(a -> "Rejected".equalsIgnoreCase(a.getApprovalStatus()));
                    anyApproved = approvals.stream().anyMatch(a -> "Approved".equalsIgnoreCase(a.getApprovalStatus()));
                    break;
                default:
                    throw new IllegalArgumentException("Invalid workflow type");
            }

            if (anyRejected) {
                manualWorkflowStatus.setStatus("Rejected");
            } else if (allCompleted) {
                manualWorkflowStatus.setStatus("Completed");
            } else if (anyApproved) {
                manualWorkflowStatus.setStatus("In Progress");
            } else {
                manualWorkflowStatus.setStatus("Pending");
            }

            manualWorkflowStatusRepository.save(manualWorkflowStatus);
        }
    }

    public void processAcknowledgerSerialStatus(Long documentId, Long userId, String acknowledgmentStatus, String statusComments) {
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        User acknowledger = userRepository.findById(Math.toIntExact(userId))
                .orElseThrow(() -> new RuntimeException("Acknowledger not found"));

        List<Acknowledge> acknowledgments = acknowledgerRepository.findByDocumentIdAndAcknowledgerId(documentId, userId);

        if (acknowledgments.isEmpty()) {
            throw new RuntimeException("Acknowledge record not found");
        }

        String loggedInUserEmail = getLoggedInUserEmail();

        for (Acknowledge acknowledge : acknowledgments) {
            acknowledge.setAcknowledgeStatus(acknowledgmentStatus);
            acknowledge.setStatusComments(statusComments);
            acknowledge.setAcknowledgedBy(loggedInUserEmail);
            acknowledgerRepository.save(acknowledge);

            if ("Rejected".equalsIgnoreCase(acknowledge.getAcknowledgeStatus())) {
                document.setStatus("Rejected");
                document.setWorkflowId(null);
                documentRepository.save(document);

                List<Long> participantIds = acknowledgerRepository.findByDocumentId(documentId).stream()
                        .map(a -> a.getAcknowledger().getId())
                        .distinct()
                        .collect(Collectors.toList());

                notificationService.sendNotificationToUsers(participantIds, documentId,
                        "In manual workflow, Document '" + document.getFileName() + "' has been rejected.");
                notificationService.sendNotificationToUsers(List.of(document.getInitiator().getId()), documentId,
                        "In manual workflow, Document '" + document.getFileName() + "' has been rejected.");

                return;
            }

            if ("Acknowledged".equalsIgnoreCase(acknowledge.getAcknowledgeStatus())) {
                List<Acknowledge> existingAcknowledgments = acknowledgerRepository.findByDocumentId(documentId);

                List<Long> acknowledgerIds = existingAcknowledgments.stream()
                        .map(a -> a.getAcknowledger().getId())
                        .collect(Collectors.toList());

                int currentIndex = acknowledgerIds.indexOf(userId);

                if (currentIndex + 1 < acknowledgerIds.size()) {
                    Long nextAcknowledgerId = acknowledgerIds.get(currentIndex + 1);
                    User nextAcknowledger = userRepository.findById(Math.toIntExact(nextAcknowledgerId))
                            .orElseThrow(() -> new RuntimeException("Next acknowledger not found"));

                    String notificationMessage = "In manual workflow, Document '" + document.getFileName() + "' is pending for your acknowledgment.";
                    notificationService.sendNotificationToUsers(List.of(nextAcknowledger.getId()), documentId, notificationMessage);
                } else {
                    if (existingAcknowledgments.stream().allMatch(a -> "Acknowledged".equalsIgnoreCase(a.getAcknowledgeStatus()))) {
                        document.setStatus("Acknowledged");
                        document.setWorkflowId(null);
                        documentRepository.save(document);

                        List<Long> participantIds = acknowledgerIds.stream().distinct().collect(Collectors.toList());
                        notificationService.sendNotificationToUsers(participantIds, documentId,
                                "In manual workflow, Document '" + document.getFileName() + "' has been fully acknowledged.");
                        notificationService.sendNotificationToUsers(List.of(document.getInitiator().getId()), documentId,
                                "In manual workflow, Document '" + document.getFileName() + "' has been fully acknowledged.");
                    }
                }
            }
        }
    }

    public void processAcknowledgerParallelStatus(Long documentId, Long userId, String status, String statusComments) {
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        User acknowledger = userRepository.findById(Math.toIntExact(userId))
                .orElseThrow(() -> new RuntimeException("Acknowledger not found"));

        List<Acknowledge> acknowledgments = acknowledgerRepository.findByDocumentIdAndAcknowledgerId(documentId, userId);

        if (acknowledgments.isEmpty()) {
            throw new RuntimeException("Acknowledge record not found");
        }

        User initiator = document.getInitiator();
        String loggedInUserEmail = getLoggedInUserEmail();

        for (Acknowledge acknowledge : acknowledgments) {
            acknowledge.setAcknowledgeStatus(status);
            acknowledge.setAcknowledgedBy(loggedInUserEmail);
            acknowledge.setStatusComments(statusComments);
            acknowledgerRepository.save(acknowledge);

            if ("Rejected".equalsIgnoreCase(status)) {
                notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                        acknowledger.getFullName() + " has rejected the document: " + document.getFileName());
            } else if ("Acknowledged".equalsIgnoreCase(status)) {
                notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                        acknowledger.getFullName() + " has acknowledged the document: " + document.getFileName());
            }
        }

        boolean allRejected = acknowledgments.stream()
                .allMatch(ack -> "Rejected".equalsIgnoreCase(ack.getAcknowledgeStatus()));
        boolean allApproved = acknowledgments.stream()
                .allMatch(ack -> "Acknowledged".equalsIgnoreCase(ack.getAcknowledgeStatus()));
        boolean mixedStatus = acknowledgments.stream()
                .anyMatch(ack -> "Acknowledged".equalsIgnoreCase(ack.getAcknowledgeStatus()))
                && acknowledgments.stream().anyMatch(ack -> "Rejected".equalsIgnoreCase(ack.getAcknowledgeStatus()));

        if (allRejected) {
            document.setStatus("Rejected");
            document.setWorkflowId(null);
            documentRepository.save(document);

            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                    "In manual workflow, The document has been rejected by all acknowledgers: " + document.getFileName());
        } else if (allApproved) {
            document.setStatus("Acknowledged");
            document.setWorkflowId(null);
            documentRepository.save(document);

            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                    "In manual workflow, The document has been acknowledged by all acknowledgers: " + document.getFileName());

            List<Long> acknowledgerIds = acknowledgments.stream()
                    .map(ack -> ack.getAcknowledger().getId())
                    .toList();
            notificationService.sendNotificationToUsers(acknowledgerIds, document.getId(),
                    "In manual workflow, The document has been acknowledged by all acknowledgers: " + document.getFileName());
        } else if (mixedStatus) {
            document.setStatus("Clarified");
            document.setWorkflowId(null);
            documentRepository.save(document);

            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                    "In manual workflow, The document has mixed acknowledged and rejections, and its status is now clarified: " + document.getFileName());
        } else {
            document.setStatus("Pending acknowledgment");
            documentRepository.save(document);
        }
    }

    public void processReviewerSerialStatus(Long documentId, Long userId, String reviewStatus, String statusComments) {
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        User reviewer = userRepository.findById(Math.toIntExact(userId))
                .orElseThrow(() -> new RuntimeException("Reviewer not found"));

        List<Review> reviews = reviewerRepository.findByDocumentIdAndReviewerId(documentId, userId);

        if (reviews.isEmpty()) {
            throw new RuntimeException("Review record not found");
        }

        String loggedInUserEmail = getLoggedInUserEmail();

        for (Review review : reviews) {
            review.setReviewStatus(reviewStatus);
            review.setStatusComments(statusComments);
            review.setReviewedBy(loggedInUserEmail);
            reviewerRepository.save(review);

            if ("Rejected".equalsIgnoreCase(review.getReviewStatus())) {
                document.setStatus("Rejected");
                document.setWorkflowId(null);
                documentRepository.save(document);

                List<Long> allParticipantIds = reviewerRepository.findByDocumentId(documentId).stream()
                        .map(r -> r.getReviewer().getId())
                        .distinct()
                        .collect(Collectors.toList());
                notificationService.sendNotificationToUsers(allParticipantIds, documentId,
                        "In manual workflow, Document '" + document.getFileName() + "' has been rejected.");
                notificationService.sendNotificationToUsers(List.of(document.getInitiator().getId()), documentId,
                        "In manual workflow, Document '" + document.getFileName() + "' has been rejected.");

                return;
            }

            if ("Reviewed".equalsIgnoreCase(review.getReviewStatus())) {
                List<Review> existingReviews = reviewerRepository.findByDocumentId(documentId);

                List<Long> reviewerIds = existingReviews.stream()
                        .map(r -> r.getReviewer().getId())
                        .collect(Collectors.toList());

                int currentIndex = reviewerIds.indexOf(userId);

                if (currentIndex + 1 < reviewerIds.size()) {
                    Long nextReviewerId = reviewerIds.get(currentIndex + 1);
                    User nextReviewer = userRepository.findById(Math.toIntExact(nextReviewerId))
                            .orElseThrow(() -> new RuntimeException("Next reviewer not found"));

                    String notificationMessage = "In manual workflow, Document '" + document.getFileName() + "' is pending for your review.";
                    notificationService.sendNotificationToUsers(List.of(nextReviewer.getId()), documentId, notificationMessage);
                } else {
                    if (existingReviews.stream().allMatch(r -> "Reviewed".equalsIgnoreCase(r.getReviewStatus()))) {
                        document.setStatus("Reviewed");
                        document.setWorkflowId(null);
                        documentRepository.save(document);

                        List<Long> allParticipantIds = reviewerIds.stream().distinct().collect(Collectors.toList());
                        notificationService.sendNotificationToUsers(allParticipantIds, documentId,
                                "In manual workflow, Document '" + document.getFileName() + "' has been reviewed by all reviewers.");
                        notificationService.sendNotificationToUsers(List.of(document.getInitiator().getId()), documentId,
                                "In manual workflow, Document '" + document.getFileName() + "' has been fully reviewed.");
                    }
                }
            }
        }
    }

    public void processReviewerParallelStatus(Long documentId, Long reviewerId, String reviewStatus, String statusComments) {
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        User reviewer = userRepository.findById(Math.toIntExact(reviewerId))
                .orElseThrow(() -> new RuntimeException("Reviewer not found"));

        List<Review> reviews = reviewerRepository.findByDocumentIdAndReviewerId(documentId, reviewerId);

        if (reviews.isEmpty()) {
            throw new RuntimeException("Review record not found");
        }

        User initiator = document.getInitiator();
        String loggedInUserEmail = getLoggedInUserEmail();

        for (Review review : reviews) {
            review.setReviewStatus(reviewStatus);
            review.setStatusComments(statusComments);
            review.setReviewedBy(loggedInUserEmail);
            reviewerRepository.save(review);

            if ("Reviewed".equalsIgnoreCase(reviewStatus)) {
                notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                        reviewer.getFullName() + " has reviewed document: " + document.getFileName());
            } else if ("Rejected".equalsIgnoreCase(reviewStatus)) {
                notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                        reviewer.getFullName() + " has rejected the review for document: " + document.getFileName());
            }
        }

        boolean allRejected = reviews.stream().allMatch(r -> "Rejected".equals(r.getReviewStatus()));
        boolean allApproved = reviews.stream().allMatch(r -> "Reviewed".equals(r.getReviewStatus()));
        boolean mixedStatus = reviews.stream()
                .anyMatch(appr -> "Reviewed".equalsIgnoreCase(appr.getReviewStatus()))
                && reviews.stream().anyMatch(appr -> "Rejected".equalsIgnoreCase(appr.getReviewStatus()));

        if (allRejected) {
            document.setStatus("Rejected");
            document.setWorkflowId(null);
            documentRepository.save(document);
            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                    "In manual workflow, The document has been rejected by all reviewers: " + document.getFileName());
        } else if (allApproved) {
            document.setStatus("Reviewed");
            document.setWorkflowId(null);
            documentRepository.save(document);
            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                    "In manual workflow, The document has been reviewed by all reviewers: " + document.getFileName());
        } else if (mixedStatus) {
            document.setStatus("Clarified");
            document.setWorkflowId(null);
            documentRepository.save(document);

            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                    "In manual workflow, The document has mixed reviewed and rejections, and its status is now clarified: " + document.getFileName());
        } else {
            document.setStatus("Pending for approval");
            documentRepository.save(document);
        }
    }

    public void processApprovalSerialStatus(Long documentId, Long userId, String approvalStatus, String statusComments) {
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        User approver = userRepository.findById(Math.toIntExact(userId))
                .orElseThrow(() -> new RuntimeException("Approver not found"));

        List<Approval> approvals = approvalRepository.findByDocumentIdAndApproverId(documentId, userId);

        if (approvals.isEmpty()) {
            throw new RuntimeException("Approval record not found");
        }

        String loggedInUserEmail = getLoggedInUserEmail();

        for (Approval approval : approvals) {
            approval.setApprovalStatus(approvalStatus);
            approval.setStatusComments(statusComments);
            approval.setApprovedBy(loggedInUserEmail);
            approvalRepository.save(approval);

            if ("Rejected".equalsIgnoreCase(approval.getApprovalStatus())) {
                document.setStatus("Rejected");
                document.setWorkflowId(null);
                documentRepository.save(document);

                List<Long> allParticipantIds = approvalRepository.findByDocumentId(documentId).stream()
                        .map(a -> a.getApprover().getId())
                        .distinct()
                        .collect(Collectors.toList());
                notificationService.sendNotificationToUsers(allParticipantIds, documentId,
                        "In manual workflow, Document '" + document.getFileName() + "' has been rejected.");
                notificationService.sendNotificationToUsers(List.of(document.getInitiator().getId()), documentId,
                        "In manual workflow, Document '" + document.getFileName() + "' has been rejected.");

                return;
            }

            if ("Approved".equalsIgnoreCase(approval.getApprovalStatus())) {
                List<Approval> existingApprovals = approvalRepository.findByDocumentId(documentId);

                List<Long> approverIds = existingApprovals.stream()
                        .map(a -> a.getApprover().getId())
                        .collect(Collectors.toList());

                int currentIndex = approverIds.indexOf(userId);

                if (currentIndex + 1 < approverIds.size()) {
                    Long nextApproverId = approverIds.get(currentIndex + 1);
                    User nextApprover = userRepository.findById(Math.toIntExact(nextApproverId))
                            .orElseThrow(() -> new RuntimeException("Next approver not found"));

                    String notificationMessage = "In manual workflow, Document '" + document.getFileName() + "' is pending for your approval.";
                    notificationService.sendNotificationToUsers(List.of(nextApprover.getId()), documentId, notificationMessage);
                } else {
                    if (existingApprovals.stream().allMatch(a -> "Approved".equalsIgnoreCase(a.getApprovalStatus()))) {
                        document.setStatus("Approved");
                        document.setWorkflowId(null);
                        documentRepository.save(document);

                        List<Long> allParticipantIds = approverIds.stream().distinct().collect(Collectors.toList());
                        notificationService.sendNotificationToUsers(allParticipantIds, documentId,
                                "In manual workflow, Document '" + document.getFileName() + "' has been approved by all approvers.");
                        notificationService.sendNotificationToUsers(List.of(document.getInitiator().getId()), documentId,
                                "In manual workflow, Document '" + document.getFileName() + "' has been fully approved.");
                    }
                }
            }
        }
    }

    public void processApprovalParallelStatus(Long documentId, Long userId, String status, String statusComments) {
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        User approver = userRepository.findById(Math.toIntExact(userId))
                .orElseThrow(() -> new RuntimeException("Approver not found"));

        List<Approval> approvals = approvalRepository.findByDocumentIdAndApproverId(documentId, userId);

        if (approvals.isEmpty()) {
            throw new RuntimeException("Approval record not found");
        }

        User initiator = document.getInitiator();
        String loggedInUserEmail = getLoggedInUserEmail();

        for (Approval approval : approvals) {
            approval.setApprovalStatus(status);
            approval.setStatusComments(statusComments);
            approval.setApprovedBy(loggedInUserEmail);
            approvalRepository.save(approval);

            if ("Rejected".equalsIgnoreCase(status)) {
                notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                        approver.getFullName() + " has rejected the document: " + document.getFileName());
            } else if ("Approved".equalsIgnoreCase(status)) {
                notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                        approver.getFullName() + " has approved the document: " + document.getFileName());
            }
        }

        boolean allRejected = approvals.stream()
                .allMatch(appr -> "Rejected".equalsIgnoreCase(appr.getApprovalStatus()));
        boolean allApproved = approvals.stream()
                .allMatch(appr -> "Approved".equalsIgnoreCase(appr.getApprovalStatus()));
        boolean mixedStatus = approvals.stream()
                .anyMatch(appr -> "Approved".equalsIgnoreCase(appr.getApprovalStatus()))
                && approvals.stream().anyMatch(appr -> "Rejected".equalsIgnoreCase(appr.getApprovalStatus()));

        if (allRejected) {
            document.setStatus("Rejected");
            document.setWorkflowId(null);
            documentRepository.save(document);

            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                    "In manual workflow, The document has been rejected by all approvers: " + document.getFileName());
        } else if (allApproved) {
            document.setStatus("Approved");
            document.setWorkflowId(null);
            documentRepository.save(document);

            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                    "In manual workflow, The document has been approved by all approvers: " + document.getFileName());

            List<Long> approverIds = approvals.stream()
                    .map(appr -> appr.getApprover().getId())
                    .toList();
            notificationService.sendNotificationToUsers(approverIds, document.getId(),
                    "In manual workflow, The document has been approved by all approvers: " + document.getFileName());
        } else if (mixedStatus) {
            document.setStatus("Clarified");
            document.setWorkflowId(null);
            documentRepository.save(document);

            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
                    "In manual workflow, The document has mixed approvals and rejections, and its status is now clarified: " + document.getFileName());
        } else {
            document.setStatus("Pending for approval");
            documentRepository.save(document);
        }
    }

    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName = authentication.getName();

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getEmail)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
    }

    public List<ManualWorkflowStatus> getWorkflowsByInitiator(String initiatedBy) {
        return manualWorkflowStatusRepository.findByInitiatedBy(initiatedBy);
    }
}


//    private static final Logger log = LoggerFactory.getLogger(UnifiedWorkflowService.class);
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Autowired
//    private DocumentRepository documentRepository;
//
//    @Autowired
//    private AcknowledgeRepository acknowledgerRepository;
//
//    @Autowired
//    private ReviewerRepository reviewerRepository;
//
//    @Autowired
//    private ApprovalRepository approvalRepository;
//
//    @Autowired
//    private NotificationService notificationService;
//
//    @Autowired
//    private BaseWorkflowRepository baseWorkflowRepository;
//
//    @Autowired
//    private AuditLogService auditLogService;
//
//    @Autowired
//    private ManualWorkflowStatusRepository manualWorkflowStatusRepository;
//
//    @Value("${app.base-url-frontend}")
//    private String baseUrlFrontend;
//
//    private String generateDocumentUrl(DocumentEntity document) {
//        return baseUrlFrontend + "/approval_request/" + document.getId();
//    }
//
//    private String generateDocumentUrlForView(DocumentEntity document) {
//        return baseUrlFrontend + "/view_req_notification/" + document.getId();
//    }
//
//    private String generateDocumentUrlForAcknowledge(DocumentEntity document) {
//        return baseUrlFrontend + "/acknowledge_request/" + document.getId();
//    }
//
//    private String generateDocumentUrlForReview(DocumentEntity document) {
//        return baseUrlFrontend + "/review_request/" + document.getId();
//    }
//
//    public ManualWorkflowResponse processWorkflow(UnifiedWorkflowRequest request) {
//        log.info("Starting processWorkflow for documentId: {}", request.getDocumentId());
//
//        log.debug("Workflow Request Details: {}", request);
//        if (request.getWorkflowType() == null) {
//            log.error("WorkflowType is null for documentId: {}", request.getDocumentId());
//            throw new IllegalArgumentException("WorkflowType must not be null");
//        }
//
//        log.debug("Workflow Request Details: {}", request);
//        Optional<ManualWorkflowStatus> existingWorkflowStatus = manualWorkflowStatusRepository
//                .findByDocumentIdAndWorkflowType(request.getDocumentId(), request.getWorkflowType().name());
//
//        if (existingWorkflowStatus.isPresent()) {
//            ManualWorkflowStatus workflowStatus = existingWorkflowStatus.get();
//            if ("Pending".equalsIgnoreCase(workflowStatus.getStatus())) {
//                log.warn("Workflow is already pending for documentId: {}", request.getDocumentId());
//                throw new RuntimeException("Workflow is already pending for this document.");
//            } else if ("Completed".equalsIgnoreCase(workflowStatus.getStatus())) {
//                log.warn("Document is already approved for documentId: {}", request.getDocumentId());
//                throw new RuntimeException("This document is already approved.");
//            }
//        }
//
//        BaseWorkflow baseWorkflow = new BaseWorkflow();
//        baseWorkflow.setDocumentId(request.getDocumentId());
//        baseWorkflow.setInitiatorId(request.getInitiatorId());
//        baseWorkflow.setComments(request.getComments());
//        baseWorkflow.setWorkflowType(request.getWorkflowType().name());
//        baseWorkflow.setProcessType(request.getProcessType());
//        baseWorkflow.setStatus("Initiated");
//        String loggedInUserEmail = getLoggedInUserEmail();
//        baseWorkflow.setInitiatedBy(loggedInUserEmail);
//
//        log.info("Creating BaseWorkflow for documentId: {}", request.getDocumentId());
//
//        String tableName;
//        switch (request.getWorkflowType()) {
//            case ACKNOWLEDGER:
//                tableName = "acknowledge";
//                break;
//            case REVIEWER:
//                tableName = "review";
//                break;
//            case APPROVAL:
//                tableName = "approval";
//                break;
//            default:
//                throw new IllegalArgumentException("Invalid workflow type");
//        }
//        baseWorkflow.setTableName(tableName);
//
//        try {
//            baseWorkflowRepository.save(baseWorkflow);
//            log.info("BaseWorkflow saved successfully with ID: {}", baseWorkflow.getId());
//        } catch (Exception e) {
//            log.error("Error saving BaseWorkflow: {}", e.getMessage(), e);
//            throw new RuntimeException("Error saving BaseWorkflow", e);
//        }
//
//        auditLogService.logAction("Workflow initiated", "Document", request.getDocumentId(), loggedInUserEmail);
//
//        // Associate the BaseWorkflow with the DocumentEntity
//        DocumentEntity document = documentRepository.findById(request.getDocumentId())
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//        document.setWorkflowId(baseWorkflow);
//        documentRepository.save(document);
//
//        ManualWorkflowStatus manualWorkflowStatus= new ManualWorkflowStatus();
//        manualWorkflowStatus.setWorkflowType(request.getWorkflowType().name());
//        manualWorkflowStatus.setDocumentId(request.getDocumentId());
//        manualWorkflowStatus.setDocumentName(document.getFileName());
//        manualWorkflowStatus.setInitiatedBy(loggedInUserEmail);
//        manualWorkflowStatus.setStatus("Pending");
//        manualWorkflowStatus.setCreatedDate(new Date());
//        manualWorkflowStatusRepository.save(manualWorkflowStatus);
//
//        log.info("ManualWorkflowStatus created for documentId: {}", request.getDocumentId());
//
//        switch (request.getWorkflowType()) {
//            case ACKNOWLEDGER:
//                if ("SERIAL".equalsIgnoreCase(request.getProcessType())) {
//                    log.info("Initiating serial acknowledgment process for documentId: {}", request.getDocumentId());
//                    processAcknowledgerSerial(request.getInitiatorId(), request.getDocumentId(), request.getUserIds(), request.getComments());
//                } else {
//                    log.info("Initiating parallel acknowledgment process for documentId: {}", request.getDocumentId());
//                    processAcknowledgerParallel(request.getInitiatorId(), request.getDocumentId(), request.getUserIds(), request.getComments());
//                }
//                break;
//            case REVIEWER:
//                if ("SERIAL".equalsIgnoreCase(request.getProcessType())) {
//                    log.info("Initiating serial review process for documentId: {}", request.getDocumentId());
//                    processReviewerSerial(request.getInitiatorId(), request.getDocumentId(), request.getUserIds(), request.getComments());
//                } else {
//                    log.info("Initiating parallel review process for documentId: {}", request.getDocumentId());
//                    processReviewerParallel(request.getInitiatorId(), request.getDocumentId(), request.getUserIds(), request.getComments());
//                }
//                break;
//            case APPROVAL:
//                if ("SERIAL".equalsIgnoreCase(request.getProcessType())) {
//                    log.info("Initiating serial approval process for documentId: {}", request.getDocumentId());
//                    processApprovalSerial(request.getInitiatorId(), request.getDocumentId(), request.getUserIds(), request.getComments());
//                } else {
//                    log.info("Initiating parallel approval process for documentId: {}", request.getDocumentId());
//                    processApprovalParallel(request.getInitiatorId(), request.getDocumentId(), request.getUserIds(), request.getComments());
//                }
//                break;
//            default:
//                log.error("Invalid workflow type: {}", request.getWorkflowType());
//                throw new IllegalArgumentException("Invalid workflow type");
//        }
//        log.info("Workflow process completed for documentId: {}", request.getDocumentId());
//        return null;
//    }
//
//    private void processAcknowledgerSerial(Long initiatorId, Long documentId, List<Long> userIds,String comments) {
//        User initiator = userRepository.findById(Math.toIntExact(initiatorId))
//                .orElseThrow(() -> new RuntimeException("Initiator not found"));
//
//        DocumentEntity document = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        document.setInitiator(initiator);
//        document.setStatus("Pending for acknowledgment");
//
//        String documentUrl = generateDocumentUrlForAcknowledge(document);
//        String documentUrls = generateDocumentUrlForView(document);
//
//        // Save acknowledgment records for all users
//        for (Long userId : userIds) {
//            User user = userRepository.findById(Math.toIntExact(userId))
//                    .orElseThrow(() -> new RuntimeException("Acknowledger not found"));
//
//            Acknowledge acknowledge = new Acknowledge();
//            acknowledge.setDocument(document);
//            acknowledge.setAcknowledger(user);
//            acknowledge.setAcknowledgeStatus("Pending");
//            acknowledge.setComments(comments);
//            acknowledgerRepository.save(acknowledge);
//        }
//
//        // Notify only the first user
//        Long firstUserId = userIds.get(0);
//        notificationService.sendNotificationToUsers(List.of(firstUserId), documentId,
//                "In manual workflow, you have been assigned to acknowledge the document: " + document.getFileName() + ". View it here: " + documentUrl);
//
//        notificationService.sendNotificationToUsers(List.of(initiatorId), documentId,
//                "In manual workflow, acknowledgment process initiated for document: " + document.getFileName() + ". View it here: " + documentUrls);
//
//        documentRepository.save(document);
//        auditLogService.logAction("Acknowledger serial process initiated", "Document", documentId, getLoggedInUserEmail());
//    }
//
//    private void processAcknowledgerParallel(Long initiatorId, Long documentId, List<Long> userIds,String comments) {
//        // Implement parallel workflow processing logic for Acknowledger
//        User initiator = userRepository.findById(Math.toIntExact(initiatorId))
//                .orElseThrow(() -> new RuntimeException("Initiator not found"));
//
//        DocumentEntity document = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        document.setInitiator(initiator);
//        document.setStatus("Pending acknowledgment");
//
//        String documentUrl = generateDocumentUrlForAcknowledge(document);
//        String documentUrls = generateDocumentUrlForView(document);
//
//        for (Long acknowledgerId : userIds) {
//            User acknowledger = userRepository.findById(Math.toIntExact(acknowledgerId))
//                    .orElseThrow(() -> new RuntimeException("Acknowledger not found"));
//
//            Acknowledge acknowledge = new Acknowledge();
//            acknowledge.setAcknowledger(acknowledger);
//            acknowledge.setDocument(document);
//            acknowledge.setComments(comments);
//            acknowledge.setAcknowledgeStatus("Pending"); // Default status
//            acknowledgerRepository.save(acknowledge);
//
//            String notificationMessage = "In manual workflow, Document '" + document.getFileName() + "' is pending for your acknowledgment.View it here: " + documentUrl;
//            notificationService.sendNotificationToUsers(List.of(acknowledger.getId()), documentId, notificationMessage);
//        }
//
//        String initiationMessage = "In manual workflow, You have successfully initiated an acknowledgment process for document: " + document.getFileName() + ".To preview document click here:" + documentUrls;
//        notificationService.sendNotificationToUsers(List.of(initiatorId), documentId, initiationMessage);
//        documentRepository.save(document);
//        auditLogService.logAction("Acknowledger parallel process initiated", "Document", documentId, getLoggedInUserEmail());
//    }
//
//    private void processReviewerSerial(Long initiatorId, Long documentId, List<Long> userIds,String comments) {
//        // Implement serial workflow processing logic for Reviewer
//        User initiator = userRepository.findById(Math.toIntExact(initiatorId))
//                .orElseThrow(() -> new RuntimeException("Initiator not found"));
//
//        DocumentEntity document = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        document.setInitiator(initiator);
//        document.setStatus("Pending for review");
//        String documentUrl = generateDocumentUrlForReview(document);
//        String documentUrls = generateDocumentUrlForView(document);
//
//        for (Long reviewerId : userIds) {
//            User reviewer = userRepository.findById(Math.toIntExact(reviewerId))
//                    .orElseThrow(() -> new RuntimeException("Reviewer not found"));
//
//            Review review = new Review();
//            review.setReviewer(reviewer);
//            review.setDocument(document);
//            review.setComments(comments);
//            review.setReviewStatus("Pending");
//            reviewerRepository.save(review);
//        }
//
//        // Notify the first reviewer only
//        Long firstReviewerId = userIds.get(0);
//        notificationService.sendNotificationToUsers(List.of(firstReviewerId), documentId,
//                "In manual workflow, Document '" + document.getFileName() + "' is pending for your review. View it here: " + documentUrl);
//
//        notificationService.sendNotificationToUsers(List.of(initiatorId), documentId,
//                "In manual workflow, Review process initiated for document: " + document.getFileName() + ". View it here: " + documentUrls);
//
//        documentRepository.save(document);
//        auditLogService.logAction("Reviewer serial process initiated", "Document", documentId, getLoggedInUserEmail());
//    }
//
//    private void processReviewerParallel(Long initiatorId, Long documentId, List<Long> userIds,String comments) {
//        // Implement parallel workflow processing logic for Reviewer
//        User initiator = userRepository.findById(Math.toIntExact(initiatorId))
//                .orElseThrow(() -> new RuntimeException("Initiator not found"));
//
//        DocumentEntity document = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        document.setInitiator(initiator);
//        document.setStatus("Pending for review");
//        String documentUrl = generateDocumentUrlForReview(document);
//        String documentUrls = generateDocumentUrlForView(document);
//
//        // Notify each reviewer and create reviews
//        for (Long reviewerId : userIds) {
//            User reviewer = userRepository.findById(Math.toIntExact(reviewerId))
//                    .orElseThrow(() -> new RuntimeException("Reviewer not found"));
//
//            // Create a review for each reviewer
//            Review review = new Review();
//            review.setReviewer(reviewer);
//            review.setDocument(document);
//            review.setReviewStatus("Pending");
//            review.setComments(comments); // Set initial review status to "Pending"
//            reviewerRepository.save(review); // Save the review
//
//
//            String notificationMessage = "In manual workflow, Document '" + document.getFileName() + "' is pending for your review. View it here: " + documentUrl;
//            notificationService.sendNotificationToUsers(List.of(reviewer.getId()), documentId, notificationMessage);
//            auditLogService.logAction("Reviewer parallel process initiated", "Document", documentId, getLoggedInUserEmail());
//        }
//
//        String initiationMessage = "In manual workflow, You have successfully initiated a review process for document: " + document.getFileName() + ". View it here: " + documentUrls;
//        notificationService.sendNotificationToUsers(List.of(initiatorId), documentId, initiationMessage);
//
//        // Save the updated document
//        documentRepository.save(document);
//    }
//
//    private void processApprovalSerial(Long initiatorId, Long documentId, List<Long> userIds,String comments) {
//        // Implement serial workflow processing logic for Approval
//        User initiator = userRepository.findById(Math.toIntExact(initiatorId))
//                .orElseThrow(() -> new RuntimeException("Initiator not found"));
//
//        DocumentEntity document = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        document.setInitiator(initiator);
//        document.setStatus("Pending for approval");
//        String documentUrl = generateDocumentUrl(document);
//        String documentUrls = generateDocumentUrlForView(document);
//
//        for (Long approverId : userIds) {
//            User approver = userRepository.findById(Math.toIntExact(approverId))
//                    .orElseThrow(() -> new RuntimeException("Approver not found"));
//
//            Approval approval = new Approval();
//            approval.setApprover(approver);
//            approval.setDocument(document);
//            approval.setApprovalStatus("Pending");
//            approval.setComments(comments);
//            approvalRepository.save(approval);
//        }
//
//        // Notify the first approver only
//        Long firstApproverId = userIds.get(0);
//        notificationService.sendNotificationToUsers(List.of(firstApproverId), documentId,
//                "In manual workflow, Document '" + document.getFileName() + "' is pending for your approval. View it here: " + documentUrl);
//
//        notificationService.sendNotificationToUsers(List.of(initiatorId), documentId,
//                "In manual workflow, Approval process initiated for document: " + document.getFileName() + ". View it here: " + documentUrls);
//
//        documentRepository.save(document);
//        auditLogService.logAction("Approval serial process initiated", "Document", documentId, getLoggedInUserEmail());
//    }
//
//
//    private void processApprovalParallel(Long initiatorId, Long documentId, List<Long> userIds,String comments) {
//        // Implement parallel workflow processing logic for Approval
//        User initiator = userRepository.findById(Math.toIntExact(initiatorId))
//                .orElseThrow(() -> new RuntimeException("Initiator not found"));
//
//        DocumentEntity document = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        document.setInitiator(initiator);
//        document.setStatus("Pending for approval");
//        String documentUrl = generateDocumentUrl(document);
//        String documentUrls = generateDocumentUrlForView(document);
//
//        for (Long approverId : userIds) {
//            User approver = userRepository.findById(Math.toIntExact(approverId))
//                    .orElseThrow(() -> new RuntimeException("Approver not found"));
//
//            Approval approval = new Approval();
//            approval.setApprover(approver);
//            approval.setDocument(document);
//            approval.setApprovalStatus("Pending"); // Default status
//            approval.setComments(comments);
//            approvalRepository.save(approval);
//
//
//            String notificationMessage = "In manual workflow, Document '" + document.getFileName() + "' is pending for your approval. View it here: " + documentUrl;
//            notificationService.sendNotificationToUsers(List.of(approver.getId()), documentId, notificationMessage);
//        }
//
//        String initiationMessage = "In manual workflow, You have successfully initiated an approval process for document: " + document.getFileName() + ". View it here: " + documentUrls;
//        notificationService.sendNotificationToUsers(List.of(initiatorId), documentId, initiationMessage);
//
//        documentRepository.save(document);
//        auditLogService.logAction("Reviewer parallel process initiated", "Document", documentId, getLoggedInUserEmail());
//
//    }
//
////    public ManualWorkflowResponse processStatusUpdate(UnifiedStatusUpdateRequest request) {
////        log.debug("Processing status update for documentId: {}, userId: {}, status: {}", request.getDocumentId(), request.getUserId(), request.getStatus());
////
////        DocumentEntity document = documentRepository.findById(request.getDocumentId())
////                .orElseThrow(() -> new RuntimeException("Document not found"));
////
////        User user = userRepository.findById(Math.toIntExact(request.getUserId()))
////                .orElseThrow(() -> new RuntimeException("User not found"));
////
////        String normalizedStatus = normalizeStatus(request.getStatus());
////        String workflowTypeFromStatus = getWorkflowTypeByStatus(request.getStatus());
////
////        log.debug("Looking for BaseWorkflow with documentId: {} and workflowType: {}", request.getDocumentId(), workflowTypeFromStatus);
////
////        BaseWorkflow baseWorkflow = baseWorkflowRepository
////                .findByDocumentIdAndWorkflowType(request.getDocumentId(), workflowTypeFromStatus)
////                .orElseThrow(() -> new RuntimeException("Base workflow record not found"));
////        // Determine the workflow type and process type based on the document and user
////        WorkflowType workflowType = WorkflowType.valueOf(baseWorkflow.getWorkflowType());
////        boolean isSerial = "SERIAL".equalsIgnoreCase(baseWorkflow.getProcessType());
////
////        String loggedInUserEmail = getLoggedInUserEmail();
////
////        switch (workflowType) {
////            case ACKNOWLEDGER:
////                if (isSerial) {
////                    processAcknowledgerSerialStatus(request.getDocumentId(), request.getUserId(), request.getStatus(), request.getStatusComments());
////                } else {
////                    processAcknowledgerParallelStatus(request.getDocumentId(), request.getUserId(), request.getStatus(), request.getStatusComments());
////                }
////                break;
////            case REVIEWER:
////                if (isSerial) {
////                    processReviewerSerialStatus(request.getDocumentId(), request.getUserId(), request.getStatus(), request.getStatusComments());
////                } else {
////                    processReviewerParallelStatus(request.getDocumentId(), request.getUserId(), request.getStatus(), request.getStatusComments());
////                }
////                break;
////            case APPROVAL:
////                if (isSerial) {
////                    processApprovalSerialStatus(request.getDocumentId(), request.getUserId(), request.getStatus(), request.getStatusComments());
////                } else {
////                    processApprovalParallelStatus(request.getDocumentId(), request.getUserId(), request.getStatus(), request.getStatusComments());
////                }
////                break;
////            default:
////                throw new IllegalArgumentException("Invalid workflow type");
////        }
////        updateManualWorkflowStatus(request.getDocumentId(),workflowType);
////        auditLogService.logAction("Status updated", "Document", request.getDocumentId(), loggedInUserEmail);
////        return new ManualWorkflowResponse(true, "Status updated successfully", document.getStatus());
////    }
//
//
//    public ManualWorkflowResponse processStatusUpdate(UnifiedStatusUpdateRequest request) {
//        // Fetch the document
//        DocumentEntity document = documentRepository.findById(request.getDocumentId())
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        // Fetch the user
//        User user = userRepository.findById(Math.toIntExact(request.getUserId()))
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        // Fetch the base workflow
//        WorkflowType workflowType;
//        String correctedStatus = request.getStatus().toLowerCase();
//
//        switch (correctedStatus) {
//            case "acknowledged":
//                workflowType = WorkflowType.ACKNOWLEDGER;
//                correctedStatus="acknowledged";
//                break;
//            case "reviewed":
//                correctedStatus ="reviewed";
//                workflowType = WorkflowType.REVIEWER;
//                break;
//            case "approved":
//                workflowType = WorkflowType.APPROVAL;
//                correctedStatus="approved";
//                break;
//            case "rejected_review":
//                workflowType = WorkflowType.REVIEWER;
//                correctedStatus = "rejected";
//                break;
//            case "rejected_acknowledge":
//                workflowType = WorkflowType.ACKNOWLEDGER;
//                correctedStatus = "rejected";
//                break;
//            case "rejected_approval":
//                workflowType = WorkflowType.APPROVAL;
//                correctedStatus = "rejected";
//                break;
//            default:
//                throw new IllegalArgumentException("Invalid status provided: " + request.getStatus());
//        }
//
//        // ✅ Find BaseWorkflow based on documentId + workflowType
//        BaseWorkflow baseWorkflow = baseWorkflowRepository
//                .findByDocumentIdAndWorkflowType(request.getDocumentId(), workflowType.name())
//                .orElseThrow(() -> new RuntimeException("Base workflow record not found for given document and workflow type"));
//
//
//        boolean isSerial = "SERIAL".equalsIgnoreCase(baseWorkflow.getProcessType());
//        String loggedInUserEmail = getLoggedInUserEmail();
//
//        // ✅ Process status update based on workflow type
//        switch (workflowType) {
//            case ACKNOWLEDGER:
//                if (isSerial) {
//                    processAcknowledgerSerialStatus(request.getDocumentId(), request.getUserId(), correctedStatus, request.getStatusComments());
//                } else {
//                    processAcknowledgerParallelStatus(request.getDocumentId(), request.getUserId(), correctedStatus, request.getStatusComments());
//                }
//                break;
//            case REVIEWER:
//                if (isSerial) {
//                    processReviewerSerialStatus(request.getDocumentId(), request.getUserId(), correctedStatus, request.getStatusComments());
//                } else {
//                    processReviewerParallelStatus(request.getDocumentId(), request.getUserId(), correctedStatus, request.getStatusComments());
//                }
//                break;
//            case APPROVAL:
//                if (isSerial) {
//                    processApprovalSerialStatus(request.getDocumentId(), request.getUserId(), correctedStatus, request.getStatusComments());
//                } else {
//                    processApprovalParallelStatus(request.getDocumentId(), request.getUserId(), correctedStatus, request.getStatusComments());
//                }
//                break;
//            default:
//                throw new IllegalArgumentException("Invalid workflow type");
//        }
//
//        // ✅ Update the overall manual workflow status
//        updateManualWorkflowStatus(request.getDocumentId(), workflowType);
//
//        // ✅ Audit log the action
//        auditLogService.logAction("Status updated", "Document", request.getDocumentId(), loggedInUserEmail);
//
//        // ✅ Return response
//        return new ManualWorkflowResponse(true, "Status updated successfully", document.getStatus());
//    }
//
//    private String normalizeStatus(String status) {
//        status = status.toUpperCase();  // Convert status to uppercase for case insensitivity
//
//        if (status.startsWith("REJECTED")) {
//            return "Rejected";  // This still works for cases like "rejected_review" or "REJECTED_REVIEW"
//        }
//
//        switch (status.toUpperCase()) { // Make sure the comparison is case-insensitive
//            case "REVIEWED":
//                return "Reviewed";
//            case "ACKNOWLEDGED":
//                return "Acknowledged";
//            case "APPROVED":
//                return "Approved";
//            default:
//                throw new IllegalArgumentException("Unknown status: " + status);
//        }
//    }
//
//
//
//    private String getWorkflowTypeByStatus(String status) {
//        switch (status.toUpperCase()) {
//            case "REVIEWED":
//                return "REVIEWER";     // status REVIEWED → workflowType REVIEWER
//            case "ACKNOWLEDGED":
//                return "ACKNOWLEDGER"; // status ACKNOWLEDGED → workflowType ACKNOWLEDGER
//            case "APPROVED":
//                return "APPROVAL";     // status APPROVED → workflowType APPROVAL
//            case "REJECTED":
//                // Handle the "Rejected" status appropriately
//                // You might want to return a specific workflow type or handle it as a special case
//                return "REJECTION";    // Example: Map to a hypothetical "REJECTION" workflow type
//            default:
//                throw new IllegalArgumentException("Invalid status: " + status);
//        }
//    }
//
//
//
////    private String getWorkflowTypeByStatus(String status) {
////        switch (status.toUpperCase()) {
////            case "REVIEWED":
////                return "REVIEWER";     // status REVIEWED → workflowType REVIEWER
////            case "ACKNOWLEDGED":
////                return "ACKNOWLEDGER"; // status ACKNOWLEDGED → workflowType ACKNOWLEDGER
////            case "APPROVED":
////                return "APPROVAL";     // status APPROVED → workflowType APPROVAL
////            default:
////                throw new IllegalArgumentException("Invalid status: " + status);
////        }
////    }
//
//    private void updateManualWorkflowStatus(Long documentId, WorkflowType workflowType) {
//        ManualWorkflowStatus manualWorkflowStatus = manualWorkflowStatusRepository.findByDocumentIdAndWorkflowType(documentId, workflowType.name())
//                .orElseThrow(() -> new RuntimeException("ManualWorkflowStatus not found"));
//
//        boolean allCompleted = false;
//
//        switch (workflowType) {
//            case ACKNOWLEDGER:
//                List<Acknowledge> acknowledgments = acknowledgerRepository.findByDocumentId(documentId);
//                allCompleted = acknowledgments.stream().allMatch(a -> "Acknowledged".equalsIgnoreCase(a.getAcknowledgeStatus()));
//                break;
//            case REVIEWER:
//                List<Review> reviews = reviewerRepository.findByDocumentId(documentId);
//                allCompleted = reviews.stream().allMatch(r -> "Reviewed".equalsIgnoreCase(r.getReviewStatus()));
//                break;
//            case APPROVAL:
//                List<Approval> approvals = approvalRepository.findByDocumentId(documentId);
//                allCompleted = approvals.stream().allMatch(a -> "Approved".equalsIgnoreCase(a.getApprovalStatus()));
//                break;
//            default:
//                throw new IllegalArgumentException("Invalid workflow type");
//        }
//
//        if (allCompleted) {
//            manualWorkflowStatus.setStatus("Completed");
//        } else {
//            manualWorkflowStatus.setStatus("In Progress");
//        }
//
//        manualWorkflowStatusRepository.save(manualWorkflowStatus);
//    }
//
//    public void processAcknowledgerSerialStatus(Long documentId, Long userId, String acknowledgmentStatus, String statusComments) {
//        DocumentEntity document = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        User acknowledger = userRepository.findById(Math.toIntExact(userId))
//                .orElseThrow(() -> new RuntimeException("Acknowledger not found"));
//
//        Acknowledge acknowledge = acknowledgerRepository.findByDocumentIdAndAcknowledgerId(documentId, userId)
//                .orElseThrow(() -> new RuntimeException("Acknowledge record not found"));
//
//        acknowledge.setAcknowledgeStatus(acknowledgmentStatus);
//        acknowledge.setStatusComments(statusComments);
//        String loggedInUserEmail = getLoggedInUserEmail();
//        acknowledge.setAcknowledgedBy(loggedInUserEmail);
//        acknowledgerRepository.save(acknowledge);
//
//        // Handle Rejection: Stop workflow immediately
//        if ("Rejected".equalsIgnoreCase(acknowledge.getAcknowledgeStatus())) {
//            document.setStatus("Rejected");
//            document.setWorkflowId(null);
//            documentRepository.save(document);
//
//            // Notify participants
//            List<Long> participantIds = acknowledgerRepository.findByDocumentId(documentId).stream()
//                    .map(a -> a.getAcknowledger().getId())
//                    .distinct()
//                    .collect(Collectors.toList());
//
//            notificationService.sendNotificationToUsers(participantIds, documentId,
//                    "In manual workflow, Document '" + document.getFileName() + "' has been rejected.");
//            notificationService.sendNotificationToUsers(List.of(document.getInitiator().getId()), documentId,
//                    "In manual workflow, Document '" + document.getFileName() + "' has been rejected.");
//
//            return;
//        }
//
//        // Handle Approval: Process the next acknowledger
//        if ("Acknowledged".equalsIgnoreCase(acknowledge.getAcknowledgeStatus())) {
//            List<Acknowledge> existingAcknowledgments = acknowledgerRepository.findByDocumentId(documentId);
//
//            // Get all acknowledger IDs in order
//            List<Long> acknowledgerIds = existingAcknowledgments.stream()
//                    .map(a -> a.getAcknowledger().getId())
//                    .collect(Collectors.toList());
//
//            int currentIndex = acknowledgerIds.indexOf(userId);
//
//            if (currentIndex + 1 < acknowledgerIds.size()) {
//                Long nextAcknowledgerId = acknowledgerIds.get(currentIndex + 1);
//                User nextAcknowledger = userRepository.findById(Math.toIntExact(nextAcknowledgerId))
//                        .orElseThrow(() -> new RuntimeException("Next acknowledger not found"));
//
//                String notificationMessage = "In manual workflow, Document '" + document.getFileName() + "' is pending for your acknowledgment.";
//                notificationService.sendNotificationToUsers(List.of(nextAcknowledger.getId()), documentId, notificationMessage);
//            } else {
//                if (existingAcknowledgments.stream().allMatch(a -> "Acknowledged".equalsIgnoreCase(a.getAcknowledgeStatus()))) {
//                    document.setStatus("Acknowledged");
//                    document.setWorkflowId(null);
//                    documentRepository.save(document);
//
//                    List<Long> participantIds = acknowledgerIds.stream().distinct().collect(Collectors.toList());
//                    notificationService.sendNotificationToUsers(participantIds, documentId,
//                            "In manual workflow, Document '" + document.getFileName() + "' has been fully acknowledged.");
//                    notificationService.sendNotificationToUsers(List.of(document.getInitiator().getId()), documentId,
//                            "In manual workflow, Document '" + document.getFileName() + "' has been fully acknowledged.");
//                }
//            }
//        }
//    }
//
//    public void processAcknowledgerParallelStatus(Long documentId, Long userId, String status, String statusComments) {
//        DocumentEntity document = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        User acknowledger = userRepository.findById(Math.toIntExact(userId))
//                .orElseThrow(() -> new RuntimeException("Acknowledger not found"));
//
//        Acknowledge acknowledge = acknowledgerRepository.findByDocumentIdAndAcknowledgerId(documentId, userId)
//                .orElseThrow(() -> new RuntimeException("Acknowledge record not found"));
//
//        User initiator = document.getInitiator();
//
//        acknowledge.setAcknowledgeStatus(status);
//        String loggedInUserEmail = getLoggedInUserEmail();
//        acknowledge.setAcknowledgedBy(loggedInUserEmail);
//        acknowledge.setStatusComments(statusComments);
//
//
//        if ("Rejected".equalsIgnoreCase(status)) {
//            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
//                    acknowledger.getFullName() + " has rejected the document: " + document.getFileName());
//        } else if ("Acknowledged".equalsIgnoreCase(status)) {
//            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
//                    acknowledger.getFullName() + " has acknowledged the document: " + document.getFileName());
//        }
//
//        acknowledgerRepository.save(acknowledge);
//
//        List<Acknowledge> acknowledgments = acknowledgerRepository.findByDocumentId(document.getId());
//        boolean allRejected = acknowledgments.stream()
//                .allMatch(ack -> "Rejected".equalsIgnoreCase(ack.getAcknowledgeStatus()));
//        boolean allApproved = acknowledgments.stream()
//                .allMatch(ack -> "Acknowledged".equalsIgnoreCase(ack.getAcknowledgeStatus()));
//        boolean mixedStatus = acknowledgments.stream()
//                .anyMatch(ack -> "Acknowledged".equalsIgnoreCase(ack.getAcknowledgeStatus()))
//                && acknowledgments.stream().anyMatch(ack -> "Rejected".equalsIgnoreCase(ack.getAcknowledgeStatus()));
//
//        if (allRejected) {
//            document.setStatus("Rejected");
//            document.setWorkflowId(null);
//            documentRepository.save(document);
//
//            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
//                    "In manual workflow, The document has been rejected by all acknowledgers: " + document.getFileName());
//        } else if (allApproved) {
//            document.setStatus("Acknowledged");
//            document.setWorkflowId(null);
//            documentRepository.save(document);
//
//            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
//                    "In manual workflow, The document has been acknowledged by all acknowledgers: " + document.getFileName());
//
//            List<Long> acknowledgerIds = acknowledgments.stream()
//                    .map(ack -> ack.getAcknowledger().getId())
//                    .toList();
//            notificationService.sendNotificationToUsers(acknowledgerIds, document.getId(),
//                    "In manual workflow, The document has been acknowledged by all acknowledgers: " + document.getFileName());
//        } else if (mixedStatus) {
//            document.setStatus("Clarified");
//            document.setWorkflowId(null);
//            documentRepository.save(document);
//
//            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
//                    "In manual workflow, The document has mixed acknowledged and rejections, and its status is now clarified: " + document.getFileName());
//        } else {
//            document.setStatus("Pending acknowledgment");
//            documentRepository.save(document);
//        }
//    }
//
//    public void processReviewerSerialStatus(Long documentId, Long userId, String reviewStatus, String statusComments) {
//        DocumentEntity document = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        User reviewer = userRepository.findById(Math.toIntExact(userId))
//                .orElseThrow(() -> new RuntimeException("Reviewer not found"));
//
//        Review review = reviewerRepository.findByDocumentIdAndReviewerId(documentId, userId)
//                .orElseThrow(() -> new RuntimeException("Review record not found"));
//
//        // Update the review status instead of saving it in comments
//        review.setReviewStatus(reviewStatus);  // This is where the review status should be updated
//        review.setStatusComments(statusComments);// Optional: Save the comments as well
//        String loggedInUserEmail = getLoggedInUserEmail();
//        review.setReviewedBy(loggedInUserEmail);
//        reviewerRepository.save(review);
//
//        // Handle Rejection: Stop workflow immediately
//        if ("Rejected".equalsIgnoreCase(review.getReviewStatus())) {
//            document.setStatus("Rejected");
//            document.setWorkflowId(null);
//            documentRepository.save(document);
//
//            // Notify all participants about the rejection
//            List<Long> allParticipantIds = reviewerRepository.findByDocumentId(documentId).stream()
//                    .map(r -> r.getReviewer().getId())
//                    .distinct()
//                    .collect(Collectors.toList());
//            notificationService.sendNotificationToUsers(allParticipantIds, documentId,
//                    "In manual workflow, Document '" + document.getFileName() + "' has been rejected.");
//            notificationService.sendNotificationToUsers(List.of(document.getInitiator().getId()), documentId,
//                    "In manual workflow, Document '" + document.getFileName() + "' has been rejected.");
//
//            return; // Stop further processing
//        }
//
//        // Handle Approval: Process the next reviewer in the sequence
//        if ("Reviewed".equalsIgnoreCase(review.getReviewStatus())) {
//            List<Review> existingReviews = reviewerRepository.findByDocumentId(documentId);
//
//            // Get all reviewer IDs in order
//            List<Long> reviewerIds = existingReviews.stream()
//                    .map(r -> r.getReviewer().getId())
//                    .collect(Collectors.toList());
//
//            // Find current reviewer's position in the sequence
//            int currentIndex = reviewerIds.indexOf(userId);
//
//            // Notify the next reviewer if any
//            if (currentIndex + 1 < reviewerIds.size()) {
//                Long nextReviewerId = reviewerIds.get(currentIndex + 1);
//                User nextReviewer = userRepository.findById(Math.toIntExact(nextReviewerId))
//                        .orElseThrow(() -> new RuntimeException("Next reviewer not found"));
//
//                String notificationMessage = "In manual workflow, Document '" + document.getFileName() + "' is pending for your review.";
//                notificationService.sendNotificationToUsers(List.of(nextReviewer.getId()), documentId, notificationMessage);
//
//                // Create a Review record for the next reviewer if it doesn't already exist
//                Optional<Review> existingNextReview = reviewerRepository.findByDocumentIdAndReviewerId(documentId, nextReviewerId);
//                if (!existingNextReview.isPresent()) {
//                    Review nextReview = new Review();
//                    nextReview.setReviewer(nextReviewer);
//                    nextReview.setDocument(document);
//                    nextReview.setReviewStatus("Pending");
//                    reviewerRepository.save(nextReview);
//                }
//            } else {
//                // If last reviewer, check if all reviews are completed
//                if (existingReviews.stream().allMatch(r -> "Reviewed".equalsIgnoreCase(r.getReviewStatus()))) {
//                    document.setStatus("Reviewed");
//                    document.setWorkflowId(null);
//                    documentRepository.save(document);
//
//                    // Notify all participants about full review
//                    List<Long> allParticipantIds = reviewerIds.stream().distinct().collect(Collectors.toList());
//                    notificationService.sendNotificationToUsers(allParticipantIds, documentId,
//                            "In manual workflow, Document '" + document.getFileName() + "' has been reviewed by all reviewers.");
//                    notificationService.sendNotificationToUsers(List.of(document.getInitiator().getId()), documentId,
//                            "In manual workflow, Document '" + document.getFileName() + "' has been fully reviewed.");
//                }
//            }
//        }
//    }
//
//    public void processReviewerParallelStatus(Long documentId, Long reviewerId, String reviewStatus, String statusComments) {
//        // Find the document
//        DocumentEntity document = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        // Find the reviewer (user)
//        User reviewer = userRepository.findById(Math.toIntExact(reviewerId))
//                .orElseThrow(() -> new RuntimeException("Reviewer not found"));
//
//        // Fetch the review record based on documentId and reviewerId
//        Review review = reviewerRepository.findByDocumentIdAndReviewerId(documentId, reviewerId)
//                .orElseThrow(() -> new RuntimeException("Review record not found"));
//
//        User initiator = document.getInitiator();
//        review.setReviewStatus(reviewStatus);
//        review.setStatusComments(statusComments);
//        String loggedInUserEmail = getLoggedInUserEmail();
//        review.setReviewedBy(loggedInUserEmail); // Set reviewedBy
//        reviewerRepository.save(review);
//
//        // Mark review as approved or rejected based on the string approval status
//        if ("Reviewed".equalsIgnoreCase(reviewStatus)) {
//            review.setReviewStatus("Reviewed");
//            review.setStatusComments(statusComments);// Optional: Set comments if required
//            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
//                    reviewer.getFullName() + " has reviewed  document: " + document.getFileName());
//        } else if ("Rejected".equalsIgnoreCase(reviewStatus)) {
//            review.setReviewStatus("Rejected");
//            review.setStatusComments(statusComments); // Set comments for rejection
//            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
//                    reviewer.getFullName()+ " has rejected the review for document: " + document.getFileName());
//        } else {
//            throw new RuntimeException("Invalid approval status. It should be either 'Approved' or 'Rejected'.");
//        }
//
//        reviewerRepository.save(review);
//
//        // Check the current review statuses
//        List<Review> reviews = reviewerRepository.findByDocumentId(document.getId());
//
//        boolean allRejected = reviews.stream().allMatch(r -> "Rejected".equals(r.getReviewStatus()));
//        boolean allApproved = reviews.stream().allMatch(r -> "Reviewed".equals(r.getReviewStatus()));
//        boolean mixedStatus = reviews.stream()
//                .anyMatch(appr -> "Reviewed".equalsIgnoreCase(appr.getReviewStatus()))
//                && reviews.stream().anyMatch(appr -> "Rejected".equalsIgnoreCase(appr.getReviewStatus()));
//
//        if (allRejected) {
//            // Update document status to "Rejected"
//            document.setStatus("Rejected");
//            document.setWorkflowId(null);
//            documentRepository.save(document);
//            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
//                    "In manual workflow, The document has been rejected by all reviewers: " + document.getFileName());
//        } else if (allApproved) {
//            // Update document status to "Reviewed"
//            document.setStatus("Reviewed");
//            document.setWorkflowId(null);
//            documentRepository.save(document);
//            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
//                    "In manual workflow, The document has been reviewed by all reviewers: " + document.getFileName());
//        } else if (mixedStatus) {
//            document.setStatus("Clarified");
//            document.setWorkflowId(null);
//            documentRepository.save(document);
//
//            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
//                    "In manual workflow, The document has mixed reviewed and rejections, and its status is now clarified: " + document.getFileName());
//        } else {
//            document.setStatus("Pending for approval");
//            documentRepository.save(document);
//        }
//    }
//
//    private List<Long> reviewerIds(DocumentEntity document) {
//        // Fetch all reviews for the given document
//        List<Review> reviews = reviewerRepository.findByDocumentId(document.getId());
//        // Extract and return the reviewer IDs
//        return reviews.stream()
//                .map(review -> review.getReviewer().getId())
//                .toList();
//    }
//
//    public void processApprovalSerialStatus(Long documentId, Long userId, String approvalStatus, String statusComments) {
//        DocumentEntity document = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        User approver = userRepository.findById(Math.toIntExact(userId))
//                .orElseThrow(() -> new RuntimeException("Approver not found"));
//
//        Approval approval = approvalRepository.findByDocumentIdAndApproverId(documentId, userId)
//                .orElseThrow(() -> new RuntimeException("Approval record not found"));
//
//        // Update the approval status instead of saving it in comments
//        approval.setApprovalStatus(approvalStatus);  // This is where the approval status should be updated
//        approval.setStatusComments(statusComments); // Optional: Save the comments as well
//        String loggedInUserEmail = getLoggedInUserEmail();
//        approval.setApprovedBy(loggedInUserEmail);
//        approvalRepository.save(approval);
//
//        // Handle Rejection: Stop workflow immediately
//        if ("Rejected".equalsIgnoreCase(approval.getApprovalStatus())) {
//            document.setStatus("Rejected");
//            document.setWorkflowId(null);
//            documentRepository.save(document);
//
//            // Notify all participants about the rejection
//            List<Long> allParticipantIds = approvalRepository.findByDocumentId(documentId).stream()
//                    .map(a -> a.getApprover().getId())
//                    .distinct()
//                    .collect(Collectors.toList());
//            notificationService.sendNotificationToUsers(allParticipantIds, documentId,
//                    "In manual workflow, Document '" + document.getFileName() + "' has been rejected.");
//            notificationService.sendNotificationToUsers(List.of(document.getInitiator().getId()), documentId,
//                    "In manual workflow, Document '" + document.getFileName() + "' has been rejected.");
//
//            return; // Stop further processing
//        }
//
//        // Handle Approval: Process the next approver in the sequence
//        if ("Approved".equalsIgnoreCase(approval.getApprovalStatus())) {
//            List<Approval> existingApprovals = approvalRepository.findByDocumentId(documentId);
//
//            // Get all approver IDs in order
//            List<Long> approverIds = existingApprovals.stream()
//                    .map(a -> a.getApprover().getId())
//                    .collect(Collectors.toList());
//
//            // Find current approver's position in the sequence
//            int currentIndex = approverIds.indexOf(userId);
//
//            // Notify the next approver if any
//            if (currentIndex + 1 < approverIds.size()) {
//                Long nextApproverId = approverIds.get(currentIndex + 1);
//                User nextApprover = userRepository.findById(Math.toIntExact(nextApproverId))
//                        .orElseThrow(() -> new RuntimeException("Next approver not found"));
//
//                String notificationMessage = "In manual workflow, Document '" + document.getFileName() + "' is pending for your approval.";
//                notificationService.sendNotificationToUsers(List.of(nextApprover.getId()), documentId, notificationMessage);
//
//                // Create an Approval record for the next approver if it doesn't already exist
//                Optional<Approval> existingNextApproval = approvalRepository.findByDocumentIdAndApproverId(documentId, nextApproverId);
//                if (!existingNextApproval.isPresent()) {
//                    Approval nextApproval = new Approval();
//                    nextApproval.setApprover(nextApprover);
//                    nextApproval.setDocument(document);
//                    nextApproval.setApprovalStatus("Pending");
//                    approvalRepository.save(nextApproval);
//                }
//            } else {
//                // If last approver, check if all approvals are completed
//                if (existingApprovals.stream().allMatch(a -> "Approved".equalsIgnoreCase(a.getApprovalStatus()))) {
//                    document.setStatus("Approved");
//                    document.setWorkflowId(null);
//                    documentRepository.save(document);
//
//                    // Notify all participants about full approval
//                    List<Long> allParticipantIds = approverIds.stream().distinct().collect(Collectors.toList());
//                    notificationService.sendNotificationToUsers(allParticipantIds, documentId,
//                            "In manual workflow, Document '" + document.getFileName() + "' has been approved by all approvers.");
//                    notificationService.sendNotificationToUsers(List.of(document.getInitiator().getId()), documentId,
//                            "In manual workflow, Document '" + document.getFileName() + "' has been fully approved.");
//                }
//            }
//        }
//    }
//
//    public void processApprovalParallelStatus(Long documentId, Long userId, String status, String statusComments) {
//        DocumentEntity document = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        User approver = userRepository.findById(Math.toIntExact(userId))
//                .orElseThrow(() -> new RuntimeException("Approver not found"));
//
//        Approval approval = approvalRepository.findByDocumentIdAndApproverId(documentId, userId)
//                .orElseThrow(() -> new RuntimeException("Approval record not found"));
//
//        User initiator = document.getInitiator();
//
//        approval.setApprovalStatus(status);
//        approval.setStatusComments(statusComments);
//        String loggedInUserEmail = getLoggedInUserEmail();
//        approval.setApprovedBy(loggedInUserEmail); // Set approvedBy
//        approvalRepository.save(approval);
//
//
////        if ("Rejected".equalsIgnoreCase(status)) {
////            approval.setStatusComments(statusComments);
////            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
////                    approver.getFullName() + " has rejected the document: " + document.getFileName());
////        } else if ("Approved".equalsIgnoreCase(status)) {
////            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
////                    approver.getFullName() + " has approved the document: " + document.getFileName());
////        }
//
//      //  approvalRepository.save(approval);
//
//        List<Approval> approvals = approvalRepository.findByDocumentId(document.getId());
//        boolean allRejected = approvals.stream()
//                .allMatch(appr -> "Rejected".equalsIgnoreCase(appr.getApprovalStatus()));
//        boolean allApproved = approvals.stream()
//                .allMatch(appr -> "Approved".equalsIgnoreCase(appr.getApprovalStatus()));
//        boolean mixedStatus = approvals.stream()
//                .anyMatch(appr -> "Approved".equalsIgnoreCase(appr.getApprovalStatus()))
//                && approvals.stream().anyMatch(appr -> "Rejected".equalsIgnoreCase(appr.getApprovalStatus()));
//
//        if (allRejected) {
//            document.setStatus("Rejected");
//            document.setWorkflowId(null);
//            documentRepository.save(document);
//
//            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
//                    "In manual workflow, The document has been rejected by all approvers: " + document.getFileName());
//        } else if (allApproved) {
//            document.setStatus("Approved");
//            document.setWorkflowId(null);
//            documentRepository.save(document);
//
//            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
//                    "In manual workflow, The document has been approved by all approvers: " + document.getFileName());
//
//            List<Long> approverIds = approvals.stream()
//                    .map(appr -> appr.getApprover().getId())
//                    .toList();
//            notificationService.sendNotificationToUsers(approverIds, document.getId(),
//                    "In manual workflow, The document has been approved by all approvers: " + document.getFileName());
//        } else if (mixedStatus) {
//            document.setStatus("Clarified");
//            document.setWorkflowId(null);
//            documentRepository.save(document);
//
//            notificationService.sendNotificationToUsers(List.of(initiator.getId()), document.getId(),
//                    "In manual workflow, The document has mixed approvals and rejections, and its status is now clarified: " + document.getFileName());
//        } else {
//            document.setStatus("Pending for approval");
//            documentRepository.save(document);
//        }
//    }
//
//
//    private String getLoggedInUserEmail() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email
//
//        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
//                .map(User::getEmail) // Assuming User entity has a getEmail() method
//                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
//    }
//
//    public List<ManualWorkflowStatus> getWorkflowsByInitiator(String initiatedBy) {
//        return manualWorkflowStatusRepository.findByInitiatedBy(initiatedBy);
//    }
//}
