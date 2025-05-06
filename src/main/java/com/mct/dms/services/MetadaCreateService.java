package com.mct.dms.services;

import com.mct.dms.dto.MetadataGroup2DTO;
import com.mct.dms.dto.MetadataLabel2DTO;
import com.mct.dms.entities.MetadataGroup;
import com.mct.dms.entities.MetadataLabel;
import com.mct.dms.entities.MetadataType;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.MetadataGroupRepo;
import com.mct.dms.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;


@Service

public class MetadaCreateService {


    private static final Logger log = LoggerFactory.getLogger(MetadaCreateService.class);

    @Autowired
    private MetadataGroupRepo groupRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public MetadataGroup2DTO createMetadataGroup(MetadataGroup2DTO requestDTO) {
        MetadataGroup group = new MetadataGroup();
        group.setGroupName(requestDTO.getGroupName());
        group.setDescription(requestDTO.getDescription());

        MetadataGroup finalGroup = group;
        List<MetadataLabel> labelList = requestDTO.getLabels().stream().map(labelDTO -> {
            MetadataLabel label = new MetadataLabel();
            label.setLabelName(labelDTO.getLabelName());
            label.setGroup(finalGroup);

            // Convert MetadataType2DTO List<String> type to Entity
            List<MetadataType> typeList = labelDTO.getType().stream()
                    .map(typeStr -> {
                        MetadataType type = new MetadataType();
                        try {
                            type.setType(MetadataType.TypeEnum.valueOf(typeStr.toUpperCase())); // Convert String to Enum
                        } catch (IllegalArgumentException e) {
                            throw new RuntimeException("Invalid MetadataType: " + typeStr);
                        }
                        type.setLabel(label);
                        return type;
                    }).collect(Collectors.toList());


            label.setType(typeList);
            return label;
        }).collect(Collectors.toList());

        group.setLabels(labelList);
        group = groupRepository.save(group);

        auditLogService.logAction("Metadata created successfully", "Document", null, getLoggedInUserEmail());
        return convertGroupToDTO(group);
    }

    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getEmail) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
    }


    private MetadataGroup2DTO convertGroupToDTO(MetadataGroup group) {
        MetadataGroup2DTO dto = new MetadataGroup2DTO();
        dto.setId(group.getId());
        dto.setGroupName(group.getGroupName());
        dto.setDescription(group.getDescription());

        dto.setLabels(group.getLabels().stream()
                .map(this::convertLabelToDTO)
                .collect(Collectors.toList()));

        return dto;
    }


    private MetadataLabel2DTO convertLabelToDTO(MetadataLabel label) {
        MetadataLabel2DTO dto = new MetadataLabel2DTO();
        dto.setId(label.getId());
        dto.setLabelName(label.getLabelName());

        // Convert List<MetadataType> to List<String>
        if (label.getType() != null && !label.getType().isEmpty()) {
            List<String> typeStrings = label.getType().stream()
                    .map(type -> type.getType().name()) // Convert Enum to String
                    .collect(Collectors.toList());
            dto.setType(typeStrings);
        }
        return dto;
    }
}




