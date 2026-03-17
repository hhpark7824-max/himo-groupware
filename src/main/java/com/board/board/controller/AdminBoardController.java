package com.board.board.controller;

import com.board.board.entity.Board;
import com.board.board.service.BoardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminBoardController {

    private final BoardService boardService;

    // 게시판 목록 (검색 + 페이징)
    @GetMapping("/boards")
    public String boards(@RequestParam(required = false) String q,
                         @RequestParam(required = false, defaultValue = "ALL") String useYn,
                         @RequestParam(required = false, defaultValue = "0") int page,
                         @RequestParam(required = false, defaultValue = "10") int size,
                         Model model) {

        PageRequest pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "boardId")
        );

        Page<Board> boardsPage = boardService.getBoardsAdmin(q, useYn, pageable);

        model.addAttribute("boardsPage", boardsPage);
        model.addAttribute("boards", boardsPage.getContent()); // 기존 th:each 유지
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("useYn", useYn);
        model.addAttribute("size", size);

        return "admin/board_list";
    }

    // 게시판 생성 화면
    @GetMapping("/board/create")
    public String createForm(Model model) {
        model.addAttribute("board", new Board());
        return "admin/board_create";
    }

    // 게시판 생성 처리
    @PostMapping("/board/create")
    public String createBoard(@ModelAttribute Board board) {
        boardService.saveBoard(board);
        return "redirect:/admin/boards";
    }

    // 게시판 수정 화면
    @GetMapping("/board/edit/{id}")
    public String editForm(@PathVariable("id") Long boardId, Model model) {
        Board board = boardService.getBoard(boardId);
        if (board == null) {
            return "redirect:/admin/boards";
        }
        model.addAttribute("board", board);
        return "admin/boardEdit";
    }

    // 게시판 수정 처리
    @PostMapping("/board/edit/{id}")
    public String updateBoard(@PathVariable("id") Long boardId,
                              @ModelAttribute Board board) {
        board.setBoardId(boardId);
        boardService.saveBoard(board);
        return "redirect:/admin/boards";
    }

    // 게시판 삭제
    @PostMapping("/board/delete/{id}")
    public String delete(@PathVariable("id") Long boardId) {
        boardService.deleteBoard(boardId);
        return "redirect:/admin/boards";
    }
}