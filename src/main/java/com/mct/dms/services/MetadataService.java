package com.mct.dms.services;

import com.mct.dms.dto.*;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.MetadataGroup;
import com.mct.dms.entities.MetadataLabel;
import com.mct.dms.entities.MetadataValue;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.MetadataGroupRepo;
import com.mct.dms.repositories.MetadataLabelRepo;
import com.mct.dms.repositories.MetadataValueRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MetadataService {

    @Autowired
    private MetadataGroupRepo groupRepository;

    @Autowired
    private MetadataLabelRepo labelRepository;

    @Autowired
    private MetadataValueRepo valueRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @PersistenceContext
    private EntityManager entityManager;




    @Transactional
    public MetadataGroupDTO createMetadataGroup(MetadataGroupDTO requestDTO) {
        MetadataGroup group = new MetadataGroup();
        group.setGroupName(requestDTO.getGroupName());
        group.setDescription(requestDTO.getDescription());

        List<MetadataLabel> labelList = new ArrayList<>();

        for (MetadataLabelDTO labelDTO : requestDTO.getLabels()) {
            MetadataLabel label = new MetadataLabel();
            label.setLabelName(labelDTO.getLabelName());
            label.setGroup(group);

            List<MetadataValue> valueList = new ArrayList<>();
            for (MetadataValueDTO valueDTO : labelDTO.getValues()) {
                MetadataValue value = new MetadataValue();
                value.setValue(valueDTO.getValue());
                value.setLabel(label);
                valueList.add(value);
            }
            label.setValues(valueList);
            labelList.add(label);
        }

        group.setLabels(labelList);
        group = groupRepository.save(group);

        return convertToDTO(group);
    }

    private MetadataGroupDTO convertToDTO(MetadataGroup group) {
        MetadataGroupDTO dto = new MetadataGroupDTO();
        dto.setId(group.getId());
        dto.setGroupName(group.getGroupName());
        dto.setDescription(group.getDescription());

        List<MetadataLabelDTO> labelDTOs = group.getLabels().stream().map(label -> {
            MetadataLabelDTO labelDTO = new MetadataLabelDTO();
            labelDTO.setId(label.getId());
            labelDTO.setLabelName(label.getLabelName());

            List<MetadataValueDTO> valueDTOs = label.getValues().stream().map(value -> {
                MetadataValueDTO valueDTO = new MetadataValueDTO();
                valueDTO.setId(value.getId());
                valueDTO.setValue(value.getValue());
                return valueDTO;
            }).collect(Collectors.toList());

            labelDTO.setValues(valueDTOs);
            return labelDTO;
        }).collect(Collectors.toList());

        dto.setLabels(labelDTOs);
        return dto;
    }



    @Transactional
    public void addMetadataToDocument(Long documentId, MetadataAssignmentDTO requestDTO) {
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        MetadataGroup group = groupRepository.findById(requestDTO.getMetadataGroupId())
                .orElseThrow(() -> new RuntimeException("Metadata group not found"));

        for (MetadataSelectionDTO selection : requestDTO.getSelections()) {
            MetadataLabel label = labelRepository.findByGroupAndLabelName(group, selection.getLabelName())
                    .orElseThrow(() -> new RuntimeException("Label not found in metadata group"));

            for (String valueStr : selection.getValues()) {
                MetadataValue value = valueRepository.findByLabelAndValue(label, valueStr)
                        .orElseThrow(() -> new RuntimeException("Value not found for label"));

                value.setDocument(document); // Associate the value with the document
                valueRepository.save(value);
            }
        }
    }

    public List<DocumentEntity> searchDocumentsByMetadata(MetadataSearchDTO searchDTO) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<DocumentEntity> query = cb.createQuery(DocumentEntity.class);
        Root<DocumentEntity> documentRoot = query.from(DocumentEntity.class);
        Join<DocumentEntity, MetadataValue> valueJoin = documentRoot.join("metadataValues");
        Join<MetadataValue, MetadataLabel> labelJoin = valueJoin.join("label");

        List<Predicate> predicates = new ArrayList<>();
        for (MetadataSearchFilterDTO filter : searchDTO.getFilters()) {
            predicates.add(cb.and(
                    cb.equal(labelJoin.get("labelName"), filter.getLabelName()),
                    cb.equal(valueJoin.get("value"), filter.getValue())
            ));
        }

        query.select(documentRoot).where(cb.and(predicates.toArray(new Predicate[0])));
        return entityManager.createQuery(query).getResultList();
    }


    @Transactional
    public void updateDocumentMetadata(Long documentId, MetadataAssignmentDTO updatedMetadata) {
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        // Update existing metadata or create new ones
        addMetadataToDocument(documentId, updatedMetadata);
    }

    public List<MetadataGroup> getAllMetadataGroups() {
        return groupRepository.findAll();
    }

    @Transactional
    public void deleteMetadataGroup(Long groupId) {
        if (!groupRepository.existsById(groupId)) {
            throw new RuntimeException("Metadata group not found with id: " + groupId);
        }
        groupRepository.deleteById(groupId);
    }


}


