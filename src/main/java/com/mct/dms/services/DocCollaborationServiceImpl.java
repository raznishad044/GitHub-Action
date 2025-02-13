package com.mct.dms.services;

import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.apache.commons.beanutils.BeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.mct.dms.constant.Constants;
import com.mct.dms.dto.CollabAuditStatusDto;
import com.mct.dms.entities.DocCollaboration;
import com.mct.dms.entities.DocCollaborationAudit;
import com.mct.dms.exceptions.CustomNotFoundException;
import com.mct.dms.repositories.DocCollaborationAuditRepository;
import com.mct.dms.repositories.DocCollaborationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocCollaborationServiceImpl implements DocCollaborationService {

	private final DocCollaborationRepository docCollaborationRepository;

	private final DocCollaborationAuditRepository docCollaborationAuditRepository;

	@Lazy
	private final DocCollaborationAuditService docCollaborationAuditService;

	private static final Logger log = LoggerFactory.getLogger(DocCollaborationServiceImpl.class);

	// 1 step : use
	/**
	 * insert initial task details
	 */
	@Override
	public DocCollaboration startCollaboration(DocCollaboration docCollaboration)
			throws IllegalAccessException, InvocationTargetException {
		log.info("Starting document collaboration for document: {}", docCollaboration);
		// maually added value in initiate table
		docCollaboration.setStatus(Constants.ACTIVE);
		// Added for Audit Purpose, maually added value in audit table
		docCollaboration.getDocCollabAudit().get(0).setAction(Constants.INPROGRESS);
		docCollaboration.getDocCollabAudit().get(0).setStatus(Constants.ACTIVE);
		DocCollaboration collaboration = docCollaborationRepository.save(docCollaboration);
		return collaboration;
	}

	// 2 STEP : use
	/**
	 * Fetch document details based on doucment id and activeInactiveStatus
	 */

	@Override
	public List<DocCollaborationAudit> getCollabByDucumentIdactiveInactiveStatus(Long documentId,
			String activeInactiveStatus) {
		log.info("Fetching collaboration audit records for document ID: {} with status: {}", documentId,
				activeInactiveStatus);
		try {

			// Validate input parameters
			if (documentId == null || activeInactiveStatus == null || activeInactiveStatus.isBlank()) {
				log.error("Invalid input: documentId or activeInactiveStatus is null/empty");
				throw new IllegalArgumentException("Document ID and status must not be null or empty");
			}

			List<DocCollaborationAudit> docCollaborationAudits = docCollaborationAuditRepository
					.findByDocumentIdAndStatus(documentId, activeInactiveStatus);

			if (docCollaborationAudits.isEmpty()) {
				log.warn("No audit records found for document ID: {} with status: {}", documentId,
						activeInactiveStatus);
			} else {
				log.info("Retrieved {} audit records for document ID: {} with status: {}",
						docCollaborationAudits.size(), documentId, activeInactiveStatus);
			}

			return docCollaborationAudits;
		} catch (Exception e) {
			log.error("Error while fetching audit records for document ID: {} with status: {}. Error: {}", documentId,
					activeInactiveStatus, e.getMessage(), e);
			throw new RuntimeException("Failed to fetch audit records", e);
		}
	}

	// 3 step :use
	/**
	 * 1: save data into audit table 2: find second last entry of the table 3:
	 * update existing second last row data in audit table 4. call to
	 * rejectCollabAuditOperation method
	 * 
	 * @throws InvocationTargetException
	 * @throws IllegalAccessException
	 */

	@Override
	public DocCollaborationAudit addCollabAuditOperation(DocCollaborationAudit docCollaborationAudit)
			throws IllegalAccessException, InvocationTargetException {
		log.info("save audit collaboration details for document: {}", docCollaborationAudit);
		// Added for Audit Purpose, maually added value in audit table
		docCollaborationAudit.setAction(Constants.INPROGRESS);
		docCollaborationAudit.setStatus(Constants.ACTIVE);

		if (docCollaborationAudit.getDocWorklowStatus().equals(Constants.REJECT)) {
			DocCollaborationAudit rejectcollaborationAudit = new DocCollaborationAudit();
			BeanUtils.copyProperties(rejectcollaborationAudit, docCollaborationAudit);
			rejectCollabAuditOperation(rejectcollaborationAudit);
			docCollaborationAudit.setDocWorklowStatus(Constants.EDIT);
		}

		if (docCollaborationAudit.getDocWorklowStatus().equals(Constants.APPROVED)) {
			docCollaborationAudit.setAction(Constants.COMPLETE);
			docCollaborationAudit.setStatus(Constants.INACTIVE);
			updateInitiateStatus(docCollaborationAudit.getDocCollaborationId());

		}
		// save data into audit table
		DocCollaborationAudit collaborationAudit = docCollaborationAuditService
				.saveDocAuditOperation(docCollaborationAudit);

		// find second last entry of the table
		DocCollaborationAudit docCollaborationAudits = docCollaborationAuditRepository.findSecondLastRecordById();
		CollabAuditStatusDto collabAuditStatusDto = new CollabAuditStatusDto();
		if (docCollaborationAudits.getAction().equals(Constants.INPROGRESS)) {
			collabAuditStatusDto.setAction(Constants.COMPLETE);
		}
		if (docCollaborationAudits.getStatus().equals(Constants.ACTIVE)) {
			collabAuditStatusDto.setStatus(Constants.INACTIVE);
		}
		// update existing second last row data in audit table
		updateCollabAuditStatus(collabAuditStatusDto, docCollaborationAudits.getId());
		return collaborationAudit;

	}

	// workflow status for rejection
	public DocCollaborationAudit rejectCollabAuditOperation(DocCollaborationAudit docCollaborationAudit) {
		// Added for Audit Purpose, maually added value in audit table
		docCollaborationAudit.setAction(Constants.INPROGRESS);
		docCollaborationAudit.setStatus(Constants.ACTIVE);

		// save data into audit table
		DocCollaborationAudit collaborationAudit = docCollaborationAuditService
				.saveDocAuditOperation(docCollaborationAudit);
		// find second last entry of the table
		DocCollaborationAudit docCollaborationAudits = docCollaborationAuditRepository.findSecondLastRecordById();
		CollabAuditStatusDto collabAuditStatusDto = new CollabAuditStatusDto();
		if (docCollaborationAudit.getAction().equals(Constants.INPROGRESS)) {
			collabAuditStatusDto.setAction(Constants.COMPLETE);
		}
		if (docCollaborationAudit.getStatus().equals(Constants.ACTIVE)) {
			collabAuditStatusDto.setStatus(Constants.INACTIVE);
		}
		updateCollabAuditStatus(collabAuditStatusDto, docCollaborationAudits.getId());
		return collaborationAudit;
	}

	// 4 step: use
	// use for fetch all audit collaboration
	@Override
	public List<DocCollaborationAudit> getAllCollabAudit() {
		log.info("Fetching collaboration audit records: getAllCollabAudit: {}");
		List<DocCollaborationAudit> docCollaborationAudits = docCollaborationAuditRepository.findAll();
		return docCollaborationAudits;
	}

	// 5 step: use
	// use for fetch all initiate collaboration
	@Override
	public List<DocCollaboration> getAllCollabInitiates() {
		List<DocCollaboration> docCollaborations = docCollaborationRepository.findAll();
		return docCollaborations;
	}

	// use in step 3 add audit collaboration
	// for updatre status and notifiy to observer
	@Override
	public DocCollaborationAudit updateCollabAuditStatus(CollabAuditStatusDto collabAuditStatusDto,
			Long docCollabAuditId) {
		Optional<DocCollaborationAudit> optional = docCollaborationAuditRepository.findById(docCollabAuditId);
		if (optional.isPresent()) {
		}
		DocCollaborationAudit docCollaborationAudits = optional.get();
		docCollaborationAudits.setAction(collabAuditStatusDto.getAction());
		docCollaborationAudits.setStatus(collabAuditStatusDto.getStatus());
		// updateAuditFields(docCollaborationAudits,collabAuditStatusDto);
		DocCollaborationAudit updateAudit = docCollaborationAuditRepository.save(docCollaborationAudits);
		return updateAudit;
	}

	// use in step 3 add audit collaboration
	// for updatre status of Initiate table from Active to Complete

	public DocCollaboration updateInitiateStatus(Long collaborationId) {
		Optional<DocCollaboration> optional = docCollaborationRepository.findById(collaborationId);
		if (optional.isPresent()) {

		}
		DocCollaboration docCollaboration = optional.get();
		docCollaboration.setStatus("COMPLTED");
		// updateAuditFields(docCollaborationAudits,collabAuditStatusDto);
		DocCollaboration updateDocCollaboration = docCollaborationRepository.save(docCollaboration);
		return updateDocCollaboration;

	}

	// not use
	/**
	 *
	 */
	@Override
	public List<DocCollaborationAudit> getCollabAuditByInitiateId(Long initiateId) {
		log.info("Fetching collaboration audit records for initiate ID: {} with status: {}", initiateId);
		return Optional.ofNullable(docCollaborationAuditRepository.findByInitiateId(initiateId))
				.orElse(Collections.emptyList());
	}

	// not use

	@Override
	public List<DocCollaboration> getCollabByStatus(String status) {
		if (status == null || status.isBlank()) {
			throw new IllegalArgumentException("Status cannot be null or empty");
		}
		List<DocCollaboration> collaborations = docCollaborationRepository.findByStatus(status);

		return Optional.of(collaborations).filter(list -> !list.isEmpty())
				.orElseThrow(() -> new CustomNotFoundException("No collaborations found for status: " + status));
	}

}
