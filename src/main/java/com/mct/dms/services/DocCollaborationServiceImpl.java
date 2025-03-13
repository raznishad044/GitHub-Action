package com.mct.dms.services;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mct.dms.constant.Constants;
import com.mct.dms.entities.DocCollaboration;
import com.mct.dms.entities.DocCollaborationAudit;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.DocCollaborationAuditRepository;
import com.mct.dms.repositories.DocCollaborationRepository;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocCollaborationServiceImpl implements DocCollaborationService {
	
	@Value("${collab.workflow.url}")
	private String collabWorkflowUrl;

	private final DocCollaborationRepository docCollaborationRepository;

	private final DocCollaborationAuditRepository docCollaborationAuditRepository;
	private final UserRepository userRepository;
	private final NotificationService notificationService;
	private final DocumentRepository documentRepository;

	private static final Logger log = LoggerFactory.getLogger(DocCollaborationServiceImpl.class);

	// 1 step : use
	/**
	 * insert initial task details
	 */
	@Override
	public DocCollaboration startCollaboration(DocCollaboration docCollaboration)
			throws IllegalAccessException, InvocationTargetException {
		log.info("Starting document collaboration for document: {}", docCollaboration);

		// Step1 : Store Collaboration
		docCollaboration.setStatus(Constants.ACTIVE);
		User user = userRepository.getById(Math.toIntExact(docCollaboration.getInitiatorId()));
		docCollaboration.setInitiatorName(user.getFullName());
		DocCollaboration collaboration = docCollaborationRepository.save(docCollaboration);

		// Step 2 : STORE Initial Audit for L1 with EDIT workflow status
		DocCollaborationAudit audit = new DocCollaborationAudit();
		audit.setDocCollaborationId(docCollaboration.getId());
		audit.setDocumentId(docCollaboration.getDocumentId());
		audit.setDocumentName(docCollaboration.getDocumentName());
		audit.setDocVersion(docCollaboration.getDocVersion());
		// new added
		audit.setObservers(docCollaboration.getObservers());
		audit.setApprovers(docCollaboration.getApprovers());
		// generat url
		Optional<DocumentEntity> documentEntity = documentRepository.findById(docCollaboration.getDocumentId());
		if (documentEntity.isPresent()) {
			DocumentEntity entity = documentEntity.get();

		//	audit.setFileUrl("http://192.168.100.167:3000/collaoration_appoval/" + entity.getId());
		//	audit.setFileUrl(collabWorkflowUrl +"/collaboration_workflow/"+ entity.getId());
			audit.setWorkflowUrl(collabWorkflowUrl +"/collaboration_workflow/"+ entity.getId());
		//	audit.setWorkflowApprovalUrl(collabWorkflowUrl +"/collaboration_request/"+ entity.getId());
			

		}
		audit.setAction(Constants.INPROGRESS);
		audit.setStatus(Constants.ACTIVE);
		audit.setDocWorklowStatus(Constants.EDIT);
		audit.setNotify("File for edit");
		Long userId = docCollaboration.getCollaborators().get("L-1");
		audit.setCollaboratorId(userId);
		audit.setCollaboratorLabel("L-1");
		User userAccount = userRepository.getById(userId.intValue());
		audit.setCollaboratorName(userAccount.getFullName());
		docCollaborationAuditRepository.save(audit);

		// use for notification

	//	List<Long> users = new ArrayList<>();
		//Set<Long> userSet = new HashSet<>();
		//userSet.add(docCollaboration.getInitiatorId());
		//userSet.addAll(docCollaboration.getObservers());
		//userSet.addAll(docCollaboration.getCollaborators().values());
		//userSet.addAll(docCollaboration.getApprovers());
		// set convert to list
	//	users.addAll(userSet);
		//notificationService.sendNotificationToUsers(users, docCollaboration.getDocumentId(),
			//	"We have initiated the collaboration for edit of document ID : " + docCollaboration.getDocumentId()+"and documentName: "+ docCollaboration.getDocumentName()
				//		+ "'. You can view the document here: " + audit.getWorkflowUrl());
		
		List<Long> collaboratorsUsers = new ArrayList<>();
		Set<Long> collaboratorsUsersSet = new HashSet<>();
		collaboratorsUsersSet.add(audit.getCollaboratorId());
		collaboratorsUsers.addAll(collaboratorsUsersSet);
		
		/*
		 * List<Long> observersUsers = new ArrayList<>(); Set<Long> observersUsersSet =
		 * new HashSet<>(); observersUsersSet.addAll((docCollaboration.getObservers()));
		 * observersUsers.addAll(observersUsersSet);
		 */
		/*
		 * List<Long> approverUsers = new ArrayList<>(); Set<Long> approverUsersSet =
		 * new HashSet<>(); approverUsersSet.addAll(docCollaboration.getApprovers());
		 * approverUsers.addAll(approverUsersSet);
		 */	
		if(collaboratorsUsers!=null) {
			notificationService.sendNotificationToUsers(collaboratorsUsers, docCollaboration.getDocumentId(),
				"We have initiated the collaboration for edit of document name : " + docCollaboration.getDocumentName()
						+ "'. You can get workflow URL here: " + audit.getWorkflowUrl());
		
		} /*
			 * else if(docCollaboration.getObservers()!=null) {
			 * notificationService.sendNotificationToUsers(observersUsers,
			 * docCollaboration.getDocumentId(),
			 * "We have initiated the collaboration for review of document name : "+
			 * docCollaboration.getDocumentName() + "'. You can get workflow URL here: " +
			 * audit.getWorkflowUrl());
			 * 
			 * }else if(docCollaboration.getApprovers()!=null) {
			 * notificationService.sendNotificationToUsers(approverUsers,
			 * docCollaboration.getDocumentId(),
			 * "We have initiated the collaboration for reject/approved of document name : "
			 * + docCollaboration.getDocumentName() + "'. You can get workflow URL here: " +
			 * audit.getWorkflowApprovalUrl());
			 * 
			 * }
			 */
			
		return collaboration;
	}

	// 4 step :use
	/**
	 * 1: save data into audit table: updateRejectActionInCollabAudit method
	 * 
	 * @throws InvocationTargetException
	 * @throws IllegalAccessException
	 */

	@Override
	public DocCollaborationAudit addCollabAuditOperation(DocCollaborationAudit docCollaborationAudit)
			throws IllegalAccessException, InvocationTargetException {
		log.info("save audit collaboration details for document: {}", docCollaborationAudit);
		// Added for Audit Purpose, maually added value in audit table
		DocCollaborationAudit response = null;
		DocCollaboration docCollaboration = docCollaborationRepository
				.findById(docCollaborationAudit.getDocCollaborationId()).get();
		Optional<String> labelOpt = docCollaboration.getCollaborators().entrySet().stream()
				.filter(entry -> entry.getValue().equals(docCollaborationAudit.getCollaboratorId()))
				.map(Map.Entry::getKey).findFirst();

		if (docCollaborationAudit.getDocWorklowStatus().equals(Constants.REJECT)) {

			docCollaborationAudit.setAction(Constants.INPROGRESS);
			docCollaborationAudit.setStatus(Constants.ACTIVE);
			if (labelOpt.isPresent()) {
				docCollaborationAudit.setCollaboratorLabel(labelOpt.get());
			}
			docCollaborationAudit.setObservers(docCollaborationAudit.getObservers());
			docCollaborationAudit.setApprovers(docCollaborationAudit.getApprovers());

			User userDetails = userRepository.getById(docCollaborationAudit.getCollaboratorId().intValue());
			docCollaborationAudit.setCollaboratorName(userDetails.getFullName());
			docCollaborationAudit.setUpdatedBy(docCollaborationAudit.getUpdatedBy());
			// generat url
			Optional<DocumentEntity> entityOptional = documentRepository
					.findById(docCollaborationAudit.getDocumentId());
			if (entityOptional.isPresent()) {
				DocumentEntity entity = entityOptional.get();

				// audit.setFileUrl("http://192.168.100.167:8080/" +
				// entity.getFilePath().replaceFirst("^/", ""));
				//docCollaborationAudit.setFileUrl("http://192.168.100.167:3000/collaoration_appoval/" + entity.getId());
				//docCollaborationAudit.setworkflowUrl(collabWorkflowUrl +"/collaboration_workflow/"+ entity.getId());
				docCollaborationAudit.setWorkflowUrl(collabWorkflowUrl +"/collaboration_workflow/"+ entity.getId());
				
			}

			// Step 1 : Store current audit of REJECT
			docCollaborationAuditRepository.save(docCollaborationAudit);

			// update updated by
			docCollaborationAuditRepository.workflowUpdatedByInCollabAudit(docCollaborationAudit.getUpdatedBy(),
					docCollaborationAudit.getDocCollaborationId());

			// Step 2 : Update Status as In-Active for current collaborator
			docCollaborationAuditRepository.updateRejectActionInCollabAudit(docCollaborationAudit.getCollaboratorId(),
					docCollaborationAudit.getDocCollaborationId());
			// Step 3 : Create new entry for current collaborator with workflow status
			// "EDIT"

			// Step 2 : STORE Initial Audit for L1 with EDIT workflow status
			DocCollaborationAudit audit = new DocCollaborationAudit();
			audit.setDocCollaborationId(docCollaborationAudit.getDocCollaborationId());
			audit.setDocumentId(docCollaborationAudit.getDocumentId());
			audit.setDocumentName(docCollaborationAudit.getDocumentName());
			audit.setDocVersion(docCollaborationAudit.getDocVersion());
			// new added
			audit.setObservers(docCollaborationAudit.getObservers());
			audit.setApprovers(docCollaborationAudit.getApprovers());
			// generat url
			Optional<DocumentEntity> documentEntity = documentRepository.findById(docCollaboration.getDocumentId());
			if (documentEntity.isPresent()) {
				DocumentEntity entity = documentEntity.get();

				// audit.setFileUrl("http://192.168.100.167:8080/" +
				// entity.getFilePath().replaceFirst("^/", ""));
				//audit.setFileUrl("http://192.168.100.167:3000/collaoration_appoval/" + entity.getId());
			//	audit.setFileUrl(collabWorkflowUrl +"/collaboration_workflow/"+ entity.getId());
				audit.setWorkflowUrl(collabWorkflowUrl +"/collaboration_workflow/"+ entity.getId());
				audit.setWorkflowApprovalUrl(collabWorkflowUrl +"/collaboration_request/"+ entity.getId());
				
			}
			// audit.setFileUrl(docCollaborationAudit.getFileUrl());
			audit.setAction(Constants.INPROGRESS);
			audit.setStatus(Constants.ACTIVE);
			audit.setDocWorklowStatus(Constants.EDIT);
			audit.setNotify("File for edit");
			audit.setCollaboratorId(docCollaborationAudit.getCollaboratorId());
			if (labelOpt.isPresent()) {
				audit.setCollaboratorLabel(labelOpt.get());
			}
			User userAccount = userRepository.getById(docCollaborationAudit.getCollaboratorId().intValue());
			audit.setCollaboratorName(userAccount.getFullName());
			response = docCollaborationAuditRepository.save(audit);

			// use for notification
			
			List<Long> collaboratorsUsers = new ArrayList<>();
			Set<Long> collaboratorsUsersSet = new HashSet<>();
			collaboratorsUsersSet.add(docCollaborationAudit.getCollaboratorId());
			collaboratorsUsers.addAll(collaboratorsUsersSet);
			
			List<Long> observersUsers = new ArrayList<>();
			Set<Long> observersUsersSet = new HashSet<>();
			observersUsersSet.addAll((docCollaborationAudit.getObservers()));
			observersUsers.addAll(observersUsersSet);
			
			List<Long> approverUsers = new ArrayList<>();
			Set<Long> approverUsersSet = new HashSet<>();
			approverUsersSet.addAll(docCollaborationAudit.getApprovers());
			approverUsers.addAll(approverUsersSet);

			if(docCollaboration.getCollaborators().values()!=null) {
				notificationService.sendNotificationToUsers(collaboratorsUsers, docCollaborationAudit.getDocumentId(),
					"We have initiated the collaboration for edit of document name : " + docCollaborationAudit.getDocumentName()
							+ "'. You can get workflow URL here: " + audit.getWorkflowUrl());
			
			} else if(docCollaboration.getObservers()!=null) {
				notificationService.sendNotificationToUsers(observersUsers, docCollaboration.getDocumentId(),
						"We have initiated the collaboration for review and approved of document name : "+ docCollaboration.getDocumentName()
								+ "'. You can get workflow URL here: " + audit.getWorkflowUrl());
				
			}else if(docCollaboration.getApprovers()!=null) {
				notificationService.sendNotificationToUsers(approverUsers, docCollaboration.getDocumentId(),
						"We have initiated the collaboration for reject/approved of document name : "+ docCollaboration.getDocumentName()
								+ "'. You can get workflow URL here: " + audit.getWorkflowApprovalUrl());
				
			}
				
			

			/*
			 * List<Long> userId = new ArrayList<>(); Set<Long> userIds = new HashSet<>();
			 * userIds.add(docCollaboration.getInitiatorId());
			 * userIds.addAll(docCollaboration.getObservers());
			 * userIds.addAll(docCollaboration.getCollaborators().values());
			 * userIds.addAll(docCollaboration.getApprovers()); // set convert to list
			 * userId.addAll(userIds); notificationService.sendNotificationToUsers(userId,
			 * docCollaboration.getDocumentId(),
			 * "We have initiated the collaboration for edit of document ID : " +
			 * docCollaboration.getDocumentId() + "'. You can view the document here: " +
			 * audit.getWorkflowUrl());
			 */
			
			
				
			
			
		} else if (docCollaborationAudit.getDocWorklowStatus().equals(Constants.REVIEW)) {
			DocCollaborationAudit audit = new DocCollaborationAudit();
			audit.setDocCollaborationId(docCollaborationAudit.getDocCollaborationId());
			audit.setDocumentId(docCollaborationAudit.getDocumentId());
			audit.setDocumentName(docCollaborationAudit.getDocumentName());
			audit.setDocVersion(docCollaborationAudit.getDocVersion());
			// generat url
			Optional<DocumentEntity> documentEntity = documentRepository
					.findById(docCollaborationAudit.getDocumentId());
			if (documentEntity.isPresent()) {
				DocumentEntity entity = documentEntity.get();

				// audit.setFileUrl("http://192.168.100.167:8080/" +
				// entity.getFilePath().replaceFirst("^/", ""));
				//audit.setFileUrl("http://192.168.100.167:3000/collaoration_appoval/" + entity.getId());
				//audit.setFileUrl(collabWorkflowUrl +"/collaboration_workflow/"+ entity.getId());
				audit.setWorkflowUrl(collabWorkflowUrl +"/collaboration_workflow/"+ entity.getId());
				audit.setWorkflowApprovalUrl(collabWorkflowUrl +"/collaboration_request/"+ entity.getId());
			}

			audit.setAction(Constants.INPROGRESS);
			audit.setStatus(Constants.ACTIVE);
			audit.setDocWorklowStatus(Constants.REVIEW);
			audit.setNotify(docCollaborationAudit.getNotify());
			audit.setCollaboratorId(docCollaborationAudit.getCollaboratorId());
			if (labelOpt.isPresent()) {
				audit.setCollaboratorLabel(labelOpt.get());
			}
			audit.setObservers(docCollaborationAudit.getObservers());
			audit.setApprovers(docCollaborationAudit.getApprovers());

			User userAccount = userRepository.getById(docCollaborationAudit.getCollaboratorId().intValue());
			audit.setCollaboratorName(userAccount.getFullName());
			response = docCollaborationAuditRepository.save(audit);
			// Workflow updated by
			docCollaborationAuditRepository.workflowUpdatedByInCollabAudit(docCollaborationAudit.getUpdatedBy(),
					docCollaborationAudit.getDocCollaborationId());
			// use for notification

			/*
			 * List<Long> userId = new ArrayList<>(); Set<Long> userIds = new HashSet<>();
			 * userIds.add(docCollaboration.getInitiatorId());
			 * userIds.addAll(docCollaboration.getObservers());
			 * userIds.addAll(docCollaboration.getCollaborators().values());
			 * userIds.addAll(docCollaboration.getApprovers()); // set convert to list
			 * userId.addAll(userIds); notificationService.sendNotificationToUsers(userId,
			 * docCollaboration.getDocumentId(),
			 * "We have initiated the collaboration for review of document ID : " +
			 * docCollaboration.getDocumentId() + "'. You can view the document here: " +
			 * audit.getWorkflowUrl());
			 */
			
			List<Long> observersUser = new ArrayList<>();
			Set<Long> observersUsersSet = new HashSet<>();
			observersUsersSet.addAll((docCollaborationAudit.getObservers()));
			observersUser.addAll(observersUsersSet);
			
			List<Long> approverUsers = new ArrayList<>();
			Set<Long> approverUsersSet = new HashSet<>();
			approverUsersSet.addAll(docCollaborationAudit.getApprovers());
			approverUsers.addAll(approverUsersSet);
			
			  if(docCollaborationAudit.getObservers()!=null) {
					notificationService.sendNotificationToUsers(observersUser, docCollaboration.getDocumentId(),
							"We have initiated the collaboration for review and approved of document name : "+ docCollaboration.getDocumentName()
									+ "'. You can get workflow URL here: " + audit.getWorkflowApprovalUrl());
					
			  }else if(docCollaborationAudit.getApprovers()!=null) {
					notificationService.sendNotificationToUsers(approverUsers, docCollaboration.getDocumentId(),
							"We have initiated the collaboration for reject/approved of document name : "+ docCollaboration.getDocumentName()
									+ "'. You can get workflow URL here: " + audit.getWorkflowApprovalUrl());
					
				}
			  
			
		} else if (docCollaborationAudit.getDocWorklowStatus().equals(Constants.APPROVED)) {
			// Step 1 : Store current audit as workflow status as 'APPROVED'
			DocCollaborationAudit audit = new DocCollaborationAudit();
			audit.setDocCollaborationId(docCollaborationAudit.getDocCollaborationId());
			audit.setDocumentId(docCollaborationAudit.getDocumentId());
			audit.setDocumentName(docCollaborationAudit.getDocumentName());
			audit.setDocVersion(docCollaborationAudit.getDocVersion());
			// generat url
			Optional<DocumentEntity> documentEntity = documentRepository
					.findById(docCollaborationAudit.getDocumentId());
			if (documentEntity.isPresent()) {
				DocumentEntity entity = documentEntity.get();

				// audit.setFileUrl("http://192.168.100.167:8080/" +
				// entity.getFilePath().replaceFirst("^/", ""));
				//audit.setFileUrl("http://192.168.100.167:3000/collaoration_appoval/" + entity.getId());
				audit.setWorkflowUrl(collabWorkflowUrl +"/collaboration_workflow/"+ entity.getId());
			}
			audit.setAction(Constants.COMPLETE);
			audit.setStatus(Constants.INACTIVE);
			audit.setDocWorklowStatus(Constants.APPROVED);
			audit.setNotify(docCollaborationAudit.getNotify());
			audit.setCollaboratorId(docCollaborationAudit.getCollaboratorId());
			if (labelOpt.isPresent()) {
				audit.setCollaboratorLabel(labelOpt.get());
			}

			// new added
			audit.setObservers(docCollaborationAudit.getObservers());
			audit.setApprovers(docCollaborationAudit.getApprovers());
			audit.setUpdatedBy(docCollaborationAudit.getUpdatedBy());

			User userAccount = userRepository.getById(docCollaborationAudit.getCollaboratorId().intValue());
			audit.setCollaboratorName(userAccount.getFullName());
			response = docCollaborationAuditRepository.save(audit);
			docCollaborationAuditRepository.updateRejectActionInCollabAudit(docCollaborationAudit.getCollaboratorId(),
					docCollaborationAudit.getDocCollaborationId());
			// Workflow updated by
			docCollaborationAuditRepository.workflowUpdatedByInCollabAudit(docCollaborationAudit.getUpdatedBy(),
					docCollaborationAudit.getDocCollaborationId());

			// Step 2 : Lookup next collaborator for Doc Collaborator ID
			String nextLabel = null;
			if (labelOpt.isPresent()) {
				int nextLableNum = Integer.valueOf(labelOpt.get().split("-")[1]) + 1;
				nextLabel = "L-" + nextLableNum;
			}
			if (docCollaboration.getCollaborators().containsKey(nextLabel)) {

				// Step 3 : STORE Initial Audit for next available Label with EDIT workflow
				// status
				DocCollaborationAudit auditObj = new DocCollaborationAudit();
				auditObj.setDocCollaborationId(docCollaboration.getId());
				auditObj.setDocumentId(docCollaboration.getDocumentId());
				auditObj.setDocumentName(docCollaborationAudit.getDocumentName());
				auditObj.setDocVersion(docCollaborationAudit.getDocVersion());
				
				// new added
				auditObj.setObservers(docCollaboration.getObservers());
				auditObj.setApprovers(docCollaboration.getApprovers());

				// generat url
				Optional<DocumentEntity> docEntityOptional = documentRepository
						.findById(docCollaborationAudit.getDocumentId());
				if (docEntityOptional.isPresent()) {
					DocumentEntity entity = docEntityOptional.get();

					// auditObj.setFileUrl("http://192.168.100.167:8080/" +
					// entity.getFilePath().replaceFirst("^/", ""));
				//	auditObj.setFileUrl("http://192.168.100.167:3000/collaoration_appoval/" + entity.getId());
				//	auditObj.setFileUrl(collabWorkflowUrl +"/collaboration_workflow/"+ entity.getId());
					auditObj.setWorkflowUrl(collabWorkflowUrl +"/collaboration_workflow/"+ entity.getId());
					auditObj.setWorkflowApprovalUrl(collabWorkflowUrl +"/collaboration_request/"+ entity.getId());
				}
				auditObj.setAction(Constants.INPROGRESS);
				auditObj.setStatus(Constants.ACTIVE);
				auditObj.setDocWorklowStatus(Constants.EDIT);
				auditObj.setNotify("File for edit");
				Long userId = docCollaboration.getCollaborators().get(nextLabel);
				auditObj.setCollaboratorId(userId);
				auditObj.setCollaboratorLabel(nextLabel);
				User userAcct = userRepository.getById(userId.intValue());
				auditObj.setCollaboratorName(userAcct.getFullName());
				docCollaborationAuditRepository.save(auditObj);

				// use for notification

				/*
				 * List<Long> users = new ArrayList<>(); Set<Long> userSet = new HashSet<>();
				 * userSet.add(docCollaboration.getInitiatorId());
				 * userSet.addAll(docCollaboration.getObservers());
				 * userSet.addAll(docCollaboration.getCollaborators().values());
				 * userSet.addAll(docCollaboration.getApprovers()); // set convert to list
				 * users.addAll(userSet); notificationService.sendNotificationToUsers(users,
				 * docCollaboration.getDocumentId(),
				 * "We have initiated the collaboration for edit of document ID : " +
				 * docCollaboration.getDocumentId() + "'. You can view the document here: " +
				 * auditObj.getWorkflowUrl());
				 */
				
				List<Long> collaboratorsUsers = new ArrayList<>();
				Set<Long> collaboratorsUsersSet = new HashSet<>();
				collaboratorsUsersSet.add(auditObj.getCollaboratorId());
				collaboratorsUsers.addAll(collaboratorsUsersSet);
				
				List<Long> observersUsers = new ArrayList<>();
				Set<Long> observersUsersSet = new HashSet<>();
				observersUsersSet.addAll((docCollaborationAudit.getObservers()));
				observersUsers.addAll(observersUsersSet);
				
				List<Long> approverUsers = new ArrayList<>();
				Set<Long> approverUsersSet = new HashSet<>();
				approverUsersSet.addAll(docCollaborationAudit.getApprovers());
				approverUsers.addAll(approverUsersSet);

				if(docCollaborationAudit.getCollaboratorId()!=null) {
					notificationService.sendNotificationToUsers(collaboratorsUsers, docCollaborationAudit.getDocumentId(),
						"We have initiated the collaboration for edit of document name : " + docCollaborationAudit.getDocumentName()
								+ "'. You can get workflow URL here: " + auditObj.getWorkflowUrl());
				
				} else if(docCollaborationAudit.getObservers()!=null) {
					notificationService.sendNotificationToUsers(observersUsers, docCollaboration.getDocumentId(),
							"We have initiated the collaboration for review and approved of document name : "+ docCollaboration.getDocumentName()
									+ "'. You can get workflow URL here: " + auditObj.getWorkflowApprovalUrl());
					
				}else if(docCollaborationAudit.getApprovers()!=null) {
					notificationService.sendNotificationToUsers(approverUsers, docCollaboration.getDocumentId(),
							"We have initiated the collaboration for reject/approved of document name : "+ docCollaboration.getDocumentName()
									+ "'. You can get workflow URL here: " + auditObj.getWorkflowApprovalUrl());
					
				}
				
				
			} else {
				docCollaboration.setStatus(Constants.COMPLETE);
				docCollaborationRepository.saveAndFlush(docCollaboration);
				docCollaborationAuditRepository
						.updateCompleteActionInCollabAudit(docCollaborationAudit.getDocCollaborationId());
				log.info("Collaboration has been completed for Document ID : " + docCollaboration.getDocumentId()
						+ " and marked all the required status in Audit records as COMPLETED");
			
		
			}
			}
		
			return response;

		}
		
		
		
	
	

	// optional: use
	// use for fetch all audit collaboration

	@Override
	public List<DocCollaborationAudit> getAllCollabAudit() {
		log.info("Fetching collaboration audit records: getAllCollabAudit: {}");
		List<DocCollaborationAudit> docCollaborationAudits = docCollaborationAuditRepository.findAll();
		return docCollaborationAudits;
	}

	// optional:use
	// use for fetch all initiate collaboration

	@Override
	public List<DocCollaboration> getAllCollabInitiates() {
		List<DocCollaboration> docCollaborations = docCollaborationRepository.findAll();
		return docCollaborations;
	}

	// step 2: use
	@Override
	public DocCollaboration getCollabInitiateByDocId(Long docId) {
		DocCollaboration docCollaboration = docCollaborationRepository.findCollabInitiateByDocId(docId);
		return docCollaboration;
	}

	// step 3: use
	@Override
	public List<DocCollaborationAudit> getCollabAuditByInitiateId(Long initiateId) {
		log.info("Fetching collaboration audit records for initiate ID: {} with status: {}", initiateId);
		return Optional.ofNullable(docCollaborationAuditRepository.findByInitiateId(initiateId))
				.orElse(Collections.emptyList());
	}
	
	
	/*
	 * /////// // Utility method to handle notification sending logic private void
	 * sendNotificationIfNotNull(Collection<Long> userCollection, String
	 * notificationType, Long documentId, String documentName, String workflowUrl) {
	 * if (userCollection != null && !userCollection.isEmpty()) { List<Long>
	 * usersList = new ArrayList<>(userCollection); // Convert to List only when
	 * needed String notificationMessage = String.format(
	 * "We have initiated the collaboration for %s of document name: '%s'. You can get workflow URL here: %s"
	 * , notificationType, documentName, workflowUrl );
	 * notificationService.sendNotificationToUsers(usersList, documentId,
	 * notificationMessage); } }
	 * 
	 * public void handleCollaborationNotifications(DocCollaboration
	 * docCollaboration, Audit audit) { // Sending notification to Collaborators
	 * sendNotificationIfNotNull( docCollaboration.getCollaborators().values(),
	 * "edit", docCollaboration.getDocumentId(), docCollaboration.getDocumentName(),
	 * audit.getWorkflowUrl() );
	 * 
	 * // Sending notification to Observers sendNotificationIfNotNull(
	 * docCollaboration.getObservers(), "review", docCollaboration.getDocumentId(),
	 * docCollaboration.getDocumentName(), audit.getWorkflowUrl() );
	 * 
	 * // Sending notification to Approvers sendNotificationIfNotNull(
	 * docCollaboration.getApprovers(), "reject/approve",
	 * docCollaboration.getDocumentId(), docCollaboration.getDocumentName(),
	 * audit.getWorkflowUrl() ); }
	 */
	
	
	
}
