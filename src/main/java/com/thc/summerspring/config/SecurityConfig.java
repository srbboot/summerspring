package com.thc.summerspring.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thc.summerspring.repository.UserRepository;
import com.thc.summerspring.security.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.filter.CorsFilter;

@EnableWebSecurity
@EnableMethodSecurity
@Configuration
public class SecurityConfig {

    private final UserRepository userRepository;
    private final CorsFilterConfiguration corsFilterConfiguration;
    private final ObjectMapper objectMapper;
    private final AuthService authService;
    private final ExternalProperties externalProperties;

    public SecurityConfig(UserRepository userRepository, CorsFilterConfiguration corsFilterConfiguration, ObjectMapper objectMapper, AuthService authService, ExternalProperties externalProperties) {
        this.userRepository = userRepository;
        this.corsFilterConfiguration = corsFilterConfiguration;
        this.objectMapper = objectMapper;
        this.authService = authService;
        this.externalProperties = externalProperties;
    }

    // 비밀번호 암호화를 위한 BCryptPasswordEncoder 빈 등록
    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     *  Spring Security 권한 설정.
     */
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // CSRF 보호 비활성화 (JWT 사용 시 필요)
                .sessionManagement(management -> management.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // 세션 사용 안함
                .formLogin(AbstractHttpConfigurer::disable) // form 기반 로그인 비활성화
                .httpBasic(AbstractHttpConfigurer::disable) // HTTP Basic 인증 비활성화
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/user/login", "/api/user/signup", "/api/auth").permitAll() // 로그인, 회원가입, 토큰 갱신 경로는 모두 허용
                        // .anyRequest().authenticated() // 그 외 모든 요청은 인증 필요
                        .anyRequest().permitAll()
                )
                .addFilter(corsFilterConfiguration.corsFilter()) // CORS 필터 추가
                .apply(new CustomDsl()); // 커스텀 DSL 적용))
        return http.build();
    }

    // 커스텀 필터를 필터 체인에 추가하는 클래스
    public class CustomDsl extends AbstractHttpConfigurer<CustomDsl, HttpSecurity> {

        /**
         *  Jwt Token Authentication을 위한 filter 설정.
         *
         *  jwtAuthenticationFilter: 인증을 위한 필터("/api/login")
         *  JwtAuthorizationFilter: 인가를 위한 필터
         *  FilterExceptionHandlerFilter: TokenExpiredException 핸들링을 위한 필터
         */
        @Override
        public void configure(HttpSecurity http) throws Exception {
            AuthenticationManager authenticationManager = http.getSharedObject(AuthenticationManager.class);

            // 1. 로그인 요청을 처리하는 필터
            JwtAuthenticationFilter jwtAuthenticationFilter = new JwtAuthenticationFilter(authenticationManager, objectMapper, authService, externalProperties);
            jwtAuthenticationFilter.setFilterProcessesUrl("/api/user/login");

            // 2. 토큰 만료 예외를 처리하는 필터 (가장 먼저 실행)
            FilterExceptionHandlerFilter filterExceptionHandlerFilter = new FilterExceptionHandlerFilter();

            // 3. 토큰 인가를 처리하는 필터
            JwtAuthorizationFilter jwtAuthorizationFilter = new JwtAuthorizationFilter(authenticationManager, userRepository, authService, externalProperties);

            http.addFilter(corsFilterConfiguration.corsFilter())
                    .addFilter(jwtAuthenticationFilter)
                    .addFilter(jwtAuthorizationFilter)
                    .addFilterBefore(filterExceptionHandlerFilter, BasicAuthenticationFilter.class);
        }

    }

}
