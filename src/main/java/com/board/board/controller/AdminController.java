package com.board.board.controller;

import com.board.board.entity.Board;
import com.board.board.entity.User;
import com.board.board.service.BoardService;
import com.board.board.service.UserBoardService;
import com.board.board.service.UserService;
import com.board.board.service.SaupjangService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
//import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//import javax.servlet.http.HttpSession;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final UserBoardService userBoardService;
    private final SaupjangService saupjangService;
    private final BoardService boardService;

    /* 
    // Role 추출 헬퍼 메서드
    private String extractRole(Authentication auth) {
        return auth.getAuthorities().stream()
                .filter(a -> a.getAuthority().startsWith("ROLE_"))
                .findFirst()
                .map(a -> a.getAuthority())
                .orElse("ROLE_USER");
    }
    */

    /* -----------------------------------------
     *  관리자 홈
     * ----------------------------------------- */
    @GetMapping("/home")
    public String adminHome(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model
    ) {
        Page<Board> boardsPage = boardService.findBoardsForAdminHome(
                q, PageRequest.of(page, size)
        );

        model.addAttribute("boardsPage", boardsPage);
        model.addAttribute("q", q);
        model.addAttribute("size", size);

        return "admin/home";
    }

    /* -----------------------------------------
     *  사용자 목록 (검색 + 페이징 + 페이지 윈도우)
     *  URL: /admin/users
     * ----------------------------------------- */
    @GetMapping("/users")
    public String userList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String keyword,
            Model model
    ) {
        // 기존 getUsers()는 그대로 두고, 검색용 searchUsers()만 활용
        Page<User> users = userService.searchUsers(keyword, page, 25);

        model.addAttribute("users", users.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", users.getTotalPages());
        model.addAttribute("totalCount", users.getTotalElements());
        model.addAttribute("keyword", keyword);

        // 페이징 번호 윈도우(startPage~endPage) 계산 (thymeleaf에서 사용)
        int totalPages = users.getTotalPages();
        int windowSize = 7; 

        int startPage = Math.max(0, page - windowSize / 2);
        int endPage = Math.min(totalPages - 1, startPage + windowSize - 1);

        // endPage가 먼저 닿았을 때 startPage 보정
        startPage = Math.max(0, endPage - windowSize + 1);

        model.addAttribute("startPage", startPage);
        model.addAttribute("endPage", endPage);

        return "admin/user_list";
    }

    /* -----------------------------------------
     *  사용자 상세 정보
     * ----------------------------------------- */
    @GetMapping("/user/{userId}")
    public String userDetail(@PathVariable String userId, Model model) {

        User user = userService.getUser(userId);

        model.addAttribute("user", user);
        model.addAttribute("saupjangList", saupjangService.findAll());
        model.addAttribute("boards", boardService.getAllBoards());
        model.addAttribute("userBoards", userBoardService.getUserBoards(userId));

        return "admin/user_detail";
    }

    /* -----------------------------------------
     *  사용자 기본정보 수정
     * ----------------------------------------- */
    @PostMapping("/user/update")
    public String updateUser(User user) {
        userService.updateUser(user);
        return "redirect:/admin/users";
    }

    /* -----------------------------------------
     *  사용자 삭제
     * ----------------------------------------- */
    @PostMapping("/user/delete/{userId}")
    public String deleteUser(@PathVariable String userId) {
        userService.deleteUser(userId);
        return "redirect:/admin/users";
    }

    /* -----------------------------------------
     *  사용자 게시판 권한 수정
     * ----------------------------------------- */
    @PostMapping("/user/boards/update")
    public String updateUserBoards(
            @RequestParam String userId,
            @RequestParam(required = false, name = "boardIds") List<Long> boardIds
    ) {
        if (boardIds == null) boardIds = List.of();

        userBoardService.saveUserBoards(userId, boardIds);

        return "redirect:/admin/user/" + userId;
    }
}