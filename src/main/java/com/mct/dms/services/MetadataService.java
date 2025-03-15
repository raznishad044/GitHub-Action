package com.mct.dms.services;

import com.mct.dms.dto.*;
import com.mct.dms.entities.MetadataGroup;
import com.mct.dms.entities.MetadataLabel;
import com.mct.dms.entities.MetadataType;
import com.mct.dms.entities.MetadataValue;
import com.mct.dms.repositories.MetadataGroupRepo;
import com.mct.dms.repositories.MetadataLabelRepo;
import com.mct.dms.repositories.MetadataTypeRepo;
import com.mct.dms.repositories.MetadataValueRepo;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


@Service
public class MetadataService {

    private static final Logger log = LoggerFactory.getLogger(MetadataService.class);


    @Autowired
    private MetadataGroupRepo groupRepository;

    @Autowired
    private MetadataValueRepo metadataValueRepo;

    @Autowired
    private MetadataLabelRepo metadataLabelRepo;

    @Autowired
    private MetadataTypeRepo metadataTypeRepo;
//    public MetadataGroupDTO createMetadataGroup(MetadataGroupDTO requestDTO) {
//        MetadataGroup group = new MetadataGroup();
//        group.setGroupName(requestDTO.getGroupName());
//        group.setDescription(requestDTO.getDescription());
//
//        List<MetadataLabel> labelList = new ArrayList<>();
//
//        for (MetadataLabelDTO labelDTO : requestDTO.getLabels()) {
//            MetadataLabel label = new MetadataLabel();
//            label.setLabelName(labelDTO.getLabelName());
//            label.setGroup(group);
//
//            List<MetadataType> typeList = new ArrayList<>();
//            if (labelDTO.getType() != null) {
//                for (String typeStr : labelDTO.getType()) {
//                    try {
//                        MetadataType type = new MetadataType();
//                        type.setType(MetadataType.TypeEnum.valueOf(typeStr.toUpperCase()));
//                        type.setLabel(label);
//                        typeList.add(type);
//                    } catch (IllegalArgumentException e) {
//                        throw new IllegalArgumentException("Invalid metadata type: " + typeStr);
//                    }
//                }
//            }
//
//            label.setType(typeList);
//            labelList.add(label);
//        }
//
//        group.setLabels(labelList);
//        group = groupRepository.save(group);
//
//        return convertGroupToDTO(group);
//    }

//    @Transactional
//    public List<MetadataGroupDTO> getAllMetadataGroups() {
//        log.info("Fetching all metadata groups with labels...");
//
//        List<MetadataGroup> groups = groupRepository.findAllWithLabels();
//
//        if (groups.isEmpty()) {
//            log.warn("No metadata groups found!");
//            return List.of();
//        }
//
//        log.info("Fetched {} metadata groups", groups.size());
//
//        return groups.stream()
//                .map(this::convertGroupToDTO)
//                .collect(Collectors.toList());
//    }
//
//    private MetadataGroupDTO convertGroupToDTO(MetadataGroup group) {
//        MetadataGroupDTO dto = new MetadataGroupDTO();
//        dto.setId(group.getId());
//        dto.setGroupName(group.getGroupName());
//        dto.setDescription(group.getDescription());
//
//        dto.setLabels(group.getLabels().stream()
//                .map(this::convertLabelToDTO)
//                .collect(Collectors.toList()));
//
//        return dto;
//    }
//
//    private MetadataLabelDTO convertLabelToDTO(MetadataLabel label) {
//        MetadataLabelDTO dto = new MetadataLabelDTO();
//        dto.setId(label.getId());
//        dto.setLabelName(label.getLabelName());
//
//        if (label.getType() != null && !label.getType().isEmpty()) {
//            List<MetadataTypeDTO> typeDTOs = label.getType().stream()
//                    .filter(Objects::nonNull) // Ensure non-null values
//                    .map(this::convertTypeToDTO)
//                    .collect(Collectors.toList());
//            dto.setType(typeDTOs);
//        }
//
//        return dto;
//    }
//
//
//    private MetadataTypeDTO convertTypeToDTO(MetadataType type) {
//        MetadataTypeDTO dto = new MetadataTypeDTO();
//        dto.setId(type.getId());
//        dto.setType(type.getType() != null ? MetadataType.TypeEnum.valueOf(type.getType().name()) : null);
//
//        // Fix: Convert single MetadataLabel to an ID
//        dto.setLabelId(type.getLabel().getId());
//
//        return dto;
//    }
//
//    private MetadataValueDTO convertToDTO(MetadataValue metadataValue) {
//        return new MetadataValueDTO(
//                metadataValue.getId(),
//                metadataValue.getValue(),
//                metadataValue.getLabel() != null ? metadataValue.getLabel().getLabelName() : null,
//                metadataValue.getLabel() != null && metadataValue.getLabel().getGroup() != null ?
//                        metadataValue.getLabel().getGroup().getGroupName() : null
//        );
//    }


    @Transactional
    public List<MetadataGroupStructuredDTO> getAllStructuredMetadataGroups() {
        log.info("Fetching all metadata groups with labels and values...");

        List<MetadataGroup> groups = groupRepository.findAllWithLabels();

        if (groups.isEmpty()) {
            log.warn("No metadata groups found!");
            return List.of();
        }

        log.info("Fetched {} metadata groups", groups.size());

        return groups.stream()
                .map(this::convertGroupToStructuredDTO)
                .collect(Collectors.toList());
    }

    private MetadataGroupStructuredDTO convertGroupToStructuredDTO(MetadataGroup group) {
        MetadataGroupStructuredDTO dto = new MetadataGroupStructuredDTO();
        dto.setId(group.getId());
        dto.setGroupName(group.getGroupName());
        dto.setDescription(group.getDescription());

        List<MetadataGroupStructuredDTO.LabelDTO> labelDTOs = group.getLabels().stream()
                .map(label -> {
                    MetadataGroupStructuredDTO.LabelDTO labelDTO = new MetadataGroupStructuredDTO.LabelDTO();
                    labelDTO.setId(label.getId());
                    labelDTO.setLabelName(label.getLabelName());

                    List<MetadataGroupStructuredDTO.LabelDTO.TypeDTO> typeDTOs = label.getType().stream()
                            .map(type -> {
                                MetadataGroupStructuredDTO.LabelDTO.TypeDTO typeDTO = new MetadataGroupStructuredDTO.LabelDTO.TypeDTO();
                                typeDTO.setId(type.getId());
                                typeDTO.setTypeName(type.getType().name());

                                List<MetadataGroupStructuredDTO.ValueDTO> valueDTOs = label.getValues().stream()
                                        .map(value -> new MetadataGroupStructuredDTO.ValueDTO(value.getId(), value.getValue()))
                                        .collect(Collectors.toList());

                                typeDTO.setValues(valueDTOs);
                                return typeDTO;
                            })
                            .collect(Collectors.toList());

                    labelDTO.setTypes(typeDTOs);
                    return labelDTO;
                })
                .collect(Collectors.toList());

        dto.setLabels(labelDTOs);
        return dto;
    }

    private MetadataGroupDTO convertGroupToDTO(MetadataGroup group) {
        MetadataGroupDTO dto = new MetadataGroupDTO();
        dto.setId(group.getId());
        dto.setGroupName(group.getGroupName());
        dto.setDescription(group.getDescription());

        dto.setLabels(group.getLabels().stream()
                .map(this::convertLabelToDTO)
                .collect(Collectors.toList()));

        return dto;
    }

    private MetadataLabelDTO convertLabelToDTO(MetadataLabel label) {
        MetadataLabelDTO dto = new MetadataLabelDTO();
        dto.setId(label.getId());
        dto.setLabelName(label.getLabelName());

        if (label.getType() != null && !label.getType().isEmpty()) {
            List<MetadataTypeDTO> typeDTOs = label.getType().stream()
                    .filter(Objects::nonNull)
                    .map(this::convertTypeToDTO)
                    .collect(Collectors.toList());
            dto.setType(typeDTOs);
        }

        if (label.getValues() != null && !label.getValues().isEmpty()) {
            List<MetadataValueDTO> valueDTOs = label.getValues().stream()
                    .filter(Objects::nonNull)
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            dto.setValues(valueDTOs);
        }

        return dto;
    }

    private MetadataTypeDTO convertTypeToDTO(MetadataType type) {
        MetadataTypeDTO dto = new MetadataTypeDTO();
        dto.setId(type.getId());
        dto.setType(type.getType() != null ? MetadataType.TypeEnum.valueOf(type.getType().name()) : null);
        dto.setLabelId(type.getLabel().getId());

        return dto;
    }

    private MetadataValueDTO convertToDTO(MetadataValue metadataValue) {
        return new MetadataValueDTO(
                metadataValue.getId(),
                metadataValue.getValue(),
                metadataValue.getLabel() != null ? metadataValue.getLabel().getLabelName() : null,
                metadataValue.getLabel() != null && metadataValue.getLabel().getGroup() != null ?
                        metadataValue.getLabel().getGroup().getGroupName() : null
        );
    }
    @Transactional
    public void deleteMetadataGroup(Long groupId) {
        MetadataGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Metadata group not found with id: " + groupId));

        // Step 1: Delete all MetadataValues associated with MetadataLabels
        for (MetadataLabel label : group.getLabels()) {
            metadataValueRepo.deleteByLabel(label);
        }

        // Step 2: Delete all MetadataTypes associated with MetadataLabels
        for (MetadataLabel label : group.getLabels()) {
            metadataTypeRepo.deleteByLabel(label);
        }

        // Step 3: Delete all MetadataLabels
        metadataLabelRepo.deleteAll(group.getLabels());

        // Step 4: Delete the MetadataGroup
        groupRepository.delete(group);
    }

}