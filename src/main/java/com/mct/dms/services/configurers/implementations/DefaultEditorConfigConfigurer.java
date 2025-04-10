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

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.reflect.TypeToken;
import com.mct.dms.entities.User;
import com.mct.dms.mappers.Mapper;
import com.mct.dms.services.configurers.EditorConfigConfigurer;
import com.mct.dms.services.configurers.wrappers.DefaultCustomizationWrapper;
import com.mct.dms.services.configurers.wrappers.DefaultEmbeddedWrapper;
import com.mct.dms.services.configurers.wrappers.DefaultFileWrapper;
import com.mct.dms.documentserver.managers.document.DocumentManager;
import com.mct.dms.documentserver.managers.template.TemplateManager;
import com.mct.dms.documentserver.models.enums.Action;
import com.mct.dms.documentserver.models.enums.Mode;
import com.mct.dms.documentserver.models.filemodel.EditorConfig;
import com.mct.dms.documentserver.util.file.FileUtility;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;

@Service
@Primary
public class DefaultEditorConfigConfigurer implements EditorConfigConfigurer<DefaultFileWrapper> {

        @Autowired
        private Mapper<User, com.mct.dms.documentserver.models.filemodel.User> mapper;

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
        public void configure(final EditorConfig config,
                        final DefaultFileWrapper wrapper) {// define the editorConfig configurer



                if (wrapper.getActionData() != null) { // check if the actionData is not empty in the editorConfig
                                                       // wrapper

                        // set actionLink to the editorConfig
                        config.setActionLink(objectMapper.readValue(wrapper.getActionData(),
                                        (JavaType) new TypeToken<HashMap<String, Object>>() {
                                        }.getType()));
                }
                String fileName = wrapper.getFileName(); // set the fileName parameter from the editorConfig wrapper

                boolean userIsAnon = false;
//                boolean userIsAnon = wrapper.getUser()
//                                .getFullName().equals("Anonymous"); // check if the user from the editorConfig wrapper is
//                                                                // anonymous or not

                // set a template to the editorConfig if the user is not anonymous
                config.setTemplates(userIsAnon ? null : templateManager.createTemplates(fileName));
                config.setCallbackUrl(documentManager.getCallback(fileName)); // set the callback URL to the
                                                                              // editorConfig

                config.setCanRequestCreateNew(false);

                // set the document URL where it will be created to the editorConfig if the user
                // is not anonymous
//                config.setCreateUrl(userIsAnon ? null : documentManager.getCreateUrl(fileName, false));
                config.setCreateUrl(null);


                // Add custom configuration to hide the "Create New" button
                HashMap<String, Object> plugins = new HashMap<>();
                plugins.put("pluginsData", new ArrayList<>());

                // Create a plugins configuration to hide the "Create New" button
                HashMap<String, Object> pluginsConfig = new HashMap<>();

                // Define toolbar configuration to hide specific buttons
                HashMap<String, Object> toolbar = new HashMap<>();

                // Specify which buttons to hide
                ArrayList<String> hideButtons = new ArrayList<>();
                hideButtons.add("file:new");  // Hide the "Create New" button

                toolbar.put("hideButtons", hideButtons);
                pluginsConfig.put("toolbar", toolbar);

                plugins.put("pluginsConfig", pluginsConfig);

                // Add the plugins configuration to the editor config
                config.getCustomization().setPlugins(plugins);




                config.setLang(wrapper.getLang()); // set the language to the editorConfig
                Boolean canEdit = wrapper.getCanEdit(); // check if the file of the specified type can be edited or not
                Action action = wrapper.getAction(); // get the action parameter from the editorConfig wrapper
                config.setCoEditing(action.equals(Action.view) && userIsAnon ? new HashMap<String, Object>() {
                        {
                                put("mode", "strict");
                                put("change", false);
                        }
                } : null);

                defaultCustomizationConfigurer.configure(config.getCustomization(),
                                DefaultCustomizationWrapper.builder() // define the customization configurer
                                                .action(action)
                                                .user(userIsAnon ? null : wrapper.getUser())
                                                .build());
                config.setMode(canEdit && !action.equals(Action.view) ? Mode.edit : Mode.view);
                config.setUser(mapper.toModel(wrapper.getUser()));
                defaultEmbeddedConfigurer.configure(config.getEmbedded(), DefaultEmbeddedWrapper.builder()
                                .type(wrapper.getType())
                                .fileName(fileName)
                                .build());
        }
}
