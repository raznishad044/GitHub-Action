package com.mct.dms.dto;

import java.util.Date;


public class EncryptedFileDetailDto {

	private long id;
	private long userId;
	private String fileName;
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

	public EncryptedFileDetailDto(long id, long userId, String fileName, Date createdDate, Date updatedDate, String createdBy, String updatedBy) {
		this.id = id;
		this.userId = userId;
		this.fileName = fileName;
		this.createdDate = createdDate;
		this.updatedDate = updatedDate;
		this.createdBy = createdBy;
		this.updatedBy = updatedBy;
	}

	public EncryptedFileDetailDto() {
	}

	@Override
	public String toString() {
		return "EncryptedFileDetailDto{" +
				"id=" + id +
				", userId=" + userId +
				", fileName='" + fileName + '\'' +
				", createdDate=" + createdDate +
				", updatedDate=" + updatedDate +
				", createdBy='" + createdBy + '\'' +
				", updatedBy='" + updatedBy + '\'' +
				'}';
	}
}
