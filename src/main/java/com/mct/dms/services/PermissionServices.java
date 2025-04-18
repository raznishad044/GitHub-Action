/**
 *
 * (c) Copyright Ascensio System SIA 2024
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package com.mct.dms.services;

import java.util.HashSet;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mct.dms.entities.Group;
import com.mct.dms.entities.Permission;
import com.mct.dms.repositories.PermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class PermissionServices{

    @Autowired
    private PermissionRepository permissionRepository;

    // create permissions with the specified parameters
    public Set<Permission> createPermission(final List<Group> reviewGroups,
                                            final List<Group> commentViewGroups,
                                            final List<Group> commentEditGroups,
                                            final List<Group> commentRemoveGroups,
                                            final List<Group> userInfoGroups,
                                            final Boolean chat,
                                            final Boolean protect) {

        Permission permission = new Permission();
        permission.setReviewGroups(reviewGroups);  // define the groups whose changes the user can accept/reject
        permission.setCommentsViewGroups(commentViewGroups);  // defines the groups whose comments the user can view
        permission.setCommentsEditGroups(commentEditGroups);  // defines the groups whose comments the user can edit
        permission.setCommentsRemoveGroups(commentRemoveGroups);  // defines the groups whose comments the user can remove
        permission.setUserInfoGroups(userInfoGroups);
        permission.setChat(chat);
        permission.setProtect(protect);

        permissionRepository.save(permission);  // save new permissions

        Set<Permission> permissions = new HashSet<>();
        permissions.add(permission);

        return permissions;
    }

    // update permissions
    public Permission updatePermission(final Permission newPermission) {
        permissionRepository.save(newPermission);  // save new permissions

        return newPermission;
    }
}

