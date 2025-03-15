package com.mct.dms.requestDto;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

public class AutomationAssignWorkflowRequest {

    private Long documentId;
    private Long workflowTemplateId;
    private Long initiatorUserId;
    private MultipartFile file;
    private Long folderId;

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public Long getWorkflowTemplateId() {
        return workflowTemplateId;
    }

    public void setWorkflowTemplateId(Long workflowTemplateId) {
        this.workflowTemplateId = workflowTemplateId;
    }

    public Long getInitiatorUserId() {
        return initiatorUserId;
    }

    public void setInitiatorUserId(Long initiatorUserId) {
        this.initiatorUserId = initiatorUserId;
    }

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }

    public Long getFolderId() {
        return folderId;
    }

    public void setFolderId(Long folderId) {
        this.folderId = folderId;
    }

    public AutomationAssignWorkflowRequest(Long documentId, Long workflowTemplateId, Long initiatorUserId, MultipartFile file, Long folderId) {
        this.documentId = documentId;
        this.workflowTemplateId = workflowTemplateId;
        this.initiatorUserId = initiatorUserId;
        this.file = file;
        this.folderId = folderId;
    }

    public AutomationAssignWorkflowRequest() {
    }

    @Override
    public String toString() {
        return "AutomationAssignWorkflowRequest{" +
                "documentId=" + documentId +
                ", workflowTemplateId=" + workflowTemplateId +
                ", initiatorUserId=" + initiatorUserId +
                ", file=" + file +
                ", folderId=" + folderId +
                '}';
    }
}
