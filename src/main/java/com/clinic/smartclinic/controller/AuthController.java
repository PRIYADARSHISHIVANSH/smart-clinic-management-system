
package com.clinic.smartclinic.controller;

import com.clinic.smartclinic.service.AuthService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public record LoginRequest(
            @NotBlank(message = "Email or phone is required")
            String identifier,

            @NotBlank(message = "Password is required")
            String password
    ) {}

    @PostMapping("/patient/login")
    public ResponseEntity<Map<String, Object>> patientLogin(
            @Valid @RequestBody LoginRequest request) {
        return createResponse(authService.patientLogin(
                request.identifier(), request.password()));
    }

    @PostMapping("/doctor/login")
    public ResponseEntity<Map<String, Object>> doctorLogin(
            @Valid @RequestBody LoginRequest request) {
        return createResponse(authService.doctorLogin(
                request.identifier(), request.password()));
    }

    @PostMapping("/admin/login")
    public ResponseEntity<Map<String, Object>> adminLogin(
            @Valid @RequestBody LoginRequest request) {
        return createResponse(authService.adminLogin(
                request.identifier(), request.password()));
    }

    private ResponseEntity<Map<String, Object>> createResponse(
            Map<String, Object> response) {

        if (Boolean.TRUE.equals(response.get("success"))) {
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(response);
    }
}
