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

package com.mct.dms.mappers;

import com.mct.dms.documentserver.models.filemodel.CommentGroup;
import com.mct.dms.documentserver.models.filemodel.PermissionModel;
import com.mct.dms.entities.Group;
import com.mct.dms.entities.Permission;
import jakarta.annotation.PostConstruct;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@Primary
public class PermissionsMapper extends AbstractMapper<Permission, PermissionModel> {

        private final ModelMapper mapper;

        public PermissionsMapper(ModelMapper mapper) {
                super(PermissionModel.class);
            this.mapper = mapper;
        }

        @PostConstruct
        public void configure() { // configure the permission mapper
                mapper.createTypeMap(Permission.class, PermissionModel.class) // create the type Map
                                .setPostConverter(modelConverter()); // and apply the post converter to it
        }

//        @Override
//        void handleSpecificFields(final Permission source,
//                        final PermissionModel destination) { // handle specific
//                destination.setReviewGroups(
//                        Optional.ofNullable(source.getReviewGroups())
//                                .orElse(Collections.emptyList())
//                                .stream()
//                                .map(Group::getName)
//                                .collect(Collectors.toList())
//                );
//
//                // set the commentGroups parameter
//                destination.setCommentGroups(
//                        new CommentGroup(
//                                Optional.ofNullable(source.getCommentsViewGroups())
//                                        .orElse(Collections.emptyList())
//                                        .stream()
//                                        .map(Group::getName)
//                                        .collect(Collectors.toList()),
//                                Optional.ofNullable(source.getCommentsEditGroups())
//                                        .orElse(Collections.emptyList())
//                                        .stream()
//                                        .map(Group::getName)
//                                        .collect(Collectors.toList()),
//                                Optional.ofNullable(source.getCommentsRemoveGroups())
//                                        .orElse(Collections.emptyList())
//                                        .stream()
//                                        .map(Group::getName)
//                                        .collect(Collectors.toList())
//                        )
//                );
//
//                destination.setUserInfoGroups(
//                        Optional.ofNullable(source.getUserInfoGroups())
//                                .orElse(Collections.emptyList())
//                                .stream()
//                                .map(g -> g.getName())
//                                .collect(Collectors.toList())
//                );
//
//        }


        @Override
        void handleSpecificFields(final Permission source,
                                  final PermissionModel destination) { // handle specific

                destination.setReviewGroups(source.getReviewGroups().stream()
                                .map(g -> g.getName())
                                .collect(Collectors.toList())); // set the reviewGroups parameter
                // set the commentGroups parameter
                destination.setCommentGroups(
                        new CommentGroup(
                                source.getCommentsViewGroups().stream().map(g -> g.getName())
                                        .collect(Collectors.toList()),
                                source.getCommentsEditGroups().stream().map(g -> g.getName())
                                        .collect(Collectors.toList()),
                                source.getCommentsRemoveGroups().stream().map(g -> g.getName())
                                        .collect(Collectors.toList())));


                destination.setUserInfoGroups(source.getUserInfoGroups().stream()
                                .map(g -> g.getName())
                                .collect(Collectors.toList()));
        }

}
