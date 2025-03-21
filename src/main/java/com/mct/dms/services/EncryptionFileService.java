
package com.mct.dms.services;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.security.Key;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mct.dms.dto.EncryptedFileDetailDto;
import com.mct.dms.repositories.EncryptedFileDetailRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EncryptionFileService {

	@Autowired
	private  EncryptedFileDetailRepository encryptedFileDetailRepository;

	private static final String AES = "AES";


    public String encryptFile(File inputFile, File outputFile, Key secretKey) throws Exception {
		try (FileInputStream fis = new FileInputStream(inputFile);
				FileOutputStream fos = new FileOutputStream(outputFile)) {

			Cipher cipher = Cipher.getInstance(AES);
			cipher.init(Cipher.ENCRYPT_MODE, secretKey);

			byte[] inputBytes = fis.readAllBytes();
			byte[] encryptedBytes = cipher.doFinal(inputBytes);

			fos.write(encryptedBytes);

			return Base64.getEncoder().encodeToString(secretKey.getEncoded());
		}
	}

	public void decryptFile(File encryptedFile, File outputFile, String base64Key) throws Exception {
		byte[] decodedKey = Base64.getDecoder().decode(base64Key);
		SecretKey secretKey = new SecretKeySpec(decodedKey, 0, decodedKey.length, AES);

		try (FileInputStream fis = new FileInputStream(encryptedFile);
				FileOutputStream fos = new FileOutputStream(outputFile)) {

			Cipher cipher = Cipher.getInstance(AES);
			cipher.init(Cipher.DECRYPT_MODE, secretKey);

			byte[] encryptedBytes = fis.readAllBytes();
			byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

			fos.write(decryptedBytes);
		}
	}

	public SecretKey generateKey() throws Exception {
		KeyGenerator keyGenerator = KeyGenerator.getInstance(AES);
		keyGenerator.init(128); // AES supports key sizes of 128, 192, and 256 bits
		return keyGenerator.generateKey();
	}

	public List<EncryptedFileDetailDto> getEncryptedFileDetailsByUserId(long userId) {

		// Retrieve file details from the repository and map them to DTOs
		return encryptedFileDetailRepository.findByUserId(userId).stream().map(encryptedFileDetail -> {
			EncryptedFileDetailDto dto = new EncryptedFileDetailDto();
			dto.setId(encryptedFileDetail.getId());
			dto.setUserId(encryptedFileDetail.getUserId());
			dto.setFileName(encryptedFileDetail.getFileName());
			dto.setCreatedDate(encryptedFileDetail.getCreatedDate());
			dto.setUpdatedDate(encryptedFileDetail.getUpdatedDate());
			dto.setCreatedBy(encryptedFileDetail.getCreatedBy());
			dto.setUpdatedBy(encryptedFileDetail.getUpdatedBy());
			return dto;
		}).collect(Collectors.toList());
	}
}