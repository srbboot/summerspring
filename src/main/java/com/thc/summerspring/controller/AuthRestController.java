package com.thc.summerspring.controller;

import com.thc.summerspring.exception.InvalidTokenException;
import com.thc.summerspring.security.AuthService;
import com.thc.summerspring.security.ExternalProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api/auth")
@RestController
public class AuthRestController {

    private final AuthService authService;
    private final ExternalProperties externalProperties;

    public AuthRestController(AuthService authService, ExternalProperties externalProperties) {
        this.authService = authService;
        this.externalProperties = externalProperties;
    }


    @PostMapping("")
    public ResponseEntity<Void> accessToken(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String jwtHeader = request.getHeader(externalProperties.getRefreshKey());

        if(jwtHeader == null || !jwtHeader.startsWith(externalProperties.getTokenPrefix())) {
            throw new InvalidTokenException("Invalid refresh token format or not found.");
        }

        String refreshToken = jwtHeader.substring(externalProperties.getTokenPrefix().length());

        String newAccessToken = authService.issueAccessToken(refreshToken);

        return ResponseEntity.ok().header(externalProperties.getAccessKey(), externalProperties.getTokenPrefix() + newAccessToken).build();
    }
}
