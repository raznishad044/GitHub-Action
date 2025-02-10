package com.mct.dms.services;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import javax.print.Doc;

import org.apache.commons.beanutils.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.mct.dms.constant.Constants;
import com.mct.dms.dto.CollabAuditStatusDto;
import com.mct.dms.entities.DocCollaboration;
import com.mct.dms.entities.DocCollaborationAudit;
import com.mct.dms.exceptions.CustomNotFoundException;
import com.mct.dms.repositories.DocCollaborationAuditRepository;
import com.mct.dms.repositories.DocCollaborationRepository;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocCollaborationServiceImpl implements DocCollaborationService {

	private final DocCollaborationRepository docCollaborationRepository;

	private final DocCollaborationAuditRepository docCollaborationAuditRepository;
	
	private final DocCollaborationAuditRepository docAuditRepository;
	@Lazy
	private final DocCollaborationAuditService docCollaborationAuditService;
	
	
	//@PersistenceContext
   // private EntityManager entityManager;

	// @Transactional
	/**
	 *insert initial task details
	 */
	@Override
	public DocCollaboration startCollaboration(DocCollaboration docCollaboration)
			throws IllegalAccessException, InvocationTargetException {
		//Added for Audit Purpose, maually added value in audit table
		docCollaboration.getDocCollabAudit().get(0).setAction("INPROGRESS");
		docCollaboration.getDocCollabAudit().get(0).setStatus("ACTIVE");
		
		DocCollaboration collaboration = docCollaborationRepository.save(docCollaboration);
		// addCollabAudit(docCollaboration.getDocCollabAudit());
		return collaboration;
	}

	/**
	 * insert audit details of task
	 */
	@Override
	public String addCollabAudit(DocCollaborationAudit docCollaborationAudit)
			throws IllegalAccessException, InvocationTargetException {
		Optional<DocCollaboration> docCollabOpt = docCollaborationRepository
				.findById(docCollaborationAudit.getDocCollaborationId());

		if (docCollabOpt.isPresent()) {
			DocCollaboration docCollab = docCollabOpt.get();
			DocCollaborationAudit audit = new DocCollaborationAudit();
			BeanUtils.copyProperties(audit, docCollaborationAudit);
			List<DocCollaborationAudit> audits = new ArrayList<DocCollaborationAudit>();
			audits.add(audit);
			// docCollab.getDocCollabAudit().addAll(audits);
			docCollab.getDocCollabAudit();
			docCollaborationRepository.saveAndFlush(docCollab);
		}
		return "Collab audit add successfully";

	}

	/**
	 * Fetch document details based on doucment id and activeInactiveStatus
	 */
	@Override
	public List<DocCollaborationAudit> getCollabByDucumentIdactiveInactiveStatus(Long documentId, String activeInactiveStatus) {
		
		List<DocCollaborationAudit> docCollaborationAudit = docCollaborationAuditRepository.findByDocumentIdAndStatus(documentId, activeInactiveStatus);
		return docCollaborationAudit;
		
		
		
	//	return Optional.ofNullable(docCollaborationAuditRepository.findByDocumentIdAndStatus(documentId,activeInactiveStatus))
			//	.orElse(Collections.emptyList());
	}
	
	/*
	 * private void updateAuditFields(DocCollaborationAudit audit,
	 * CollabAuditStatusDto dto) { // audit.setFileUrl(dto.getFileUrl()); //
	 * audit.setNotify(dto.getNotify()); audit.setAction(dto.getAction());
	 * audit.setStatus(dto.getStatus()); }
	 */
	/**
	 * 1: save data into audit table
	 * 2: find second last entry of the table
	 * 3: update existing second last row data in audit table
	 * @throws InvocationTargetException 
	 * @throws IllegalAccessException 
	 */
	@Override
	//@Transactional
	public DocCollaborationAudit addCollabAuditOperation(DocCollaborationAudit docCollaborationAudit) throws IllegalAccessException, InvocationTargetException {
		//Added for Audit Purpose, maually added value in audit table
		docCollaborationAudit.setAction(Constants.INPROGRESS);
		docCollaborationAudit.setStatus(Constants.ACTIVE);
		
		if(docCollaborationAudit.getDocWorklowStatus().equals(Constants.REJECT)) {
			DocCollaborationAudit rejectcollaborationAudit = new DocCollaborationAudit();
			BeanUtils.copyProperties(rejectcollaborationAudit, docCollaborationAudit);
			rejectCollabAuditOperation(rejectcollaborationAudit);
			docCollaborationAudit.setDocWorklowStatus(Constants.EDIT);
		}
		
		if(docCollaborationAudit.getDocWorklowStatus().equals(Constants.APPROVED)){
			docCollaborationAudit.setAction(Constants.COMPLETE);
			docCollaborationAudit.setStatus(Constants.INACTIVE);
			updateInitiateStatus(docCollaborationAudit.getDocCollaborationId());
			
		}
		
		
		//save data into audit table
		
		DocCollaborationAudit collaborationAudit=docCollaborationAuditService.saveDocAuditOperation(docCollaborationAudit);
		
		
	//	DocCollaborationAudit collaborationAudit = docCollaborationAuditRepository.save(docCollaborationAudit);
		//find second last entry of the table
		DocCollaborationAudit  docCollaborationAudits	= docCollaborationAuditRepository.findSecondLastRecordById();
		CollabAuditStatusDto collabAuditStatusDto = new CollabAuditStatusDto();
		String action = "INPROGRESS";
		String status = "ACTIVE";
	//	String workFlowStatus ="REJECT";
		if (docCollaborationAudits.getAction().equals(action)) {
			collabAuditStatusDto.setAction("COMPLETE");
		}
		if (docCollaborationAudits.getStatus().equals(status)) {
			collabAuditStatusDto.setStatus("INACTIVE");
		}
		
        //update existing second last row data in audit table
		updateCollabAuditStatus(collabAuditStatusDto, docCollaborationAudits.getId() );
		//entityManager.flush();
		
		
		return collaborationAudit;

	}

	
	
	// workflow status for rejection
	//@Transactional(propagation = Propagation.REQUIRES_NEW)
	public DocCollaborationAudit rejectCollabAuditOperation(DocCollaborationAudit docCollaborationAudit) {
		//Added for Audit Purpose, maually added value in audit table
		docCollaborationAudit.setAction("INPROGRESS");
		docCollaborationAudit.setStatus("ACTIVE");
		//docCollaborationAudit.setDocWorklowStatus("EDIT");
		
		// new
	//	DocCollaborationAudit response=addCollabAuditOperationForReject( docCollaborationAudit);
		//save data into audit table
		DocCollaborationAudit collaborationAudit = docCollaborationAuditService.saveDocAuditOperation(docCollaborationAudit);
		//entityManager.flush();
		//find second last entry of the table
		DocCollaborationAudit  docCollaborationAudits	= docCollaborationAuditRepository.findSecondLastRecordById();
		CollabAuditStatusDto collabAuditStatusDto = new CollabAuditStatusDto();
		String action = "INPROGRESS";
		String status = "ACTIVE";
		if (docCollaborationAudit.getAction().equals(action)) {
			collabAuditStatusDto.setAction("COMPLETE");
		}
		if (docCollaborationAudit.getStatus().equals(status)) {
			collabAuditStatusDto.setStatus("INACTIVE");
		}
		
        updateCollabAuditStatus(collabAuditStatusDto, docCollaborationAudits.getId() );
        
		return collaborationAudit;
		
	

	}

public 	DocCollaborationAudit addCollabAuditOperationForReject( DocCollaborationAudit docCollaborationAudit) {
	
	DocCollaborationAudit audit=docAuditRepository.save(docCollaborationAudit);
	
	return audit;
}
	
	
	// for updatre status and notifiy to observer

	/*
	 * @Override public DocCollaborationAudit
	 * updateCollabAuditStatus(DocCollaborationAudit docCollaborationAudit) {
	 * DocCollaborationAudit docCollaborationAuditStutus =
	 * docCollaborationAuditRepository.save(docCollaborationAudit); return
	 * docCollaborationAuditStutus; }
	 */

	/**
	 *
	 */
	@Override
	public List<DocCollaborationAudit> getCollabAuditByInitiateId(Long initiateId) {

		return Optional.ofNullable(docCollaborationAuditRepository.findByInitiateId(initiateId))
				.orElse(Collections.emptyList());
	}

	@Override
	public List<DocCollaboration> getCollabByStatus(String status) {
		if (status == null || status.isBlank()) {
			throw new IllegalArgumentException("Status cannot be null or empty");
		}

		List<DocCollaboration> collaborations = docCollaborationRepository.findByStatus(status);

		return Optional.of(collaborations).filter(list -> !list.isEmpty())
				.orElseThrow(() -> new CustomNotFoundException("No collaborations found for status: " + status));
	}

	// for updatre status and notifiy to observer
	@Override
//	@Transactional
	public DocCollaborationAudit updateCollabAuditStatus(CollabAuditStatusDto collabAuditStatusDto, Long docCollabAuditId) {
		Optional<DocCollaborationAudit> optional= docCollaborationAuditRepository.findById(docCollabAuditId);
		if(optional.isPresent()) {
			
		}
		 DocCollaborationAudit docCollaborationAudits = optional.get();
		 docCollaborationAudits.setAction(collabAuditStatusDto.getAction());
		 docCollaborationAudits.setStatus(collabAuditStatusDto.getStatus());
	//	 updateAuditFields(docCollaborationAudits,collabAuditStatusDto);
		DocCollaborationAudit updateAudit=docCollaborationAuditRepository.save(docCollaborationAudits);
		return updateAudit;
	}

	// for updatre status of Initiate table from Active to Complete
		
	public DocCollaboration updateInitiateStatus(Long collaborationId) {
			Optional<DocCollaboration> optional= docCollaborationRepository.findById(collaborationId);
			if(optional.isPresent()) {
				
			}
			DocCollaboration docCollaboration = optional.get();
			docCollaboration.setStatus("COMPLTED");
		//	 updateAuditFields(docCollaborationAudits,collabAuditStatusDto);
			DocCollaboration updateDocCollaboration=docCollaborationRepository.save(docCollaboration);
			return updateDocCollaboration;
		
		}

	@Override
	public List<DocCollaborationAudit> getAllCollabAudit() {
		 List<DocCollaborationAudit> docCollaborationAudits= docCollaborationAuditRepository.findAll();
		return docCollaborationAudits;
	}
	
	
// use for  fetch all initiate collaboration
	@Override
	public List<DocCollaboration> getAllCollabInitiates() {
		List<DocCollaboration>docCollaborations =docCollaborationRepository.findAll();
		return docCollaborations;
	}
	}
	
	

