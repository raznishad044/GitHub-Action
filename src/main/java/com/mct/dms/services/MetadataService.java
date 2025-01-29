package com.mct.dms.services;

import com.mct.dms.dto.MetadataGroupDTO;
import com.mct.dms.dto.MetadataLabelDTO;
import com.mct.dms.dto.MetadataValueDTO;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.MetadataGroup;
import com.mct.dms.entities.MetadataLabel;
import com.mct.dms.entities.MetadataValue;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.MetadataGroupRepo;
import com.mct.dms.repositories.MetadataLabelRepo;
import com.mct.dms.repositories.MetadataValueRepo;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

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

//    public MetadataGroup createMetadataGroup(MetadataGroup group) {
//        return groupRepository.save(group);
//    }
//
//    public MetadataLabel addMetadataLabel(MetadataLabel label) {
//        MetadataGroup group = groupRepository.findById(label.getId())
//                .orElseThrow(() -> new RuntimeException("Metadata Group not found"));
//        label.setGroup(group);
//        return labelRepository.save(label);
//    }
//
//    public MetadataValue addMetadataValue(MetadataValue value) {
//        MetadataLabel label = labelRepository.findById(value.getId())
//                .orElseThrow(() -> new RuntimeException(" Metadata Label not found"));
//        value.setLabel(label);
//        return valueRepository.save(value);
//    }
//
//    public List<DocumentEntity> searchMetadata(String groupName, String labelName, String value) {
//        return documentRepository.findDocumentsByMetadata(groupName, labelName, value);
//    }

//    @Transactional
//    public void addMetadata(MetadataGroupDTO requestDTO) {
//        // Step 1: Map and save the group entity
//        MetadataGroup group = new MetadataGroup();
//        group.setGroupName(requestDTO.getGroupName());
//        group.setDescription(requestDTO.getDescription());
//        group = groupRepository.save(group); // Save the group to the database
//
//        // Step 2: Iterate over labels in the DTO
//        for (MetadataLabelDTO labelDTO : requestDTO.getLabels()) {
//            // Map and save the label entity
//            MetadataLabel label = new MetadataLabel();
//            label.setLabelName(labelDTO.getLabelName());
//            label.setGroup(group);
//            label = labelRepository.save(label); // Save the label to the database
//
//            // Step 3: Iterate over values in the DTO
//            for (MetadataValueDTO valueDTO : labelDTO.getValues()) {
//                MetadataValue value = new MetadataValue();
//                value.setLabel(label); // Set the associated label entity
//
//                // Find the associated document entity
//                DocumentEntity document = documentRepository.findById(valueDTO.getDocumentId())
//                        .orElseThrow(() -> new RuntimeException("Document not found"));
//                value.setDocument(document); // Associate the document entity
//
//                value.setValue(valueDTO.getValue()); // Set the metadata value
//                valueRepository.save(value); // Save the value to the database
//            }
//        }
//    }


    @Transactional
    public MetadataGroup createMetadataGroup(MetadataGroupDTO requestDTO) {
        MetadataGroup group = new MetadataGroup();
        group.setGroupName(requestDTO.getGroupName());
        group.setDescription(requestDTO.getDescription());
        return groupRepository.save(group);
    }

    @Transactional
    public void addMetadataToDocument(Long documentId, MetadataGroupDTO requestDTO) {
        // Validate document exists
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found with id: " + documentId));

        try {
            // Create or find the metadata group
            MetadataGroup group = new MetadataGroup();
            group.setGroupName(requestDTO.getGroupName());
            group.setDescription(requestDTO.getDescription());
            group = groupRepository.save(group);

            // Process each label
            for (MetadataLabelDTO labelDTO : requestDTO.getLabels()) {
                MetadataLabel label = new MetadataLabel();
                label.setLabelName(labelDTO.getLabelName());
                label.setGroup(group);
                label = labelRepository.save(label);

                // Process values for each label
                for (MetadataValueDTO valueDTO : labelDTO.getValues()) {
                    MetadataValue value = new MetadataValue();
                    value.setValue(valueDTO.getValue());
                    value.setLabel(label);
                    value.setDocument(document);
                    valueRepository.save(value);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error adding metadata to document: " + e.getMessage());
        }
    }

    public List<DocumentEntity> searchDocumentsByMetadata(String groupName, String labelName, String value) {
        try {
            return documentRepository.findDocumentsByMetadata(groupName, labelName, value);
        } catch (Exception e) {
            throw new RuntimeException("Error searching documents by metadata: " + e.getMessage());
        }
    }

    @Transactional
    public void updateDocumentMetadata(Long documentId, MetadataGroupDTO updatedMetadata) {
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


