package com.mct.dms.services;

import com.mct.dms.dto.DocumentCustomDTO;
import com.mct.dms.dto.FolderCustomDTO;
import com.mct.dms.entities.*;
import com.mct.dms.repositories.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional

public class MetadataSearchService {

    private static final Logger log = LoggerFactory.getLogger(MetadataSearchService.class);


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

    public List<Object> searchByMetadata(List<MetadataSearchCriteria> searchCriteria) {
        if (searchCriteria == null || searchCriteria.isEmpty()) {
            throw new IllegalArgumentException("Search criteria cannot be empty");
        }

        List<Object> results = new ArrayList<>();
        results.addAll(searchDocumentsByMetadata(searchCriteria));
        results.addAll(searchFoldersByMetadata(searchCriteria));
        return results;
    }

    private List<DocumentCustomDTO> searchDocumentsByMetadata(List<MetadataSearchCriteria> searchCriteria) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<DocumentEntity> query = cb.createQuery(DocumentEntity.class);
        Root<DocumentEntity> document = query.from(DocumentEntity.class);
        List<Predicate> predicates = buildMetadataPredicates(cb, document, searchCriteria);
        query.where(cb.and(predicates.toArray(new Predicate[0]))).distinct(true);

        List<DocumentEntity> documents = entityManager.createQuery(query).getResultList();

        // Convert DocumentEntity to DocumentCustomDTO
        return documents.stream()
                .map(doc -> {
                    String value = doc.getMetadataValues().stream()
                            .map(MetadataValue::getValue)
                            .findFirst()
                            .orElse(null);

                    String departmentName = doc.getAssignToDepartments().stream()
                            .map(Department::getDepartmentName)
                            .findFirst()
                            .orElse(null);

                    String fullName = doc.getAssignToDepartments().stream()
                            .map(department -> department.getDepartmentHead().getFullName())
                            .findFirst()
                            .orElse(null);

                    return new DocumentCustomDTO(
                            doc.getId(),
                            doc.getFileName(),
                            doc.getCreatedBy(),
                            doc.getCreatedDate().toString(),
                            doc.getVersion(),
                            value,
                            departmentName,
                            fullName
                    );
                })
                .collect(Collectors.toList());
    }

    private List<FolderCustomDTO> searchFoldersByMetadata(List<MetadataSearchCriteria> searchCriteria) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Folder> query = cb.createQuery(Folder.class);
        Root<Folder> folder = query.from(Folder.class);
        List<Predicate> predicates = buildMetadataPredicates(cb, folder, searchCriteria);
        query.where(cb.and(predicates.toArray(new Predicate[0]))).distinct(true);

        List<Folder> folders = entityManager.createQuery(query).getResultList();

        // Convert Folder to FolderCustomDTO
        return folders.stream()
                .map(f -> new FolderCustomDTO(
                f.getName(),
                f.getLocalPath()
        ))
                .collect(Collectors.toList());
    }

    private <T> List<Predicate> buildMetadataPredicates(CriteriaBuilder cb, Root<T> root, List<MetadataSearchCriteria> searchCriteria) {
        List<Predicate> predicates = new ArrayList<>();
        Join<T, MetadataValue> valueJoin = root.join("metadataValues", JoinType.LEFT);
        Join<MetadataValue, MetadataLabel> labelJoin = valueJoin.join("label", JoinType.INNER);
        Join<MetadataLabel, MetadataGroup> groupJoin = labelJoin.join("group", JoinType.INNER);
        Join<MetadataValue, MetadataType> typeJoin = valueJoin.join("type", JoinType.INNER);

        for (MetadataSearchCriteria criteria : searchCriteria) {
            Predicate groupPredicate = cb.equal(groupJoin.get("groupName"), criteria.getGroupName());
            Predicate labelPredicate = cb.equal(labelJoin.get("labelName"), criteria.getLabelName());
            Predicate typePredicate = cb.equal(typeJoin.get("type"), MetadataType.TypeEnum.valueOf(criteria.getType()));
            Predicate valuePredicate = cb.equal(valueJoin.get("value"), criteria.getValue());

            Predicate combinedPredicate = cb.and(groupPredicate, labelPredicate, typePredicate, valuePredicate);
            predicates.add(combinedPredicate);

            log.debug("Built predicate: {}", combinedPredicate);
        }
        return predicates;
    }

    public void updateMetadata(Long metadataId, String newValue) {
        MetadataValue metadataValue = valueRepository.findById(metadataId)
                .orElseThrow(() -> new RuntimeException("Metadata not found"));
        metadataValue.setValue(newValue);
        valueRepository.save(metadataValue);
    }

    public void updateMetadataForDocument(Long documentId, Long metadataId, String newValue) {
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));
        MetadataValue metadataValue = valueRepository.findById(metadataId)
                .orElseThrow(() -> new RuntimeException("Metadata not found"));
        if (!metadataValue.getDocument().equals(document)) {
            throw new RuntimeException("Metadata does not belong to the specified document");
        }
        metadataValue.setValue(newValue);
        valueRepository.save(metadataValue);
    }

    public void deleteMetadata(Long metadataId) {
        if (!valueRepository.existsById(metadataId)) {
            throw new RuntimeException("Metadata not found");
        }
        valueRepository.deleteById(metadataId);
    }

    public List<MetadataValue> getAllMetadata() {
        return valueRepository.findAll();
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MetadataSearchCriteria {

        private String groupName;
        private String labelName;
        private String type;
        private String value;
    }
}
