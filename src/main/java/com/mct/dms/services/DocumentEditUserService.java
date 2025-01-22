package com.mct.dms.services;

<<<<<<< 7cafdb6645c0f62ef64110f6a2268c76a5a95b33
import com.mct.dms.entities.DocumentEditUser;
import com.mct.dms.entities.Group;
import com.mct.dms.entities.Permission;
import com.mct.dms.repositories.DocumentEditUserRepo;
=======

import java.util.List;
import java.util.Optional;

>>>>>>> 618e08716f5cb227a31a42e7499da0287d753094
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mct.dms.entities.DocumentEditUser;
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

    // get a list of all users
    public List<DocumentEditUser> findAll() {
        return documentEditUserRepo.findAll();
    }

    // get a user by their ID
    public Optional<DocumentEditUser> findUserById(final Integer userId) {
        return documentEditUserRepo.findById(userId);
    }

    // create a user with the specified parameters
    public DocumentEditUser createUser(final String name, final String email,
            final List<String> description, final String group,
            final List<String> reviewGroups,
            final List<String> viewGroups,
            final List<String> editGroups,
            final List<String> removeGroups,
            final List<String> userInfoGroups, final Boolean favoriteDoc,
            final Boolean chat,
            final Boolean protect,
            final Boolean avatar) {
        DocumentEditUser newUser = new DocumentEditUser();
        newUser.setName(name);  // set the user name
        newUser.setEmail(email);  // set the user email
        newUser.setGroup(groupServices.createGroup(group));  // set the user group
        newUser.setDescriptions(description);  // set the user description
        newUser.setFavorite(favoriteDoc);  // specify if the user has the favorite documents or not
        newUser.setAvatar(avatar);

        List<Group> groupsReview = groupServices
                .createGroups(reviewGroups);  // define the groups whose changes the user can accept/reject
        List<Group> commentGroupsView = groupServices
                .createGroups(viewGroups);  // defines the groups whose comments the user can view
        List<Group> commentGroupsEdit = groupServices
                .createGroups(editGroups);  // defines the groups whose comments the user can edit
        List<Group> commentGroupsRemove = groupServices
                .createGroups(removeGroups);  // defines the groups whose comments the user can remove
        List<Group> usInfoGroups = groupServices.createGroups(userInfoGroups);

        Permission permission = permissionService
                .createPermission(groupsReview,
                        commentGroupsView,
                        commentGroupsEdit,
                        commentGroupsRemove,
                        usInfoGroups,
                        chat,
                        protect);  // specify permissions for the current user
        newUser.setPermissions(permission);

        documentEditUserRepo.save(newUser); // save a new user

        return newUser;
    }

<<<<<<< 7cafdb6645c0f62ef64110f6a2268c76a5a95b33
=======
    public Optional<DocumentEditUser> findUserById(Long userId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findUserById'");
    }




>>>>>>> 618e08716f5cb227a31a42e7499da0287d753094
}
