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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mct.dms.AdminServices.RegistrationEmailService;
import com.mct.dms.AdminServices.UserDetailsImpl;
import com.mct.dms.documentserver.managers.jwt.JwtManager;
import com.mct.dms.documentserver.models.enums.Action;
import com.mct.dms.documentserver.models.enums.Type;
import com.mct.dms.documentserver.models.filemodel.FileModel;
import com.mct.dms.documentserver.storage.FileStoragePathBuilder;
import com.mct.dms.dto.Mentions;
import com.mct.dms.dto.Protect;
import com.mct.dms.dto.UserInfo;
import com.mct.dms.entities.AdminRegistration;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.User;
import com.mct.dms.services.DocumentDataWithPermissionService;
import com.mct.dms.services.UserService;
import com.mct.dms.services.configurers.FileConfigurer;
import com.mct.dms.services.configurers.wrappers.DefaultFileWrapper;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

import static com.mct.dms.documentserver.util.Constants.ANONYMOUS_USER_ID;

// @CrossOrigin(origins = "*", maxAge = 3600)
@Slf4j
//@RequestMapping("/fileEditor") // Define a base path for the API
@Controller
@CrossOrigin("*")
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
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FileConfigurer<DefaultFileWrapper> fileConfigurer;

    @Autowired
    private DocumentDataWithPermissionService documentService;


    @GetMapping(path = "${url.editor}")
    @ResponseBody
    public ResponseEntity<FileModel> getEditorConfig(@RequestParam("documentId") final Long documentId,
                                                     @RequestParam(value = "action", required = false) final String actionParam,
                                                     @RequestParam(value = "type", required = false) final String typeParam,
                                                     @RequestParam(value = "actionLink", required = false) final String actionLink,
                                                     @RequestParam(value = "directUrl", required = false, defaultValue = "false") final Boolean directUrl,
                                                     @CookieValue(value = "ulang", required = false, defaultValue = "en") final String lang) throws JsonProcessingException {
        // ✅ Step 1: Fetch the current logged-in user
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        // ✅ Step 2: Retrieve the document from the database using documentId
        Optional<DocumentEntity> documentOptional = documentService.findById(documentId);
        if (documentOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        DocumentEntity document = documentOptional.get();
        String filePath = document.getFilePath(); // ✅ Get the actual file path
        System.out.println("Document ID: " + documentId);
        System.out.println("Fetched File Path: " + filePath);


        if (filePath == null || filePath.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }

        // ✅ Step 3: Generate ONLYOFFICE Configuration
        Action action = actionParam != null ? Action.valueOf(actionParam) : Action.edit;
        Type type = typeParam != null ? Type.valueOf(typeParam) : Type.desktop;
        Locale locale = resolveLocale(lang);

        currentUser.setImage(currentUser.getAvatar() != null && currentUser.getAvatar() ?
                storagePathBuilder.getServerUrl(true) + "/css/img/uid-" + currentUser.getId() + ".png" : null);

        FileModel fileModel = fileConfigurer.getFileModel(
                DefaultFileWrapper.builder()
                        .fileName(new File(filePath).getName()) // ✅ Extract filename from filePath
                        .type(type)
                        .lang(locale.toLanguageTag())
                        .action(action)
                        .user(currentUser)
                        .actionData(actionLink)
                        .isEnableDirectUrl(directUrl)
                        .build());

        configureModelAttributes(fileModel, directUrl, currentUser);

        // ✅ Step 4: Return the ONLYOFFICE configuration so frontend can open it
        return ResponseEntity.ok(fileModel);
    }

//    @GetMapping(path = "${url.editor}")
//    @ResponseBody
//    public ResponseEntity<FileModel> getEditorConfig(@RequestParam("fileName") final String fileName,
//                                                     @RequestParam(value = "action", required = false) final String actionParam,
//                                                     @RequestParam(value = "type", required = false) final String typeParam,
//                                                     @RequestParam(value = "actionLink", required = false) final String actionLink,
//                                                     @RequestParam(value = "directUrl", required = false, defaultValue = "false") final Boolean directUrl,
//                                                     @CookieValue(value = "ulang", required = false, defaultValue = "en") final String lang) throws JsonProcessingException {
//        User currentUser = getCurrentUser();
//        if (currentUser == null) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
//        }
//
//        Action action = actionParam != null ? Action.valueOf(actionParam) : Action.edit;
//        Type type = typeParam != null ? Type.valueOf(typeParam) : Type.desktop;
//        Locale locale = resolveLocale(lang);
//
//        currentUser.setImage(currentUser.getAvatar() != null && currentUser.getAvatar() ?
//                storagePathBuilder.getServerUrl(true) + "/css/img/uid-" + currentUser.getId() + ".png" : null);
//
//        FileModel fileModel = fileConfigurer.getFileModel(
//                DefaultFileWrapper.builder()
//                        .fileName(fileName)
//                        .type(type)
//                        .lang(locale.toLanguageTag())
//                        .action(action)
//                        .user(currentUser)
//                        .actionData(actionLink)
//                        .isEnableDirectUrl(directUrl)
//                        .build());
//
//        configureModelAttributes(fileModel, directUrl, currentUser);
//        return ResponseEntity.ok(fileModel);
//    }
    private List<Mentions> getUserMentions(User currentUser) {
        List<Mentions> usersForMentions = new ArrayList<>();
        if (currentUser != null) {
            userService.findAll().stream()
                    .filter(u -> !u.getId().equals(currentUser.getId()) &&
                            !u.getId().equals(Long.valueOf(ANONYMOUS_USER_ID)))
                    .forEach(u -> usersForMentions.add(new Mentions(u.getFullName(), u.getEmail())));
        }
        return usersForMentions;
    }

    private List<UserInfo> getUsersInfo(User currentUser) {
        List<UserInfo> usersInfo = new ArrayList<>();
        if (currentUser != null) {
            userService.findAll().forEach(u -> {
                String image = (u.getAvatar() != null && u.getAvatar()) ?
                        storagePathBuilder.getServerUrl(true) + "/css/img/uid-" + u.getId() + ".png" : null;
                usersInfo.add(new UserInfo(u.getId(), u.getFullName(), u.getEmail(), image));
            });
        }
        return usersInfo;
    }

    private List<Protect> getUserProtect(User currentUser) {
        List<Protect> usersForProtect = new ArrayList<>();
        if (currentUser != null) {
            userService.findAll().stream()
                    .filter(u -> !u.getId().equals(currentUser.getId()) &&
                            !u.getId().equals(Long.valueOf(ANONYMOUS_USER_ID)))
                    .forEach(u -> usersForProtect.add(
                            new Protect(Math.toIntExact(u.getId()), u.getFullName(), u.getEmail())));
        }
        return usersForProtect;
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();
        return userService.findUserById(userPrincipal.getId().intValue())
                .orElse(null);
    }

    private Locale resolveLocale(String lang) {
        List<String> langsAndKeys = Arrays.asList(langs.split("\\|"));
        for (String langAndKey : langsAndKeys) {
            String[] couple = langAndKey.split(":");
            if (couple[0].equals(lang)) {
                String[] langAndCountry = couple[0].split("-");
                return new Locale(langAndCountry[0],
                        langAndCountry.length > 1 ? langAndCountry[1] : "");
            }
        }
        return new Locale("en");
    }

//    private void configureModelAttributes(FileModel fileModel, Boolean directUrl, User currentUser) throws JsonProcessingException {
//        fileModel.setDocserviceApiUrl(docserviceSite + docserviceApiUrl);
//        fileModel.setDataInsertImage(getInsertImage(directUrl));
//        fileModel.setDataDocument(getCompareFile(directUrl));
//        fileModel.setDataSpreadsheet(getSpreadsheet(directUrl));
//        fileModel.setUsersForMentions(getUserMentions(currentUser));
//        fileModel.setUsersInfo(getUsersInfo(currentUser));
//        fileModel.setUsersForProtect(getUserProtect(currentUser));
//



    private void configureModelAttributes(FileModel fileModel, Boolean directUrl, User currentUser) throws JsonProcessingException {
        fileModel.setDocserviceApiUrl(docserviceSite + docserviceApiUrl);
        fileModel.setDataInsertImage(getInsertImage(directUrl));
        fileModel.setDataDocument(getCompareFile(directUrl));
        fileModel.setDataSpreadsheet(getSpreadsheet(directUrl));
        fileModel.setUsersForMentions(getUserMentions(currentUser));
        fileModel.setUsersInfo(getUsersInfo(currentUser));
        fileModel.setUsersForProtect(getUserProtect(currentUser));

        // Disable the ability to create new documents
        fileModel.getEditorConfig().setCanRequestCreateNew(false);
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

        return objectMapper.writeValueAsString(dataInsertImage)
                .substring(1, objectMapper.writeValueAsString(dataInsertImage).length() - 1);
    }

    @SneakyThrows
    private String getCompareFile(final Boolean directUrl) {
        Map<String, Object> dataDocument = new HashMap<>();
        dataDocument.put("fileType", "docx");
        dataDocument.put("url", storagePathBuilder.getServerUrl(true) + "/assets?name=sample.docx");
        if (directUrl) {
            dataDocument.put("directUrl", storagePathBuilder.getServerUrl(true) + "/assets?name=sample.docx");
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
            dataSpreadsheet.put("directUrl", storagePathBuilder.getServerUrl(true) + "/csv");
        }

        if (jwtManager.tokenEnabled()) {
            dataSpreadsheet.put("token", jwtManager.createToken(dataSpreadsheet));
        }

        return objectMapper.writeValueAsString(dataSpreadsheet);
    }
//    @GetMapping(path = "${url.editor}")
//    public String index(@RequestParam("fileName") final String fileName,
//                        @RequestParam(value = "action", required = false) final String actionParam,
//                        @RequestParam(value = "type", required = false) final String typeParam,
//                        @RequestParam(value = "actionLink", required = false) final String actionLink,
//                        @RequestParam(value = "directUrl", required = false, defaultValue = "false") final Boolean directUrl,
//                        @CookieValue(value = "ulang", required = false, defaultValue = "en") final String lang,
//                        final Model model) throws JsonProcessingException {
//
//        User currentUser = getCurrentUser();
//        if (currentUser == null) {
//            return "index.html";
//        }
//
//        Action action = actionParam != null ? Action.valueOf(actionParam) : Action.edit;
//        Type type = typeParam != null ? Type.valueOf(typeParam) : Type.desktop;
//        Locale locale = resolveLocale(lang);
//
//        currentUser.setImage(currentUser.getAvatar() != null && currentUser.getAvatar() ?
//                storagePathBuilder.getServerUrl(true) + "/css/img/uid-" + currentUser.getId() + ".png" : null);
//
//        FileModel fileModel = fileConfigurer.getFileModel(
//                DefaultFileWrapper.builder()
//                        .fileName(fileName)
//                        .type(type)
//                        .lang(locale.toLanguageTag())
//                        .action(action)
//                        .user(currentUser)
//                        .actionData(actionLink)
//                        .isEnableDirectUrl(directUrl)
//                        .build());
//
//        configureModelAttributes(model, fileModel, directUrl, currentUser);
//
//        return "editor.html";
//    }
//
//    private List<Mentions> getUserMentions(User currentUser) {
//        List<Mentions> usersForMentions = new ArrayList<>();
//        if (currentUser != null) {
//            userService.findAll().stream()
//                    .filter(u -> !u.getId().equals(currentUser.getId()) &&
//                            !u.getId().equals(Long.valueOf(ANONYMOUS_USER_ID)))
//                    .forEach(u -> usersForMentions.add(new Mentions(u.getFullName(), u.getEmail())));
//        }
//        return usersForMentions;
//    }
//
//    private List<UserInfo> getUsersInfo(User currentUser) {
//        List<UserInfo> usersInfo = new ArrayList<>();
//        if (currentUser != null) {
//            userService.findAll().forEach(u -> {
//                String image = (u.getAvatar() != null && u.getAvatar()) ?
//                        storagePathBuilder.getServerUrl(true) + "/css/img/uid-" + u.getId() + ".png" : null;
//                usersInfo.add(new UserInfo(u.getId(), u.getFullName(), u.getEmail(), image));
//            });
//        }
//        return usersInfo;
//    }
//
//    private List<Protect> getUserProtect(User currentUser) {
//        List<Protect> usersForProtect = new ArrayList<>();
//        if (currentUser != null) {
//            userService.findAll().stream()
//                    .filter(u -> !u.getId().equals(currentUser.getId()) &&
//                            !u.getId().equals(Long.valueOf(ANONYMOUS_USER_ID)))
//                    .forEach(u -> usersForProtect.add(
//                            new Protect(Math.toIntExact(u.getId()), u.getFullName(), u.getEmail())));
//        }
//        return usersForProtect;
//    }
//
//    private User getCurrentUser() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        if (authentication == null || !authentication.isAuthenticated()) {
//            return null;
//        }
//
//        UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();
//        return userService.findUserById(userPrincipal.getId().intValue())
//                .orElse(null);
//    }
//
//    private Locale resolveLocale(String lang) {
//        List<String> langsAndKeys = Arrays.asList(langs.split("\\|"));
//        for (String langAndKey : langsAndKeys) {
//            String[] couple = langAndKey.split(":");
//            if (couple[0].equals(lang)) {
//                String[] langAndCountry = couple[0].split("-");
//                return new Locale(langAndCountry[0],
//                        langAndCountry.length > 1 ? langAndCountry[1] : "");
//            }
//        }
//        return new Locale("en");
//    }
//
//    private void configureModelAttributes(Model model, FileModel fileModel,
//                                          Boolean directUrl, User currentUser) throws JsonProcessingException {
//        model.addAttribute("model", fileModel);
//        model.addAttribute("docserviceApiUrl", docserviceSite + docserviceApiUrl);
//        model.addAttribute("dataInsertImage", getInsertImage(directUrl));
//        model.addAttribute("dataDocument", getCompareFile(directUrl));
//        model.addAttribute("dataSpreadsheet", getSpreadsheet(directUrl));
//        model.addAttribute("usersForMentions", getUserMentions(currentUser));
//        model.addAttribute("usersInfo", getUsersInfo(currentUser));
//        model.addAttribute("usersForProtect", getUserProtect(currentUser));
//    }
//
//    @SneakyThrows
//    private String getInsertImage(final Boolean directUrl) { // get an image that will be inserted into the document
//        Map<String, Object> dataInsertImage = new HashMap<>();
//        dataInsertImage.put("fileType", "png");
//        dataInsertImage.put("url", storagePathBuilder.getServerUrl(true) + "/css/img/logo.png");
//        if (directUrl) {
//            dataInsertImage.put("directUrl", storagePathBuilder
//                    .getServerUrl(false) + "/css/img/logo.png");
//        }
//
//        // check if the document token is enabled
//        if (jwtManager.tokenEnabled()) {
//
//            // create token from the dataInsertImage object
//            dataInsertImage.put("token", jwtManager.createToken(dataInsertImage));
//        }
//
//        return objectMapper.writeValueAsString(dataInsertImage)
//                .substring(1, objectMapper.writeValueAsString(dataInsertImage).length() - 1);
//    }
//
//    // get a document that will be compared with the current document
//    @SneakyThrows
//    private String getCompareFile(final Boolean directUrl) {
//        Map<String, Object> dataDocument = new HashMap<>();
//        dataDocument.put("fileType", "docx");
//        dataDocument.put("url", storagePathBuilder.getServerUrl(true) + "/assets?name=sample.docx");
//        if (directUrl) {
//            dataDocument.put("directUrl", storagePathBuilder
//                    .getServerUrl(false) + "/assets?name=sample.docx");
//        }
//
//        // check if the document token is enabled
//        if (jwtManager.tokenEnabled()) {
//
//            // create token from the dataDocument object
//            dataDocument.put("token", jwtManager.createToken(dataDocument));
//        }
//
//        return objectMapper.writeValueAsString(dataDocument);
//    }
//
//    @SneakyThrows
//    private String getSpreadsheet(final Boolean directUrl) {
//        Map<String, Object> dataSpreadsheet = new HashMap<>(); // get recipients data for mail merging
//        dataSpreadsheet.put("fileType", "csv");
//        dataSpreadsheet.put("url", storagePathBuilder.getServerUrl(true) + "/csv");
//        if (directUrl) {
//            dataSpreadsheet.put("directUrl", storagePathBuilder.getServerUrl(false) + "/csv");
//        }
//
//        // check if the document token is enabled
//        if (jwtManager.tokenEnabled()) {
//
//            // create token from the dataSpreadsheet object
//            dataSpreadsheet.put("token", jwtManager.createToken(dataSpreadsheet));
//        }
//
//        return objectMapper.writeValueAsString(dataSpreadsheet);
//    }


}