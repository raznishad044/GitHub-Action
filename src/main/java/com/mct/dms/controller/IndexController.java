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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.documentserver.storage.FileStorageMutator;
import com.mct.dms.documentserver.storage.FileStoragePathBuilder;
import com.mct.dms.documentserver.util.Misc;
import com.mct.dms.documentserver.util.file.FileUtility;
import com.mct.dms.entities.DocumentEditUser;
import com.mct.dms.services.DocumentEditUserService;

// @CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/indexApi")
public class IndexController {

    private static final Logger log = LoggerFactory.getLogger(IndexController.class);

    @Autowired
    private FileStorageMutator storageMutator;

    @Autowired
    private FileStoragePathBuilder storagePathBuilder;

    @Autowired
    private FileUtility fileUtility;

    @Autowired
    private Misc mistUtility;

    @Autowired
    private DocumentEditUserService userService;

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

    @GetMapping("${url.index}")
    public ResponseEntity<Map<String, Object>> index(@RequestParam(value = "directUrl", required = false) final Boolean directUrl) {
        java.io.File[] files = storageMutator.getStoredFiles();  // get all the stored files from the storage
        List<String> docTypes = new ArrayList<>();
        List<Boolean> filesEditable = new ArrayList<>();
        List<String> versions = new ArrayList<>();
        List<Boolean> isFillFormDoc = new ArrayList<>();
        List<String> langsAndKeys = Arrays.asList(langs.split("\\|"));

        Map<String, String> languages = new LinkedHashMap<>();

        langsAndKeys.forEach((str) -> {
            String[] couple = str.split(":");
            languages.put(couple[0], couple[1]);
        });

        List<DocumentEditUser> users = userService.findAll();  // get a list of all the users

        String tooltip = users.stream()  // get the tooltip with the user descriptions
                .map(user -> mistUtility.convertUserDescriptions(user.getName(),
                        user.getDescriptions()))  // convert user descriptions to the specified format
                .collect(Collectors.joining());

        for (java.io.File file : files) {  // run through all the files
            String fileName = file.getName();  // get file name
            docTypes.add(fileUtility
                    .getDocumentType(fileName)
                    .toString()
                    .toLowerCase());  // add a document type of each file to the list
            filesEditable.add(fileUtility.getEditedExts()
                    .contains(fileUtility.getFileExtension(fileName)));  // specify if a file is editable or not
            versions.add(" [" + storagePathBuilder.getFileVersion(fileName, true) + "]");  // add a file version to the list
            isFillFormDoc.add(fileUtility.getFillExts().contains(fileUtility.getFileExtension(fileName)));
        }

        // Prepare the response data
        Map<String, Object> response = new HashMap<>();
        response.put("isFillFormDoc", isFillFormDoc);
        response.put("versions", versions);
        response.put("files", files);
        response.put("docTypes", docTypes);
        response.put("filesEditable", filesEditable);
        response.put("datadocs", docserviceSite + docservicePreloader);
        response.put("tooltip", tooltip);
        response.put("users", users);
        response.put("languages", languages);
        response.put("directUrl", directUrl);
        response.put("serverVersion", serverVersion);

        return new ResponseEntity<>(response, HttpStatus.OK); // Return the response
    }

    @PostMapping("/config")
    @ResponseBody
    public ResponseEntity<HashMap<String, String>> configParameters() {  // get configuration parameters
        HashMap<String, String> configuration = new HashMap<>();

        configuration.put("FillExtList", String.join(",", fileUtility.getFillExts()));  // put a list of the extensions that can be filled to config
        configuration.put("ConverExtList", String.join(",", fileUtility.getConvertExts()));  // put a list of the extensions that can be converted to config
        configuration.put("EditedExtList", String.join(",", fileUtility.getEditedExts()));  // put a list of the extensions that can be edited to config
        configuration.put("UrlConverter", urlConverter);
        configuration.put("UrlEditor", urlEditor);

        return new ResponseEntity<>(configuration, HttpStatus.OK); // Return the response
    }
}
