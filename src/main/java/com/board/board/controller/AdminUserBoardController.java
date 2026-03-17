package com.board.board.controller;

import com.board.board.entity.Board;
import com.board.board.entity.User;
import com.board.board.entity.UserBoard;
import com.board.board.service.BoardService;
import com.board.board.service.UserBoardService;
import com.board.board.service.UserService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class AdminUserBoardController {

    private final UserService userService;
    private final BoardService boardService;
    private final UserBoardService userBoardService;

    /** =========================
     *  사용자 목록
     * ========================= */
    @GetMapping("/board-auth")
        public String userList(
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(required = false) String keyword,
                Model model
        ) {
        int size = 15;

        // keyword 정리 (빈값이면 null)
        String kw = (keyword == null || keyword.trim().isEmpty()) ? null : keyword.trim();

        // page 방어 (음수 방지)
        int safePage = Math.max(page, 0);

        Page<User> users = userService.searchUsers(kw, safePage, size);

        model.addAttribute("users", users.getContent());

        // Page가 확정한 값으로 넣어야 안전함
        model.addAttribute("currentPage", users.getNumber());
        model.addAttribute("totalPages", users.getTotalPages());
        model.addAttribute("totalCount", users.getTotalElements());

        model.addAttribute("keyword", kw);

        return "admin/user_board_auth_list";
        }

    /** =========================
     *  특정 사용자 권한 화면
     * ========================= */
    @GetMapping("/board-auth/{userId}")
    public String authForm(@PathVariable String userId, Model model) {

        User user = userService.getUser(userId);
        List<Board> boards = boardService.getAllBoards();
        List<UserBoard> authList = userBoardService.getUserBoards(userId);

        Set<Long> readBoardIds = authList.stream()
                .filter(ub -> "Y".equals(ub.getReadYn()))
                .map(UserBoard::getBoardId)
                .collect(Collectors.toSet());

        Set<Long> writeBoardIds = authList.stream()
                .filter(ub -> "Y".equals(ub.getWriteYn()))
                .map(UserBoard::getBoardId)
                .collect(Collectors.toSet());

        model.addAttribute("user", user);
        model.addAttribute("boards", boards);
        model.addAttribute("readBoardIds", readBoardIds);
        model.addAttribute("writeBoardIds", writeBoardIds);

        return "admin/user_board_auth_edit";
    }

    /** =========================
     *  권한 저장 (READ / WRITE 분리)
     * ========================= */
    @PostMapping("/board-auth/save")
    public String saveAuth(
            @RequestParam String userId,
            @RequestParam(required = false) List<Long> readBoardIds,
            @RequestParam(required = false) List<Long> writeBoardIds
    ) {

        // null 방어
        Set<Long> readSet = (readBoardIds == null)
                ? new HashSet<>()
                : new HashSet<>(readBoardIds);

        Set<Long> writeSet = (writeBoardIds == null)
                ? new HashSet<>()
                : new HashSet<>(writeBoardIds);

        /*
         * 핵심 규칙
         * WRITE 권한이 있으면 READ 권한은 자동 포함
         */
        writeSet.forEach(readSet::add);

        //  여기 메서드 이름이 Service와 반드시 일치해야 함
        userBoardService.saveUserBoardPermissions(
                userId,
                readSet,
                writeSet
        );

        return "redirect:/admin/user/board-auth";
    }
}
