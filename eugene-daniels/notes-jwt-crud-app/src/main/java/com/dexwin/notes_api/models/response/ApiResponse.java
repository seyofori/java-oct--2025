package com.dexwin.notes_api.models.response;

import lombok.*;

import java.util.List;

@Data
@Builder
public class ApiResponse<T> {
    private int statusCode;
    private String statusMessage;
    private T data;
    private List<ErrorDetails> errors;
    private String timestamp;

}
