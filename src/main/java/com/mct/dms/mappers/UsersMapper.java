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

import com.mct.dms.documentserver.models.filemodel.PermissionModel;
import com.mct.dms.dto.UserDto;
import com.mct.dms.entities.Permission;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import com.mct.dms.entities.User;

import jakarta.annotation.PostConstruct;

import java.util.Objects;

@Component
@Primary
public class UsersMapper extends AbstractMapper<User, UserDto> {

    @Autowired
    private PermissionsMapper permissionsMapper;

    public UsersMapper() {
        super(UserDto.class);
    }

    @PostConstruct
    public void configure() {
        mapper.createTypeMap(User.class, UserDto.class)
                .setPostConverter(modelConverter());
    }

    @Override
    protected void handleSpecificFields(final User source, final UserDto destination) {
        if (source == null) {
            return;
        }

        destination.setId(source.getId());
        destination.setFullName(source.getFullName());
        destination.setEmail(source.getEmail());
        destination.setGroup(source.getGroup());

        if (source.getDepartment() != null) {
            destination.setDepartment(source.getDepartment().getDepartmentName());
        }

        Permission sourcePermission = source.getPermission();
        if (sourcePermission != null) {
            PermissionModel permissionModel = permissionsMapper.toModel(sourcePermission);
            // Add additional permission mapping if necessary
        }
    }
}
