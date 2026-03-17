package com.board.board.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final LoginSuccessHandler loginSuccessHandler;
    private final CustomUserDetailsService userDetailsService; // 다시 추가

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            // 1. 세션 설정
            .sessionManagement()
                .sessionFixation().migrateSession()
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
                .expiredUrl("/user/login?expired")
                .and()
            .and()

            // 2. 권한 설정
            .authorizeRequests()
            // 기존 /board/user/login -> /user/login으로 변경
            .antMatchers("/user/signup", "/user/login", "/user/loginProc", "/css/**", "/js/**", "/images/**").permitAll() 
            .antMatchers("/admin/**").hasRole("ADMIN")
            //세션 연장 API는 로그인한 유저라면 누구나 접근 가능해야 함 
            .antMatchers("/user/api/session/**").authenticated()
            // /board/** 대신 모든 요청에 대해 인증 필요 설정
            .anyRequest().authenticated()

            .and()
            // 3. 로그인 설정
            .formLogin()
                .loginPage("/user/login")
                .loginProcessingUrl("/user/loginProc")
                .successHandler(loginSuccessHandler)
                .failureUrl("/user/login?error=true")
                .permitAll()

            .and()
            // 4. 로그아웃 설정
            .logout()
                .logoutUrl("/user/logout")
                .logoutSuccessUrl("/user/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
            
            .and()
            // 5. UserDetailsService 연결
            .userDetailsService(userDetailsService);

        return http.build();
    }
} // 이 중괄호가 꼭 있어야 합니다.