package com.mct.dms.entities;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.mct.dms.constant.Constants;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class DocCollaborationAudit {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	// private Long workflowInitiateId;

	// private List<Long> observers; // Who started the collaboration
	// private HashMap<String,Long> collaborators;//L1,Ram(1), L2,Ramesh(2)
	// private List<Long> approvers;
	// @JsonIgnore
	private Long docCollaborationId;
	// private Long workflowInitiateId; // startcollabid
	private Long collaboratorId;// L1, L2,L3
	private String collaboratorName;
	private Long observerId;
	private Long documentId;
	private Long approverId;
	private String fileUrl;
	private String notify;
	private String status; // active/Inactive
	private String action; // Inprogess/Complete

	private String docWorklowStatus; // Edit, Review, Approved.

	private String updatedBy = Constants.UPDATED_BY;

	@JsonSerialize(using = LocalDateTimeSerializer.class)
//	@JsonDeserialize(using = LocalDateTimeDeserializer.class)
	@Column(nullable = false, updatable = false)
	@CreationTimestamp
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime creationDate;

	@JsonSerialize(using = LocalDateTimeSerializer.class)
	// @JsonDeserialize(using = LocalDateTimeDeserializer.class)
	@Column(nullable = false)
	@UpdateTimestamp
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime modifiedDate;

}