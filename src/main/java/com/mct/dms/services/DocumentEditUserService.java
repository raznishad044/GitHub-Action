package com.mct.dms.services;

import java.util.List;
import java.util.Optional;

import com.mct.dms.documentserver.models.filemodel.CommentGroup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mct.dms.entities.User;
import com.mct.dms.entities.Group;
import com.mct.dms.entities.Permission;
import com.mct.dms.repositories.DocumentEditUserRepo;

@Service
public class DocumentEditUserService {

    private static final Logger log = LoggerFactory.getLogger(DocumentEditUserService.class);

    @Autowired
    private DocumentEditUserRepo documentEditUserRepo;

    @Autowired
    private GroupServices groupServices;

    @Autowired
    private PermissionServices permissionService;

    public List<User> findAll() {
        return documentEditUserRepo.findAll();
    }

    public Optional<User> findUserById(final Integer userId) {
        return documentEditUserRepo.findById(userId);
    }

    public Optional<User> findUserByEmail(final String email) {
        return documentEditUserRepo.findByEmail(email);
    }

    public User createUser(
            final String name,
            final String email,
            final List<String> description,
            final String group,
            final List<String> reviewGroups,
            final List<Group> commentGroups,
            final List<String> userInfoGroups,
            final Boolean favoriteDoc,
            final Boolean chat,
            final Boolean protect,
            final Boolean avatar) {

        // Create and set basic user properties
        User newUser = new User();
        newUser.setName(name);
        newUser.setEmail(email);
        newUser.setGroup(groupServices.createGroup(group));
        newUser.setDescriptions(description);
        newUser.setFavorite(favoriteDoc);
        newUser.setAvatar(avatar);
        newUser.setCanChat(chat);
        newUser.setCanProtectDocuments(protect);

        // Create permission with proper group handling
        Permission permission = permissionService.createPermission(
                reviewGroups,      // Missing parameter
                commentGroups,     // commentViewGroups
                commentGroups,     // commentEditGroups
                commentGroups,     // commentRemoveGroups
                userInfoGroups,
                chat,
                protect
        );

        newUser.setPermission(permission);

        // Save and return the new user
        return documentEditUserRepo.save(newUser);
    }

    // Overloaded method for backward compatibility if needed
    public Optional<User> findUserById(Long userId) {
        if (userId == null) {
            return Optional.empty();
        }
        return documentEditUserRepo.findById(userId.intValue());
    }
}
