package com.mct.dms.entities;

import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class EncryptedFileDetail {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long userId;
	private String fileName;
	private String filePath;
	private String encryptedFileKey;
	private Date createdDate;
	private Date updatedDate;
	private String createdBy;
	private String updatedBy;
}
