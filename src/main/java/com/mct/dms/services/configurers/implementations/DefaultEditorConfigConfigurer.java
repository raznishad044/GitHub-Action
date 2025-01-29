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

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.reflect.TypeToken;
import com.mct.dms.documentserver.managers.document.DocumentManager;
import com.mct.dms.documentserver.managers.template.TemplateManager;
import com.mct.dms.documentserver.models.enums.Action;
import com.mct.dms.documentserver.models.enums.Mode;
import com.mct.dms.documentserver.models.filemodel.EditorConfig;

import com.mct.dms.documentserver.util.file.FileUtility;
import com.mct.dms.dto.UserDto;
import com.mct.dms.entities.User;
import com.mct.dms.mappers.Mapper;
import com.mct.dms.services.configurers.EditorConfigConfigurer;
import com.mct.dms.services.configurers.wrappers.DefaultCustomizationWrapper;
import com.mct.dms.services.configurers.wrappers.DefaultEmbeddedWrapper;
import com.mct.dms.services.configurers.wrappers.DefaultFileWrapper;

import lombok.SneakyThrows;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.HashMap;

import com.mct.dms.entities.User;

@Service
@Primary
public class DefaultEditorConfigConfigurer implements EditorConfigConfigurer<DefaultFileWrapper> {

    @Autowired
    private Mapper<User, UserDto> mapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DocumentManager documentManager;

    @Autowired
    @Qualifier("sample")
    private TemplateManager templateManager;

    @Autowired
    private DefaultCustomizationConfigurer defaultCustomizationConfigurer;

    @Autowired
    private DefaultEmbeddedConfigurer defaultEmbeddedConfigurer;

    @Autowired
    private FileUtility fileUtility;

    @SneakyThrows
    public void configure(final EditorConfig config, final DefaultFileWrapper wrapper) {
        if (wrapper.getActionData() != null) {
            config.setActionLink(objectMapper.readValue(wrapper.getActionData(),
                    new TypeReference<HashMap<String, Object>>() {
                    }));
        }

        String fileName = wrapper.getFileName();
        boolean userIsAnon = "Anonymous".equals(wrapper.getUser().getName());

        config.setTemplates(userIsAnon ? null : templateManager.createTemplates(fileName));
        config.setCallbackUrl(documentManager.getCallback(fileName));
        config.setCreateUrl(userIsAnon ? null : documentManager.getCreateUrl(fileName, false));
        config.setLang(wrapper.getLang());
        Boolean canEdit = wrapper.getCanEdit();
        Action action = wrapper.getAction();

        config.setCoEditing(action.equals(Action.view) && userIsAnon ? new HashMap<String, Object>() {
            {
                put("mode", "strict");
                put("change", false);
            }
        } : null);

        defaultCustomizationConfigurer.configure(config.getCustomization(),
                DefaultCustomizationWrapper.builder()
                        .action(action)
                        .user(userIsAnon ? null : wrapper.getUser())
                        .build());

        config.setMode(canEdit && !action.equals(Action.view) ? Mode.edit : Mode.view);

        // Correct the mapper logic to set the appropriate user type
        config.setUser(userIsAnon ? null : wrapper.getUser()); // Use the existing User object

        defaultEmbeddedConfigurer.configure(config.getEmbedded(), DefaultEmbeddedWrapper.builder()
                .type(wrapper.getType())
                .fileName(fileName)
                .build());
    }
}
