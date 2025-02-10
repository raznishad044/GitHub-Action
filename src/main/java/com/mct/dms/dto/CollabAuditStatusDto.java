package com.mct.dms.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CollabAuditStatusDto {
	
	private String status;   //  Inactive/Active   active to inactive/ Inactive to Active
	private String action; 	//  Inprogess/Completed  Inprogess to complete/ Complete to Inprogress 
	
	
}