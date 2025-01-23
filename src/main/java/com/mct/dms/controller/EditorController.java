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
package com.mct.dms.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mct.dms.documentserver.managers.jwt.JwtManager;
import com.mct.dms.documentserver.models.enums.Action;
import com.mct.dms.documentserver.models.enums.Type;
import com.mct.dms.documentserver.models.filemodel.FileModel;
import com.mct.dms.documentserver.storage.FileStoragePathBuilder;
import static com.mct.dms.documentserver.util.Constants.ANONYMOUS_USER_ID;
import com.mct.dms.dto.Mentions;
import com.mct.dms.dto.Protect;
import com.mct.dms.dto.UserInfo;
import com.mct.dms.entities.DocumentEditUser;
import com.mct.dms.services.DocumentEditUserService;
import com.mct.dms.services.configurers.FileConfigurer;
import com.mct.dms.services.configurers.wrappers.DefaultFileWrapper;

import lombok.SneakyThrows;

// @CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/fileEditor") // Define a base path for the API
public class EditorController {

    private static final Logger log = LoggerFactory.getLogger(EditorController.class);

    @Value("${files.docservice.url.site}")
    private String docserviceSite;

    @Value("${files.docservice.url.api}")
    private String docserviceApiUrl;

    @Value("${files.docservice.languages}")
    private String langs;

    @Autowired
    private FileStoragePathBuilder storagePathBuilder;

    @Autowired
    private JwtManager jwtManager;

    @Autowired
    private DocumentEditUserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FileConfigurer<DefaultFileWrapper> fileConfigurer;

    @GetMapping("/open")
public ResponseEntity<Map<String, Object>> index(
        @RequestParam("fileName") final String fileName,
        @RequestParam(value = "action", required = false) final String actionParam,
        @RequestParam(value = "type", required = false) final String typeParam,
        @RequestParam(value = "actionLink", required = false) final String actionLink,
        @RequestParam(value = "directUrl", required = false, defaultValue = "false") final Boolean directUrl,
        @CookieValue(name = "uid", required = false) String uid,
        @CookieValue(value = "ulang", required = false) final String lang) throws JsonProcessingException {

    if (uid == null || uid.isEmpty()) {
        log.error("UID is null or empty");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Collections.singletonMap("message", "UID is missing in the request"));
    }

    Action action = Action.edit;
    Type type = Type.desktop;
    Locale locale = new Locale("en");

    if (actionParam != null) {
        action = Action.valueOf(actionParam);
    }
    if (typeParam != null) {
        type = Type.valueOf(typeParam);
    }

    List<String> langsAndKeys = Arrays.asList(langs.split("\\|"));
    for (String langAndKey : langsAndKeys) {
        String[] couple = langAndKey.split(":");
        if (couple[0].equals(lang)) {
            String[] langAndCountry = couple[0].split("-");
            locale = new Locale(langAndCountry[0], langAndCountry.length > 1 ? langAndCountry[1] : "");
        }
    }

    int userId;
    try {
        userId = Integer.parseInt(uid);
    } catch (NumberFormatException e) {
        log.error("Invalid UID format: {}", uid, e);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Collections.singletonMap("message", "Invalid UID format"));
    }

    Optional<DocumentEditUser> optionalUser = userService.findUserById(userId);

    if (!optionalUser.isPresent()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Collections.singletonMap("message", "User not found"));
    }

        DocumentEditUser documentEditUser = optionalUser.get();
        documentEditUser.setImage(documentEditUser.getAvatar()
                ? storagePathBuilder.getServerUrl(true) + "/css/img/uid-" + documentEditUser.getId() + ".png" : null);

    FileModel fileModel = fileConfigurer.getFileModel(
            DefaultFileWrapper.builder()
                    .fileName(fileName)
                    .type(type)
                    .lang(locale.toLanguageTag())
                    .action(action)
                    .user(documentEditUser)
                    .actionData(actionLink)
                    .isEnableDirectUrl(directUrl)
                    .build()
    );

        // Create a response map
        Map<String, Object> response = new HashMap<>();
        response.put("model", fileModel);
        response.put("docserviceApiUrl", docserviceSite + docserviceApiUrl);
        response.put("dataInsertImage", getInsertImage(directUrl));
        response.put("dataDocument", getCompareFile(directUrl));
        response.put("dataSpreadsheet", getSpreadsheet(directUrl));
        response.put("usersForMentions", getUserMentions(uid));
        response.put("usersInfo", getUsersInfo(uid));
        response.put("usersForProtect", getUserProtect(uid));

        return ResponseEntity.ok(response);
    }

    // All other methods remain unchanged
    private List<Mentions> getUserMentions(final String uid) {
        List<Mentions> usersForMentions = new ArrayList<>();
        if (uid != null && !uid.equals("4")) {
            List<DocumentEditUser> list = userService.findAll();
            for (DocumentEditUser u : list) {
                if (u.getId() != Integer.parseInt(uid) && u.getId() != ANONYMOUS_USER_ID) {
                    usersForMentions.add(new Mentions(u.getName(), u.getEmail()));
                }
            }
        }
        return usersForMentions;
    }

    private List<UserInfo> getUsersInfo(final String uid) {
        List<UserInfo> usersInfo = new ArrayList<>();
        if (uid != null && !uid.equals("4")) {
            List<DocumentEditUser> list = userService.findAll();
            for (DocumentEditUser u : list) {
                String image = u.getAvatar() ? storagePathBuilder.getServerUrl(true) + "/css/img/uid-" + u.getId() + ".png" : null;
                usersInfo.add(new UserInfo(u.getId(), u.getName(), u.getEmail(), image));
            }
        }
        return usersInfo;
    }

    private List<Protect> getUserProtect(final String uid) {
        List<Protect> usersForProtect = new ArrayList<>();
        if (uid != null && !uid.equals("4")) {
            List<DocumentEditUser> list = userService.findAll();
            for (DocumentEditUser u : list) {
                if (u.getId() != Integer.parseInt(uid) && u.getId() != ANONYMOUS_USER_ID) {
                    usersForProtect.add(new Protect(u.getId(), u.getName(), u.getEmail()));
                }
            }
        }
        return usersForProtect;
    }

    @SneakyThrows
    private String getInsertImage(final Boolean directUrl) {
        Map<String, Object> dataInsertImage = new HashMap<>();
        dataInsertImage.put("fileType", "png");
        dataInsertImage.put("url", storagePathBuilder.getServerUrl(true) + "/css/img/logo.png");
        if (directUrl) {
            dataInsertImage.put("directUrl", storagePathBuilder.getServerUrl(false) + "/css/img/logo.png");
        }

        if (jwtManager.tokenEnabled()) {
            dataInsertImage.put("token", jwtManager.createToken(dataInsertImage));
        }

        return objectMapper.writeValueAsString(dataInsertImage);
    }

    @SneakyThrows
    private String getCompareFile(final Boolean directUrl) {
        Map<String, Object> dataDocument = new HashMap<>();
        dataDocument.put("fileType", "docx");
        dataDocument.put("url", storagePathBuilder.getServerUrl(true) + "/assets?name=sample.docx");
        if (directUrl) {
            dataDocument.put("directUrl", storagePathBuilder.getServerUrl(false) + "/assets?name=sample.docx");
        }

        if (jwtManager.tokenEnabled()) {
            dataDocument.put("token", jwtManager.createToken(dataDocument));
        }

        return objectMapper.writeValueAsString(dataDocument);
    }

    @SneakyThrows
    private String getSpreadsheet(final Boolean directUrl) {
        Map<String, Object> dataSpreadsheet = new HashMap<>();
        dataSpreadsheet.put("fileType", "csv");
        dataSpreadsheet.put("url", storagePathBuilder.getServerUrl(true) + "/csv");
        if (directUrl) {
            dataSpreadsheet.put("directUrl", storagePathBuilder.getServerUrl(false) + "/csv");
        }

        if (jwtManager.tokenEnabled()) {
            dataSpreadsheet.put("token", jwtManager.createToken(dataSpreadsheet));
        }

        return objectMapper.writeValueAsString(dataSpreadsheet);
    }
}
