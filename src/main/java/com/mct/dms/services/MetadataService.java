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





//    @Transactional
//    public void updateDocumentMetadata(Long documentId, MetadataAssignmentDTO updatedMetadata) {
//        DocumentEntity document = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        // Update existing metadata or create new ones
//        addMetadataToDocument(documentId, updatedMetadata);
//    }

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


