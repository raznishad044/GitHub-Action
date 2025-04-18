//package com.mct.dms.services;
//
//import com.mct.dms.entities.Permission;
//import com.mct.dms.repositories.PermissionRepository;
//import jakarta.annotation.PostConstruct;
//import lombok.extern.slf4j.Slf4j;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//
//@Service
//public class PermissionInitializationService {
//
//    private static final Logger log = LoggerFactory.getLogger(PermissionInitializationService.class);
//
//
//    @Autowired
//    private PermissionRepository permissionRepository;
//
//    @PostConstruct
//    public void initializePermissions() {
//        log.info("Initializing default permissions...");
//
//        // Check if permissions already exist to avoid duplicates
//        if (permissionRepository.count() == 0) {
//            Permission defaultPermission = new Permission();
//            defaultPermission.setComment(true);
//            defaultPermission.setCopy(true);
//            defaultPermission.setDownload(true);
//            defaultPermission.setEdit(true);
//            defaultPermission.setPrint(true);
//            defaultPermission.setFillForms(true);
//            defaultPermission.setModifyFilter(true);
//            defaultPermission.setModifyContentControl(true);
//            defaultPermission.setReview(true);
//            defaultPermission.setChat(true);
//            defaultPermission.setTemplates(true);
//            defaultPermission.setProtect(true);
//
//            permissionRepository.save(defaultPermission);
//            log.info("Default permissions created successfully.");
//        } else {
//            log.info("Permissions already initialized.");
//        }
//    }
//}
