package com.mct.dms.entities;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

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
import jakarta.validation.constraints.Pattern;

@Entity
public class DocCollaboration {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long initiatorId;
	private String initiatorName;
	private Long documentId;
	private String documentName;
	private List<Long> observers;
	@JdbcTypeCode(SqlTypes.JSON) // Instructs Hibernate to treat this as a JSON field
	@Column(columnDefinition = "JSON") // Optional: Ensure correct column type in the DB
	private HashMap<String, Long> collaborators;
	private List<Long> approvers;
	private String notify;
	private String docVersion;
	@Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
	private String status;
	private String createdBy = Constants.CREATED_BY;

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

	public Long getInitiatorId() {
		return initiatorId;
	}

	public void setInitiatorId(Long initiatorId) {
		this.initiatorId = initiatorId;
	}

	public String getInitiatorName() {
		return initiatorName;
	}

	public void setInitiatorName(String initiatorName) {
		this.initiatorName = initiatorName;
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

	public List<Long> getObservers() {
		return observers;
	}

	public void setObservers(List<Long> observers) {
		this.observers = observers;
	}

	public HashMap<String, Long> getCollaborators() {
		return collaborators;
	}

	public void setCollaborators(HashMap<String, Long> collaborators) {
		this.collaborators = collaborators;
	}

	public List<Long> getApprovers() {
		return approvers;
	}

	public void setApprovers(List<Long> approvers) {
		this.approvers = approvers;
	}

	public String getNotify() {
		return notify;
	}

	public void setNotify(String notify) {
		this.notify = notify;
	}

	public String getDocVersion() {
		return docVersion;
	}

	public void setDocVersion(String docVersion) {
		this.docVersion = docVersion;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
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

	public DocCollaboration(Long initiatorId, Long id, String initiatorName, Long documentId, String documentName, List<Long> observers, HashMap<String, Long> collaborators, List<Long> approvers, String notify, String docVersion, String status, String createdBy, LocalDateTime creationDate, LocalDateTime modifiedDate) {
		this.initiatorId = initiatorId;
		this.id = id;
		this.initiatorName = initiatorName;
		this.documentId = documentId;
		this.documentName = documentName;
		this.observers = observers;
		this.collaborators = collaborators;
		this.approvers = approvers;
		this.notify = notify;
		this.docVersion = docVersion;
		this.status = status;
		this.createdBy = createdBy;
		this.creationDate = creationDate;
		this.modifiedDate = modifiedDate;
	}

	public DocCollaboration() {
	}

	@Override
	public String toString() {
		return "DocCollaboration{" +
				"id=" + id +
				", initiatorId=" + initiatorId +
				", initiatorName='" + initiatorName + '\'' +
				", documentId=" + documentId +
				", documentName='" + documentName + '\'' +
				", observers=" + observers +
				", collaborators=" + collaborators +
				", approvers=" + approvers +
				", notify='" + notify + '\'' +
				", docVersion='" + docVersion + '\'' +
				", status='" + status + '\'' +
				", createdBy='" + createdBy + '\'' +
				", creationDate=" + creationDate +
				", modifiedDate=" + modifiedDate +
				'}';
	}

}