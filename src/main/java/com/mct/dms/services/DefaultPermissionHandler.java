package com.mct.dms.services;

import com.mct.dms.documentserver.models.filemodel.CommentGroup;
import com.mct.dms.documentserver.models.filemodel.PermissionModel;
import com.mct.dms.entities.Group;
import com.mct.dms.entities.Permission;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.PermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DefaultPermissionHandler {


    @Autowired
    private PermissionRepository permissionRepository;

    public Permission createDefaultPermission(User user) {
        Permission permission = new Permission();

        // Set default boolean permissions
        permission.setComment(true);
        permission.setCopy(true);
        permission.setDownload(true);
        permission.setEdit(true);
        permission.setPrint(true);
        permission.setFillForms(true);
        permission.setModifyFilter(true);
        permission.setModifyContentControl(true);
        permission.setReview(true);
        permission.setChat(true);
        permission.setProtect(true);

        // Initialize empty lists for group permissions
        permission.setReviewGroups(new ArrayList<>());
        permission.setUserInfoGroups(new ArrayList<>());

        // Set default comment groups
        CommentGroup commentGroup = new CommentGroup();
        permission.setCommentsViewGroups((List<Group>) commentGroup);

        return permissionRepository.save(permission);
    }


    public PermissionModel convertToPermissionModel(Permission permission) {
        if (permission == null) {
            return createDefaultPermissionModel();
        }

        PermissionModel permissionModel = new PermissionModel();

        // Map basic permissions
        permissionModel.setComment(permission.getComment());
        permissionModel.setCopy(permission.getCopy());
        permissionModel.setDownload(permission.getDownload());
        permissionModel.setEdit(permission.getEdit());
        permissionModel.setPrint(permission.getPrint());
        permissionModel.setFillForms(permission.getFillForms());
        permissionModel.setModifyFilter(permission.getModifyFilter());
        permissionModel.setModifyContentControl(permission.getModifyContentControl());
        permissionModel.setReview(permission.getReview());
        permissionModel.setChat(permission.getChat());
        permissionModel.setProtect(permission.getProtect());

        // Convert Group objects to String names for the lists
        if (permission.getReviewGroups() != null) {
            permissionModel.setReviewGroups(
                    permission.getReviewGroups().stream()
                            .map(Group::getName)
                            .collect(Collectors.toList())
            );
        }

        // Handle CommentGroups conversion
        if (permission.getCommentsViewGroups() != null) {
            CommentGroup commentGroup = new CommentGroup(
                    permission.getCommentsViewGroups().stream()
                            .map(Group::getName)
                            .collect(Collectors.toList()),
                    permission.getCommentsEditGroups().stream()
                            .map(Group::getName)
                            .collect(Collectors.toList()),
                    permission.getCommentsRemoveGroups().stream()
                            .map(Group::getName)
                            .collect(Collectors.toList())
            );
            permissionModel.setCommentGroups(commentGroup);
        }

        // Convert UserInfoGroups
        if (permission.getUserInfoGroups() != null) {
            permissionModel.setUserInfoGroups(
                    permission.getUserInfoGroups().stream()
                            .map(Group::getName)
                            .collect(Collectors.toList())
            );
        }

        return permissionModel;
    }

    private PermissionModel createDefaultPermissionModel() {
        PermissionModel permissionModel = new PermissionModel();

        // Set default values
        permissionModel.setComment(true);
        permissionModel.setCopy(true);
        permissionModel.setDownload(true);
        permissionModel.setEdit(true);
        permissionModel.setPrint(true);
        permissionModel.setFillForms(true);
        permissionModel.setModifyFilter(true);
        permissionModel.setModifyContentControl(true);
        permissionModel.setReview(true);
        permissionModel.setChat(true);
        permissionModel.setProtect(true);

        return permissionModel;
    }

}
