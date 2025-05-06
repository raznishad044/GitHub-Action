/**
 *
 * (c) Copyright Ascensio System SIA 2024
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package com.mct.dms.dto;

import org.springframework.http.HttpStatus;


/**
 * 
 * @author jay
 * @param <T>
 * A fixed format for all the collab responses.
 */

public class CollabResponse<T> {
	private HttpStatus status;
	private int statusCode;
	private String message;
	private T data;

	public HttpStatus getStatus() {
		return status;
	}

	public void setStatus(HttpStatus status) {
		this.status = status;
	}

	public int getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(int statusCode) {
		this.statusCode = statusCode;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}

	public CollabResponse(HttpStatus status, int statusCode, String message, T data) {
		this.status = status;
		this.statusCode = statusCode;
		this.message = message;
		this.data = data;
	}

	public CollabResponse() {
	}

	@Override
	public String toString() {
		return "CollabResponse{" +
				"status=" + status +
				", statusCode=" + statusCode +
				", message='" + message + '\'' +
				", data=" + data +
				'}';
	}
}
