package com.mct.dms.controller;

import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.dto.CollabAuditStatusDto;
import com.mct.dms.entities.DocCollaboration;
import com.mct.dms.entities.DocCollaborationAudit;
import com.mct.dms.exceptions.CustomNotFoundException;
import com.mct.dms.services.DocCollaborationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/collab")
@RequiredArgsConstructor
@Slf4j
public class DocCollaborationController {

	private final DocCollaborationService docCollaborationService;

	private static final Logger logger = LoggerFactory.getLogger(DocCollaborationService.class);
	//use
	
	/**
	 * Insert initial docuemnt data
	 * @param docCollaboration
	 * @return DocCollaboration
	 * @throws IllegalAccessException
	 * @throws InvocationTargetException
	 */
	@PostMapping("/initiate")
	public ResponseEntity<DocCollaboration> startCollaboration(@RequestBody DocCollaboration docCollaboration)
			throws IllegalAccessException, InvocationTargetException {
		DocCollaboration collaboration = docCollaborationService.startCollaboration(docCollaboration);

		return ResponseEntity.ok(collaboration);
	}
	
	
	// use
	/**
	 * fetch docuemnt details based on document_id and status: ACTIVE
	 * @param documentId
	 * @return DocCollaboration
	 */
	@GetMapping()
	public ResponseEntity<List<DocCollaborationAudit>> getCollabByDucumentIdactiveInactiveStatus(@RequestParam Long documentId, @RequestParam String activeInactiveStatus) {
		try {
			List<DocCollaborationAudit> collaborations = docCollaborationService.getCollabByDucumentIdactiveInactiveStatus(documentId,activeInactiveStatus);
			return ResponseEntity.ok(collaborations);
		} catch (Exception e) {
			logger.error("Error fetching collaboration for document ID {}: {}", documentId, e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
		}
	}

	// use
	
	/**
	 * Insert audit details into audit table
	 * @param docCollaborationAudit
	 * @return DocCollaborationAudit
	 * @throws InvocationTargetException 
	 * @throws IllegalAccessException 
	 */
	@PostMapping("audit")
	public ResponseEntity<DocCollaborationAudit> addCollabAuditOperation(@RequestBody DocCollaborationAudit docCollaborationAudit) throws IllegalAccessException, InvocationTargetException {
		DocCollaborationAudit addCollabAudit = docCollaborationService.addCollabAuditOperation(docCollaborationAudit);
		return ResponseEntity.ok(addCollabAudit);
	}
	
	//use
	/**
	 * fetch audit report 
	 * @return List<DocCollaborationAudit>
	 */
	
	@GetMapping("/all-audit")
	public ResponseEntity<List<DocCollaborationAudit>> getAllCollabAudit() {
		try {
			List<DocCollaborationAudit> allCollabAudit = docCollaborationService.getAllCollabAudit();
			return ResponseEntity.ok(allCollabAudit);
		} catch (Exception e) {
			logger.error("Error fetching collaboration  audit  method getAllCollabAudit {}: {}",  e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
		}
	}
	
	
	//use
		/**
		 * fetch all initiate report 
		 * @return List<DocCollaboration>
		 */
		
	
	@GetMapping("/all-initiate")
	public ResponseEntity<List<DocCollaboration>> getAllCollabInitiates() {
		try {
			List<DocCollaboration> allCollabIntiate = docCollaborationService.getAllCollabInitiates();
			return ResponseEntity.ok(allCollabIntiate);
		} catch (Exception e) {
			logger.error("Error fetching collaboration  audit  method getAllCollabInitiates {}: {}",  e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
		}
	}
	
	
	
	
	/*
	 * // not use
	 * 
	 * @PostMapping("/audit") public ResponseEntity<String>
	 * addCollabAudit(@RequestBody DocCollaborationAudit docCollaborationAudit)
	 * throws IllegalAccessException, InvocationTargetException {
	 * docCollaborationService.addCollabAudit(docCollaborationAudit); return new
	 * ResponseEntity<>("Add collab audit successfully", HttpStatus.OK);
	 * 
	 * }
	 */	
	

	
	// not use
	/**
	 * @param initiateId
	 * @return
	 */
	@GetMapping("/audit/{initiateId}")
	public ResponseEntity<List<DocCollaborationAudit>> getCollabAuditByInitiateId(@PathVariable Long initiateId) {
		try {
			List<DocCollaborationAudit> collaborations = docCollaborationService.getCollabAuditByInitiateId(initiateId);
			return ResponseEntity.ok(collaborations);
		} catch (Exception e) {
			logger.error("Error fetching collaboration  audit for initiate ID {}: {}", initiateId, e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
		}
	}


	// update audit status
	@PatchMapping("/audit-status/{docCollabAuditId}")
	public ResponseEntity<DocCollaborationAudit> updateCollabAuditStatus(@RequestBody CollabAuditStatusDto collabAuditStatusDto,
			@PathVariable Long docCollabAuditId) {
		DocCollaborationAudit response = docCollaborationService.updateCollabAuditStatus(collabAuditStatusDto, docCollabAuditId);
		return ResponseEntity.ok(response);
	}

	
	
	
	// not use
	/**
	 * Fetch list of active document task
	 * @param status
	 * @return DocCollaboration
	 */
	@GetMapping("/status/{status}")
	public ResponseEntity<List<DocCollaboration>> getCollabByStatus(@PathVariable String status) {
		try {
			List<DocCollaboration> collaborations = docCollaborationService.getCollabByStatus(status);
			return ResponseEntity.ok(collaborations);
		} catch (CustomNotFoundException e) {
			logger.warn("No collaborations found for status '{}': {}", status, e.getMessage());
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.emptyList());
		} catch (Exception e) {
			logger.error("Unexpected error fetching collaborations for status '{}': {}", status, e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}

}
