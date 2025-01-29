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

import com.mct.dms.documentserver.models.filemodel.PermissionModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
import com.mct.dms.entities.User;
import com.mct.dms.services.DocumentEditUserService;
import com.mct.dms.services.configurers.FileConfigurer;
import com.mct.dms.services.configurers.wrappers.DefaultFileWrapper;

import lombok.SneakyThrows;

// @CrossOrigin(origins = "*", maxAge = 3600)
@Slf4j
@RestController
@RequestMapping("/fileEditor") // Define a base path for the API
public class EditorController {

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
            @CookieValue(value = "ulang", required = false) final String lang) {

        Map<String, Object> response = new HashMap<>();

        try {
            // Validate authentication
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Collections.singletonMap("error", "User not authenticated"));
            }

            // Get current user
            String userEmail = authentication.getName();
            User documentEditUser = userService.findUserByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));

            // Determine action and type
            Action action = Optional.ofNullable(actionParam)
                    .map(param -> {
                        try {
                            return Action.valueOf(param.toLowerCase());
                        } catch (IllegalArgumentException e) {
                            log.warn("Invalid action parameter: {}. Using default: edit", param);
                            return Action.edit;
                        }
                    })
                    .orElse(Action.edit);

            Type type = Optional.ofNullable(typeParam)
                    .map(param -> {
                        try {
                            return Type.valueOf(param.toLowerCase());
                        } catch (IllegalArgumentException e) {
                            log.warn("Invalid type parameter: {}. Using default: desktop", param);
                            return Type.desktop;
                        }
                    })
                    .orElse(Type.desktop);

            // Configure file model
            FileModel fileModel = fileConfigurer.getFileModel(
                    DefaultFileWrapper.builder()
                            .fileName(fileName)
                            .type(type)
                            .lang(lang != null ? lang : "en")
                            .action(action)
                            .user(documentEditUser)
                            .actionData(actionLink)
                            .isEnableDirectUrl(directUrl)
                            .build()
            );

            // Set permissions
            if (fileModel != null) {
                PermissionModel permissions = new PermissionModel();
                permissions.setComment(true);
                fileModel.setPermission(permissions);
            }

            // Build response
            response.put("model", fileModel);
            response.put("docserviceApiUrl", docserviceSite + docserviceApiUrl);

            // Add user-specific data
            String uid = documentEditUser.getId().toString();
            response.put("usersForMentions", getUserMentions(uid));
            response.put("usersInfo", getUsersInfo(uid));
            response.put("usersForProtect", getUserProtect(uid));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error processing file editor request", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("error",
                            "Failed to initialize editor: " + e.getMessage()));
        }
    }




    //    @GetMapping("/open")
//    public ResponseEntity<Map<String, Object>> index(
//            @RequestParam("fileName") final String fileName,
//            @RequestParam(value = "action", required = false) final String actionParam,
//            @RequestParam(value = "type", required = false) final String typeParam,
//            @RequestParam(value = "actionLink", required = false) final String actionLink,
//            @RequestParam(value = "directUrl", required = false, defaultValue = "false") final Boolean directUrl,
//            @CookieValue(value = "ulang", required = false) final String lang) throws JsonProcessingException {
//
//        // Get authenticated user
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        if (authentication == null || !authentication.isAuthenticated()) {
//            log.error("No authenticated user found");
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                    .body(Collections.singletonMap("message", "User not authenticated"));
//        }
//
//        String userEmail = authentication.getName();
//        log.info("Loading user by email: {}", userEmail);
//
//        // Find user by email
//        Optional<User> optionalUser = userService.findUserByEmail(userEmail);
//        if (!optionalUser.isPresent()) {
//            log.error("User not found for email: {}", userEmail);
//            return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                    .body(Collections.singletonMap("message", "User not found"));
//        }
//
//        User documentEditUser = optionalUser.get();
//        String uid = documentEditUser.getId().toString();
//
//        // Set default values
//        Action action = Action.edit;
//        Type type = Type.desktop;
//        Locale locale = new Locale("en");
//
//        // Process action parameter
//        if (actionParam != null) {
//            try {
//                action = Action.valueOf(actionParam);
//            } catch (IllegalArgumentException e) {
//                log.warn("Invalid action parameter: {}", actionParam);
//            }
//        }
//
//        // Process type parameter
//        if (typeParam != null) {
//            try {
//                type = Type.valueOf(typeParam);
//            } catch (IllegalArgumentException e) {
//                log.warn("Invalid type parameter: {}", typeParam);
//            }
//        }
//
//        // Process language
//        if (lang != null) {
//            List<String> langsAndKeys = Arrays.asList(langs.split("\\|"));
//            for (String langAndKey : langsAndKeys) {
//                String[] couple = langAndKey.split(":");
//                if (couple[0].equals(lang)) {
//                    String[] langAndCountry = couple[0].split("-");
//                    locale = new Locale(langAndCountry[0], langAndCountry.length > 1 ? langAndCountry[1] : "");
//                }
//            }
//        }
//
//        // Create response
//        Map<String, Object> response = new HashMap<>();
//        try {
//            FileModel fileModel = fileConfigurer.getFileModel(
//                    DefaultFileWrapper.builder()
//                            .fileName(fileName)
//                            .type(type)
//                            .lang(locale.toLanguageTag())
//                            .action(action)
//                            .user(documentEditUser)
//                            .actionData(actionLink)
//                            .isEnableDirectUrl(directUrl)
//                            .build()
//            );
//
//            response.put("model", fileModel);
//            response.put("docserviceApiUrl", docserviceSite + docserviceApiUrl);
//            response.put("dataInsertImage", getInsertImage(directUrl));
//            response.put("dataDocument", getCompareFile(directUrl));
//            response.put("dataSpreadsheet", getSpreadsheet(directUrl));
//            response.put("usersForMentions", getUserMentions(uid));
//            response.put("usersInfo", getUsersInfo(uid));
//            response.put("usersForProtect", getUserProtect(uid));
//
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            log.error("Error processing file editor request", e);
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(Collections.singletonMap("message", "Error processing request"));
//        }
//    }
//
//
//
//
//    // All other methods remain unchanged
    public List<Mentions> getUserMentions(final String uid) {
        List<Mentions> usersForMentions = new ArrayList<>();

        try {
            if (uid != null && !uid.equals(ANONYMOUS_USER_ID.toString())) {
                Long userId = Long.parseLong(uid);
                List<User> users = userService.findAll();

                for (User user : users) {
                    if (!user.getId().equals(userId) && !user.getId().equals(ANONYMOUS_USER_ID)) {
                        usersForMentions.add(new Mentions(
                                user.getFullName() != null ? user.getFullName() : user.getName(),
                                user.getEmail()
                        ));
                    }
                }
            }
        } catch (NumberFormatException e) {
            log.error("Invalid user ID format: {}", uid);
        } catch (Exception e) {
            log.error("Error while fetching user mentions for user ID: {}", uid, e);
        }

        return usersForMentions;
    }

    private List<UserInfo> getUsersInfo(final String uid) {
        List<UserInfo> usersInfo = new ArrayList<>();

        if (uid != null && !uid.equals("4")) {
            List<User> users = userService.findAll();

            for (User user : users) {
                String imageUrl = null;
                if (user.getStoragePathBuilder() != null) {
                    imageUrl = user.getStoragePathBuilder().getServerUrl(true) +
                            "/css/img/uid-" + user.getId() + ".png";
                }

                usersInfo.add(new UserInfo(
                        user.getId().intValue(),  // Convert Long to Integer for UserInfo
                        user.getName(),
                        user.getEmail(),
                        user.getImage() != null ? user.getImage() : imageUrl
                ));
            }
        }

        return usersInfo;
    }

    private List<Protect> getUserProtect(final String uid) {
        List<Protect> usersForProtect = new ArrayList<>();
        if (uid != null && !uid.equals("4")) {
            List<User> list = userService.findAll();
            for (User u : list) {
                if (u.getId() != Integer.parseInt(uid) && u.getId() != ANONYMOUS_USER_ID) {
                    usersForProtect.add(new Protect(Math.toIntExact(u.getId()), u.getName(), u.getEmail()));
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

