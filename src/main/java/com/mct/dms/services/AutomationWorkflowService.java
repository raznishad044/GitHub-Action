//package com.mct.dms.services;
//
//import com.mct.dms.entities.*;
//import com.mct.dms.enumerator.WorkflowProcessType;
//import com.mct.dms.enumerator.WorkflowType;
//import com.mct.dms.repositories.*;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.Optional;
//import java.util.stream.Collectors;
//
//
//@Service
//public class AutomationWorkflowService {
//    @Autowired
//    private AutomationBaseWorkflowRepository repository;
//
//
//    @Autowired
//    private UserRepository userRepository;
//
//
//    @Autowired
//    private AutomationAcknowledgeWorkflowRepository acknowledgerRepository;
//
//    @Autowired
//    private AutomationReviewWorkflowRepository reviewerRepository;
//
//    @Autowired
//    private AutomationApprovalWorkflowRepository approvalRepository;
//
//    @Autowired
//    private NotificationService notificationService;
//
//    @Autowired
//    private AutomationBaseWorkflowRepository baseWorkflowRepository;
//
//    @Autowired
//    private DocumentRepository documentRepository;
//
//    @Autowired
//    private AutomationWorkflowTemplateRepository workflowTemplateRepository;
//
//
//    public void createWorkflowTemplate(String ruleName, WorkflowType workflowType, WorkflowProcessType workflowProcessType, List<Long> userIds) {
//        AutomationWorkflowTemplate template = new AutomationWorkflowTemplate();
//        template.setRuleName(ruleName);
//        template.setWorkflowType(workflowType);
//        template.setWorkflowProcessType(workflowProcessType);
//        // Fetch User entities based on userIds
//        List<User> users = userRepository.findAllById(userIds);
//        template.setUsers(users);
//        workflowTemplateRepository.save(template);
//    }
//
//    public void assignWorkflowToDocument(Long documentId, String ruleName,Long initiatorUserId) {
//        DocumentEntity document = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        AutomationWorkflowTemplate template = workflowTemplateRepository.findByRuleName(ruleName)
//                .orElseThrow(() -> new RuntimeException("Workflow template not found"));
//
//        User initiator = userRepository.findById(initiatorUserId)
//                .orElseThrow(() -> new RuntimeException("Initiator not found"));
//        document.setInitiator(initiator);
//
//        // Process the workflow using the template
//        processWorkflow(document, template);
//    }
//
//    private void processWorkflow(DocumentEntity document, AutomationWorkflowTemplate template) {
//        List<Long> userIds = template.getUserIds();
//        WorkflowType workflowType = template.getWorkflowType();
//        WorkflowProcessType processType = template.getWorkflowProcessType();
//
//        switch (workflowType) {
//            case APPROVAL:
//                if (processType == WorkflowProcessType.SERIAL) {
//                    processApprovalWorkflowForSerial(document, userIds);
//                } else {
//                    processApprovalWorkflowForParallel(document, userIds);
//                }
//                break;
//            case REVIEWER:
//                if (processType == WorkflowProcessType.SERIAL) {
//                    processReviewWorkflowForSerial(document, userIds);
//                } else {
//                    processReviewWorkflowForParallel(document, userIds);
//                }
//                break;
//            case ACKNOWLEDGER:
//                if (processType == WorkflowProcessType.SERIAL) {
//                    processAcknowledgeWorkflowForSerial(document, userIds);
//                } else {
//                    processAcknowledgeWorkflowForParallel(document, userIds);
//                }
//                break;
//            default:
//                throw new IllegalArgumentException("Invalid workflow type");
//        }
//    }
//
//    private void processApprovalWorkflowForSerial(DocumentEntity document, List<Long> userIds) {
//        // Implement approval workflow logic
//        // Notify the first approver
//        if (!userIds.isEmpty()) {
//            Long firstApproverId = userIds.get(0);
//            document.setStatus("Pending for approval");
//            notificationService.sendNotificationToUsers(List.of(firstApproverId), document.getId(),
//                    "Document '" + document.getFileName() + "' is pending for your approval.");
//        }
//    }
//
//    private void processApprovalWorkflowForParallel(DocumentEntity document, List<Long> userIds) {
//        // Implement review workflow logic
//        // Notify all reviewers
//        document.setStatus("Pending for approval");
//        notificationService.sendNotificationToUsers(userIds, document.getId(),
//                "Document '" + document.getFileName() + "' is pending for your review.");
//    }
//
//    private void processReviewWorkflowForSerial(DocumentEntity document, List<Long> userIds) {
//        // Implement approval workflow logic
//        // Notify the first approver
//        if (!userIds.isEmpty()) {
//            Long firstApproverId = userIds.get(0);
//            document.setStatus("Pending for reviewer");
//            notificationService.sendNotificationToUsers(List.of(firstApproverId), document.getId(),
//                    "Document '" + document.getFileName() + "' is pending for your approval.");
//        }
//    }
//
//    private void processReviewWorkflowForParallel(DocumentEntity document, List<Long> userIds) {
//        // Implement review workflow logic
//        // Notify all reviewers
//        document.setStatus("Pending for reviewer");
//        notificationService.sendNotificationToUsers(userIds, document.getId(),
//                "Document '" + document.getFileName() + "' is pending for your review.");
//    }
//
//    private void processAcknowledgeWorkflowForSerial(DocumentEntity document, List<Long> userIds) {
//        // Implement approval workflow logic
//        // Notify the first approver
//        if (!userIds.isEmpty()) {
//            Long firstApproverId = userIds.get(0);
//            document.setStatus("Pending for acknowledger");
//            notificationService.sendNotificationToUsers(List.of(firstApproverId), document.getId(),
//                    "Document '" + document.getFileName() + "' is pending for your approval.");
//        }
//    }
//
//
//    private void processAcknowledgeWorkflowForParallel(DocumentEntity document, List<Long> userIds) {
//        // Implement acknowledge workflow logic
//        // Notify all acknowledgers
//        document.setStatus("Pending for acknowledger");
//        notificationService.sendNotificationToUsers(userIds, document.getId(),
//                "Document '" + document.getFileName() + "' is pending for your acknowledgment.");
//    }
//
//
//    public void handleUserAction(Long documentId, Long userId, String action) {
//        DocumentEntity document = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        AutomationWorkflowTemplate template = workflowTemplateRepository.findByRuleName(document.getRuleName())
//                .orElseThrow(() -> new RuntimeException("Workflow template not found"));
//
//        WorkflowType workflowType = template.getWorkflowType();
//        WorkflowProcessType processType = template.getWorkflowProcessType();
//
//        switch (workflowType) {
//            case APPROVAL:
//                handleApproval(document, userId, action, processType);
//                break;
//            case REVIEWER:
//                handleReview(document, userId, action, processType);
//                break;
//            case ACKNOWLEDGER:
//                handleAcknowledgment(document, userId, action, processType);
//                break;
//            default:
//                throw new IllegalArgumentException("Invalid workflow type");
//        }
//    }
//
//    private void handleApproval(DocumentEntity document, Long userId, String action, WorkflowProcessType processType) {
//        if (processType == WorkflowProcessType.SERIAL) {
//            handleSerialApproval(document, userId, action);
//        } else {
//            handleParallelApproval(document, userId, action);
//        }
//    }
//
//    private void handleSerialApproval(DocumentEntity document, Long userId, String action) {
//        if ("rejected".equalsIgnoreCase(action)) {
//            document.setStatus("Rejected");
//            // Close the workflow
//        } else if ("approved".equalsIgnoreCase(action)) {
//            // Move to the next approver or set status to "Approved" if last
//        }
//        documentRepository.save(document);
//    }
//
//    private void handleParallelApproval(DocumentEntity document, Long userId, String action) {
//        // Track approvals and rejections
//        // If any user rejects, set status to "Rejected"
//        // If all users approve, set status to "Approved"
//        documentRepository.save(document);
//    }
//
//    private void handleReview(DocumentEntity document, Long userId, String action, WorkflowProcessType processType) {
//        // Similar logic as handleApproval
//        if (processType == WorkflowProcessType.SERIAL) {
//            handleSerialReview(document, userId, action);
//        } else {
//            handleParallelReview(document, userId, action);
//        }
//    }
//
//
//    private void handleSerialReview(DocumentEntity document, Long userId, String action) {
//        if ("rejected".equalsIgnoreCase(action)) {
//            document.setStatus("Rejected");
//            // Close the workflow
//        } else if ("approved".equalsIgnoreCase(action)) {
//            // Move to the next reviewer or set status to "Reviewed" if last
//        }
//        documentRepository.save(document);
//    }
//
//    private void handleParallelReview(DocumentEntity document, Long userId, String action) {
//        // Track reviews and rejections
//        // If any user rejects, set status to "Rejected"
//        // If all users approve, set status to "Reviewed"
//        documentRepository.save(document);
//    }
//
//
//    private void handleAcknowledgment(DocumentEntity document, Long userId, String action, WorkflowProcessType processType) {
//        if (processType == WorkflowProcessType.SERIAL) {
//            handleSerialAcknowledgment(document, userId, action);
//        } else {
//            handleParallelAcknowledgment(document, userId, action);
//        }
//    }
//
//    private void handleSerialAcknowledgment(DocumentEntity document, Long userId, String action) {
//        if ("rejected".equalsIgnoreCase(action)) {
//            document.setStatus("Rejected");
//            // Close the workflow
//        } else if ("approved".equalsIgnoreCase(action)) {
//            // Move to the next acknowledger or set status to "Acknowledged" if last
//        }
//        documentRepository.save(document);
//    }
//
//    private void handleParallelAcknowledgment(DocumentEntity document, Long userId, String action) {
//        // Track acknowledgments and rejections
//        // If any user rejects, set status to "Rejected"
//        // If all users approve, set status to "Acknowledged"
//        documentRepository.save(document);
//    }
//
//
//}
//
//
//
//
//
//
