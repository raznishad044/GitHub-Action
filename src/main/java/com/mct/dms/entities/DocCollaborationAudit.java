package com.mct.dms.entities;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.mct.dms.constant.Constants;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class DocCollaborationAudit {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long docCollaborationId;
	private Long collaboratorId;
	private String collaboratorLabel; // L-1, L-2, L-3
	private String collaboratorName;
	private List<Long> observers;
	private List<Long> approvers;
	private Long documentId;
	private String documentName;
	private String docVersion;
	private String workflowEditUrl;
	private String workflowReviewUrl;
	private String workflowApprovalUrl;
	private String notify;
	private String status; // active/Inactive
	private String action; // Inprogess/Complete
	private String docWorklowStatus; // Edit, Review, Reject,Approved.
	private String updatedBy = Constants.UPDATED_BY;

	@JsonSerialize(using = LocalDateTimeSerializer.class)
	@JsonDeserialize(using = LocalDateTimeDeserializer.class)
	@Column(nullable = false, updatable = false)
	@CreationTimestamp
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime creationDate;

	@JsonSerialize(using = LocalDateTimeSerializer.class)
	@JsonDeserialize(using = LocalDateTimeDeserializer.class)

	@Column(nullable = false)

	@UpdateTimestamp

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime modifiedDate;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getDocCollaborationId() {
		return docCollaborationId;
	}

	public void setDocCollaborationId(Long docCollaborationId) {
		this.docCollaborationId = docCollaborationId;
	}

	public Long getCollaboratorId() {
		return collaboratorId;
	}

	public void setCollaboratorId(Long collaboratorId) {
		this.collaboratorId = collaboratorId;
	}

	public String getCollaboratorLabel() {
		return collaboratorLabel;
	}

	public void setCollaboratorLabel(String collaboratorLabel) {
		this.collaboratorLabel = collaboratorLabel;
	}

	public String getCollaboratorName() {
		return collaboratorName;
	}

	public void setCollaboratorName(String collaboratorName) {
		this.collaboratorName = collaboratorName;
	}

	public List<Long> getObservers() {
		return observers;
	}

	public void setObservers(List<Long> observers) {
		this.observers = observers;
	}

	public List<Long> getApprovers() {
		return approvers;
	}

	public void setApprovers(List<Long> approvers) {
		this.approvers = approvers;
	}

	public Long getDocumentId() {
		return documentId;
	}

	public void setDocumentId(Long documentId) {
		this.documentId = documentId;
	}

	public String getDocumentName() {
		return documentName;
	}

	public void setDocumentName(String documentName) {
		this.documentName = documentName;
	}

	public String getDocVersion() {
		return docVersion;
	}

	public void setDocVersion(String docVersion) {
		this.docVersion = docVersion;
	}

	public String getWorkflowEditUrl() {
		return workflowEditUrl;
	}

	public void setWorkflowEditUrl(String workflowEditUrl) {
		this.workflowEditUrl = workflowEditUrl;
	}

	public String getWorkflowReviewUrl() {
		return workflowReviewUrl;
	}

	public void setWorkflowReviewUrl(String workflowReviewUrl) {
		this.workflowReviewUrl = workflowReviewUrl;
	}

	public String getWorkflowApprovalUrl() {
		return workflowApprovalUrl;
	}

	public void setWorkflowApprovalUrl(String workflowApprovalUrl) {
		this.workflowApprovalUrl = workflowApprovalUrl;
	}

	public String getNotify() {
		return notify;
	}

	public void setNotify(String notify) {
		this.notify = notify;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	public String getDocWorklowStatus() {
		return docWorklowStatus;
	}

	public void setDocWorklowStatus(String docWorklowStatus) {
		this.docWorklowStatus = docWorklowStatus;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public LocalDateTime getCreationDate() {
		return creationDate;
	}

	public void setCreationDate(LocalDateTime creationDate) {
		this.creationDate = creationDate;
	}

	public LocalDateTime getModifiedDate() {
		return modifiedDate;
	}

	public void setModifiedDate(LocalDateTime modifiedDate) {
		this.modifiedDate = modifiedDate;
	}

	public DocCollaborationAudit(Long id, Long docCollaborationId, Long collaboratorId, String collaboratorLabel,
			String collaboratorName, List<Long> observers, List<Long> approvers, Long documentId, String documentName,
			String docVersion, String workflowEditUrl, String workflowReviewUrl, String workflowApprovalUrl,
			String notify, String status, String action, String docWorklowStatus, String updatedBy,
			LocalDateTime creationDate, LocalDateTime modifiedDate) {
		super();
		this.id = id;
		this.docCollaborationId = docCollaborationId;
		this.collaboratorId = collaboratorId;
		this.collaboratorLabel = collaboratorLabel;
		this.collaboratorName = collaboratorName;
		this.observers = observers;
		this.approvers = approvers;
		this.documentId = documentId;
		this.documentName = documentName;
		this.docVersion = docVersion;
		this.workflowEditUrl = workflowEditUrl;
		this.workflowReviewUrl = workflowReviewUrl;
		this.workflowApprovalUrl = workflowApprovalUrl;
		this.notify = notify;
		this.status = status;
		this.action = action;
		this.docWorklowStatus = docWorklowStatus;
		this.updatedBy = updatedBy;
		this.creationDate = creationDate;
		this.modifiedDate = modifiedDate;
	}

	public DocCollaborationAudit() {
		super();

	}

	@Override
	public String toString() {
		return "DocCollaborationAudit [id=" + id + ", docCollaborationId=" + docCollaborationId + ", collaboratorId="
				+ collaboratorId + ", collaboratorLabel=" + collaboratorLabel + ", collaboratorName=" + collaboratorName
				+ ", observers=" + observers + ", approvers=" + approvers + ", documentId=" + documentId
				+ ", documentName=" + documentName + ", docVersion=" + docVersion + ", workflowEditUrl="
				+ workflowEditUrl + ", workflowReviewUrl=" + workflowReviewUrl + ", workflowApprovalUrl="
				+ workflowApprovalUrl + ", notify=" + notify + ", status=" + status + ", action=" + action
				+ ", docWorklowStatus=" + docWorklowStatus + ", updatedBy=" + updatedBy + ", creationDate="
				+ creationDate + ", modifiedDate=" + modifiedDate + ", getId()=" + getId()
				+ ", getDocCollaborationId()=" + getDocCollaborationId() + ", getCollaboratorId()="
				+ getCollaboratorId() + ", getCollaboratorLabel()=" + getCollaboratorLabel()
				+ ", getCollaboratorName()=" + getCollaboratorName() + ", getObservers()=" + getObservers()
				+ ", getApprovers()=" + getApprovers() + ", getDocumentId()=" + getDocumentId() + ", getDocumentName()="
				+ getDocumentName() + ", getDocVersion()=" + getDocVersion() + ", getWorkflowEditUrl()="
				+ getWorkflowEditUrl() + ", getWorkflowReviewUrl()=" + getWorkflowReviewUrl()
				+ ", getWorkflowApprovalUrl()=" + getWorkflowApprovalUrl() + ", getNotify()=" + getNotify()
				+ ", getStatus()=" + getStatus() + ", getAction()=" + getAction() + ", getDocWorklowStatus()="
				+ getDocWorklowStatus() + ", getUpdatedBy()=" + getUpdatedBy() + ", getCreationDate()="
				+ getCreationDate() + ", getModifiedDate()=" + getModifiedDate() + ", getClass()=" + getClass()
				+ ", hashCode()=" + hashCode() + ", toString()=" + super.toString() + "]";
	}

}