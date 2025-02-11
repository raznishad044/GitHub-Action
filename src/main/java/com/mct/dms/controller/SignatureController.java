package com.mct.dms.controller;

import com.mct.dms.entities.SignatureEntity;
import com.mct.dms.repositories.SignatureRepository;
import com.mct.dms.repositories.SignatureVerificationRequest;
import com.mct.dms.util.DigitalSignatureUtil;
import jakarta.annotation.PostConstruct;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.Base64;
import java.util.Map;

@RestController
@RequestMapping("/signature")
public class SignatureController {

    @Autowired
    private SignatureRepository signatureRepository;


    private KeyPair keyPair;


    @Value("${dms.base-folder-path}")
    private String baseFolderPath;

    @PostConstruct
    public void init() {
        try {
            this.keyPair = DigitalSignatureUtil.generateKeyPair();
        } catch (Exception e) {
            System.err.println("Error initializing KeyPair: " + e.getMessage());
        }
    }

        @PostMapping("/signature/upload")
        public ResponseEntity<?> uploadSignature(@RequestParam("file") MultipartFile file,@RequestParam("userId") String userId) {
            try {
                if (file.isEmpty()) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("File is empty");
                }

                // Convert image to Base64
                byte[] fileBytes = file.getBytes();
                String base64Signature = Base64.getEncoder().encodeToString(fileBytes);

                // Generate a digital signature using SHA-256 & Private Key
                PrivateKey privateKey = keyPair.getPrivate();
                Signature signature = Signature.getInstance("SHA256withRSA");
                signature.initSign(privateKey);
                signature.update(fileBytes);
                byte[] digitalSignatureBytes = signature.sign();
                String digitalSignature = Base64.getEncoder().encodeToString(digitalSignatureBytes);

                // Ensure the directory exists
                File directory = new File(baseFolderPath);
                if (!directory.exists()) {
                    directory.mkdirs();
                }

                // Save Base64 signature and digital signature as files
                String base64FilePath = baseFolderPath + File.separator + "base64Signature.txt";
                String digitalSignatureFilePath = baseFolderPath + File.separator + "digitalSignature.txt";

                try (FileOutputStream base64Out = new FileOutputStream(base64FilePath);
                     FileOutputStream digitalOut = new FileOutputStream(digitalSignatureFilePath)) {
                    base64Out.write(base64Signature.getBytes());
                    digitalOut.write(digitalSignature.getBytes());
                }

                // Create and save the SignatureEntity
                SignatureEntity signatureEntity = new SignatureEntity();
                   signatureEntity.setBase64Signature(base64FilePath);
                signatureEntity.setDigitalSignature(digitalSignatureFilePath);
                signatureEntity.setUserId(userId);
                signatureRepository.save(signatureEntity);


                return ResponseEntity.ok(Map.of(
                        "message", "Signature processed and saved successfully!",
                        "base64FilePath", base64FilePath,
                        "digitalSignatureFilePath", digitalSignatureFilePath
                ));
            } catch (Exception e) {
                e.printStackTrace();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error processing signature");
            }
        }




    @PostMapping("/verify")
    public ResponseEntity<String> verifySignature(@RequestBody SignatureVerificationRequest request) throws Exception {
        // Fetch stored base64Signature & digital signature from DB
        String storedBase64Signature = "Stored_Base64_Signature"; // Retrieve from DB
        String storedDigitalSignature = "Stored_Digital_Signature"; // Retrieve from DB

        boolean isValid = DigitalSignatureUtil.verifySignature(storedBase64Signature, storedDigitalSignature, request.getPublicKey());

        if (isValid) {
            return ResponseEntity.ok("Signature is valid!");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid signature!");
        }
    }

    @GetMapping("/get/{userId}")
    public ResponseEntity<String> getSignature(@PathVariable String userId) {
        SignatureEntity signature = signatureRepository.findByUserId(userId);
        if (signature != null) {
            return ResponseEntity.ok(signature.getBase64Signature());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Signature not found");
    }

    @PostMapping("/signature/extract")
    public ResponseEntity<?> extractSignature(@RequestParam("file") MultipartFile file) {
        try {
            // Convert MultipartFile to BufferedImage
            BufferedImage originalImage = ImageIO.read(file.getInputStream());

            // Convert to Grayscale
            BufferedImage grayImage = new BufferedImage(originalImage.getWidth(), originalImage.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
            Graphics2D g2d = grayImage.createGraphics();
            g2d.drawImage(originalImage, 0, 0, null);
            g2d.dispose();

            // Apply Thresholding to Extract Signature
            for (int x = 0; x < grayImage.getWidth(); x++) {
                for (int y = 0; y < grayImage.getHeight(); y++) {
                    int pixel = grayImage.getRGB(x, y) & 0xFF;
                    if (pixel > 200) { // Removing light-colored background
                        grayImage.setRGB(x, y, Color.WHITE.getRGB());
                    } else {
                        grayImage.setRGB(x, y, Color.BLACK.getRGB());
                    }
                }
            }

            // Convert Processed Image to Base64
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(grayImage, "png", baos);
            String base64Signature = Base64.getEncoder().encodeToString(baos.toByteArray());

            // Return Extracted Signature
            return ResponseEntity.ok(Map.of(
                    "message", "Signature extracted successfully!",
                    "base64Signature", base64Signature
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error extracting signature");
        }
    }

    @PostMapping("/signature/text")
    public ResponseEntity<?> extractSignatureFromTesseract(@RequestParam("file") MultipartFile file){
            try {
                // Convert MultipartFile to BufferedImage
                BufferedImage originalImage = ImageIO.read(file.getInputStream());

                // Initialize Tesseract instance
                Tesseract tesseract = new Tesseract();
                tesseract.setDatapath("/path/to/tessdata"); // Set the path to the tessdata directory
                tesseract.setLanguage("eng"); // Set the language to English

                // Extract text from image
                String extractedText = tesseract.doOCR(originalImage);

                // Return extracted text
                return ResponseEntity.ok(Map.of(
                        "message", "Text extracted successfully!",
                        "extractedText", extractedText
                ));
            } catch (TesseractException e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error extracting text: " + e.getMessage());
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error processing image");
            }


        }}