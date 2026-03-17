package com.board.board.service;

import com.board.board.entity.User;
import com.board.board.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repo;
    private final BCryptPasswordEncoder encoder;

    public void signup(User user) {

        if (repo.existsByUserId(user.getUserId())) {
            throw new IllegalStateException("이미 사용 중인 아이디입니다.");
        }

        user.setPassword(encoder.encode(user.getPassword()));
        user.setRole("ROLE_USER");
        repo.save(user);
    }

    public User login(String userId, String password) {

        User user = repo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        if (!encoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 틀렸습니다.");
        }

        return user;
    }

    public List<User> getAllUsers() {
        List<User> list = repo.findAll();
        System.out.println("조회된 사용자 수 = " + list.size());
        return list;
    }

    public User getUser(String userId) {
        return repo.findById(userId).orElse(null);
    }

    public void updateUser(User user) {
        User old = repo.findById(user.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("사용자 없음"));

        old.setRole(user.getRole());
        old.setSaupjang(user.getSaupjang());

        repo.save(old);
    }

    public void updateProfile(String userId,
                              String kname,
                              String saupjang,
                              String password) {
        User user = repo.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자 없음"));

        user.setKname(kname);
        user.setSaupjang(saupjang);

        if (password != null && !password.isBlank()) {
            user.setPassword(encoder.encode(password));
        }

        repo.save(user);
    }

    public void deleteUser(String userId) {
        repo.deleteById(userId);
    }

    public Page<User> getUsers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return repo.findAll(pageable);
    }

    public List<User> getUserList() {
        return repo.findAll();
    }

    public Page<User> searchUsers(String keyword, int page, int size) {

        int safePage = Math.max(page, 0);

        Pageable pageable = PageRequest.of(
                safePage,
                size,
                Sort.by(Sort.Direction.ASC, "userId") // 페이징 안정화
        );

        String kw = (keyword == null || keyword.trim().isEmpty()) ? null : keyword.trim();

        return repo.searchUsers(kw, pageable);
    }
}