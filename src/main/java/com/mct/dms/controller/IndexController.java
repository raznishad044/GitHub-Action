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

import com.mct.dms.documentserver.storage.FileStorageMutator;
import com.mct.dms.documentserver.storage.FileStoragePathBuilder;
import com.mct.dms.documentserver.util.Misc;
import com.mct.dms.documentserver.util.file.FileUtility;
import com.mct.dms.entities.User;
import com.mct.dms.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.*;
import java.util.stream.Collectors;

@CrossOrigin("*")
@Controller
public class IndexController {

    @Autowired
    private FileStorageMutator storageMutator;

    @Autowired
    private FileStoragePathBuilder storagePathBuilder;

    @Autowired
    private FileUtility fileUtility;

    @Autowired
    private Misc mistUtility;

    @Autowired
    private UserService userService;

    @Value("${files.docservice.url.site}")
    private String docserviceSite;

    @Value("${files.docservice.url.preloader}")
    private String docservicePreloader;

    @Value("${url.converter}")
    private String urlConverter;

    @Value("${url.editor}")
    private String urlEditor;

    @Value("${files.docservice.languages}")
    private String langs;

    @Value("${server.version}")
    private String serverVersion;

//    @GetMapping("${url.index}")
//    public String index(@RequestParam(value = "directUrl", required = false) final Boolean directUrl,
//                        final Model model) {
//        java.io.File[] files = storageMutator.getStoredFiles();
//        List<String> fileNames = new ArrayList<>();
//        List<String> docTypes = new ArrayList<>();
//        List<Boolean> filesEditable = new ArrayList<>();
//        List<String> versions = new ArrayList<>();
//        List<Boolean> isFillFormDoc = new ArrayList<>();
//        List<String> langsAndKeys = Arrays.asList(langs.split("\\|"));
//
//        Map<String, String> languages = new LinkedHashMap<>();
//
//        langsAndKeys.forEach((str) -> {
//            String[] couple = str.split(":");
//            languages.put(couple[0], couple[1]);
//        });
//
//        List<User> users = userService.findAll();
//
//        String tooltip = users.stream()
//                .map(user -> mistUtility.convertUserDescriptions(user.getFullName(),
//                        user.getDescriptions()))
//                .collect(Collectors.joining());
//
//        for (java.io.File file : files) {
//            String fileName = file.getName();
//            fileNames.add(fileName);
//            docTypes.add(fileUtility.getDocumentType(fileName).toString().toLowerCase());
//            filesEditable.add(fileUtility.getEditedExts().contains(fileUtility.getFileExtension(fileName)));
//            versions.add(" [" + storagePathBuilder.getFileVersion(fileName, true) + "]");
//            isFillFormDoc.add(fileUtility.getFillExts().contains(fileUtility.getFileExtension(fileName)));
//        }
//
//        model.addAttribute("fileNames", fileNames);
//        model.addAttribute("isFillFormDoc", isFillFormDoc);
//        model.addAttribute("versions", versions);
//        model.addAttribute("docTypes", docTypes);
//        model.addAttribute("filesEditable", filesEditable);
//        model.addAttribute("datadocs", docserviceSite + docservicePreloader);
//        model.addAttribute("tooltip", tooltip);
//        model.addAttribute("users", users);
//        model.addAttribute("languages", languages);
//        model.addAttribute("directUrl", directUrl);
//        model.addAttribute("serverVersion", serverVersion);
//
//        return "index.html";
//    }
//
//    @PostMapping("/config")
//    @ResponseBody
//    public HashMap<String, String> configParameters() {
//        HashMap<String, String> configuration = new HashMap<>();
//
//        configuration.put("FillExtList", String.join(",", fileUtility.getFillExts()));
//        configuration.put("ConverExtList", String.join(",", fileUtility.getConvertExts()));
//        configuration.put("EditedExtList", String.join(",", fileUtility.getEditedExts()));
//        configuration.put("UrlConverter", urlConverter);
//        configuration.put("UrlEditor", urlEditor);
//
//        return configuration;
//    }

    @GetMapping("${url.index}")
    public ResponseEntity<Map<String, Object>> index(@RequestParam(value = "directUrl", required = false) final Boolean directUrl) {
        java.io.File[] files = storageMutator.getStoredFiles();
        List<Map<String, Object>> fileList = new ArrayList<>();
        List<String> langsAndKeys = Arrays.asList(langs.split("\\|"));

        Map<String, String> languages = new LinkedHashMap<>();
        langsAndKeys.forEach((str) -> {
            String[] couple = str.split(":");
            languages.put(couple[0], couple[1]);
        });

        List<User> users = userService.findAll();

        String tooltip = users.stream()
                .map(user -> mistUtility.convertUserDescriptions(user.getFullName(), user.getDescriptions()))
                .collect(Collectors.joining());

        for (java.io.File file : files) {
            String fileName = file.getName();
            Map<String, Object> fileData = new HashMap<>();
            fileData.put("fileName", fileName);
            fileData.put("docType", fileUtility.getDocumentType(fileName).toString().toLowerCase());
            fileData.put("isEditable", fileUtility.getEditedExts().contains(fileUtility.getFileExtension(fileName)));
            fileData.put("version", storagePathBuilder.getFileVersion(fileName, true));
            fileData.put("isFillFormDoc", fileUtility.getFillExts().contains(fileUtility.getFileExtension(fileName)));
            fileList.add(fileData);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("files", fileList);
        response.put("datadocs", docserviceSite + docservicePreloader);
        response.put("tooltip", tooltip);
        response.put("users", users);
        response.put("languages", languages);
        response.put("directUrl", directUrl);
        response.put("serverVersion", serverVersion);

        return ResponseEntity.ok(response);
    }

    @CrossOrigin(origins = "*")
    @PostMapping("/config")
    public ResponseEntity<Map<String, String>> configParameters() {
        Map<String, String> configuration = new HashMap<>();
        configuration.put("FillExtList", String.join(",", fileUtility.getFillExts()));
        configuration.put("ConverExtList", String.join(",", fileUtility.getConvertExts()));
        configuration.put("EditedExtList", String.join(",", fileUtility.getEditedExts()));
        configuration.put("UrlConverter", urlConverter);
        configuration.put("UrlEditor", urlEditor);

        return ResponseEntity.ok(configuration);
    }
}


