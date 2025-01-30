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
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Primary
public class PermissionsMapper extends AbstractMapper<Permission, PermissionModel> {

    public PermissionsMapper() {
        super(PermissionModel.class);
    }

    @PostConstruct
    public void configure() {
        mapper.createTypeMap(Permission.class, PermissionModel.class)
                .setPostConverter(modelConverter());
    }

    @Override
    protected void handleSpecificFields(final Permission source, final PermissionModel destination) {
        if (source == null || destination == null) {
            return;
        }

        // Map basic permission flags
        mapBasicPermissions(source, destination);

        // Map group-related permissions
        mapGroupPermissions(source, destination);
    }

    private void mapBasicPermissions(Permission source, PermissionModel destination) {
        destination.setComment(source.getComment());
        destination.setCopy(source.getCopy());
        destination.setDownload(source.getDownload());
        destination.setEdit(source.getEdit());
        destination.setPrint(source.getPrint());
        destination.setFillForms(source.getFillForms());
        destination.setModifyFilter(source.getModifyFilter());
        destination.setModifyContentControl(source.getModifyContentControl());
        destination.setReview(source.getReview());
        destination.setChat(source.getChat());
    }

    protected void mapGroupPermissions(Permission source, PermissionModel destination) {
        // Map review groups
        destination.setReviewGroups(source.getReviewGroups());

        // Map comment groups
        if (source.getCommentsViewGroups()!= null) {
            destination.setCommentGroups((CommentGroup) source.getCommentsViewGroups());
        } else {
            destination.setCommentGroups(new CommentGroup(
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>()
            ));
        }

        // Map user info groups
        destination.setUserInfoGroups(source.getUserInfoGroups());
    }


    private List<String> mapGroupNames(List<Group> groups) {
        return groups != null
                ? groups.stream()
                .map(Group::getName)
                .collect(Collectors.toList())
                : new ArrayList<>();
    }
}
