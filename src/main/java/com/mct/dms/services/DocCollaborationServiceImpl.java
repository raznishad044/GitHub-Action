package com.mct.dms.services;

import com.mct.dms.constant.Constants;
import com.mct.dms.entities.DocCollaboration;
import com.mct.dms.entities.DocCollaborationAudit;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.DocCollaborationAuditRepository;
import com.mct.dms.repositories.DocCollaborationRepository;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.util.urlutils.UrlUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DocCollaborationServiceImpl implements DocCollaborationService {

//	@Value("${collab.workflow.url}")
//	private String collabWorkflowUrl;

	@Autowired
	private HttpServletRequest request;

	private String getBackendBaseUrl() {
		return UrlUtils.getFrontendBaseUrl(request);  // You can create a similar utility for backend if needed
	}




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

	@Autowired
	private AuditLogService auditLogService;

	private String generateDocumentUrlForView(DocumentEntity document) {
//		return collabWorkflowUrl + "/collaboration_workflow/";

		return getBackendBaseUrl() + "/collaboration_workflow/";


	}

	private String generateDocumentUrlForOberserver(DocumentEntity document) {
//		return collabWorkflowUrl + "/collaboration_observed/";

		return getBackendBaseUrl() + "/collaboration_observed/";

	}

	@Override
	public DocCollaboration startCollaboration(DocCollaboration docCollaboration)
			throws IllegalAccessException, InvocationTargetException {
		log.info("Starting document collaboration for document: {}", docCollaboration);

		// Step1 : Store Collaboration
		docCollaboration.setStatus(Constants.ACTIVE);
		User initiator = userRepository.getById(Math.toIntExact(docCollaboration.getInitiatorId()));
		docCollaboration.setInitiatorName(initiator.getFullName());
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
		// generate url
		Optional<DocumentEntity> documentEntity = documentRepository.findById(docCollaboration.getDocumentId());
		if (documentEntity.isPresent()) {
			DocumentEntity entity = documentEntity.get();

//			audit.setWorkflowEditUrl(collabWorkflowUrl + "/collab_action/" + entity.getId());

			audit.setWorkflowEditUrl(getBackendBaseUrl() + "/collab_action/" + entity.getId());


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

		List<Long> collaboratorsUsers = new ArrayList<>();
		Set<Long> collaboratorsUsersSet = new HashSet<>();
		collaboratorsUsersSet.add(audit.getCollaboratorId());
		collaboratorsUsers.addAll(collaboratorsUsersSet);

		if (collaboratorsUsers != null) {
			notificationService.sendNotificationToUsers(collaboratorsUsers, docCollaboration.getDocumentId(),
					"A new document collaboration has started, and you have been assigned as a collaborator to edit the document '"
							+ docCollaboration.getDocumentName() + "'. You can edit it using the following link: "
							+ audit.getWorkflowEditUrl());

		}

		String documentViewUrl = documentEntity.map(this::generateDocumentUrlForView).orElse("");

// Send notification to initiator
		notificationService.sendNotificationToUsers(Collections.singletonList(initiator.getId()),
				docCollaboration.getDocumentId(),
				"You have initiated a collaboration for the '"
						+ docCollaboration.getDocumentName()
						+ "'. You can view the document here: " + documentViewUrl +docCollaboration.getDocumentId()
		);
		auditLogService.logAction("Doc collaboration is initiated","Collaboration",docCollaboration.getId(),getLoggedInUserEmail());

						return collaboration;
	}

	private String getLoggedInUserEmail() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

		return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
				.map(User::getEmail) // Assuming User entity has a getEmail() method
				.orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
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
//				audit.setWorkflowEditUrl(collabWorkflowUrl + "/collab_action/" + entity.getId());
				audit.setWorkflowEditUrl(getBackendBaseUrl() + "/collab_action/" + entity.getId());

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

			if (docCollaboration.getCollaborators().values() != null) {
				notificationService.sendNotificationToUsers(collaboratorsUsers, docCollaborationAudit.getDocumentId(),
						"A new document collaboration has started, and you have been assigned as a collaborator to edit the document '"
								+ docCollaboration.getDocumentName() + "'. You can edit it using the following link: "
								+ audit.getWorkflowEditUrl());

			}

		} else if (docCollaborationAudit.getDocWorklowStatus().equals(Constants.REVIEW)) {
			DocCollaborationAudit audit = new DocCollaborationAudit();
			audit.setDocCollaborationId(docCollaborationAudit.getDocCollaborationId());
			audit.setDocumentId(docCollaborationAudit.getDocumentId());
			audit.setDocumentName(docCollaborationAudit.getDocumentName());
			audit.setDocVersion(docCollaborationAudit.getDocVersion());
			// generate url
			Optional<DocumentEntity> documentEntity = documentRepository
					.findById(docCollaborationAudit.getDocumentId());
			if (documentEntity.isPresent()) {
				DocumentEntity entity = documentEntity.get();
				if (docCollaborationAudit.getObservers() != null && !docCollaborationAudit.getObservers().isEmpty()) {
//					audit.setWorkflowReviewUrl(collabWorkflowUrl + "/collaboration_observed/" + entity.getId());
					audit.setWorkflowReviewUrl(getBackendBaseUrl() + "/collaboration_observed/" + entity.getId());

				} else if (docCollaborationAudit.getApprovers() != null
						&& !docCollaborationAudit.getApprovers().isEmpty()) {
//					audit.setWorkflowApprovalUrl(collabWorkflowUrl + "/collaboration_request/" + entity.getId());
					audit.setWorkflowApprovalUrl(getBackendBaseUrl() + "/collaboration_request/" + entity.getId());


				}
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
			List<Long> observersUser = new ArrayList<>();
			Set<Long> observersUsersSet = new HashSet<>();
			observersUsersSet.addAll((docCollaborationAudit.getObservers()));
			observersUser.addAll(observersUsersSet);

			List<Long> approverUsers = new ArrayList<>();
			Set<Long> approverUsersSet = new HashSet<>();
			approverUsersSet.addAll(docCollaborationAudit.getApprovers());
			approverUsers.addAll(approverUsersSet);

			String documentObserver = documentEntity.map(this::generateDocumentUrlForOberserver).orElse("");

			if (docCollaborationAudit.getObservers() != null && !docCollaborationAudit.getObservers().isEmpty()) {
				notificationService.sendNotificationToUsers(observersUser, docCollaborationAudit.getDocumentId(),
						"A document review has been initiated for '" + docCollaborationAudit.getDocumentName()
								+ "'. You have been assigned as an observer. You can view the document here: "
								+ documentObserver + docCollaborationAudit.getDocumentId());
			} else if (docCollaborationAudit.getApprovers() != null
					&& !docCollaborationAudit.getApprovers().isEmpty()) {
				notificationService.sendNotificationToUsers(approverUsers, docCollaborationAudit.getDocumentId(),
						"A document approval has been initiated for '" + docCollaborationAudit.getDocumentName()
								+ "'. You have been assigned as an approver. You can view the document here: "
								+ audit.getWorkflowApprovalUrl());

			}

		} else if (docCollaborationAudit.getDocWorklowStatus().equals(Constants.APPROVED)) {
			// Step 1 : Store current audit as workflow status as 'APPROVED'
			DocCollaborationAudit audit = new DocCollaborationAudit();
			audit.setDocCollaborationId(docCollaborationAudit.getDocCollaborationId());
			audit.setDocumentId(docCollaborationAudit.getDocumentId());
			audit.setDocumentName(docCollaborationAudit.getDocumentName());
			audit.setDocVersion(docCollaborationAudit.getDocVersion());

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
//					auditObj.setWorkflowEditUrl(collabWorkflowUrl + "/collab_action/" + entity.getId());
					auditObj.setWorkflowEditUrl(getBackendBaseUrl() + "/collab_action/" + entity.getId());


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

				List<Long> collaboratorsUsers = new ArrayList<>();
				Set<Long> collaboratorsUsersSet = new HashSet<>();
				collaboratorsUsersSet.add(auditObj.getCollaboratorId());
				collaboratorsUsers.addAll(collaboratorsUsersSet);

				if (docCollaborationAudit.getCollaboratorId() != null) {
					notificationService.sendNotificationToUsers(collaboratorsUsers,
							docCollaborationAudit.getDocumentId(),
							"A new document collaboration has started, and you have been assigned as a collaborator to edit the document '"
									+ docCollaboration.getDocumentName()
									+ "'. You can edit it using the following link: " + auditObj.getWorkflowEditUrl());

				}

			} else {
				docCollaboration.setStatus(Constants.COMPLETE);
				docCollaborationRepository.saveAndFlush(docCollaboration);
				docCollaborationAuditRepository
						.updateCompleteActionInCollabAudit(docCollaborationAudit.getDocCollaborationId());
				log.info("Collaboration has been completed for Document ID : " + docCollaboration.getDocumentId()
						+ " and marked all the required status in Audit records as COMPLETED");
				auditLogService.logAction("Collaboration completed","Collaboration",null,getLoggedInUserEmail());

			}
		}

		return response;

	}

	// optional: use
	// use for fetch all audit collaboration

	/*
	 * @Override public List<DocCollaborationAudit> getAllCollabAudit() {
	 * log.info("Fetching collaboration audit records: getAllCollabAudit: {}");
	 * List<DocCollaborationAudit> docCollaborationAudits =
	 * docCollaborationAuditRepository.findAll(); return docCollaborationAudits; }
	 */
	@Override
	public List<DocCollaborationAudit> getAllCollabAudit() {
		log.info("Fetching collaboration audit records in descending order: getAllCollabAudit");

		// Fetch all records sorted by 'id' in descending order
		return docCollaborationAuditRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
	}

	// optional:use
	// use for fetch all initiate collaboration

	@Override
	public List<DocCollaboration> getAllCollabInitiates() {
		log.info("Fetching collaboration initiated records in descending order: getAllCollabInitiates");
		// Fetch all records sorted by 'id' in descending order
		return docCollaborationRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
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

	// use for filter by status,docId and collaborationId
	@Override
	public List<DocCollaborationAudit> getCollabAuditFilterByValue(Long docId, Long initiateId, String status) {
		// Fetch all records first
		List<DocCollaborationAudit> allAudits = docCollaborationAuditRepository.findAll();

		// Apply filtering using Stream API
		return allAudits.stream().filter(audit -> docId == null || Objects.equals(audit.getDocumentId(), docId))
				.filter(audit -> initiateId == null || Objects.equals(audit.getDocCollaborationId(), initiateId))
				.filter(audit -> status == null || Objects.equals(audit.getStatus(), status)) // Fix: Safe comparison
				.collect(Collectors.toList());
	}
}
