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
package com.mct.dms.services.configurers.implementations;

import com.mct.dms.documentserver.models.enums.Type;
import com.mct.dms.entities.User;
import com.mct.dms.services.DefaultPermissionHandler;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import com.mct.dms.documentserver.managers.jwt.JwtManager;
import com.mct.dms.documentserver.models.enums.Action;
import com.mct.dms.documentserver.models.enums.DocumentType;
import com.mct.dms.documentserver.models.filemodel.FileModel;
import com.mct.dms.documentserver.models.filemodel.PermissionModel;
import com.mct.dms.documentserver.util.file.FileUtility;
import com.mct.dms.mappers.Mapper;
import com.mct.dms.services.configurers.FileConfigurer;
import com.mct.dms.services.configurers.wrappers.DefaultFileWrapper;
import com.mct.dms.services.configurers.wrappers.DefaultDocumentWrapper;

import java.util.HashMap;
import java.util.Map;

@Service
@Primary
public class DefaultFileConfigurer implements FileConfigurer<DefaultFileWrapper> {

    @Autowired
    private ObjectFactory<FileModel> fileModelObjectFactory;

    @Autowired
    private FileUtility fileUtility;

    @Autowired
    private JwtManager jwtManager;

    @Autowired
    private Mapper<com.mct.dms.entities.Permission, PermissionModel> mapper;

    @Autowired
    private DefaultDocumentConfigurer defaultDocumentConfigurer;

    @Autowired
    private DefaultEditorConfigConfigurer defaultEditorConfigConfigurer;

    @Autowired
    private DefaultPermissionHandler permissionHandler;

    @Override
    public void configure(final FileModel fileModel, final DefaultFileWrapper wrapper) {
        if (fileModel == null) {
            return;
        }

        String fileName = wrapper.getFileName();
        Action action = wrapper.getAction();
        User user = wrapper.getUser();

        configureFileModel(fileModel, fileName, wrapper.getType());
        configurePermissionsAndEditability(fileModel, wrapper, action);
        configureDocumentAndEditor(fileModel, wrapper, fileName);
        generateAndSetToken(fileModel);
    }

    @Override
    public FileModel getFileModel(final DefaultFileWrapper wrapper) {
        FileModel fileModel = fileModelObjectFactory.getObject();
        configure(fileModel, wrapper);
        return fileModel;
    }

    private void configureFileModel(FileModel fileModel, String fileName, Type type) {
        DocumentType documentType = fileUtility.getDocumentType(fileName);
        fileModel.setDocumentType(documentType);
        fileModel.setType(type);
    }

    private void configurePermissionsAndEditability(FileModel fileModel, DefaultFileWrapper wrapper, Action action) {
        User user = wrapper.getUser();
        updatePermissions(fileModel, user);

        String fileExt = fileUtility.getFileExtension(wrapper.getFileName());
        Boolean canEdit = determineEditability(fileExt, action, wrapper);
        wrapper.setCanEdit(canEdit);
    }

    private Boolean determineEditability(String fileExt, Action action, DefaultFileWrapper wrapper) {
        Boolean canEdit = fileUtility.getEditedExts().contains(fileExt);
        if ((!canEdit && (action.equals(Action.edit) || action.equals(Action.fillForms)))
                && fileUtility.getFillExts().contains(fileExt)) {
            canEdit = true;
            wrapper.setAction(Action.fillForms);
        }
        return canEdit;
    }

    private void configureDocumentAndEditor(FileModel fileModel, DefaultFileWrapper wrapper, String fileName) {
        DefaultDocumentWrapper documentWrapper = DefaultDocumentWrapper.builder()
                .fileName(fileName)
                .permission(fileModel.getPermission())
                .favorite(wrapper.getUser().getFavorite())
                .isEnableDirectUrl(wrapper.getIsEnableDirectUrl())
                .build();

        defaultDocumentConfigurer.configure(fileModel.getDocument(), documentWrapper);
        defaultEditorConfigConfigurer.configure(fileModel.getEditorConfig(), wrapper);
    }

    private void generateAndSetToken(FileModel fileModel) {
        Map<String, Object> tokenData = new HashMap<>();
        tokenData.put("type", fileModel.getType());
        tokenData.put("documentType", fileModel.getDocumentType());
        tokenData.put("document", fileModel.getDocument());
        tokenData.put("editorConfig", fileModel.getEditorConfig());

        fileModel.setToken(jwtManager.createToken(tokenData));
    }

    private void updatePermissions(FileModel fileModel, User user) {
        if (user != null) {
            if (user.getPermission() == null) {
                user.setPermission(permissionHandler.createDefaultPermission(user));
            }
            fileModel.setPermission(permissionHandler.convertToPermissionModel(user.getPermission()));
        } else {
            fileModel.setPermission(permissionHandler.convertToPermissionModel(null));
        }
    }
}