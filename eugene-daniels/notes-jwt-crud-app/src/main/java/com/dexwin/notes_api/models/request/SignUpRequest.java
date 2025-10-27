package com.dexwin.notes_api.models.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SignUpRequest {
    @NotBlank
    private String fullName;
    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;
}
