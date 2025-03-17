package com.mct.dms.dto;

import com.fasterxml.jackson.annotation.JsonInclude;



@JsonInclude(JsonInclude.Include.NON_NULL)
public class CollabAuditStatusDto {
	
	private String status;   //  Inactive/Active   active to inactive/ Inactive to Active
	private String action; 	//  Inprogess/Completed  Inprogess to complete/ Complete to Inprogress 

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	public CollabAuditStatusDto(String status, String action) {
		this.status = status;
		this.action = action;
	}

	public CollabAuditStatusDto() {
	}

	@Override
	public String toString() {
		return "CollabAuditStatusDto{" +
				"status='" + status + '\'' +
				", action='" + action + '\'' +
				'}';
	}
}