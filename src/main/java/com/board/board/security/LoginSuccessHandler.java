package com.board.board.security;

import com.board.board.dto.AuthorityResultDto;
import com.board.board.dto.OrderSignResultDto;
import com.board.board.entity.User;
import com.board.board.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;

import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

import com.board.board.mapper.AuthorityResultMapper;

import java.util.List;
/*
@Component
@RequiredArgsConstructor
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        String userId = authentication.getName();
        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            response.sendRedirect("/user/login?error");
            return;
        }

        // 새로 추가된 중요한 로직: SecurityContext에 새로운 CustomUserDetails 객체 재설정
        // 이렇게 하면 Context가 최신 정보(ROLE_USER)로 덮어씌워지고 principal.username이 올바르게 설정됩니다.
        CustomUserDetails newPrincipal = new CustomUserDetails(user);
        Authentication newAuth = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                newPrincipal,
                authentication.getCredentials(),
                newPrincipal.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(newAuth);

        // 로그인 성공 : 세션 서장 (기존 세션 변수 저장 로직은 유지)
        request.getSession().setAttribute( "userId", user.getUserId());
        request.getSession().setAttribute("role", user.getRole());
        request.getSession().setAttribute("saupjang", user.getSaupjang());

        String role = user.getRole();

        if ("ROLE_ADMIN".equals(role)) {
            response.sendRedirect("/admin/home");
            return;
        }

        String saupjang = user.getSaupjang();
        response.sendRedirect("/board/list?saupjang=" + saupjang);
    }
}

*/
//import com.board.board.mapper.OrderSignMapper;

@Component
@RequiredArgsConstructor
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final AuthorityResultMapper authorityResultMapper;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        String userId = authentication.getName();

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            response.sendRedirect("/user/login?error");
            return;
        }

        // [세션 타임아웃 설정 추가]
        // ROLE_ADMIN 권한을 가진 사용자에게 무한 세션 부여
        if ("ROLE_ADMIN".equals(user.getRole())) {
            request.getSession().setMaxInactiveInterval(-1); // -1은 무제한
            System.out.println("관리자[" + userId + "] 로그인: 세션 타임아웃 무제한 설정");
        } else {
            // 일반 사용자는 30분(1800초) 또는 원하는 시간으로 명시적 설정 가능
            request.getSession().setMaxInactiveInterval(1800);
        }
        
        request.getSession().setAttribute("userId", user.getUserId());
        request.getSession().setAttribute("role", user.getRole());
        request.getSession().setAttribute("saupjang", user.getSaupjang());
        request.getSession().setAttribute("kname", user.getKname());

        String userLevel = authorityResultMapper.selectUserLevel(user.getUserId());
        request.getSession().setAttribute("userLevel", userLevel == null ? "" : userLevel);

        String saupjang = user.getSaupjang();
        request.getSession().setAttribute("saupjang", saupjang);

        String saupjangName = "";
        if (saupjang != null && !saupjang.trim().isEmpty()) {
            saupjangName = authorityResultMapper.selectSaupjangName(saupjang.trim());
        }
        request.getSession().setAttribute("saupjangName", saupjangName);


        // 권한에 따라 이동
        if ("ROLE_ADMIN".equals(user.getRole())) {
            response.sendRedirect("/admin/home");
        } else {
            response.sendRedirect("/board/list?saupjang=" + user.getSaupjang());
        }
    }
}
