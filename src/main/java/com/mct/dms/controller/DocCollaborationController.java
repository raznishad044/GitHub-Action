package com.mct.dms.controller;

import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.constant.Constants;
import com.mct.dms.dto.CollabResponse;
import com.mct.dms.entities.DocCollaboration;
import com.mct.dms.entities.DocCollaborationAudit;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.repositories.DocCollaborationRepository;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.services.DocCollaborationService;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/collab")
@RequiredArgsConstructor
@Slf4j
public class DocCollaborationController {

	private final DocCollaborationService docCollaborationService;
	private final DocumentRepository documentRepository;
	private final DocCollaborationRepository docCollaborationRepository;

	private static final Logger logger = LoggerFactory.getLogger(DocCollaborationController.class);
	// 1 step : use

	/**
	 * Insert initial docuemnt data
	 * 
	 * @param docCollaboration
	 * @return DocCollaboration
	 * @throws IllegalAccessException
	 * @throws InvocationTargetException
	 */
	@PostMapping("/initiate")
	public ResponseEntity<CollabResponse<DocCollaboration>> startCollaboration(
			@RequestBody DocCollaboration docCollaboration) throws IllegalAccessException, InvocationTargetException {
		logger.info("Initiating collaboration for document: {}", docCollaboration);
		DocCollaboration collaborationById = docCollaborationRepository
				.findCollabInitiateByDocId(docCollaboration.getDocumentId());
		if (collaborationById != null && collaborationById.getDocumentId().equals(docCollaboration.getDocumentId())) {
			throw new RuntimeException(
					"Collaboration already existed for Document ID: " + docCollaboration.getDocumentId());
		}

		Optional<DocumentEntity> optional = documentRepository.findById(docCollaboration.getDocumentId());
		DocumentEntity docEntity = optional.orElseThrow(() -> new EntityNotFoundException(
				"Document with ID " + docCollaboration.getDocumentId() + " not found."));

		CollabResponse<DocCollaboration> response = new CollabResponse<DocCollaboration>();
		DocCollaboration collabInitiateByDocId = docCollaborationService
				.getCollabInitiateByDocId(docCollaboration.getDocumentId());
		if (collabInitiateByDocId != null && collabInitiateByDocId.getStatus().equals(Constants.ACTIVE)) {
			response.setData(collabInitiateByDocId);
			response.setStatus(HttpStatus.PRECONDITION_FAILED);
			response.setStatusCode(412);
			response.setMessage(
					"A Collaboration is already running for Document ID:" + docCollaboration.getDocumentId());
		} else {
			DocCollaboration collaboration = docCollaborationService.startCollaboration(docCollaboration);
			response.setData(collaboration);
			response.setStatus(HttpStatus.OK);
			response.setStatusCode(200);
			response.setMessage("A Collaboration is created for Document ID:" + docCollaboration.getDocumentId());
		}
		return ResponseEntity.ok().body(response);
	}

	// 4.step : use

	/**
	 * Insert audit details into audit table
	 * 
	 * @param docCollaborationAudit
	 * @return DocCollaborationAudit
	 * @throws InvocationTargetException
	 * @throws IllegalAccessException
	 */

	@PostMapping("/audit")
	public ResponseEntity<CollabResponse<DocCollaborationAudit>> addCollabAuditOperation(
			@RequestBody DocCollaborationAudit docCollaborationAudit)
			throws IllegalAccessException, InvocationTargetException {

		logger.info("Adding audit collaboration for document ID: {}", docCollaborationAudit.getDocumentId());

		CollabResponse<DocCollaborationAudit> response = new CollabResponse<>();

		String status = docCollaborationAudit.getDocWorklowStatus();

		if (!isValidWorkflowStatus(status)) {
			response.setData(docCollaborationAudit);
			response.setStatus(HttpStatus.BAD_REQUEST);
			response.setStatusCode(400);
			response.setMessage("Invalid workflow status. Please provide a valid workflow status.");
		} else {
			DocCollaborationAudit addCollabAudit = docCollaborationService
					.addCollabAuditOperation(docCollaborationAudit);
			response.setData(addCollabAudit);
			response.setStatus(HttpStatus.OK);
			response.setStatusCode(200);
			response.setMessage("Collaboration audit workflow successfully created.");
		}

		return ResponseEntity.status(response.getStatus()).body(response);
	}

	/**
	 * Checks if the given workflow status is invalid.
	 */
	private boolean isValidWorkflowStatus(String status) {
		return status != null && (Constants.REVIEW.equals(status) || Constants.REJECT.equals(status)
				|| Constants.APPROVED.equals(status));
	}

	// optional: use
	/**
	 * fetch audit report
	 * 
	 * @return List<DocCollaborationAudit>
	 */

	@GetMapping("/all-audit")
	public ResponseEntity<List<DocCollaborationAudit>> getAllCollabAudit() {
		try {
			List<DocCollaborationAudit> allCollabAudit = docCollaborationService.getAllCollabAudit();
			return ResponseEntity.ok(allCollabAudit);
		} catch (Exception e) {
			logger.error("Error fetching collaboration  audit  method getAllCollabAudit {}: {}", e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
		}
	}

	// optional: use
	/**
	 * fetch all initiate report
	 * 
	 * @return List<DocCollaboration>
	 */

	@GetMapping("/all-initiate")
	public ResponseEntity<List<DocCollaboration>> getAllCollabInitiates() {
		try {
			List<DocCollaboration> allCollabIntiate = docCollaborationService.getAllCollabInitiates();
			return ResponseEntity.ok(allCollabIntiate);
		} catch (Exception e) {
			logger.error("Error fetching collaboration initiates  method getAllCollabInitiates {}: {}", e.getMessage(),
					e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
		}
	}

	// step 2: use
	@GetMapping("/initiate/docid/{docId}")
	public ResponseEntity<CollabResponse<DocCollaboration>> getCollabInitiateByDocId(@PathVariable Long docId) {
		CollabResponse<DocCollaboration> response = new CollabResponse<DocCollaboration>();
		try {
			DocCollaboration collabInitiateByDocId = docCollaborationService.getCollabInitiateByDocId(docId);
			if (collabInitiateByDocId != null && collabInitiateByDocId.getStatus().equals(Constants.ACTIVE)) {
				response.setData(collabInitiateByDocId);
				response.setStatus(HttpStatus.OK);
				response.setStatusCode(200);
				response.setMessage("A Collaboration is already running for Document ID:" + docId);
				return ResponseEntity.ok(response);
			} else {
				response.setData(null);
				response.setStatus(HttpStatus.BAD_REQUEST);
				response.setStatusCode(400);
				response.setMessage("No Collaboration exists for Document ID:" + docId);
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);

			}

		} catch (Exception e) {
			logger.error("Error fetching collaboration initiates  method getCollabInitiateByDocId {}: {}",
					e.getMessage(), e);
			response.setMessage("\"Error fetching collaboration initiate for Document ID:" + docId);
			response.setData(null);
			response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
			response.setStatusCode(500);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}

	}

	// step 3: use
	@GetMapping("/audit/docid/{docId}")
	public ResponseEntity<CollabResponse<List<DocCollaborationAudit>>> getCollabAuditByDocId(@PathVariable Long docId) {
		CollabResponse<List<DocCollaborationAudit>> response = new CollabResponse<List<DocCollaborationAudit>>();
		try {
			DocCollaboration collabInitiateByDocId = docCollaborationService.getCollabInitiateByDocId(docId);
			if (collabInitiateByDocId != null && collabInitiateByDocId.getStatus().equals(Constants.ACTIVE)) {
				List<DocCollaborationAudit> docCollaborationAudits = docCollaborationService
						.getCollabAuditByInitiateId(collabInitiateByDocId.getId());

				response.setData(docCollaborationAudits);
				response.setStatus(HttpStatus.OK);
				response.setStatusCode(200);
				response.setMessage("Collaboration Audit details of Document ID:" + docId);
				return ResponseEntity.ok(response);
			} else {
				response.setData(null);
				response.setStatus(HttpStatus.BAD_REQUEST);
				response.setStatusCode(400);
				response.setMessage("No Audit details as there's No Collaboration exists for Document ID:" + docId);
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
			}

		} catch (Exception e) {
			logger.error("Error fetching collaboration audit details  method getCollabAuditByDocId {}: {}",
					e.getMessage(), e);
			response.setMessage("\"Error fetching collaboration audit details for Document ID:" + docId);
			response.setData(null);
			response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
			response.setStatusCode(500);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	// use for filter by status,docId and collaborationId

	@GetMapping("/audit/filter")
	public ResponseEntity<CollabResponse<List<DocCollaborationAudit>>> getCollabAuditFilterByValue(

			@RequestParam(required = false) Long docId, @RequestParam(required = false) Long initiateId,
			@RequestParam(required = false) String status) {

		CollabResponse<List<DocCollaborationAudit>> response = new CollabResponse<>();

		try {
			List<DocCollaborationAudit> collaborationAudit = docCollaborationService.getCollabAuditFilterByValue(docId,
					initiateId, status);

			if (collaborationAudit == null || collaborationAudit.isEmpty()) {
				response.setData(null);
				response.setStatus(HttpStatus.NOT_FOUND);
				response.setStatusCode(404);
				response.setMessage("No audit details found for the given filter values: docId=" + docId
						+ ", initiateId=" + initiateId + ", status=" + status);
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
			}

			// Validate if any audit entry matches the required criteria
			boolean isValidAudit = collaborationAudit.stream()
					.anyMatch(audit -> (audit.getDocumentId() != null || audit.getDocCollaborationId() != null)
							|| status.equals(audit.getStatus()));

			if (isValidAudit) {
				response.setData(collaborationAudit);
				response.setStatus(HttpStatus.OK);
				response.setStatusCode(200);
				response.setMessage("Collaboration audit details retrieved successfully for: docId=" + docId
						+ ", initiateId=" + initiateId + ", status=" + status);
				return ResponseEntity.ok(response);
			} else {
				response.setData(null);
				response.setStatus(HttpStatus.NO_CONTENT);
				response.setStatusCode(204);
				response.setMessage("No matching audit details found for: docId=" + docId + ", initiateId=" + initiateId
						+ ", status=" + status);
				return ResponseEntity.status(HttpStatus.NO_CONTENT).body(response);
			}

		} catch (Exception e) {
			logger.error("Error fetching collaboration audit details for docId={}, initiateId={}, status={}: {}", docId,
					initiateId, status, e.getMessage(), e);

			response.setMessage("Error fetching collaboration audit details for: docId=" + docId + ", initiateId="
					+ initiateId + ", status=" + status);
			response.setData(null);
			response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
			response.setStatusCode(500);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

}
