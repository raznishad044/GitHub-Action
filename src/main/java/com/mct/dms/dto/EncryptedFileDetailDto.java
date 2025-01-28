package com.mct.dms.dto;

import java.util.Date;

import lombok.Data;

@Data
public class EncryptedFileDetailDto {

	private long id;
	private long userId;
	private String fileName;
	private Date createdDate;
	private Date updatedDate;
	private String createdBy;
	private String updatedBy;

}
