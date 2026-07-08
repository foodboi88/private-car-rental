package com.carrental.auth.controller;

import com.carrental.auth.dto.*;
import com.carrental.auth.service.AuthService;
import com.carrental.common.dto.ApiResponse;
import com.carrental.common.exception.TenantAccessDeniedException;
import com.carrental.security.TokenService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final TokenService tokenService;

    public AuthController(AuthService authService, TokenService tokenService) {
        this.authService = authService;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response) {
        
        LoginResponse loginResponse = authService.login(request);

        if (loginResponse.getRefreshToken() != null) {
            setRefreshTokenCookie(response, loginResponse.getRefreshToken());
        }

        return ResponseEntity.ok(ApiResponse.success(loginResponse, "Login successful"));
    }

    @PostMapping("/select-tenant")
    public ResponseEntity<ApiResponse<LoginResponse>> selectTenant(
            @Valid @RequestBody SelectTenantRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse) {
        
        String refreshToken = getRefreshTokenFromCookie(servletRequest);
        if (refreshToken == null) {
            throw new TenantAccessDeniedException("Session expired. Please log in again.");
        }

        UUID userId = tokenService.getUserIdFromRefreshToken(refreshToken);
        if (userId == null) {
            throw new TenantAccessDeniedException("Session expired. Please log in again.");
        }

        // Invalidate old token session to prevent reuse/leakage
        tokenService.invalidateRefreshToken(refreshToken);

        LoginResponse loginResponse = authService.selectTenant(request, userId);

        if (loginResponse.getRefreshToken() != null) {
            setRefreshTokenCookie(servletResponse, loginResponse.getRefreshToken());
        }

        return ResponseEntity.ok(ApiResponse.success(loginResponse, "Tenant selected successfully"));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse) {
        
        String refreshToken = getRefreshTokenFromCookie(servletRequest);
        if (refreshToken != null) {
            tokenService.invalidateRefreshToken(refreshToken);
        }

        // Clear Cookie
        ResponseCookie cookie = ResponseCookie.from("refresh_token", "")
                .httpOnly(true)
                .secure(true)
                .path("/api/auth")
                .maxAge(0)
                .sameSite("Lax")
                .build();
        servletResponse.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok(ApiResponse.success(null, "Logged out successfully"));
    }

    private void setRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
        ResponseCookie cookie = ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(true)
                .path("/api/auth")
                .maxAge(7 * 24 * 3600) // 7 days
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private String getRefreshTokenFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("refresh_token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}
