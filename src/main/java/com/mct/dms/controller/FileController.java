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

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mct.dms.documentserver.callbacks.CallbackHandler;
import com.mct.dms.documentserver.managers.callback.CallbackManager;
import com.mct.dms.documentserver.managers.document.DocumentManager;
import com.mct.dms.documentserver.managers.history.HistoryManager;
import com.mct.dms.documentserver.managers.jwt.JwtManager;
import com.mct.dms.documentserver.models.enums.DocumentType;
import com.mct.dms.documentserver.storage.FileStorageMutator;
import com.mct.dms.documentserver.storage.FileStoragePathBuilder;
import com.mct.dms.documentserver.util.file.FileUtility;
import com.mct.dms.documentserver.util.service.ServiceConverter;
import com.mct.dms.dto.ConvertedData;
import com.mct.dms.dto.Converter;
import com.mct.dms.dto.Reference;
import com.mct.dms.dto.ReferenceData;
import com.mct.dms.dto.Rename;
import com.mct.dms.dto.Restore;
import com.mct.dms.dto.SaveAs;
import com.mct.dms.dto.Track;
import com.mct.dms.entities.DocumentEditUser;
import com.mct.dms.services.DocumentEditUserService;

import jakarta.servlet.http.HttpServletRequest;

// @CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/fileUploadApi")
public class FileController {

    private static final Logger log = LoggerFactory.getLogger(FileController.class);
    @Value("${files.docservice.header}")
    private String documentJwtHeader;

    @Value("${filesize-max}")
    private String filesizeMax;

    @Value("${files.docservice.url.site}")
    private String docserviceUrlSite;

    @Value("${files.docservice.url.command}")
    private String docserviceUrlCommand;

    @Autowired
    private FileUtility fileUtility;

    @Autowired
    private DocumentManager documentManager;

    @Autowired
    private JwtManager jwtManager;

    @Autowired
    private FileStorageMutator storageMutator;

    @Autowired
    private FileStoragePathBuilder storagePathBuilder;

    @Autowired
    private DocumentEditUserService userService;

    @Autowired
    private CallbackHandler callbackHandler;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ServiceConverter serviceConverter;

    @Autowired
    private CallbackManager callbackManager;

    @Autowired
    private HistoryManager historyManager;

    /**
     * Create user metadata and return it in JSON format.
     */
    private String createUserMetadata(final String uid, final String fullFileName) {
        Optional<DocumentEditUser> optionalUser = userService.findUserById(Integer.parseInt(uid)); // find a user by ID
        String documentType = fileUtility.getDocumentType(fullFileName).toString().toLowerCase();  // get document type
        if (optionalUser.isPresent()) {
            DocumentEditUser user = optionalUser.get();
            storageMutator.createMeta(fullFileName, String.valueOf(user.getId()), user.getName());  // create meta
        }
        return "{ \"filename\": \"" + fullFileName + "\", \"documentType\": \"" + documentType + "\" }";
    }

    /**
     * Download file from server storage.
     */
    private ResponseEntity<Resource> downloadFile(final String fileName) {
        Resource resource = storageMutator.loadFileAsResource(fileName);
        String contentType = "application/octet-stream";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    /**
     * Download a sample file from predefined template directory.
     */
    private ResponseEntity<Resource> downloadSample(final String fileName) {
        String serverPath = System.getProperty("user.dir");
        String contentType = "application/octet-stream";
        String[] fileLocation = {serverPath, "src", "main", "resources", "assets", "document-templates", "sample", fileName};
        Path filePath = Paths.get(String.join(File.separator, fileLocation));
        Resource resource;
        try {
            resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            }
        } catch (MalformedURLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Download specific version of a file from history.
     */
    private ResponseEntity<Resource> downloadFileHistory(final String fileName, final String version, final String file) {
        Resource resource = storageMutator.loadFileAsResourceHistory(fileName, version, file);
        String contentType = "application/octet-stream";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    /**
     * Handle file upload.
     */
    @PostMapping("/upload")
    @ResponseBody
    public String upload(@RequestParam("file") final MultipartFile file, @CookieValue("uid") final String uid) {
        try {
            String fullFileName = file.getOriginalFilename();
            String fileExtension = fileUtility.getFileExtension(fullFileName);
            long fileSize = file.getSize();
            byte[] bytes = file.getBytes();

            // Validate file size
            if (fileUtility.getMaxFileSize() < fileSize || fileSize <= 0) {
                return "{ \"error\": \"File size is incorrect\" }";
            }

            // Validate file extension
            if (!fileUtility.getFileExts().contains(fileExtension)) {
                return "{ \"error\": \"File type is not supported\" }";
            }

            // Update file in storage
            String fileNamePath = storageMutator.updateFile(fullFileName, bytes);
            if (fileNamePath.isBlank()) {
                throw new IOException("Could not update file");
            }

            // Create metadata
            fullFileName = fileUtility.getFileNameWithoutExtension(fileNamePath) + "." + fileExtension;
            return createUserMetadata(uid, fullFileName);
        } catch (Exception e) {
            e.printStackTrace();
            return "{ \"error\": \"Something went wrong when uploading the file.\" }";
        }
    }

    @PostMapping(path = "${url.converter}")
    @ResponseBody
    public String convert(@RequestBody final Converter body,
                          @CookieValue("uid") final String uid, @CookieValue("ulang") final String lang) {
        String fileName = body.getFileName();
        String fileUri = documentManager.getDownloadUrl(fileName, true);
        String filePass = body.getFilePass() != null ? body.getFilePass() : null;
        String fileExt = fileUtility.getFileExtension(fileName);
        DocumentType type = fileUtility.getDocumentType(fileName);
        String internalFileExt = "ooxml";

        try {
            // Convert the file if supported
            if (fileUtility.getConvertExts().contains(fileExt)) {
                String key = serviceConverter.generateRevisionId(fileUri);
                ConvertedData response = serviceConverter
                        .getConvertedData(fileUri, fileExt, internalFileExt, key, filePass, true, lang);

                String newFileUri = response.getUri();
                String newFileType = "." + response.getFileType();

                if (newFileUri.isEmpty()) {
                    return "{ \"step\" : \"0\", \"filename\" : \"" + fileName + "\"}";
                }

                // Handle the converted file
                String correctedName = documentManager.getCorrectName(fileUtility
                        .getFileNameWithoutExtension(fileName) + newFileType);

                InputStream stream = new URL(newFileUri).openStream();
                storageMutator.deleteFile(fileName);
                storageMutator.createFile(Path.of(storagePathBuilder.getFileLocation(correctedName)), stream);
                fileName = correctedName;
            }
            return createUserMetadata(uid, fileName);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "{ \"error\": \"The file can't be converted.\"}";
    }

    @PostMapping("/delete")
    @ResponseBody
    public String delete(@RequestBody final Converter body) {
        try {
            String fullFileName = fileUtility.getFileName(body.getFileName());
            boolean fileSuccess = storageMutator.deleteFile(fullFileName);
            boolean historySuccess = storageMutator.deleteFileHistory(fullFileName);

            return "{ \"success\": \"" + (fileSuccess && historySuccess) + "\"}";
        } catch (Exception e) {
            return "{ \"error\": \"" + e.getMessage() + "\"}";
        }
    }


    @GetMapping("/downloadhistory")
    public ResponseEntity<Resource> downloadHistory(final HttpServletRequest request,
                                                    @RequestParam("fileName") final String fileName,
                                                    @RequestParam("ver") final String version,
                                                    @RequestParam("file") final String file) {
        try {
            if (jwtManager.tokenEnabled() && jwtManager.tokenUseForRequest()) {
                String header = request.getHeader(documentJwtHeader == null
                        || documentJwtHeader.isEmpty() ? "Authorization" : documentJwtHeader);
                if (header != null && !header.isEmpty()) {
                    jwtManager.readToken(header.replace("Bearer ", ""));
                } else {
                    return null;
                }
            }
            return downloadFileHistory(fileName, version, file);
        } catch (Exception e) {
            return null;
        }
    }

    @GetMapping(path = "${url.download}")
    public ResponseEntity<Resource> download(final HttpServletRequest request,
                                             @RequestParam("fileName") final String fileName,
                                             @RequestParam(value = "userAddress", required = false)
                                             final String userAddress) {
        try {
            if (jwtManager.tokenEnabled() && userAddress != null && jwtManager.tokenUseForRequest()) {
                String header = request.getHeader(documentJwtHeader == null
                        || documentJwtHeader.isEmpty() ? "Authorization" : documentJwtHeader);
                if (header != null && !header.isEmpty()) {
                    jwtManager.readToken(header.replace("Bearer ", ""));
                } else {
                    return null;
                }
            }
            return downloadFile(fileName);
        } catch (Exception e) {
            return null;
        }
    }

    @GetMapping("/create")
    public ResponseEntity<?> create(@RequestParam("fileExt") final String fileExt,
                                    @RequestParam(value = "sample", required = false) final Optional<Boolean> isSample,
                                    @CookieValue(value = "uid", required = false) final String uid) {
        // specify if the sample data exists or not
        Boolean sampleData = (isSample.isPresent() && !isSample.isEmpty()) && isSample.get();

        if (fileExt != null) {
            try {
                Optional<DocumentEditUser> documentEditUser = userService.findUserById(Integer.parseInt(uid));  // find a user by their ID

                if (!documentEditUser.isPresent()) {
                    // if the user with the specified ID doesn't exist, return a bad request response
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body("Could not find any user with id = " + uid);
                }

                // create a demo document with the sample data
                String fileName = documentManager.createDemo(fileExt, sampleData, uid, documentEditUser.get().getName());

                if (fileName.isBlank()) {
                    // if the filename is invalid or missing
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body("You must have forgotten to add asset files");
                }

                // return a success response with the URL to the editor
                Map<String, String> response = new HashMap<>();
                response.put("redirectUrl", "/editor?fileName=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));

                return ResponseEntity.ok(response);  // returning JSON with the redirect URL

            } catch (Exception ex) {
                // if any error occurs, return an internal server error response with the error message
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(ex.getMessage());
            }
        }

        // if file extension is not provided, return a bad request response
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("File extension is required");
    }


    @GetMapping("/assets")
    public ResponseEntity<Resource> getAssets(@RequestParam("name") final String name) {
        // Download sample files from the assets
        return downloadSample(name);
    }

    @GetMapping("/csv")
    public ResponseEntity<Resource> downloadCsv() {
        // Download a sample CSV file
        return downloadSample("csv.csv");
    }

    @GetMapping("/files")
    public ResponseEntity<?> getFiles(@RequestParam(value = "fileId", required = false) final String fileId) {
        // Get file information
        ArrayList<Map<String, Object>> filesInfo;

        try {
            // If fileId is provided, get file info for that specific file, otherwise get all files info
            filesInfo = (fileId == null) ? documentManager.getFilesInfo() : documentManager.getFilesInfo(fileId);

            return ResponseEntity.ok(filesInfo);  // Return the file information as a JSON response
        } catch (Exception ex) {
            // Handle any error that occurs during fetching of file information
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving file information: " + ex.getMessage());
        }
    }

    @PostMapping(path = "${url.track}")
    public ResponseEntity<?> trackFileChanges(final HttpServletRequest request,
                                              @RequestParam("fileName") final String fileName,
                                              @RequestParam("userAddress") final String userAddress,
                                              @RequestBody final Track body) {
        Track track;

        try {
            // Convert the request body to a string using ObjectMapper
            String bodyString = objectMapper.writeValueAsString(body);

            // Get the authorization header (defaulting to "Authorization" or using a custom header if specified)
            String header = request.getHeader(documentJwtHeader == null || documentJwtHeader.isEmpty()
                    ? "Authorization" : documentJwtHeader);

            if (bodyString.isEmpty()) {
                // If the request body is empty, return an error response
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("{\"error\":1,\"message\":\"Request payload is empty\"}");
            }

            // Parse the JWT from the request body and header
            JSONObject bodyCheck = jwtManager.parseBody(bodyString, header);

            // Deserialize the parsed body into a Track object
            track = objectMapper.readValue(bodyCheck.toJSONString(), Track.class);
        } catch (Exception e) {
            // If there's an error during processing, log it and return the error message
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }

        // Process the track request and handle file changes
        int error = callbackHandler.handle(track, fileName);

        // Return a JSON response indicating success or error
        return ResponseEntity.ok("{\"error\":" + error + "}");
    }

    @PostMapping("/saveas")
    public ResponseEntity<?> saveAs(@RequestBody final SaveAs body, @CookieValue("uid") final String uid) {
        try {
            // Get the correct file name and extension
            String fileName = documentManager.getCorrectName(body.getTitle());
            String curExt = fileUtility.getFileExtension(fileName);

            // Check if the file extension is supported
            if (!fileUtility.getFileExts().contains(curExt)) {
                return ResponseEntity.badRequest().body("{\"error\":\"File type is not supported\"}");
            }

            // Open a connection to the provided URL
            URL url = new URL(body.getUrl());
            java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
            InputStream stream = connection.getInputStream();

            // Check the file size
            if (Integer.parseInt(filesizeMax) < stream.available() || stream.available() <= 0) {
                return ResponseEntity.badRequest().body("{\"error\":\"File size is incorrect\"}");
            }

            // Create the file and store it
            storageMutator.createFile(Path.of(storagePathBuilder.getFileLocation(fileName)), stream);
            createUserMetadata(uid, fileName);

            // Return the file name in the response
            return ResponseEntity.ok("{\"file\":  \"" + fileName + "\"}");
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("{\"error\" : 1, \"message\" : \"" + e.getMessage() + "\"}");
        }
    }

    @PostMapping("/rename")
    public ResponseEntity<?> rename(@RequestBody final Rename body) {
        String fileName = body.getFileName();
        HashMap<String, String> meta = new HashMap<>();
        meta.put("title", fileName + "." + body.getFileType());

        try {
            // Call the callbackManager to rename the file
            callbackManager.commandRequest("meta", body.getFileKey(), meta);
            return ResponseEntity.ok("{\"result\":\"ok\"}");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("{\"error\" : 1, \"message\" : \"" + e.getMessage() + "\"}");
        }
    }

    @PostMapping("/reference")
    public ResponseEntity<?> reference(@RequestBody final Reference body) {
        try {
            JSONParser parser = new JSONParser();
            Gson gson = new GsonBuilder().disableHtmlEscaping().create();
            String userAddress = "";
            String fileName = "";

            // Check if referenceData exists and matches the instanceId
            if (body.getReferenceData() != null) {
                ReferenceData referenceData = body.getReferenceData();
                if (referenceData.getInstanceId().equals(storagePathBuilder.getServerUrl(false))) {
                    JSONObject fileKey = (JSONObject) parser.parse(referenceData.getFileKey());
                    userAddress = (String) fileKey.get("userAddress");
                    if (userAddress.equals(InetAddress.getLocalHost().getHostAddress())) {
                        fileName = (String) fileKey.get("fileName");
                    }
                }
            }

            // Process link if fileName is not available
            String link = body.getLink();
            if (fileName.isEmpty() && link != null) {
                if (!link.contains(storagePathBuilder.getServerUrl(true))) {
                    HashMap<String, String> data = new HashMap<>();
                    data.put("url", link);
                    data.put("directUrl", link);
                    return ResponseEntity.ok(gson.toJson(data));
                }

                // Extract fileName from the link
                UriComponents uriComponents = UriComponentsBuilder.fromUriString(body.getLink()).build();
                fileName = uriComponents.getQueryParams().getFirst("fileName");
                boolean fileExists = new File(storagePathBuilder.getFileLocation(fileName)).exists();
                if (!fileExists) {
                    return ResponseEntity.badRequest().body("{\"error\":\"File does not exist\"}");
                }
            }

            // Handle fileName based on path if still not found
            if (fileName.isEmpty()) {
                try {
                    String path = (String) body.getPath();
                    path = fileUtility.getFileName(path);
                    File file = new File(storagePathBuilder.getFileLocation(path));
                    if (file.exists()) {
                        fileName = path;
                    }
                } catch (Exception e) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("{\"error\" : 1, \"message\" : \"" + e.getMessage() + "\"}");
                }
            }

            // If fileName is still empty, return error
            if (fileName.isEmpty()) {
                return ResponseEntity.badRequest().body("{\"error\":\"File not found\"}");
            }

            // Construct response data
            HashMap<String, Object> fileKey = new HashMap<>();
            fileKey.put("fileName", fileName);
            fileKey.put("userAddress", InetAddress.getLocalHost().getHostAddress());

            HashMap<String, Object> referenceData = new HashMap<>();
            referenceData.put("instanceId", storagePathBuilder.getServerUrl(true));
            referenceData.put("fileKey", gson.toJson(fileKey));

            HashMap<String, Object> data = new HashMap<>();
            data.put("fileType", fileUtility.getFileExtension(fileName));
            data.put("key", serviceConverter.generateRevisionId(
                    storagePathBuilder.getStorageLocation() + "/" + fileName + "/"
                            + new File(storagePathBuilder.getFileLocation(fileName)).lastModified()));
            data.put("url", documentManager.getDownloadUrl(fileName, true));
            data.put("directUrl", body.getDirectUrl() ? documentManager.getDownloadUrl(fileName, false) : null);
            data.put("referenceData", referenceData);
            data.put("path", fileName);
            data.put("link", storagePathBuilder.getServerUrl(true) + "/editor?fileName=" + fileName);

            // If JWT is enabled, include token in the response
            if (jwtManager.tokenEnabled()) {
                String token = jwtManager.createToken(data);
                data.put("token", token);
            }

            return ResponseEntity.ok(gson.toJson(data));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("{\"error\" : 1, \"message\" : \"" + e.getMessage() + "\"}");
        }
    }
    @GetMapping("/history")
    @ResponseBody
    public String getHistory(@RequestParam("fileName") final String fileName) {
        return historyManager.getHistory(fileName);
    }

    @GetMapping("/historydata")
    @ResponseBody
    public String history(@RequestParam("fileName") final String fileName,
                          @RequestParam("version") final String version,
                          @RequestParam(value = "directUrl", defaultValue = "false") final Boolean directUrl) {
        return historyManager.getHistoryData(fileName, version, directUrl);
    }

    @PutMapping("/restore")
    @ResponseBody
    public String restoreFile(@RequestBody final Restore body, @CookieValue("uid") final Integer uid) {
        try {
            String sourceStringFile = storagePathBuilder.getFileLocation(body.getFileName());
            File sourceFile = new File(sourceStringFile);
            Path sourcePathFile = sourceFile.toPath();
            String historyDirectory = storagePathBuilder.getHistoryDir(sourcePathFile.toString());

            Integer bumpedVersion = storagePathBuilder.getFileVersion(historyDirectory, false);
            String bumpedVersionStringDirectory = documentManager.versionDir(historyDirectory, bumpedVersion, true);
            File bumpedVersionDirectory = new File(bumpedVersionStringDirectory);
            if (!bumpedVersionDirectory.exists()) {
                bumpedVersionDirectory.mkdir();
            }

            Path bumpedKeyPathFile = Paths.get(bumpedVersionStringDirectory, "key.txt");
            String bumpedKeyStringFile = bumpedKeyPathFile.toString();
            File bumpedKeyFile = new File(bumpedKeyStringFile);
            String bumpedKey = serviceConverter.generateRevisionId(
                    storagePathBuilder.getStorageLocation()
                            + "/" + body.getFileName() + "/" + Long.toString(sourceFile.lastModified())
            );
            FileWriter bumpedKeyFileWriter = new FileWriter(bumpedKeyFile);
            bumpedKeyFileWriter.write(bumpedKey);
            bumpedKeyFileWriter.close();

            DocumentEditUser documentEditUser = userService.findUserById(uid).get();
            createChangeLog(bumpedVersionStringDirectory, documentEditUser);

            String previousBasename = "prev." + fileUtility.getFileExtension(body.getFileName());
            Path bumpedFile = Paths.get(bumpedVersionStringDirectory, previousBasename);
            Files.move(sourcePathFile, bumpedFile);

            String recoveryVersionStringDirectory = documentManager.versionDir(historyDirectory, body.getVersion(), true);
            Path recoveryPathFile = Paths.get(recoveryVersionStringDirectory, previousBasename);
            restoreFromVersion(sourcePathFile, recoveryPathFile);

            JSONObject responseBody = new JSONObject();
            responseBody.put("error", null);
            responseBody.put("success", true);
            return responseBody.toJSONString();
        } catch (Exception error) {
            return createErrorResponse(error);
        }
    }

    private void createChangeLog(String versionDir, DocumentEditUser user) throws IOException {
        Path changeLogPath = Paths.get(versionDir, "changes.json");
        File changeLogFile = new File(changeLogPath.toString());
        JSONObject changeLog = new JSONObject();

        JSONObject userLog = new JSONObject();
        userLog.put("id", user.getId());
        userLog.put("name", user.getName());

        JSONObject changeItem = new JSONObject();
        changeItem.put("created", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        changeItem.put("user", userLog);

        JSONArray changesArray = new JSONArray();
        changesArray.add(changeItem);

        changeLog.put("serverVersion", null);
        changeLog.put("changes", changesArray);

        try (FileWriter writer = new FileWriter(changeLogFile)) {
            writer.write(changeLog.toJSONString());
        }
    }

    private void restoreFromVersion(Path sourcePathFile, Path recoveryPathFile) throws IOException {
        String recoveryStringFile = recoveryPathFile.toString();
        try (FileInputStream recoveryStream = new FileInputStream(recoveryStringFile)) {
            storageMutator.createFile(sourcePathFile, recoveryStream);
        }
    }

    private String createErrorResponse(Exception error) {
        JSONObject responseBody = new JSONObject();
        responseBody.put("error", error.getMessage());
        responseBody.put("success", false);
        return responseBody.toJSONString();
    }
}
