package com.board.board.controller;

import com.board.board.entity.User;
import com.board.board.service.SaupjangService;
import com.board.board.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserProfileController {

    private final UserService userService;
    private final SaupjangService saupjangService;

    /* =========================
       내 정보 수정 화면
     ========================= */
    @GetMapping("/profile")
    public String profileForm(Authentication auth, Model model) {

        String userId = auth.getName();

        User user = userService.getUser(userId);

        model.addAttribute("user", user);
        model.addAttribute("saupjangList", saupjangService.findAll());

        return "user/profile";
    }

    /* =========================
       내 정보 수정 처리
     ========================= */
    @PostMapping("/profile")
    public String updateProfile(@RequestParam String kname,
                                @RequestParam String saupjang,
                                @RequestParam(required = false) String password,
                                Authentication auth) {

        String userId = auth.getName();

        userService.updateProfile(userId, kname, saupjang, password);

        return "redirect:/user/profile?success";
    }
}
