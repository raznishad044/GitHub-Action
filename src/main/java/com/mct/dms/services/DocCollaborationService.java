package com.mct.dms.services;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

import com.mct.dms.dto.CollabAuditStatusDto;
import com.mct.dms.entities.DocCollaboration;
import com.mct.dms.entities.DocCollaborationAudit;

public interface DocCollaborationService {

	DocCollaboration startCollaboration(DocCollaboration docCollaboration) throws IllegalAccessException, InvocationTargetException;

	String addCollabAudit(DocCollaborationAudit docCollaborationAudit)
			throws IllegalAccessException, InvocationTargetException;

	List<DocCollaborationAudit> getCollabByDucumentIdactiveInactiveStatus(Long collabId, String activeInactiveStatus);

	//DocCollaborationAudit updateCollabAuditStatus(DocCollaborationAudit docCollaborationAudit);

	List<DocCollaborationAudit> getCollabAuditByInitiateId(Long initiateId);

	List<DocCollaboration> getCollabByStatus(String status);

	DocCollaborationAudit updateCollabAuditStatus(CollabAuditStatusDto collabAuditStatusDto, Long initiateId);

	DocCollaborationAudit addCollabAuditOperation(DocCollaborationAudit docCollaborationAudit) throws IllegalAccessException, InvocationTargetException;

	List<DocCollaborationAudit> getAllCollabAudit();

	List<DocCollaboration> getAllCollabInitiates();

	//String updateCollabAuditStatus(Long docCollaborationId, String action, String status);

}