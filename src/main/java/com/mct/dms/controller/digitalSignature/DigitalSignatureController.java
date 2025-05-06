package com.mct.dms.controller.digitalSignature;

import com.mct.dms.dto.digitalSignature.DigitalSignatureDTO;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.Folder;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.FolderRepository;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.services.DocumentDataWithPermissionService;
import com.mct.dms.services.digitalSignture.DigitalDocsSignature;
import com.mct.dms.services.digitalSignture.DigitalSignatureDocumentService;
import com.mct.dms.services.digitalSignture.DigitalSignatureService;
import com.mct.dms.services.loggedInUserResolver.UserResolverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Date;
import java.util.Map;


@RestController
@RequestMapping("/digital-signature")
public class DigitalSignatureController {

    private final DigitalSignatureDocumentService digitalSignatureDocumentService;

    private final DocumentRepository documentRepository;
    private final DigitalDocsSignature digitalDocsSignature;
    private final DigitalSignatureService digitalSignatureService;
    private final UserResolverService userResolverService;

    private final DocumentDataWithPermissionService documentDataWithPermissionService;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private FolderRepository folderRepository;
    public DigitalSignatureController(
            DigitalSignatureDocumentService digitalSignatureDocumentService, DocumentRepository documentRepository,
            DigitalDocsSignature digitalDocsSignature,
            DigitalSignatureService digitalSignatureService, UserResolverService userResolverService, DocumentDataWithPermissionService documentDataWithPermissionService) {
        this.digitalSignatureDocumentService = digitalSignatureDocumentService;
        this.documentRepository = documentRepository;
        this.digitalDocsSignature = digitalDocsSignature;
        this.digitalSignatureService = digitalSignatureService;
        this.userResolverService = userResolverService;
        this.documentDataWithPermissionService = documentDataWithPermissionService;
    }



    @Value("${files.storage}") // Base folder path from application.properties
    private String baseFolderPath;



@PostMapping("/sign-document")
public ResponseEntity<String> signDocument(@RequestBody DigitalSignatureDTO digitalSignatureDTO) {
    try {
        String createdBy = getLoggedInUsername();
        Long documentId = digitalSignatureDTO.getDocumentId();
        String signerName = digitalSignatureDTO.getSignerName();
        Long folderId = digitalSignatureDTO.getFolderId();

        if (documentId == null || signerName == null || signerName.isEmpty() || folderId == null) {
            return ResponseEntity.badRequest().body("documentId, signerName, and folderId are required!");
        }

        // Retrieve existing document entity from the database
        DocumentEntity existingDocument = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found for ID: " + documentId));

        String documentPath = existingDocument.getFilePath();
        if (documentPath == null || documentPath.isEmpty()) {
            return ResponseEntity.badRequest().body("Document path not found for the given ID");
        }

        // Read the existing document
        Path originalPath = Paths.get(documentPath);
        if (!Files.exists(originalPath)) {
            return ResponseEntity.badRequest().body("Document does not exist at the specified path");
        }

        byte[] documentBytes = Files.readAllBytes(originalPath);

        // Generate or retrieve key pair
        KeyPair keyPair = digitalDocsSignature.getOrCreateKeyPair(getLoggedInUserEmail());
        PrivateKey privateKey = keyPair.getPrivate();
        PublicKey publicKey = keyPair.getPublic();
        String publicKeyStr = Base64.getEncoder().encodeToString(publicKey.getEncoded());

        // Sign the document with the private key
        byte[] signedDocument = digitalDocsSignature.signDocumentWithStoredKey(
                documentBytes, originalPath.getFileName().toString(), signerName);

        // Define the new storage path in `baseFolderPath`
        Path signedFilePath = Paths.get(baseFolderPath, "e-signed" + originalPath.getFileName().toString());



        //Ensure the base folder exists
        Files.createDirectories(Paths.get(baseFolderPath));

        // Increment the version of the document
        BigDecimal newVersion = incrementVersions(existingDocument.getVersion());

        //Save the signed document in `baseFolderPath`
        Files.write(signedFilePath, signedDocument, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);



        // Create a new document entry for the signed document
        DocumentEntity signedDocumentEntity = new DocumentEntity();
        signedDocumentEntity.setFileName("e-signed" + existingDocument.getFileName());  // Keep similar name
        signedDocumentEntity.setFilePath(signedFilePath.toString());  // New path
        signedDocumentEntity.setVersion(newVersion);  // Set the new version
        // Fetch the Folder entity from the database using the folderId
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new RuntimeException("Folder not found for ID: " + folderId));
        User user = userResolverService.resolveCurrentUser();
        signedDocumentEntity.setUser(user);
        signedDocumentEntity.setFolder(folder); // Now set the Folder entity
        signedDocumentEntity.setCreatedDate(LocalDateTime.now());
        signedDocumentEntity.setCreatedBy(createdBy); // Timestamp

//      Save the new signed document as a separate record
        documentRepository.save(signedDocumentEntity);

        return ResponseEntity.ok("Signed document created successfully at: " + signedFilePath.toString());

    } catch (Exception e) {
        return ResponseEntity.internalServerError().body("Error signing document: " + e.getMessage());
    }
}

    private Long getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getId) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
    }

    public BigDecimal incrementVersions(BigDecimal currentVersion) {
        // Use BigDecimal.valueOf to create a BigDecimal from a double
        BigDecimal increment = BigDecimal.valueOf(0.1);
        // Add the increment to the current version
        BigDecimal newVersion = currentVersion.add(increment);
        // Return the new version as a BigDecimal
        return newVersion;
    }

    private String getLoggedInUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }



    @PostMapping("/verify-signature")
    public ResponseEntity<String> verifySignature(@RequestBody Map<String, Long> request) {
        try {
            Long userId = request.get("userId");
            Long documentId = request.get("documentId");

            if (userId == null || documentId == null) {
                return ResponseEntity.badRequest().body("Missing required fields: userId, documentId");
            }

            boolean isValid = digitalSignatureDocumentService.verifySignature(userId, documentId);
            return ResponseEntity.ok(isValid ? "Signature is valid" : "Signature verification failed");

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error verifying signature: " + e.getMessage());
        }
    }

}

