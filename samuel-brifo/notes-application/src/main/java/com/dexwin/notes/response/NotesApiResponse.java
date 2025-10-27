package com.dexwin.notes.response;

import io.swagger.v3.oas.annotations.media.Schema;

public class NotesApiResponse<T> {
	
	@Schema(name = "status", example = "failed")
	private String status;
	@Schema(name = "code", example = "500")
	private int code;
	@Schema(name = "message", example = "operation failed")
	private String message;
	private T data;
	
	public NotesApiResponse() {
	}
	
	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public int getCode() {
		return code;
	}

	public T getData() {
		return data;
	}



	public void setData(T data) {
		this.data = data;
	}



	public void setCode(int code) {
		this.code = code;
	}

	public String getMessage() {
		return message;
	}


	public void setMessage(String message) {
		this.message = message;
	}

	@Override
	public String toString() {
		return "NotesApiResponse [status=" + status + ", code=" + code + ", message=" + message + ", data=" + data
				+ "]";
	}


	

}
