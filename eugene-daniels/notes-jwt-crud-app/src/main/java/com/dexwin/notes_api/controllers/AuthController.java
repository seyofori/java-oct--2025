package com.dexwin.notes_api.controllers;

import com.dexwin.notes_api.models.request.LoginRequest;
import com.dexwin.notes_api.models.request.SignUpRequest;
import com.dexwin.notes_api.models.response.ApiResponse;
import com.dexwin.notes_api.models.response.ErrorDetails;
import com.dexwin.notes_api.models.response.LoginResponse;
import com.dexwin.notes_api.models.response.RegisterResponse;
import com.dexwin.notes_api.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<RegisterResponse>> signup(@Valid @RequestBody SignUpRequest request) {
        try {
            RegisterResponse userResponse = userService.signUp(request.getFullName(), request.getEmail(), request.getPassword());
            ApiResponse<RegisterResponse> response = ApiResponse.<RegisterResponse>builder()
                    .statusCode(HttpStatus.CREATED.value())
                    .statusMessage("User registered successfully")
                    .data(userResponse)
                    .timestamp(LocalDateTime.now().toString())
                    .build();
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            ApiResponse<RegisterResponse> response = ApiResponse.<RegisterResponse>builder()
                    .statusCode(HttpStatus.BAD_REQUEST.value())
                    .statusMessage(e.getMessage())
                    .errors(List.of(new ErrorDetails("email", e.getMessage())))
                    .timestamp(LocalDateTime.now().toString())
                    .build();
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse loginResponse = userService.login(request);
            ApiResponse<LoginResponse> response = ApiResponse.<LoginResponse>builder()
                    .statusCode(HttpStatus.OK.value())
                    .statusMessage("Login successful")
                    .data(loginResponse)
                    .timestamp(LocalDateTime.now().toString())
                    .build();
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            ApiResponse<LoginResponse> response = ApiResponse.<LoginResponse>builder()
                    .statusCode(HttpStatus.BAD_REQUEST.value())
                    .statusMessage(e.getMessage())
                    .errors(List.of(new ErrorDetails("credentials", e.getMessage())))
                    .timestamp(LocalDateTime.now().toString())
                    .build();
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }
}
