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
import com.mct.dms.dto.*;
import com.mct.dms.entities.DocumentEditHistory;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.Folder;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.DocumentEditHistoryRepository;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.FolderRepository;
import com.mct.dms.services.DocumentFileService;
import com.mct.dms.services.UserService;
import com.mct.dms.services.loggedInUserResolver.UserResolverService;
import com.mct.dms.validators.FileFormatValidator;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.*;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
@Slf4j
@Controller
public class FileController {

    @Value("${files.docservice.header}")
    private String documentJwtHeader;

    @Value("${filesize-max}")
    private String filesizeMax;

    @Autowired
    private FolderRepository folderRepository;

    @Value("${files.docservice.url.site}")
    private String docserviceUrlSite;

    @Value("${files.docservice.url.command}")
    private String docserviceUrlCommand;

    @Value("${redirect.base.url}")
    private String redirectBaseUrl;

    @Value("${files.storage}")
    private String baseFolderPath;

    @Value("${files.storage.history}")
    private String baseFolderPaths;

    @Autowired
    private DocumentEditHistoryRepository documentEditHistoryRepository;


    @Autowired
    private UserResolverService userResolverService;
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
    private UserService userService;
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

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private DocumentFileService documentFileService;

    private String createUserMetadata(final String uid, final String fullFileName) {
        // Find the user by their ID
        Optional<User> optionalUser = userService.findUserById(Integer.parseInt(uid));

        // Get the document type
        String documentType = fileUtility.getDocumentType(fullFileName).toString().toLowerCase();

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();

            // Create metadata with the user ID, name, and document type
            storageMutator.createMeta(fullFileName,
                    String.valueOf(user.getId()),
                    user.getFullName());
        }

        // Return metadata as a JSON string
        return "{ \"filename\": \"" + fullFileName + "\", \"documentType\": \"" + documentType + "\" }";
    }

    // download data from the specified file
    private ResponseEntity<Resource> downloadFile(final String fileName) {
        Resource resource = storageMutator.loadFileAsResource(fileName);  // load the specified file as a resource
        String contentType = "application/octet-stream";

        // create a response with the content type, header and body with the file data
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    private ResponseEntity<Resource> downloadSample(final String fileName) {
        String serverPath = System.getProperty("user.dir");
        String contentType = "application/octet-stream";
        String[] fileLocation = new String[]{serverPath, "src", "main", "resources", "assets", "document-templates",
                "sample", fileName};
        Path filePath = Paths.get(String.join(File.separator, fileLocation));
        Resource resource;
        try {
            resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            }
        } catch (MalformedURLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // download data from the specified history file
    private ResponseEntity<Resource> downloadFileHistory(final String fileName,
                                                         final String version,
                                                         final String file) {

        // load the specified file as a resource
        Resource resource = storageMutator.loadFileAsResourceHistory(fileName, version, file);
        String contentType = "application/octet-stream";

        // create a response with the content type, header and body with the file data
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @PostMapping("/upload")
    @ResponseBody
    public String upload(@RequestParam("file") final MultipartFile file,  // upload a file
                         @CookieValue("uid") final String uid) {
        try {
            String fullFileName = file.getOriginalFilename();  // get file name
            String fileExtension = fileUtility.getFileExtension(fullFileName);  // get file extension
            long fileSize = file.getSize();  // get file size
            byte[] bytes = file.getBytes();  // get file in bytes

            // check if the file size exceeds the maximum file size or is less than 0
            if (fileUtility.getMaxFileSize() < fileSize || fileSize <= 0) {
                return "{ \"error\": \"File size is incorrect\"}";  // if so, write an error message to the response
            }

            // check if file extension is supported by the editor
            if (!fileUtility.getFileExts().contains(fileExtension)) {

                // if not, write an error message to the response
                return "{ \"error\": \"File type is not supported\"}";
            }

            String fileNamePath = storageMutator.updateFile(fullFileName, bytes);  // update a file
            if (fileNamePath.isBlank()) {
                throw new IOException("Could not update a file");  // if the file cannot be updated, an error occurs
            }

            fullFileName = fileUtility.getFileNameWithoutExtension(fileNamePath)
                    + "." + fileExtension;  // get full file name

            return createUserMetadata(uid, fullFileName);  // create user metadata and return it
        } catch (Exception e) {
            e.printStackTrace();
        }

        // if the operation of file uploading is unsuccessful, an error occurs
        return "{ \"error\": \"Something went wrong when uploading the file.\"}";
    }


    @PostMapping(path = "${url.converter}")
    @ResponseBody
    public String convert(@RequestBody final Converter body,  // convert a file
                          @CookieValue("uid") final String uid, @CookieValue("ulang") final String lang) {
        // get file name
        String fileName = body.getFileName();

        // get URL for downloading a file with the specified name
        String fileUri = documentManager.getDownloadUrl(fileName, true);

        // get file password if it exists
        String filePass = body.getFilePass() != null ? body.getFilePass() : null;

        // get file extension
        String fileExt = fileUtility.getFileExtension(fileName);

        // get document type (word, cell or slide)
        DocumentType type = fileUtility.getDocumentType(fileName);

        // convert to .ooxml
        String internalFileExt = "ooxml";

        try {
            // check if the file with such an extension can be converted
            if (fileUtility.getConvertExts().contains(fileExt)) {
                String key = serviceConverter.generateRevisionId(fileUri);  // generate document key
                ConvertedData response = serviceConverter  // get the URL to the converted file
                        .getConvertedData(fileUri, fileExt, internalFileExt, key, filePass, true, lang);

                String newFileUri = response.getUri();
                String newFileType = "." + response.getFileType();

                if (newFileUri.isEmpty()) {
                    return "{ \"step\" : \"0\", \"filename\" : \"" + fileName + "\"}";
                }

                /* get a file name of an internal file extension with an index if the file
                 with such a name already exists */
                String nameWithInternalExt = fileUtility.getFileNameWithoutExtension(fileName) + newFileType;
                String correctedName = documentManager.getCorrectName(nameWithInternalExt);

                URL url = new URL(newFileUri);
                java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
                InputStream stream = connection.getInputStream();  // get input stream of the converted file

                if (stream == null) {
                    connection.disconnect();
                    throw new RuntimeException("Input stream is null");
                }

                // remove source file
                storageMutator.deleteFile(fileName);

                // create the converted file with input stream
                storageMutator.createFile(Path.of(storagePathBuilder.getFileLocation(correctedName)), stream);
                fileName = correctedName;
            }

            // create meta information about the converted file with the user ID and name specified
            return createUserMetadata(uid, fileName);
        } catch (Exception e) {
            e.printStackTrace();
        }
        // if the operation of file converting is unsuccessful, an error occurs
        return "{ \"error\": \"" + "The file can't be converted.\"}";
    }

    @PostMapping("/delete")
    @ResponseBody
    public String delete(@RequestBody final Converter body) {  // delete a file
        try {
            String fullFileName = fileUtility.getFileName(body.getFileName());  // get full file name

            // delete a file from the storage and return the status of this operation (true or false)
            boolean fileSuccess = storageMutator.deleteFile(fullFileName);

            // delete file history and return the status of this operation (true or false)
            boolean historySuccess = storageMutator.deleteFileHistory(fullFileName);

            return "{ \"success\": \"" + (fileSuccess && historySuccess) + "\"}";
        } catch (Exception e) {
            // if the operation of file deleting is unsuccessful, an error occurs
            return "{ \"error\": \"" + e.getMessage() + "\"}";
        }
    }

    @GetMapping("/downloadhistory")
    public ResponseEntity<Resource> downloadHistory(final HttpServletRequest request, // download a file
                                                    @RequestParam("fileName") final String fileName,
                                                    @RequestParam("ver") final String version,
                                                    @RequestParam("file") final String file) { // history file
        try {
            // check if a token is enabled or not
            if (jwtManager.tokenEnabled() && jwtManager.tokenUseForRequest()) {
                String header = request.getHeader(documentJwtHeader == null  // get the document JWT header
                        || documentJwtHeader.isEmpty() ? "Authorization" : documentJwtHeader);
                if (header != null && !header.isEmpty()) {
                    String token = header
                            .replace("Bearer ", "");  // token is the header without the Bearer prefix
                    jwtManager.readToken(token);  // read the token
                } else {
                    return null;
                }
            }
            return downloadFileHistory(fileName, version, file);  // download data from the specified file
        } catch (Exception e) {
            return null;
        }
    }


    @GetMapping(path = "${url.download}")
    public ResponseEntity<Resource> download(final HttpServletRequest request,
                                             @RequestParam("fileName") final String fileName,
                                             @RequestParam(value = "userAddress", required = false) final String userAddress) {
        try {
            // ✅ Step 1: If cmd param exists, extract tokenSession and call jwtManager
            String cmdParam = request.getParameter("cmd");
            if (cmdParam != null && !cmdParam.isEmpty()) {
                JSONObject cmdJson = new JSONObject(); // org.json.simple.JSONObject
                String tokenSession = cmdJson.get("tokenSession") != null ? cmdJson.get("tokenSession").toString() : null;

                if (tokenSession != null && !tokenSession.isEmpty()) {
                    jwtManager.readToken(tokenSession);
                }
            }


            // ✅ Step 2: Fallback token validation if userAddress is passed
            if (jwtManager.tokenEnabled() && userAddress != null && jwtManager.tokenUseForRequest()) {
                String header = request.getHeader(documentJwtHeader == null
                        || documentJwtHeader.isEmpty() ? "Authorization" : documentJwtHeader);
                if (header != null && !header.isEmpty()) {
                    String token = header.replace("Bearer ", "");
                    jwtManager.readToken(token); // ✅ Already implemented
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
                }
            }

            // ✅ Step 3: Proceed to download
            return downloadFile(fileName);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


//    @GetMapping(path = "${url.download}")
//    public ResponseEntity<Resource> download(final HttpServletRequest request,  // download a file
//                                             @RequestParam("fileName") final String fileName,
//                                             @RequestParam(value = "userAddress", required = false)
//                                             final String userAddress) {
//        try {
//            // check if a token is enabled or not
//            if (jwtManager.tokenEnabled() && userAddress != null && jwtManager.tokenUseForRequest()) {
//                String header = request.getHeader(documentJwtHeader == null // get the document JWT header
//                        || documentJwtHeader.isEmpty() ? "Authorization" : documentJwtHeader);
//                if (header != null && !header.isEmpty()) {
//                    String token = header
//                            .replace("Bearer ", "");  // token is the header without the Bearer prefix
//                    jwtManager.readToken(token);  // read the token
//                } else {
//                    return null;
//                }
//            }
//            return downloadFile(fileName);  // download data from the specified file
//        } catch (Exception e) {
//            return null;
//        }
//    }


    @GetMapping("/create")
    public Object create(
            @RequestParam("fileExt") final String fileExt,
            @RequestParam(value = "sample", required = false) final Optional<Boolean> isSample,
            @CookieValue(value = "uid", required = false) final String uid,
            HttpServletRequest request) {

        Boolean sampleData = (isSample.isPresent() && !isSample.isEmpty()) && isSample.get();

        if (fileExt == null || fileExt.isEmpty()) {
            if (isApiRequest(request)) {
                Map<String, String> response = new HashMap<>();
                response.put("error", "File extension is required");
                return ResponseEntity.badRequest().body(response);
            } else {
                return "redirect:error.html?message=File+extension+is+required";
            }
        }

        try {
            Optional<User> user = userService.findUserById(Integer.parseInt(uid));
            if (!user.isPresent()) {
                if (isApiRequest(request)) {
                    Map<String, String> response = new HashMap<>();
                    response.put("error", "Could not find any user with id = " + uid);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                } else {
                    return "redirect:error.html?message=User+not+found";
                }
            }

            String fileName = documentManager.createDemo(
                    fileExt,
                    sampleData,
                    uid,
                    user.get().getFullName()
            );

            if (fileName == null || fileName.isBlank()) {
                if (isApiRequest(request)) {
                    Map<String, String> response = new HashMap<>();
                    response.put("error", "Failed to create document. Asset files may be missing.");
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
                } else {
                    return "redirect:error.html?message=Failed+to+create+document";
                }
            }

            String redirectUrl = redirectBaseUrl + "/create_new_document?fileName=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8);

            if (isApiRequest(request)) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("fileName", fileName);
                response.put("redirectUrl", redirectUrl);
                return ResponseEntity.ok(response);
            } else {
                return "redirect:" + redirectUrl;
            }

        } catch (NumberFormatException e) {
            if (isApiRequest(request)) {
                Map<String, String> response = new HashMap<>();
                response.put("error", "Invalid user ID format");
                return ResponseEntity.badRequest().body(response);
            } else {
                return "redirect:error.html?message=Invalid+user+ID+format";
            }
        } catch (Exception e) {
            if (isApiRequest(request)) {
                Map<String, String> response = new HashMap<>();
                response.put("error", e.getMessage());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            } else {
                return "redirect:error.html?message=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            }
        }

    }


    @GetMapping("/create-redirect")
    public String createRedirect(
            @RequestParam("fileExt") final String fileExt,
            @RequestParam(value = "sample", required = false) final Optional<Boolean> isSample,
            @CookieValue(value = "uid", required = false) final String uid,
            Model model) {

        Boolean sampleData = (isSample.isPresent() && !isSample.isEmpty()) && isSample.get();

        try {
            Optional<User> user = userService.findUserById(Integer.parseInt(uid));
            if (!user.isPresent()) {
                model.addAttribute("error", "Could not find any user with id = " + uid);
                return "error.html";
            }

            String fileName = documentManager.createDemo(
                    fileExt,
                    sampleData,
                    uid,
                    user.get().getFullName()
            );

            if (fileName == null || fileName.isBlank()) {
                model.addAttribute("error", "Failed to create document. Asset files may be missing.");
                return "error.html";
            }

            String redirectUrl = redirectBaseUrl + "/create_new_document?fileName=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8);

            return "redirect:" + redirectUrl;
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "error.html";
        }
    }


    private boolean isApiRequest(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        String requestedWith = request.getHeader("X-Requested-With");

        // If X-Requested-With header is present, it's definitely an API request
        if ("XMLHttpRequest".equals(requestedWith)) {
            return true;
        }

        // If Accept header explicitly requests JSON, it's an API request
        if (accept != null && accept.contains("application/json") && !accept.contains("text/html")) {
            return true;
        }

        // Check for specific query parameter that can be added by frontend
        String apiParam = request.getParameter("api");
        if ("true".equals(apiParam)) {
            return true;
        }

        // Check the User-Agent to help identify browser requests
        String userAgent = request.getHeader("User-Agent");
        if (userAgent != null && (
                userAgent.contains("Mozilla") ||
                        userAgent.contains("Chrome") ||
                        userAgent.contains("Safari") ||
                        userAgent.contains("Edge") ||
                        userAgent.contains("Firefox"))) {
            // It's likely a browser request
            return false;
        }

        // Otherwise, assume it's a browser request
        return false;
    }


    @GetMapping("/assets")
    public ResponseEntity<Resource> assets(@RequestParam("name") final String name) {  // get sample files from the assests
        return downloadSample(name);
    }

    @GetMapping("/csv")
    public ResponseEntity<Resource> csv() {  // download a csv file
        return downloadSample("csv.csv");
    }


    @GetMapping("/files")
    @ResponseBody
    public ArrayList<Map<String, Object>> files(@RequestParam(value = "fileId", required = false) final String fileId) {  // get files information
        return fileId == null ? documentManager.getFilesInfo() : documentManager.getFilesInfo(fileId);
    }





    @PostMapping(path = "${url.track}")
    @ResponseBody
    public String track(final HttpServletRequest request,  // track file changes
                        @RequestParam("fileName") final String fileName,
                        @RequestParam("userAddress") final String userAddress,
                        @RequestBody final Track body) {
        Track track;
        try {
            String bodyString = objectMapper
                    .writeValueAsString(body);  // write the request body to the object mapper as a string
            String header = request.getHeader(documentJwtHeader == null  // get the request header
                    || documentJwtHeader.isEmpty() ? "Authorization" : documentJwtHeader);

            if (bodyString.isEmpty()) {  // if the request body is empty, an error occurs
                throw new RuntimeException("{\"error\":1,\"message\":\"Request payload is empty\"}");
            }

            JSONObject bodyCheck = jwtManager.parseBody(bodyString, header);  // parse the request body
            track = objectMapper.readValue(bodyCheck.toJSONString(), Track.class);  // read the request body
        } catch (Exception e) {
            e.printStackTrace();
            return e.getMessage();
        }

        int error = callbackHandler.handle(track, fileName);


//        if (error == 0) {
//            Optional<DocumentEntity> optional = documentRepository.findByFileName(fileName);
//            if (optional.isPresent()) {
//                DocumentEntity documentEntity = optional.get();
//
//                log.info("Current version for {}: {}", fileName, documentEntity.getVersion());
//
//                BigDecimal newVersion = documentFileService.incrementVersions(documentEntity.getVersion());
//
//                // Save the current document state to history
//                DocumentEditHistory editHistory = new DocumentEditHistory();
//                editHistory.setDocument(documentEntity);
//                editHistory.setVersionHistory(newVersion);
//                editHistory.setModifiedDate(new Date());
//                editHistory.setModifiedBy(userAddress);
//
//                // Save the document content to a versioned location
//                //  saveDocumentVersion(fileName, newVersion);
//
//                // Log the creation of a new history entry
//                log.info("Creating new history entry for {}: version {}", fileName, newVersion);
//                // Update the document entity with the new version
//             //   documentEntity.setVersion(newVersion);
//                documentRepository.save(documentEntity);
//
//                // Save the edit history to the database
//                documentEditHistoryRepository.save(editHistory);
//            }
//            }
            return "{\"error\":" + error + "}";
        }

//
//    @PostMapping(path = "${url.track}")
//    @ResponseBody
//    public String track(final HttpServletRequest request,  // track file changes
//                        @RequestParam("fileName") final String fileName,
//                        @RequestParam("userAddress") final String userAddress,
//                        @RequestBody final Track body) throws IOException {
//        Track track;
//        try {
//            String bodyString = objectMapper
//                    .writeValueAsString(body);  // write the request body to the object mapper as a string
//            String header = request.getHeader(documentJwtHeader == null  // get the request header
//                    || documentJwtHeader.isEmpty() ? "Authorization" : documentJwtHeader);
//
//            if (bodyString.isEmpty()) {  // if the request body is empty, an error occurs
//                throw new RuntimeException("{\"error\":1,\"message\":\"Request payload is empty\"}");
//            }
//
//            JSONObject bodyCheck = jwtManager.parseBody(bodyString, header);  // parse the request body
//            track = objectMapper.readValue(bodyCheck.toJSONString(), Track.class);  // read the request body
//        } catch (Exception e) {
//            e.printStackTrace();
//            return e.getMessage();
//        }
//
//        int error = callbackHandler.handle(track, fileName);
//
//
//        if (error == 0) {
//            Optional<DocumentEntity> optional = documentRepository.findByFileName(fileName);
//            if (optional.isPresent()) {
//                DocumentEntity documentEntity = optional.get();
//
//                Path historyDirPath = Paths.get(baseFolderPath, fileName + "-hist");
//
//                // Ensure the history directory exists
//                if (!Files.exists(historyDirPath)) {
//                    try {
//                        Files.createDirectories(historyDirPath);
//                    } catch (IOException e) {
//                        log.error("Error creating history directory", e);
//                        return "{\"error\":1,\"message\":\"Failed to create history directory\"}";
//                    }
//                }
//
//                // Determine the next version number by counting existing directories
//                long versionCount = Files.list(historyDirPath).filter(Files::isDirectory).count();
//                long newVersion = versionCount + 1;
//
//                // Save the document content to a versioned location
//                saveDocumentVersion(fileName, newVersion);
//
//                // Update the document entity with the new version
//                documentEntity.setVersion(BigDecimal.valueOf(newVersion));
//                documentRepository.save(documentEntity);
//
//                // Save the edit history to the database
//                DocumentEditHistory editHistory = new DocumentEditHistory();
//                editHistory.setDocument(documentEntity);
//                editHistory.setVersionHistory(BigDecimal.valueOf(newVersion));
//                editHistory.setModifiedDate(new Date());
//                editHistory.setModifiedBy(userAddress);
//                documentEditHistoryRepository.save(editHistory);
//
//                log.info("Document version saved: {} version {}", fileName, newVersion);
//            }
//        }
//
//        return "{\"error\":" + error + "}";
//    }
//


    private void saveDocumentVersion(String fileName, long version) {
        try {
            // Define the path for the versioned document
            Path versionedPath = Paths.get(baseFolderPaths, fileName + "-hist", String.valueOf(version));

            // Ensure the version directory exists
            if (!Files.exists(versionedPath)) {
                Files.createDirectories(versionedPath);
            }

            // Copy the current document to the versioned path
            Path currentPath = Paths.get(baseFolderPath, fileName);
            Files.copy(currentPath, versionedPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);

            log.info("Document version saved: " + versionedPath.toString());
        } catch (IOException e) {
            log.error("Error saving document version", e);
        }
    }


    @PostMapping("/saveas")
    @ResponseBody
    public String saveAs(@RequestBody final SaveAs body,
                         @CookieValue(value = "uid", required = false) final String uid,
                         HttpServletRequest request) {
        try {
            // Extract user ID from cookie or request parameter
            String userId = uid;

            // If userId is null, anonymous, or empty, try to extract it from the URL
            if (userId == null || userId.isEmpty() || "anonymous".equals(userId)) {
                // Check if the URL contains a userId parameter
                String url = body.getUrl();
                if (url != null && url.contains("userId=")) {
                    try {
                        String[] urlParts = url.split("userId=");
                        if (urlParts.length > 1) {
                            String paramValue = urlParts[1];
                            // If there are more parameters after userId, extract just the value
                            if (paramValue.contains("&")) {
                                paramValue = paramValue.split("&")[0];
                            }
                            userId = paramValue;
                        }
                    } catch (Exception e) {
                        log.warn("Failed to extract userId from URL: " + e.getMessage());
                    }
                }

                // If still no userId, check request headers
                if (userId == null || userId.isEmpty() || "anonymous".equals(userId)) {
                    String userIdHeader = request.getHeader("X-User-ID");
                    if (userIdHeader != null && !userIdHeader.isEmpty()) {
                        userId = userIdHeader;
                    }
                }

                // If still no userId, check cookies directly from request
                if (userId == null || userId.isEmpty() || "anonymous".equals(userId)) {
                    Cookie[] cookies = request.getCookies();
                    if (cookies != null) {
                        for (Cookie cookie : cookies) {
                            if ("uid".equals(cookie.getName())) {
                                userId = cookie.getValue();
                                break;
                            }
                        }
                    }
                }

                // If still no valid userId, log warning and use a default
                if (userId == null || userId.isEmpty() || "anonymous".equals(userId)) {
                    log.warn("Could not determine user ID for SaveAs operation. Using default user.");
                    return "{ \"error\" : 1, \"message\" : \"User not authenticated\" }";
                }
            }

            log.info("Processing SaveAs request for user ID: " + userId);

            // Retrieve user based on userId
            Optional<User> optionalUser = userService.findUserById(Integer.parseInt(userId));
            if (!optionalUser.isPresent()) {
                throw new IllegalArgumentException("User not found for UID:" + userId);
            }

            User user = optionalUser.get();
            String userEmail = user.getEmail();

            // Create a MultipartFile from the URL
            URL url = new URL(body.getUrl());
            java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
            InputStream stream = connection.getInputStream();

            // Convert InputStream to MultipartFile
            MultipartFile multipartFile = convertInputStreamToMultipartFile(stream, body.getTitle());

            // Validate file format
            if (!FileFormatValidator.isSupportedFileType(multipartFile)) {
                log.warn("Invalid file format: " + multipartFile.getOriginalFilename());
                return "{\"error\":\"Invalid file format\"}";
            }

            // Define the target path in the base directory
            String originalFileName = multipartFile.getOriginalFilename();
            Path targetPath = Paths.get(baseFolderPath, originalFileName);

            // Check if the file already exists and add a suffix if necessary
            int suffix = 1;
            while (Files.exists(targetPath)) {
                String newFileName = originalFileName.replaceFirst("(\\.[^.]+)$", "_" + suffix + "$1");
                targetPath = Paths.get(baseFolderPath, newFileName);
                suffix++;
            }

            // Save the file to the base directory
            Files.copy(multipartFile.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            // Retrieve the current document version if it exists
            BigDecimal currentVersion = documentRepository.findByFileName(originalFileName)
                    .map(DocumentEntity::getVersion)
                    .orElse(BigDecimal.valueOf(1.0));

            // Increment the version
            BigDecimal newVersion = documentFileService.incrementVersions(currentVersion);

            // Create and save the document entity
            DocumentEntity document = new DocumentEntity();
            document.setFileName(targetPath.getFileName().toString());
            document.setFilePath(targetPath.toString());
            document.setCreatedBy(userEmail);
            document.setCreatedDate(LocalDateTime.now());
            document.setVersion(newVersion);
            document.setUser(user);

            // Use a default folder or retrieve based on some logic
            Folder myDriveFolder = folderRepository.findByUserAndName(user, "MyDrive")
                    .orElseThrow(() -> new IllegalArgumentException("MyDrive folder not found for user: " + user.getEmail()));
            document.setFolder(myDriveFolder);
            documentRepository.save(document);

            log.info("File saved successfully: " + targetPath.getFileName() + " for user: " + userEmail);
            return "{\"success\": true, \"file\": \"" + targetPath.getFileName() + "\", \"documentId\": \"" + document.getId() + "\"}";
        } catch (IOException e) {
            log.error("Error saving document", e);
            return "{ \"error\" : 1, \"message\" : \"" + e.getMessage() + "\"}";
        } catch (Exception e) {
            log.error("Unexpected error in saveAs", e);
            return "{ \"error\" : 1, \"message\" : \"" + e.getMessage() + "\"}";
        }
    }


//    @PostMapping("/saveas")
//    @ResponseBody
//    public String saveAs(@RequestBody
//                         final SaveAs body,
//                         @CookieValue(value = "uid", required = false)
//                         final String uid,
//                         HttpServletRequest request) {
//        try {
//            // Extract user ID from cookie or request parameter
//            String userId = uid;
//
//            // If userId is null, anonymous, or empty, try to extract it from the URL
//            if (userId == null || userId.isEmpty() || "anonymous".equals(userId)) {
//                // Check if the URL contains a userId parameter
//                String url = body.getUrl();
//                if (url != null && url.contains("userId=")) {
//                    try {
//                        String[] urlParts = url.split("userId=");
//                        if (urlParts.length > 1) {
//                            String paramValue = urlParts[1];
//                            // If there are more parameters after userId, extract just the value
//                            if (paramValue.contains("&")) {
//                                paramValue = paramValue.split("&")[0];
//                            }
//                            userId = paramValue;
//                        }
//                    } catch (Exception e) {
//                        log.warn("Failed to extract userId from URL: " + e.getMessage());
//                    }
//                }
//
//                // If still no userId, check request headers
//                if (userId == null || userId.isEmpty() || "anonymous".equals(userId)) {
//                    String userIdHeader = request.getHeader("X-User-ID");
//                    if (userIdHeader != null && !userIdHeader.isEmpty()) {
//                        userId = userIdHeader;
//                    }
//                }
//
//                // If still no userId, check cookies directly from request
//                if (userId == null || userId.isEmpty() || "anonymous".equals(userId)) {
//                    Cookie[] cookies = request.getCookies();
//                    if (cookies != null) {
//                        for (Cookie cookie : cookies) {
//                            if ("uid".equals(cookie.getName())) {
//                                userId = cookie.getValue();
//                                break;
//                            }
//                        }
//                    }
//                }
//
//                // If still no valid userId, log warning and use a default
//                if (userId == null || userId.isEmpty() || "anonymous".equals(userId)) {
//                    log.warn("Could not determine user ID for SaveAs operation. Using default user.");
//                    // You might want to set a default user ID here or return an error
//                    return "{ \"error\" : 1, \"message\" : \"User not authenticated\" }";
//                }
//            }
//
//            log.info("Processing SaveAs request for user ID: " + userId);
//
//            // Retrieve user based on userId
//            Optional<User> optionalUser = userService.findUserById(Integer.parseInt(userId));
//            if (!optionalUser.isPresent()) {
//                throw new IllegalArgumentException("User not found for UID:" + userId);
//            }
//
//            User user = optionalUser.get();
//            String userEmail = user.getEmail();
//
//            // Create a MultipartFile from the URL
//            URL url = new URL(body.getUrl());
//            java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
//            InputStream stream = connection.getInputStream();
//
//            // Convert InputStream to MultipartFile
//            MultipartFile multipartFile = convertInputStreamToMultipartFile(stream, body.getTitle());
//
//            // Validate file format
//            if (!FileFormatValidator.isSupportedFileType(multipartFile)) {
//                log.warn("Invalid file format: " + multipartFile.getOriginalFilename());
//                return "{\"error\":\"Invalid file format\"}";
//            }
//
//            // Define the target path in the base directory
//            Path targetPath = Paths.get(baseFolderPath, multipartFile.getOriginalFilename());
//
//            // Save the file to the base directory
//            Files.copy(multipartFile.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
//
//            // Retrieve the current document version if it exists
//            String fileName = multipartFile.getOriginalFilename();
//            BigDecimal currentVersion = documentRepository.findByFileName(fileName)
//                    .map(DocumentEntity::getVersion)
//                    .orElse(BigDecimal.valueOf(1.0));
//
//            // Increment the version
//            BigDecimal newVersion = documentFileService.incrementVersions(currentVersion);
//
//            // Create and save the document entity
//            DocumentEntity document = new DocumentEntity();
//            document.setFileName(fileName);
//            document.setFilePath(targetPath.toString());
//            document.setCreatedBy(userEmail);
//            document.setCreatedDate(LocalDateTime.now());
//            document.setVersion(newVersion);
//            document.setUser(user);
//
//            // Use a default folder or retrieve based on some logic
//            Folder myDriveFolder = folderRepository.findByUserAndName(user, "MyDrive")
//                    .orElseThrow(() -> new IllegalArgumentException("MyDrive folder not found for user: " + user.getEmail()));
//            document.setFolder(myDriveFolder);
//            documentRepository.save(document);
//
//            log.info("File saved successfully: " + fileName + " for user: " + userEmail);
//            return "{\"success\": true, \"file\": \"" + fileName + "\", \"documentId\": \"" + document.getId() + "\"}";
//        } catch (IOException e) {
//            log.error("Error saving document", e);
//            return "{ \"error\" : 1, \"message\" : \"" + e.getMessage() + "\"}";
//        } catch (Exception e) {
//            log.error("Unexpected error in saveAs", e);
//            return "{ \"error\" : 1, \"message\" : \"" + e.getMessage() + "\"}";
//        }
//    }




//    @PostMapping("/saveas")
//    @ResponseBody
//    public String saveAs(@RequestBody final SaveAs body, @CookieValue("uid") final String uid) {
//        try {
//            // Retrieve user email based on uid
//            Optional<User> optionalUser = userService.findUserById(Integer.parseInt(uid));
//            if (!optionalUser.isPresent()) {
//                throw new IllegalArgumentException("User not found for UID:" + uid);
//            }
//            User user = optionalUser.get();
//            String userEmail = user.getEmail();
//
//            // Create a MultipartFile from the URL
//            URL url = new URL(body.getUrl());
//            java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
//            InputStream stream = connection.getInputStream();
//
//            // Convert InputStream to MultipartFile
//            MultipartFile multipartFile = convertInputStreamToMultipartFile(stream, body.getTitle());
//
//            // Validate file format
//            if (!FileFormatValidator.isSupportedFileType(multipartFile)) {
//                log.warn("Invalid file format: " + multipartFile.getOriginalFilename());
//                return "{\"error\":\"Invalid file format\"}";
//            }
//
//            // Define the target path in the base directory
//            Path targetPath = Paths.get(baseFolderPath, multipartFile.getOriginalFilename());
//
//            // Save the file to the base directory
//            Files.copy(multipartFile.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
//
//            // Retrieve the current document version if it exists
//            String fileName = multipartFile.getOriginalFilename(); // Initialize fileName
//            BigDecimal currentVersion = documentRepository.findByFileName(fileName)
//                    .map(DocumentEntity::getVersion)
//                    .orElse(BigDecimal.valueOf(1.0));
//
//            // Increment the version
//            BigDecimal newVersion = documentFileService.incrementVersions(currentVersion);
//
//            // Create and save the document entity
//            DocumentEntity document = new DocumentEntity();
//            document.setFileName(fileName);
//            document.setFilePath(targetPath.toString());
//            document.setCreatedBy(userEmail);
//            document.setCreatedDate(new Date());
//            document.setVersion(newVersion);
//            document.setUser(user);
//
//            // Use a default folder or retrieve based on some logic
//            Folder myDriveFolder = folderRepository.findByUserAndName(user, "MyDrive")
//                    .orElseThrow(() -> new IllegalArgumentException("MyDrive folder not found for user: " + user.getEmail()));
//            document.setFolder(myDriveFolder);
//
//            documentRepository.save(document);
//
//            log.info("File saved successfully: " + fileName);
//            return "{\"file\":  \"" + fileName + "\", \"documentId\": \"" + document.getId() + "\"}";
//
//        } catch (IOException e) {
//            log.error("Error saving document", e);
//            return "{ \"error\" : 1, \"message\" : \"" + e.getMessage() + "\"}";
//        }
//    }

    private MultipartFile convertInputStreamToMultipartFile(InputStream inputStream, String fileName) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[16384];
        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        buffer.flush();

        return new MultipartFile() {
            @Override
            public String getName() {
                return fileName;
            }

            @Override
            public String getOriginalFilename() {
                return fileName;
            }

            @Override
            public String getContentType() {
                try {
                    return Files.probeContentType(Path.of(fileName));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

            @Override
            public boolean isEmpty() {
                return buffer.size() == 0;
            }

            @Override
            public long getSize() {
                return buffer.size();
            }

            @Override
            public byte[] getBytes() throws IOException {
                return buffer.toByteArray();
            }

            @Override
            public InputStream getInputStream() throws IOException {
                return new ByteArrayInputStream(buffer.toByteArray());
            }

            @Override
            public void transferTo(File dest) throws IOException, IllegalStateException {
                Files.write(dest.toPath(), buffer.toByteArray());
            }
        };
    }




    @PostMapping("/rename")
    @ResponseBody
    public String rename(@RequestBody final Rename body) {
        String fileName = body.getFileName();

        HashMap<String, String> meta = new HashMap<>();
        meta.put("title", fileName + "." + body.getFileType());

        try {
            callbackManager.commandRequest("meta", body.getFileKey(), meta);
            return "result ok";
        } catch (Exception e) {
            e.printStackTrace();
            return e.getMessage();
        }
    }

    @CrossOrigin(origins = "*")
    @PostMapping("/reference")
    @ResponseBody
    public String reference(@RequestBody final Reference body) {
        try {
            JSONParser parser = new JSONParser();
            Gson gson = new GsonBuilder().disableHtmlEscaping().create();

            String userAddress = "";
            String fileName = "";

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

            String link = body.getLink();
            if (fileName.equals("") && link != null) {
                if (!link.contains(storagePathBuilder.getServerUrl(true))) {
                    HashMap<String, String> data = new HashMap<>();
                    data.put("url", link);
                    data.put("directUrl", link);
                    return gson.toJson(data);
                }

                UriComponents uriComponents = UriComponentsBuilder.fromUriString(body.getLink()).build();
                fileName = uriComponents.getQueryParams().getFirst("fileName");
                boolean fileExists = new File(storagePathBuilder.getFileLocation(fileName)).exists();
                if (!fileExists) {
                    return "{ \"error\": \"File is not exist\"}";
                }
            }

            if (fileName.equals("")) {
                try {
                    String path = (String) body.getPath();
                    path = fileUtility.getFileName(path);
                    File f = new File(storagePathBuilder.getFileLocation(path));
                    if (f.exists()) {
                        fileName = path;
                    }
                } catch (Exception e) {
                    return "{ \"error\" : 1, \"message\" : \"" + e.getMessage() + "\"}";
                }
            }

            if (fileName.equals("")) {
                return "{ \"error\": \"File not found\"}";
            }

            HashMap<String, Object> fileKey = new HashMap<>();
            fileKey.put("fileName", fileName);
            fileKey.put("userAddress", InetAddress.getLocalHost().getHostAddress());

            HashMap<String, Object> referenceData = new HashMap<>();
            referenceData.put("instanceId", storagePathBuilder.getServerUrl(true));
            referenceData.put("fileKey", gson.toJson(fileKey));

            HashMap<String, Object> data = new HashMap<>();
            data.put("fileType", fileUtility.getFileExtension(fileName));
            data.put("key", serviceConverter.generateRevisionId(
                    storagePathBuilder.getStorageLocation()
                            + "/" + fileName + "/"
                            + new File(storagePathBuilder.getFileLocation(fileName)).lastModified()
            ));
            data.put("url", documentManager.getDownloadUrl(fileName, true));
            data.put("directUrl", body.getDirectUrl() ? documentManager.getDownloadUrl(fileName, false) : null);
            data.put("referenceData", referenceData);
            data.put("path", fileName);
            data.put("link", storagePathBuilder.getServerUrl(true) + "/editor?fileName=" + fileName);

            if (jwtManager.tokenEnabled()) {
                String token = jwtManager.createToken(data);
                data.put("token", token);
            }
            return gson.toJson(data);
        } catch (Exception e) {
            e.printStackTrace();
            return "{ \"error\" : 1, \"message\" : \"" + e.getMessage() + "\"}";
        }
    }

    @GetMapping("/history")
    @ResponseBody
    public String history(@RequestParam("fileName") final String fileName) {
        return historyManager.getHistory(fileName);
    }

    @GetMapping("/historydata")
    @ResponseBody
    public String history(@RequestParam("fileName") final String fileName,
                          @RequestParam("version") final String version,
                          @RequestParam(value = "directUrl", defaultValue = "false") final Boolean directUrl) {
        return historyManager.getHistoryData(fileName, version, directUrl);
    }

//    @PutMapping("/restore")
//    @ResponseBody
//    public String restore(@RequestBody final Restore body, @CookieValue("uid") final Integer uid) {
//        try {
//            String sourceStringFile = storagePathBuilder.getFileLocation(body.getFileName());
//            File sourceFile = new File(sourceStringFile);
//            Path sourcePathFile = sourceFile.toPath();
//            String historyDirectory = storagePathBuilder.getHistoryDir(sourcePathFile.toString());
//
//            Integer bumpedVersion = storagePathBuilder.getFileVersion(historyDirectory, false);
//            String bumpedVersionStringDirectory = documentManager.versionDir(historyDirectory, bumpedVersion, true);
//            File bumpedVersionDirectory = new File(bumpedVersionStringDirectory);
//            if (!bumpedVersionDirectory.exists()) {
//                bumpedVersionDirectory.mkdir();
//            }
//
//            Path bumpedKeyPathFile = Paths.get(bumpedVersionStringDirectory, "key.txt");
//            String bumpedKeyStringFile = bumpedKeyPathFile.toString();
//            File bumpedKeyFile = new File(bumpedKeyStringFile);
//            String bumpedKey = serviceConverter.generateRevisionId(
//                    storagePathBuilder.getStorageLocation()
//                            + "/"
//                            + body.getFileName()
//                            + "/"
//                            + Long.toString(sourceFile.lastModified())
//            );
//            FileWriter bumpedKeyFileWriter = new FileWriter(bumpedKeyFile);
//            bumpedKeyFileWriter.write(bumpedKey);
//            bumpedKeyFileWriter.close();
//
//            User user = userService.findUserById(uid).get();
//
//            Path bumpedChangesPathFile = Paths.get(bumpedVersionStringDirectory, "changes.json");
//            String bumpedChangesStringFile = bumpedChangesPathFile.toString();
//            File bumpedChangesFile = new File(bumpedChangesStringFile);
//            JSONObject bumpedChangesUser = new JSONObject();
//            // Don't add the `uid-` prefix.
//            // https://github.com/ONLYOFFICE/document-server-integration/issues/437#issuecomment-1663526562
//            bumpedChangesUser.put("id", user.getId());
//            bumpedChangesUser.put("name", user.getFullName());
//            JSONObject bumpedChangesChangesItem = new JSONObject();
//            bumpedChangesChangesItem.put("created", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
//            bumpedChangesChangesItem.put("user", bumpedChangesUser);
//            JSONArray bumpedChangesChanges = new JSONArray();
//            bumpedChangesChanges.add(bumpedChangesChangesItem);
//            JSONObject bumpedChanges = new JSONObject();
//            bumpedChanges.put("serverVersion", null);
//            bumpedChanges.put("changes", bumpedChangesChanges);
//            String bumpedChangesContent = bumpedChanges.toJSONString();
//            FileWriter bumpedChangesFileWriter = new FileWriter(bumpedChangesFile);
//            bumpedChangesFileWriter.write(bumpedChangesContent);
//            bumpedChangesFileWriter.close();
//
//            String sourceExtension = fileUtility.getFileExtension(body.getFileName());
//            String previousBasename = "prev." + sourceExtension;
//
//            Path bumpedFile = Paths.get(bumpedVersionStringDirectory, previousBasename);
//            Files.move(sourcePathFile, bumpedFile);
//
//            String recoveryVersionStringDirectory = documentManager.versionDir(
//                    historyDirectory,
//                    body.getVersion(),
//                    true
//            );
//            Path recoveryPathFile = Paths.get(recoveryVersionStringDirectory, previousBasename);
//            String recoveryStringFile = recoveryPathFile.toString();
//            FileInputStream recoveryStream = new FileInputStream(recoveryStringFile);
//            storageMutator.createFile(sourcePathFile, recoveryStream);
//            recoveryStream.close();
//
//            JSONObject responseBody = new JSONObject();
//            responseBody.put("error", null);
//            responseBody.put("success", true);
//            return responseBody.toJSONString();
//        } catch (Exception error) {
//            error.printStackTrace();
//            JSONObject responseBody = new JSONObject();
//            responseBody.put("error", error.getMessage());
//            responseBody.put("success", false);
//            return responseBody.toJSONString();
//        }
//    }

    @PutMapping("/restore")
    @ResponseBody
    public String restore(@RequestBody final Restore body, @CookieValue("uid") final Integer uid) {
        JSONObject responseBody = new JSONObject();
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
                            + "/"
                            + body.getFileName()
                            + "/"
                            + Long.toString(sourceFile.lastModified())
            );
            try (FileWriter bumpedKeyFileWriter = new FileWriter(bumpedKeyFile)) {
                bumpedKeyFileWriter.write(bumpedKey);
            }

            User user = userService.findUserById(uid).orElseThrow(() -> new RuntimeException("User not found for ID: " + uid));

            Path bumpedChangesPathFile = Paths.get(bumpedVersionStringDirectory, "changes.json");
            String bumpedChangesStringFile = bumpedChangesPathFile.toString();
            File bumpedChangesFile = new File(bumpedChangesStringFile);
            JSONObject bumpedChangesUser = new JSONObject();
            bumpedChangesUser.put("id", user.getId());
            bumpedChangesUser.put("name", user.getFullName());
            JSONObject bumpedChangesChangesItem = new JSONObject();
            bumpedChangesChangesItem.put("created", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            bumpedChangesChangesItem.put("user", bumpedChangesUser);
            JSONArray bumpedChangesChanges = new JSONArray();
            bumpedChangesChanges.add(bumpedChangesChangesItem);
            JSONObject bumpedChanges = new JSONObject();
            bumpedChanges.put("serverVersion", null);
            bumpedChanges.put("changes", bumpedChangesChanges);
            String bumpedChangesContent = bumpedChanges.toJSONString();
            try (FileWriter bumpedChangesFileWriter = new FileWriter(bumpedChangesFile)) {
                bumpedChangesFileWriter.write(bumpedChangesContent);
            }

            String sourceExtension = fileUtility.getFileExtension(body.getFileName());
            String previousBasename = "prev." + sourceExtension;

            Path bumpedFile = Paths.get(bumpedVersionStringDirectory, previousBasename);
            Files.move(sourcePathFile, bumpedFile);

            String recoveryVersionStringDirectory = documentManager.versionDir(
                    historyDirectory,
                    body.getVersion(),
                    true
            );
            Path recoveryPathFile = Paths.get(recoveryVersionStringDirectory, previousBasename);
            String recoveryStringFile = recoveryPathFile.toString();
            try (FileInputStream recoveryStream = new FileInputStream(recoveryStringFile)) {
                storageMutator.createFile(sourcePathFile, recoveryStream);
            }

            responseBody.put("error", null);
            responseBody.put("success", true);
        } catch (FileAlreadyExistsException e) {
            responseBody.put("error", "File already exists: " + e.getMessage());
            responseBody.put("success", false);
        } catch (RuntimeException e) {
            responseBody.put("error", "Runtime error: " + e.getMessage());
            responseBody.put("success", false);
        } catch (Exception e) {
            responseBody.put("error", "Unexpected error: " + e.getMessage());
            responseBody.put("success", false);
        }
        return responseBody.toJSONString();
    }




    //    @GetMapping("/create")
//    public String create(@RequestParam("fileExt")
//                         final String fileExt, // create a sample file of the specified extension
//                         @RequestParam(value = "sample", required = false) final Optional<Boolean> isSample,
//                         @CookieValue(value = "uid", required = false) final String uid,
//                         final Model model) {
//        // specify if the sample data exists or not
//        Boolean sampleData = (isSample.isPresent() && !isSample.isEmpty()) && isSample.get();
//        if (fileExt != null) {
//            try {
//                Optional<User> user = userService.findUserById(Integer.parseInt(uid));  // find a user by their ID
//                if (!user.isPresent()) {
//                    // if the user with the specified ID doesn't exist, an error occurs
//                    throw new RuntimeException("Could not fine any user with id = " + uid);
//                }
//                String fileName = documentManager.createDemo(fileExt,
//                        sampleData,
//                        uid,
//                        user.get().getFullName());  // create a demo document with the sample data
//                if (fileName.isBlank() || fileName == null) {
//                    throw new RuntimeException("You must have forgotten to add asset files");
//                }
//                return "redirect:editor?fileName=" + URLEncoder
//                        .encode(fileName, StandardCharsets.UTF_8);  // redirect the request
//            } catch (Exception ex) {
//                model.addAttribute("error", ex.getMessage());
//                return "error.html";
//            }
//        }
//        return "redirect:/";
//    }





    //    @PostMapping("/saveas")
//    @ResponseBody
//    public String saveAs(@RequestBody final SaveAs body, @CookieValue("uid") final String uid) {
//        try {
//            String fileName = documentManager.getCorrectName(body.getTitle());
//            String curExt = fileUtility.getFileExtension(fileName);
//
//            if (!fileUtility.getFileExts().contains(curExt)) {
//                return "{\"error\":\"File type is not supported\"}";
//            }
//
//            URL url = new URL(body.getUrl());
//            java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
//            InputStream stream = connection.getInputStream();
//
//            if (Integer.parseInt(filesizeMax) < stream.available() || stream.available() <= 0) {
//                return "{\"error\":\"File size is incorrect\"}";
//            }
//
//            // Save the file to the specified location
//            Path filePath = Path.of(storagePathBuilder.getFileLocation(fileName));
//            storageMutator.createFile(filePath, stream);
//
//            // Retrieve the current document version if it exists
//            Double currentVersion = documentRepository.findByFileName(fileName)
//                    .map(DocumentEntity::getVersion)
//                    .orElse(1.0);
//
//            // Increment the version
//            Double newVersion = documentFileService.incrementVersion(currentVersion);
//
//            // Create a new DocumentEntity
//            DocumentEntity newDocument = new DocumentEntity();
//            newDocument.setFileName(fileName);
//            newDocument.setFilePath(filePath.toString());
//            newDocument.setCreatedBy(uid); // Assuming uid is the logged-in user's identifier
//            newDocument.setCreatedDate(new Date());
//            newDocument.setVersion(newVersion);
//
//            // Save the new document entity to the database
//            documentRepository.save(newDocument);
//
//            return "{\"file\":  \"" + fileName + "\", \"documentId\": \"" + newDocument.getId() + "\"}";
//        } catch (IOException e) {
//            e.printStackTrace();
//            return "{ \"error\" : 1, \"message\" : \"" + e.getMessage() + "\"}";
//        }
//    }


//    @PostMapping("/saveas")
//    @ResponseBody
//    public String saveAs(@RequestBody final SaveAs body, @CookieValue("uid") final String uid) {
//        try {
//            String fileName = documentManager.getCorrectName(body.getTitle());
//            String curExt = fileUtility.getFileExtension(fileName);
//
//            if (!fileUtility.getFileExts().contains(curExt)) {
//                return "{\"error\":\"File type is not supported\"}";
//            }
//
//            URL url = new URL(body.getUrl());
//            java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
//            InputStream stream = connection.getInputStream();
//
//            if (Integer.parseInt(filesizeMax) < stream.available() || stream.available() <= 0) {
//                return "{\"error\":\"File size is incorrect\"}";
//            }
//
//            // Save the file to the specified location
//            Path filePath = Path.of(storagePathBuilder.getFileLocation(fileName));
//            storageMutator.createFile(filePath, stream);
//
//            // Retrieve the current document version if it exists
//            BigDecimal currentVersion = documentRepository.findByFileName(fileName)
//                    .map(DocumentEntity::getVersion)
//                    .orElse(BigDecimal.valueOf(1.0));
//
//            // Increment the version
//            BigDecimal newVersion = documentFileService.incrementVersions(currentVersion);
//
//            // Retrieve user email based on uid
//            Optional<User> optionalUser = userService.findUserById(Integer.parseInt(uid));
//            String userEmail = optionalUser.map(User::getEmail).orElse("unknown@example.com");
//
//            // Create a new DocumentEntity
//            DocumentEntity newDocument = new DocumentEntity();
//            newDocument.setFileName(fileName);
//            newDocument.setFilePath(filePath.toString());
//            newDocument.setCreatedBy(userEmail); // Set the email as createdBy
//            newDocument.setCreatedDate(new Date());
//            newDocument.setVersion(newVersion);
//
//            // Save the new document entity to the database
//            documentRepository.save(newDocument);
//
//            return "{\"file\":  \"" + fileName + "\", \"documentId\": \"" + newDocument.getId() + "\"}";
//        } catch (IOException e) {
//            e.printStackTrace();
//            return "{ \"error\" : 1, \"message\" : \"" + e.getMessage() + "\"}";
//        }
//    }
//
}
