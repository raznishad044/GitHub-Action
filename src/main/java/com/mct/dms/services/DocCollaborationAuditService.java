package com.mct.dms.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.mct.dms.entities.DocCollaborationAudit;
import com.mct.dms.repositories.DocCollaborationAuditRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocCollaborationAuditService {
	private final DocCollaborationAuditRepository docCollaborationAuditRepository;

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public DocCollaborationAudit saveDocAuditOperation(DocCollaborationAudit docCollaborationAudit) {
				return docCollaborationAuditRepository.save(docCollaborationAudit);
	}
}
