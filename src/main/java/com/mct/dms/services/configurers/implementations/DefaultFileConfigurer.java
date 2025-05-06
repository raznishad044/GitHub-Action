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

import com.mct.dms.documentserver.managers.jwt.JwtManager;
import com.mct.dms.documentserver.models.enums.Action;
import com.mct.dms.documentserver.models.enums.DocumentType;
import com.mct.dms.documentserver.models.filemodel.FileModel;
import com.mct.dms.documentserver.models.filemodel.PermissionModel;
import com.mct.dms.documentserver.util.file.FileUtility;
import com.mct.dms.mappers.Mapper;
import com.mct.dms.services.configurers.FileConfigurer;
import com.mct.dms.services.configurers.wrappers.DefaultDocumentWrapper;
import com.mct.dms.services.configurers.wrappers.DefaultFileWrapper;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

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

//        @Autowired
//        private Mapper mapper;

        @Autowired
        private ModelMapper modelMapper;


        @Autowired
        private com.mct.dms.services.configurers.implementations.DefaultDocumentConfigurer defaultDocumentConfigurer;

        @Autowired
        private DefaultEditorConfigConfigurer defaultEditorConfigConfigurer;

        public void configure(final FileModel fileModel, final DefaultFileWrapper wrapper) { // define the file
                                                                                             // configurer
                if (fileModel != null) { // check if the file model is specified
                        String fileName = wrapper.getFileName(); // get the fileName parameter from the file wrapper
                        Action action = wrapper.getAction(); // get the action parameter from the file wrapper

                        DocumentType documentType = fileUtility
                                        .getDocumentType(fileName); // get the document type of the specified file
                        fileModel.setDocumentType(documentType); // set the document type to the file model
                        fileModel.setType(wrapper.getType()); // set the platform type to the file model

//                        PermissionModel userPermissions = mapper.toModel(wrapper.getUser()
//                                        .getPermissionForEditor()); // convert the permission entity to the model


                        PermissionModel userPermissions = modelMapper.map(wrapper.getUser().getPermissionForEditor(), PermissionModel.class);


                        String fileExt = fileUtility.getFileExtension(wrapper.getFileName());
                        Boolean canEdit = fileUtility.getEditedExts().contains(fileExt);
                        if ((!canEdit && action.equals(Action.edit) || action.equals(Action.fillForms)) && fileUtility
                                        .getFillExts().contains(fileExt)) {
                                canEdit = true;
                                wrapper.setAction(Action.fillForms);
                        }
                        wrapper.setCanEdit(canEdit);

                        DefaultDocumentWrapper documentWrapper = DefaultDocumentWrapper // define the document wrapper
                                        .builder()
                                        .fileName(fileName)
                                        .permission(updatePermissions(userPermissions, action, canEdit))
                                        .favorite(wrapper.getUser().getFavorite())
                                        .isEnableDirectUrl(wrapper.getIsEnableDirectUrl())
                                        .build();

                        defaultDocumentConfigurer
                                        .configure(fileModel.getDocument(), documentWrapper); // define the document
                                                                                              // configurer
                        defaultEditorConfigConfigurer
                                        .configure(fileModel.getEditorConfig(), wrapper); // define the editorConfig
                                                                                          // configurer

                        Map<String, Object> map = new HashMap<>();
                        map.put("type", fileModel.getType());
                        map.put("documentType", documentType);
                        map.put("document", fileModel.getDocument());
                        map.put("editorConfig", fileModel.getEditorConfig());

                        fileModel.setToken(jwtManager.createToken(map)); // create a token and set it to the file model
                }
        }

        @Override
        public FileModel getFileModel(final DefaultFileWrapper wrapper) { // get file model
                FileModel fileModel = fileModelObjectFactory.getObject();
                configure(fileModel, wrapper); // and configure it
                return fileModel;
        }

        private PermissionModel updatePermissions(final PermissionModel userPermissions, final Action action, final Boolean canEdit) {
                if (userPermissions == null) {
                        throw new IllegalArgumentException("userPermissions cannot be null");
                }


                userPermissions.setComment(
                        !action.equals(Action.view)
                                && !action.equals(Action.fillForms)
                                && !action.equals(Action.embedded)
                                && !action.equals(Action.blockcontent));

                userPermissions.setFillForms(
                        !action.equals(Action.view)
                                && !action.equals(Action.comment)
                                && !action.equals(Action.blockcontent));

                userPermissions.setReview(canEdit
                        && (action.equals(Action.review) || action.equals(Action.edit)));

                userPermissions.setEdit(canEdit
                        && (action.equals(Action.view)
                        || action.equals(Action.edit)
                        || action.equals(Action.filter)
                        || action.equals(Action.blockcontent)));

                return userPermissions;
        }
}
