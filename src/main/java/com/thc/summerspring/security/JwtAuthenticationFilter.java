package com.thc.summerspring.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thc.summerspring.dto.UserDto;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


import java.io.IOException;

/**
 * 로그인 요청을 처리하고, 인증 성공 시 JWT 토큰을 발급하는 필터.
 * "/api/user/login" 으로 들어오는 POST 요청에 대해 실행됩니다.
 */
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private final AuthenticationManager authenticationManager;
    private final ObjectMapper objectMapper;
    private final AuthService authService;
    private final ExternalProperties externalProperties;

    /**
     * 로그인하려는 사용자의 자격(아이디, 비밀번호)을 확인하여 Authentication 객체를 생성합니다.
     */
    @Transactional
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {
        try {
            // 1. 요청 바디에서 사용자 아이디와 비밀번호를 추출합니다.
            UserDto.LoginReqDto userLoginDto = objectMapper.readValue(request.getInputStream(), UserDto.LoginReqDto.class);

            // 2. 추출한 정보로 Spring Security의 AuthenticationToken을 만듭니다.
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userLoginDto.getUsername(), userLoginDto.getPassword());

            // 3. AuthenticationManager를 통해 인증을 시도합니다.
            //    이때 PrincipalDetailsService의 loadUserByUsername이 호출됩니다.
            return authenticationManager.authenticate(authenticationToken);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 인증 성공 시 호출되는 메서드.
     * Access Token과 Refresh Token을 발급하여 응답 헤더에 담습니다.
     */
    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Authentication authResult) throws IOException, ServletException {
        PrincipalDetails principalDetails = (PrincipalDetails) authResult.getPrincipal();

        // Refresh Token 생성 및 DB 저장
        String refreshToken = authService.createRefreshToken(principalDetails.getUser().getId());

        // Access Token 발급
        String accessToken = authService.issueAccessToken(refreshToken);

        // 응답 헤더에 Access Token과 Refresh Token을 담습니다.
        response.addHeader(externalProperties.getAccessKey(), externalProperties.getTokenPrefix() + accessToken);
        response.addHeader(externalProperties.getRefreshKey(), externalProperties.getTokenPrefix() + refreshToken);

        System.out.println("로그인 성공: JWT 토큰 발급 완료");
    }
}
