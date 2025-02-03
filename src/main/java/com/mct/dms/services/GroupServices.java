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

import com.mct.dms.entities.Group;
import com.mct.dms.repositories.GroupRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class GroupServices {

    @Autowired
    private GroupRepository groupRepository;

    // create a new group with the specified name
    // Predefined groups added on startup
    private static final List<String> DEFAULT_GROUPS = List.of("group-1", "group-2", "group-3", "group-4");

    @PostConstruct
    public void initializeGroups() {
        createGroupsIfNotExist(DEFAULT_GROUPS);
    }

    // Create a new group with the specified name
    public Group createGroup(final String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Group name cannot be null or empty");
        }

        return groupRepository.findGroupByName(name)
                .orElseGet(() -> {
                    Group newGroup = new Group();
                    newGroup.setName(name);
                    return groupRepository.save(newGroup);
                });
    }

    // Create multiple groups if they don’t already exist
    public void createGroupsIfNotExist(List<String> groupNames) {
        groupNames.forEach(this::createGroup);
    }

    // Create a list of groups from the reviewGroups permission parameter
    public List<Group> createGroups(final List<String> reviewGroups) {
        if (reviewGroups == null || reviewGroups.isEmpty()) {
            return List.of();
        }
        return reviewGroups.stream()
                .map(this::createGroup)
                .collect(Collectors.toList());
    }
}
