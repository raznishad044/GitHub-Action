package com.mct.dms.services;

import com.mct.dms.dto.DocumentSearchDto;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
public class MetadataSearchService {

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

    private List<DocumentSearchDto> searchDocumentsByMetadata(List<MetadataSearchCriteria> searchCriteria) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<DocumentEntity> query = cb.createQuery(DocumentEntity.class);
        Root<DocumentEntity> document = query.from(DocumentEntity.class);
        List<Predicate> predicates = buildMetadataPredicates(cb, document, searchCriteria);
        query.where(cb.and(predicates.toArray(new Predicate[0]))).distinct(true);

        List<DocumentEntity> documents = entityManager.createQuery(query).getResultList();

        // Convert DocumentEntity to DocumentSearchDto
        return documents.stream()
                .map(doc -> new DocumentSearchDto(
                        doc.getFileName(),
                        doc.getCreatedBy(),
                        doc.getCreatedDate(),
                        doc.getVersion(),
                        doc.getMetadataValues()))
                .collect(Collectors.toList());
    }


    private List<Folder> searchFoldersByMetadata(List<MetadataSearchCriteria> searchCriteria) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Folder> query = cb.createQuery(Folder.class);
        Root<Folder> folder = query.from(Folder.class);
        List<Predicate> predicates = buildMetadataPredicates(cb, folder, searchCriteria);
        query.where(cb.and(predicates.toArray(new Predicate[0]))).distinct(true);
        return entityManager.createQuery(query).getResultList();
    }

    private <T> List<Predicate> buildMetadataPredicates(CriteriaBuilder cb, Root<T> root, List<MetadataSearchCriteria> searchCriteria) {
        List<Predicate> predicates = new ArrayList<>();
        Join<T, MetadataValue> valueJoin = root.join("metadataValues", JoinType.INNER);
        Join<MetadataValue, MetadataLabel> labelJoin = valueJoin.join("label", JoinType.INNER);
        Join<MetadataLabel, MetadataGroup> groupJoin = labelJoin.join("group", JoinType.INNER);

        for (MetadataSearchCriteria criteria : searchCriteria) {
            predicates.add(cb.and(
                    cb.equal(groupJoin.get("groupName"), criteria.getGroupName()),
                    cb.equal(labelJoin.get("labelName"), criteria.getLabelName()),
                    cb.equal(valueJoin.get("value"), criteria.getValue())
            ));
        }
        return predicates;
    }

    public void updateMetadata(Long metadataId, String newValue) {
        MetadataValue metadataValue = valueRepository.findById(metadataId)
                .orElseThrow(() -> new RuntimeException("Metadata not found"));
        metadataValue.setValue(newValue);
        valueRepository.save(metadataValue);
    }

    public void deleteMetadata(Long metadataId) {
        if (!valueRepository.existsById(metadataId)) {
            throw new RuntimeException("Metadata not found");
        }
        valueRepository.deleteById(metadataId);
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MetadataSearchCriteria {
        private String groupName;
        private String labelName;
        private String value;
    }
}
    


