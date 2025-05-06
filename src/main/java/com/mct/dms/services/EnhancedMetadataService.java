package com.mct.dms.services;


import com.mct.dms.dto.EnhancedMetadataAssignmentDTO;
import com.mct.dms.dto.MetadataSelectionDTO;
import com.mct.dms.entities.*;
import com.mct.dms.repositories.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class EnhancedMetadataService {
    @Autowired
    private MetadataGroupRepo metadataGroupRepo;

    @Autowired
    private MetadataLabelRepo labelRepository;

    @Autowired
    private MetadataValueRepo valueRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private FolderRepository folderRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public void assignMetadata(EnhancedMetadataAssignmentDTO request) {
        validateRequest(request);
        MetadataGroup group = findMetadataGroup(request);
        Set<DocumentEntity> targetDocuments = collectTargetDocuments(request);

        if (targetDocuments.isEmpty()) {
            throw new IllegalArgumentException("No valid documents found for the provided criteria");
        }

        processMetadataAssignments(targetDocuments, group, request.getSelections());
    }

    private void validateRequest(EnhancedMetadataAssignmentDTO request) {
        if (request.getMetadataGroupId() == null &&
                (request.getMetadataGroupName() == null || request.getMetadataGroupName().trim().isEmpty())) {
            throw new IllegalArgumentException("Either metadataGroupId or metadataGroupName must be provided");
        }

        if (isEmpty(request.getSelections())) {
            throw new IllegalArgumentException("Metadata selections cannot be empty");
        }
    }

//    private void validateRequest(EnhancedMetadataAssignmentDTO request) {
//        if (request.getSelections() == null || request.getSelections().isEmpty()) {
//            throw new IllegalArgumentException("Metadata selections cannot be empty");
//        }
//    }



    private MetadataGroup findMetadataGroup(EnhancedMetadataAssignmentDTO request) {
        if (request.getMetadataGroupId() != null) {
            return metadataGroupRepo.findById(request.getMetadataGroupId())
                    .orElseThrow(() -> new RuntimeException("Metadata group not found with ID: " +
                            request.getMetadataGroupId()));
        }
        return metadataGroupRepo.findByGroupName(request.getMetadataGroupName())
                .orElseThrow(() -> new RuntimeException("Metadata group not found with name: " +
                        request.getMetadataGroupName()));
    }

    private Set<DocumentEntity> collectTargetDocuments(EnhancedMetadataAssignmentDTO request) {
        Set<DocumentEntity> documents = new HashSet<>();

        if (!isEmpty(request.getDocumentIds())) {
            documents.addAll(documentRepository.findAllById(request.getDocumentIds()));
        } else if (!isEmpty(request.getFolderIds())) {
            for (Long folderId : request.getFolderIds()) {
                Folder folder = folderRepository.findById(folderId)
                        .orElseThrow(() -> new RuntimeException("Folder not found with ID: " + folderId));
                documents.addAll(documentRepository.findByFolder(folder));
            }
        } else {
            throw new IllegalArgumentException("Either document IDs or folder IDs must be provided");
        }
        return documents;
    }

    private void processMetadataAssignments(Set<DocumentEntity> documents,
                                            MetadataGroup group,
                                            List<MetadataSelectionDTO> selections) {
        for (DocumentEntity document : documents) {
            for (MetadataSelectionDTO selection : selections) {
                MetadataLabel label = labelRepository.findByGroupAndLabelName(group, selection.getLabelName())
                        .orElseThrow(() -> new RuntimeException("Label not found: " + selection.getLabelName()));

                for (MetadataType type : label.getType()) {
                    for (String valueStr : selection.getValues()) {
                        if (!isValidType(valueStr, type.getType())) {
                            throw new IllegalArgumentException("Invalid value Type: " + type.getType());
                        }
                        MetadataValue value = new MetadataValue();
                        value.setValue(valueStr);
                        value.setLabel(label);
                        value.setDocument(document);
                        value.setType(type);
                        valueRepository.save(value);
                    }
                }
            }
        }
    }

    private boolean isValidType(String value, MetadataType.TypeEnum type) {
        switch (type) {
            case EMAIL:
                return value.matches("^[A-Za-z0-9+_.-]+@(.+)$");
            case INTEGER:
                return value.matches("^\\d+$");
            case TEXT:
                return true;
            case DATE:
                return value.matches("^\\d{4}-\\d{2}-\\d{2}$");
            case URL:
                return value.matches("^(https?|ftp)://[^\\s/$.?#].[^\\s]*$");
            default:
                return false;
        }
    }

    private boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }
}
