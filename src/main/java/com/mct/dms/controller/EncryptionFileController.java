
package com.mct.dms.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.itextpdf.io.exceptions.IOException;
import com.mct.dms.dto.EncryptedFileDetailDto;
import com.mct.dms.entities.EncryptedFileDetail;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.EncryptedFileDetailRepository;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.services.EncryptionFileService;

@RestController
@RequestMapping("/api/files")
public class EncryptionFileController {

	@Value("${file.storage.path.encrypted}")
	private String encryptedFilePath;

	@Autowired
	private EncryptionFileService encryptionFileService;

	@Autowired
	private EncryptedFileDetailRepository encryptedFileDetailRepository;

	@Autowired
	private UserRepository userRepository;

	@PostMapping("/encrypt")
	public ResponseEntity<List<String>> encryptFiles(@RequestParam("file") List<MultipartFile> files,
			@RequestParam long userId, @RequestParam(required = false) Long encryptedFileDetailId) {

		if (files == null || files.isEmpty()) {
			return ResponseEntity.badRequest().body(Collections.singletonList("No files provided for encryption."));
		}

		List<String> responseMessages = new ArrayList<>();

		try {
			for (MultipartFile file : files) {
				// Generate the output file path
				String outputFilePath = encryptedFilePath + "\\" + System.nanoTime() + "_" + file.getOriginalFilename();

				// Handle existing encrypted file detail
				if (encryptedFileDetailId != null) {
					Optional<EncryptedFileDetail> optional = encryptedFileDetailRepository
							.findById(encryptedFileDetailId);
					if (optional.isPresent()) {
						outputFilePath = optional.get().getFilePath();
						new File(outputFilePath).delete();
					}
				}

				// Transfer MultipartFile to input file
				File inputFile = new File(
						encryptedFilePath + "\\" + System.nanoTime() + "_" + file.getOriginalFilename());
				file.transferTo(inputFile);

				// Encrypt the file
				SecretKey secretKey = encryptionFileService.generateKey();
				File outputFile = new File(outputFilePath);
				String secretKeyEncoded = encryptionFileService.encryptFile(inputFile, outputFile, secretKey);

				// Create or update EncryptedFileDetail entity
				EncryptedFileDetail encryptedFileDetail = encryptedFileDetailId != null
						? encryptedFileDetailRepository.findById(encryptedFileDetailId)
								.orElse(new EncryptedFileDetail())
						: new EncryptedFileDetail();

				// Retrieve user details
				User user = userRepository.findById((int) userId)
						.orElseThrow(() -> new RuntimeException("User not found for ID: " + userId));

				encryptedFileDetail.setUserId(user.getId());
				encryptedFileDetail.setFileName(file.getOriginalFilename());
				encryptedFileDetail.setFilePath(outputFile.getAbsolutePath());
				encryptedFileDetail.setEncryptedFileKey(secretKeyEncoded);
				if (encryptedFileDetail.getCreatedDate() == null) {
					encryptedFileDetail.setCreatedDate(new Date());
				}
				encryptedFileDetail.setUpdatedDate(new Date());
				encryptedFileDetail.setCreatedBy(user.getFullName());
				encryptedFileDetail.setUpdatedBy(user.getFullName());

				encryptedFileDetailRepository.save(encryptedFileDetail);

				// Clean up temporary input file
				if (inputFile.exists() && !inputFile.delete()) {
					System.err.println("Failed to delete temporary input file: " + inputFile.getAbsolutePath());
				}

				// responseMessages.add(
				// "File: " + file.getOriginalFilename() + " encrypted successfully. Key: " +
				// secretKeyEncoded);

				responseMessages.add("File: " + file.getOriginalFilename() + " encrypted successfully");

			}

			return ResponseEntity.ok(responseMessages);
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(Collections.singletonList("Encryption failed: " + e.getMessage()));
		}
	}

	@GetMapping("decrypt")
	public ResponseEntity<byte[]> decryptMultipleAndDownloadFiles(@RequestParam List<Long> encryptedIds) {
		try {
			// Temporary directory for decrypted files
			File tempDir = Files.createTempDirectory("decrypted_files").toFile();

			// Process each encrypted file ID
			for (Long encryptedId : encryptedIds) {
				// Retrieve encrypted file details
				EncryptedFileDetail encryptedFileDetail = encryptedFileDetailRepository.findById(encryptedId)
						.orElseThrow(
								() -> new RuntimeException("Encrypted file details not found for ID: " + encryptedId));

				// Generate a unique name for the decrypted file
				// String uniqueFileName = System.nanoTime() + "_" +
				// encryptedFileDetail.getFileName();
				String uniqueFileName = encryptedFileDetail.getFileName();
				File encryptedFile = new File(encryptedFileDetail.getFilePath());
				File decryptedFile = new File(tempDir, uniqueFileName);

				// Decrypt the file
				encryptionFileService.decryptFile(encryptedFile, decryptedFile,
						encryptedFileDetail.getEncryptedFileKey());
			}

			// Create a ZIP file for all decrypted files
			File zipFile = new File(tempDir.getParent(), "decrypted_files.zip");
			try (FileOutputStream fos = new FileOutputStream(zipFile); ZipOutputStream zos = new ZipOutputStream(fos)) {

				for (File file : tempDir.listFiles()) {
					try (FileInputStream fis = new FileInputStream(file)) {
						ZipEntry zipEntry = new ZipEntry(file.getName());
						zos.putNextEntry(zipEntry);
						byte[] buffer = new byte[1024];
						int length;
						while ((length = fis.read(buffer)) > 0) {
							zos.write(buffer, 0, length);
						}
						zos.closeEntry();
					}
				}
			}

			// Read the ZIP file into a byte array
			byte[] zipData = Files.readAllBytes(zipFile.toPath());

			// Clean up temporary files
			for (File file : tempDir.listFiles()) {
				file.delete();
			}
			tempDir.delete();
			zipFile.delete();

			// Return the ZIP file in the response
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
			headers.setContentDisposition(ContentDisposition.attachment().filename("decrypted_files.zip").build());
			return ResponseEntity.ok().headers(headers).body(zipData);

		} catch (IOException ex) {
			throw new RuntimeException("Error while processing the decrypted files", ex);
		} catch (Exception ex) {
			throw new RuntimeException("An unexpected error occurred", ex);
		}
	}

	@GetMapping("/users/{userId}/encrypted-file-details")
	public ResponseEntity<List<EncryptedFileDetailDto>> getEncryptedFileDetailsByUserId(@PathVariable long userId) {
		List<EncryptedFileDetailDto> encryptedFileDetailDtos = encryptionFileService
				.getEncryptedFileDetailsByUserId(userId);
		return ResponseEntity.ok(encryptedFileDetailDtos);
	}

}
