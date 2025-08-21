package com.thc.summerspring.security;

import com.thc.summerspring.domain.User;
import com.thc.summerspring.exception.NoMatchingDataException;
import com.thc.summerspring.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import java.io.IOException;

/**
 * Access Token을 검증하고 유효한 경우 인가를 처리하는 필터.
 * 모든 요청에 대해 실행되며, 토큰이 유효하면 SecurityContextHolder에 인증 정보를 저장합니다.
 */
public class JwtAuthorizationFilter extends BasicAuthenticationFilter {

    private final UserRepository userRepository;
    private final AuthService authService;
    private final ExternalProperties externalProperties;

    public JwtAuthorizationFilter(AuthenticationManager authenticationManager, UserRepository userRepository, AuthService authService, ExternalProperties externalProperties) {
        super(authenticationManager);
        this.userRepository = userRepository;
        this.authService = authService;
        this.externalProperties = externalProperties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        String jwtHeader = request.getHeader(externalProperties.getAccessKey());

        // 1. 헤더에 Access Token이 없거나, 토큰 Prefix가 "Bearer "로 시작하지 않으면 다음 필터로 넘어갑니다.
        if (jwtHeader == null || !jwtHeader.startsWith(externalProperties.getTokenPrefix())) {
            chain.doFilter(request, response);
            return;
        }

        // 2. Access Token을 추출하고 유효성을 검증합니다.
        String accessToken = jwtHeader.substring(externalProperties.getTokenPrefix().length());
        Long userId = authService.verifyAccessToken(accessToken);

        // 3. 토큰에서 추출한 userId로 사용자 정보를 조회합니다.
        //    (EntityGraph를 사용하여 User의 권한 정보도 함께 로딩)
        User userEntity = userRepository.findEntityGraphRoleTypeById(userId)
                .orElseThrow(() -> new NoMatchingDataException("User not found with id: " + userId));

        PrincipalDetails principalDetails = new PrincipalDetails(userEntity);

        // 4. Spring Security가 인가를 처리할 수 있도록 Authentication 객체를 생성합니다.
        Authentication authentication = new UsernamePasswordAuthenticationToken(principalDetails, null, principalDetails.getAuthorities());

        // 5. SecurityContextHolder에 Authentication 객체를 저장합니다.
        //    이후 @AuthenticationPrincipal 어노테이션을 통해 사용자의 정보를 가져올 수 있습니다.
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 6. 다음 필터로 요청을 넘깁니다.
        chain.doFilter(request, response);
    }
}

