package com.mct.dms.services;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

import com.mct.dms.dto.CollabAuditStatusDto;
import com.mct.dms.entities.DocCollaboration;
import com.mct.dms.entities.DocCollaborationAudit;

public interface DocCollaborationService {

	DocCollaboration startCollaboration(DocCollaboration docCollaboration)
			throws IllegalAccessException, InvocationTargetException;
	
	List<DocCollaborationAudit> getCollabByDucumentIdactiveInactiveStatus(Long collabId, String activeInactiveStatus);

	//String addCollabAudit(DocCollaborationAudit docCollaborationAudit)throws IllegalAccessException, InvocationTargetException;


	List<DocCollaborationAudit> getCollabAuditByInitiateId(Long initiateId);

	List<DocCollaboration> getCollabByStatus(String status);


	DocCollaborationAudit addCollabAuditOperation(DocCollaborationAudit docCollaborationAudit)
			throws IllegalAccessException, InvocationTargetException;

	List<DocCollaborationAudit> getAllCollabAudit();

	List<DocCollaboration> getAllCollabInitiates();

	DocCollaborationAudit updateCollabAuditStatus(CollabAuditStatusDto collabAuditStatusDto, Long docCollabAuditId);

}