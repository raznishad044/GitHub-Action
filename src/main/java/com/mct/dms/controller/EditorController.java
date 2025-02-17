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
import com.mct.dms.entities.User;
import com.mct.dms.services.UserService;
import com.mct.dms.services.configurers.FileConfigurer;
import com.mct.dms.services.configurers.wrappers.DefaultFileWrapper;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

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
    private RegistrationEmailService adminService;

    @Autowired
    private RegistrationEmailService adminRegistrationService;  // NEW SERVICE FOR ADMIN DATA


    @Autowired
    private JwtManager jwtManager;

    @Autowired
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FileConfigurer<DefaultFileWrapper> fileConfigurer;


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



    @GetMapping(path = "${url.editor}")
    public String index(@RequestParam("fileName") final String fileName,
                        @RequestParam(value = "action", required = false) final String actionParam,
                        @RequestParam(value = "type", required = false) final String typeParam,
                        @RequestParam(value = "actionLink", required = false) final String actionLink,
                        @RequestParam(value = "directUrl", required = false, defaultValue = "false") final Boolean directUrl,
                        @CookieValue(value = "ulang", required = false, defaultValue = "en") final String lang,
                        final Model model) throws JsonProcessingException {

        User currentUser = getCurrentUser();
        AdminRegistration currentAdmin = getCurrentAdmin(); // GET ADMIN DETAILS

        if (currentUser == null && currentAdmin == null) {
            return "index.html";
        }

        Action action = actionParam != null ? Action.valueOf(actionParam) : Action.edit;
        Type type = typeParam != null ? Type.valueOf(typeParam) : Type.desktop;
        Locale locale = resolveLocale(lang);

        if (currentUser != null) {
            currentUser.setImage(currentUser.getAvatar() != null && currentUser.getAvatar() ?
                    storagePathBuilder.getServerUrl(true) + "/css/img/uid-" + currentUser.getId() + ".png" : null);
        }

        FileModel fileModel = fileConfigurer.getFileModel(
                DefaultFileWrapper.builder()
                        .fileName(fileName)
                        .type(type)
                        .lang(locale.toLanguageTag())
                        .action(action)
                        .user(currentUser)
                        .actionData(actionLink)
                        .isEnableDirectUrl(directUrl)
                        .build());

        configureModelAttributes(model, fileModel, directUrl, currentUser, currentAdmin);

        return "editor.html";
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

    private void configureModelAttributes(Model model, FileModel fileModel,
                                          Boolean directUrl, User currentUser, AdminRegistration currentAdmin) throws JsonProcessingException {
        model.addAttribute("model", fileModel);
        model.addAttribute("docserviceApiUrl", docserviceSite + docserviceApiUrl);
        model.addAttribute("dataInsertImage", getInsertImage(directUrl));
        model.addAttribute("dataDocument", getCompareFile(directUrl));
        model.addAttribute("dataSpreadsheet", getSpreadsheet(directUrl));
        model.addAttribute("usersForMentions", getUserMentions(currentUser, currentAdmin));
        model.addAttribute("usersInfo", getUsersInfo(currentUser, currentAdmin));
        model.addAttribute("usersForProtect", getUserProtect(currentUser, currentAdmin));
    }

    private List<Mentions> getUserMentions(User currentUser, AdminRegistration currentAdmin) {
        List<Mentions> mentionsList = new ArrayList<>();
        List<User> users = userService.findAll(); // ensure this is List<User>
        for (User u : users) {
            mentionsList.add(new Mentions(u.getFullName(), u.getEmail()));
        }
        List<AdminRegistration> admins = adminRegistrationService.findAll(); // ensure this is List<AdminRegistration>
        for (AdminRegistration a : admins) {
            mentionsList.add(new Mentions(a.getFullName(), a.getEmail()));
        }
        return mentionsList;
    }

    private List<UserInfo> getUsersInfo(User currentUser, AdminRegistration currentAdmin) {
        List<UserInfo> usersInfo = new ArrayList<>();
        userService.findAll().forEach(u -> {
            String image = (u.getAvatar() != null && u.getAvatar()) ?
                    storagePathBuilder.getServerUrl(true) + "/css/img/uid-" + u.getId() + ".png" : null;
            usersInfo.add(new UserInfo(u.getId(), u.getFullName(), u.getEmail(), image));
        });
        adminRegistrationService.findAll().forEach(a -> {
            usersInfo.add(
                    new UserInfo(a.getId(), a.getFullName(), a.getEmail(), null)
            );
        });
        return usersInfo;
    }

    private List<Protect> getUserProtect(User currentUser, AdminRegistration currentAdmin) {
        List<Protect> protectList = new ArrayList<>();
        userService.findAll().forEach(u -> protectList.add(new Protect(Math.toIntExact(u.getId()), u.getFullName(), u.getEmail())));
        adminRegistrationService.findAll().forEach(a -> protectList.add(new Protect(Math.toIntExact(a.getId()), a.getFullName(), a.getEmail())));
        return protectList;
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof UserDetailsImpl)) {
            // Log a warning or handle the case appropriately
            return null;
        }
        UserDetailsImpl userPrincipal = (UserDetailsImpl) principal;
        return userService.findUserById(userPrincipal.getId().intValue()).orElse(null);
    }

    private AdminRegistration getCurrentAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof UserDetailsImpl)) {
            // Log a warning or handle accordingly
            return null;
        }
        UserDetailsImpl userPrincipal = (UserDetailsImpl) principal;
        return (AdminRegistration) adminRegistrationService.findAdminById((long) userPrincipal.getId().intValue()).orElse(null);
    }

    @SneakyThrows
    private String getInsertImage(final Boolean directUrl) {
        Map<String, Object> dataInsertImage = new HashMap<>();
        dataInsertImage.put("fileType", "png");
        dataInsertImage.put("url", storagePathBuilder.getServerUrl(true) + "/css/img/logo.png");
        if (directUrl) {
            dataInsertImage.put("directUrl",
                    storagePathBuilder.getServerUrl(false) + "/css/img/logo.png");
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
            dataDocument.put("directUrl",
                    storagePathBuilder.getServerUrl(false) + "/assets?name=sample.docx");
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

//    @GetMapping(path = "${url.editor}")
//    // process request to open the editor page
//    public String index(@RequestParam("fileName") final String fileName,
//            @RequestParam(value = "action", required = false) final String actionParam,
//            @RequestParam(value = "type", required = false) final String typeParam,
//            @RequestParam(value = "actionLink", required = false) final String actionLink,
//            @RequestParam(value = "directUrl", required = false, defaultValue = "false") final Boolean directUrl,
//            @CookieValue(value = "uid") final String uid,
//            @CookieValue(value = "ulang") final String lang,
//            final Model model) throws JsonProcessingException {
//        Action action = Action.edit;
//        Type type = Type.desktop;
//        Locale locale = new Locale("en");
//
//        if (actionParam != null) {
//            action = Action.valueOf(actionParam);
//        }
//        if (typeParam != null) {
//            type = Type.valueOf(typeParam);
//        }
//
//        List<String> langsAndKeys = Arrays.asList(langs.split("\\|"));
//        for (String langAndKey : langsAndKeys) {
//            String[] couple = langAndKey.split(":");
//            if (couple[0].equals(lang)) {
//                String[] langAndCountry = couple[0].split("-");
//                locale = new Locale(langAndCountry[0], langAndCountry.length > 1 ? langAndCountry[1] : "");
//            }
//        }
//
//        Optional<User> optionalUser = userService.findUserById(Integer.parseInt(uid));
//
//        // if the user is not present, return the ONLYOFFICE start page
//        if (!optionalUser.isPresent()) {
//            return "index.html";
//        }
//
//        User user = optionalUser.get();
//        user.setImage(user.getAvatar() ? storagePathBuilder.getServerUrl(true) + "/css/img/uid-"
//                + user.getId() + ".png" : null);
//
//        // get file model with the default file parameters
//        FileModel fileModel = fileConfigurer.getFileModel(
//                DefaultFileWrapper
//                        .builder()
//                        .fileName(fileName)
//                        .type(type)
//                        .lang(locale.toLanguageTag())
//                        .action(action)
//                        .user(user)
//                        .actionData(actionLink)
//                        .isEnableDirectUrl(directUrl)
//                        .build());
//
//        // add attributes to the specified model
//        // add file model with the default parameters to the original model
//        model.addAttribute("model", fileModel);
//
//        // create the document service api URL and add it to the model
//        model.addAttribute("docserviceApiUrl", docserviceSite + docserviceApiUrl);
//
//        // get an image and add it to the model
//        model.addAttribute("dataInsertImage", getInsertImage(directUrl));
//
//        // get a document for comparison and add it to the model
//        model.addAttribute("dataDocument", getCompareFile(directUrl));
//
//        // get recipients data for mail merging and add it to the model
//        model.addAttribute("dataSpreadsheet", getSpreadsheet(directUrl));
//
//        // get user data for mentions and add it to the model
//        model.addAttribute("usersForMentions", getUserMentions(uid));
//
//        model.addAttribute("usersInfo", getUsersInfo(uid));
//
//        // get user data for protect and add it to the model
//        model.addAttribute("usersForProtect", getUserProtect(uid));
//
//        return "editor.html";
//    }
//
//    private List<Mentions> getUserMentions(final String uid) { // get user data for mentions
//        List<Mentions> usersForMentions = new ArrayList<>();
//        if (uid != null && !uid.equals("4")) {
//            List<User> list = userService.findAll();
//            for (User u : list) {
//                if (u.getId() != Integer.parseInt(uid) && u.getId() != ANONYMOUS_USER_ID) {
//
//                    // user data includes user names and emails
//                    usersForMentions.add(new Mentions(u.getName(), u.getEmail()));
//                }
//            }
//        }
//
//        return usersForMentions;
//    }
//
//    private List<UserInfo> getUsersInfo(final String uid) { // get user data for mentions
//        List<UserInfo> usersInfo = new ArrayList<>();
//        if (uid != null && !uid.equals("4")) {
//            List<User> list = userService.findAll();
//            for (User u : list) {
//                String image = u.getAvatar() ? storagePathBuilder.getServerUrl(true) + "/css/img/uid-"
//                        + u.getId() + ".png" : null;
//                usersInfo.add(new UserInfo(u.getId(), u.getName(), u.getEmail(), image));
//            }
//        }
//        return usersInfo;
//    }
//
//    private List<Protect> getUserProtect(final String uid) { // get user data for protect
//        List<Protect> usersForProtect = new ArrayList<>();
//        if (uid != null && !uid.equals("4")) {
//            List<User> list = userService.findAll();
//            for (User u : list) {
//                if (u.getId() != Integer.parseInt(uid) && u.getId() != ANONYMOUS_USER_ID) {
//
//                    // user data includes user names, IDs and emails
//                    usersForProtect.add(new Protect(Math.toIntExact(u.getId()), u.getName(), u.getEmail()));
//                }
//            }
//        }
//
//        return usersForProtect;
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