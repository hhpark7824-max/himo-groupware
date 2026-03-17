package com.board.board.controller;

import com.board.board.entity.Board;
import com.board.board.entity.User;
import com.board.board.service.SaupjangService;
import com.board.board.service.UserService;
//import com.board.board.service.UserBoardService;
import com.board.board.service.BoardService; 

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final SaupjangService saupjangService;
    //private final UserBoardService userBoardService;
    private final BoardService boardService; 

    /* =========================
       회원가입
     ========================= */

    @GetMapping("/signup")
    public String signup(Model model) {
        model.addAttribute("saupjangList", saupjangService.findAll());
        return "user/signup";
    }

    @PostMapping("/signup")
    public String signupProc(User user) {
        userService.signup(user);
        return "redirect:/user/login";
    }

    /* =========================
       로그인
     ========================= */

    @GetMapping("/login")
    public String login() {
        return "user/login";
    }

    @PostMapping("/login")
    public String loginProcess(
            @RequestParam String userId,
            @RequestParam String password,
            HttpSession session
    ) {

        User user = userService.login(userId, password);

        // 세션 저장
        session.setAttribute("userId", user.getUserId());
        session.setAttribute("role", user.getRole());

        // 메뉴용 게시판 목록 (BoardService가 책임)
        List<Board> boards =
                boardService.getBoardsForUser(user.getUserId(), user.getRole());

        session.setAttribute("menuBoards", boards);

        return "redirect:/home";
    }

    /* =========================
       관리자 테스트
     ========================= */

    @GetMapping("/test")
    @ResponseBody
    public String test() {
        System.out.println("ADMIN TEST 실행됨!");
        return "ADMIN OK";
    }


    // UserController.java 내부에 추가
    @GetMapping("/api/session/refresh")
    @ResponseBody
    public String refreshSession() {
        // 아무 로직이 없어도 이 메서드가 호출되는 순간 서버 세션 타임아웃은 리셋됩니다.
        return "OK";
    }
    
}
