package com.mct.dms.services;

import com.mct.dms.entities.DocCollaboration;
import com.mct.dms.entities.DocCollaborationAudit;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

public interface DocCollaborationService {
	DocCollaboration startCollaboration(DocCollaboration docCollaboration)
			throws IllegalAccessException, InvocationTargetException;

	List<DocCollaborationAudit> getCollabAuditByInitiateId(Long initiateId);

	DocCollaborationAudit addCollabAuditOperation(DocCollaborationAudit docCollaborationAudit)
			throws IllegalAccessException, InvocationTargetException;

	List<DocCollaborationAudit> getAllCollabAudit();

	List<DocCollaboration> getAllCollabInitiates();

	DocCollaboration getCollabInitiateByDocId(Long docId);

	List<DocCollaborationAudit> getCollabAuditFilterByValue(Long docId, Long initiateId, String status);

}