package com.dexwin.notes_api.models.request;

import lombok.Data;

@Data
public class AuthRequest {
    private String fullName;
    private String email;
    private String password;
}
