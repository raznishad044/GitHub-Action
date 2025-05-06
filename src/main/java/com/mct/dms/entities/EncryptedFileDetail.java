package com.mct.dms.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.util.Date;

@Entity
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

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getUserId() {
		return userId;
	}

	public void setUserId(long userId) {
		this.userId = userId;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getEncryptedFileKey() {
		return encryptedFileKey;
	}

	public void setEncryptedFileKey(String encryptedFileKey) {
		this.encryptedFileKey = encryptedFileKey;
	}

	public Date getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(Date createdDate) {
		this.createdDate = createdDate;
	}

	public Date getUpdatedDate() {
		return updatedDate;
	}

	public void setUpdatedDate(Date updatedDate) {
		this.updatedDate = updatedDate;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public EncryptedFileDetail(long id, long userId, String fileName, String filePath, String encryptedFileKey, Date createdDate, Date updatedDate, String createdBy, String updatedBy) {
		this.id = id;
		this.userId = userId;
		this.fileName = fileName;
		this.filePath = filePath;
		this.encryptedFileKey = encryptedFileKey;
		this.createdDate = createdDate;
		this.updatedDate = updatedDate;
		this.createdBy = createdBy;
		this.updatedBy = updatedBy;
	}

	public EncryptedFileDetail() {
	}

	@Override
	public String toString() {
		return "EncryptedFileDetail{" +
				"id=" + id +
				", userId=" + userId +
				", fileName='" + fileName + '\'' +
				", filePath='" + filePath + '\'' +
				", encryptedFileKey='" + encryptedFileKey + '\'' +
				", createdDate=" + createdDate +
				", updatedDate=" + updatedDate +
				", createdBy='" + createdBy + '\'' +
				", updatedBy='" + updatedBy + '\'' +
				'}';
	}
}
