package com.board.board.controller;

import com.board.board.entity.BoardComment;
import com.board.board.entity.BoardPost;
import com.board.board.service.BoardCommentService;
import com.board.board.service.BoardFileService;
import com.board.board.service.BoardPostService;
import com.board.board.service.BoardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpSession;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;





@Controller
@RequestMapping("/board")
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;
    private final BoardPostService postService;
    private final BoardCommentService commentService;
    private final BoardFileService fileService;

    private final BCryptPasswordEncoder passwordEncoder;


    /* 
        원래는 있어야 하나
        @RequiredArgsContructor 로 인해서 필요없음.

        
        public BoardController(
            BoardService boardService,
            BoardPostService postService,
            BoardCommentService commentService,
            BoardFileService fileService,
            BCryptPasswordEncoder passwordEncoder
        ) {
            this.boardService = boardService;
            this.postService = postService;
            this.commentService = commentService;
            this.fileService = fileService;
            this.passwordEncoder = passwordEncoder;
        }
    */
    /* =========================
       공통 유틸
     ========================= */

    private String extractRole(Authentication auth) {
        //auth.getAuthorities() : 권한 목록
        //.stream() : 하나씩 거내서 처리하겠다는 뜻
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority())); //a : 권한 하나, -> : 이렇게 할께, 권한 중에 ROLE_AMIN 이 하나라도 있으면 true
        if (isAdmin) return "ROLE_ADMIN";

        /*
            ROLE_ADMIN 이 아니면 ROLE_ 시작하는 권한들 중에 첫번 째 거를 반환하고 
            ROLE_ 시작하는 게 없으면 기본적으로 ROLE_USER 를 반환함
            현재로서는 권한의 우선 순위를 정하지 않음. 
        */
        return auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .filter(r -> r != null && r.startsWith("ROLE_"))
                .findFirst()
                .orElse("ROLE_USER");
    }

    /*
        권한의 우선 순위를 두고 싶으면 아래와 같이
        
        private static final List<String> ROLE_PRIORITY = List.of(
                "ROLE_ADMIN",
                "ROLE_MANAGER",
                "ROLE_STAFF",
                "ROLE_USER"
        );

        private String extractRole(Authentication auth) {

            // 사용자가 가진 권한들을 문자열 Set으로 모아둠 
            Set<String> roles = auth.getAuthorities().stream()
                    .map(a -> a.getAuthority())
                    .filter(r -> r != null && r.startsWith("ROLE_"))
                    .collect(java.util.stream.Collectors.toSet());

            // 우선순위대로 하나씩 존재하는지 확인
            for (String r : ROLE_PRIORITY) {
                if (roles.contains(r)) {
                    return r;
                }
            }

            // 아무 ROLE_도 없으면 기본
            return "ROLE_USER";
        }

    
    */

    private boolean hasAdminRole(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    private String returnDenied(Model model, String message) {
        model.addAttribute("errorCode", 403);
        model.addAttribute("errorMessage", message);
        return "error/denied_message";
    }

    /* =================================================
       게시판 목록 : 사용자가 볼 수 있는 게시판 목록을 보여줌 
     ===================================================*/
    @GetMapping("/list")
    public String boardList(Model model, Authentication auth) {
        model.addAttribute(
                "boards",
                boardService.getBoardsForUser(
                        auth.getName(),
                        extractRole(auth)
                )
        );
        return "board/board_list";
    }

    /* =========================
       게시글 목록 + 검색
     ========================= */
   @GetMapping("/{boardId}")
    public String postList(@PathVariable Long boardId,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "all") String type,
                        @RequestParam(required = false) String keyword,
                        Model model,
                        Authentication auth) {

        String userId = auth.getName();
        String role = extractRole(auth);

        if (!boardService.canRead(userId, boardId, role)) {
            return returnDenied(model, "해당 게시판에 접근할 수 없습니다.");
        }

        Page<BoardPost> posts = postService.getPosts(boardId, page, type, keyword);

        Map<Long, Long> fileCountMap = new HashMap<>();
        for (BoardPost p : posts.getContent()) {
            fileCountMap.put(
                    p.getPostId(),
                    fileService.getFileCount(p.getPostId())
            );
        }

        boolean canWrite = boardService.canWrite(userId, boardId, role);

        model.addAttribute("posts", posts.getContent());
        model.addAttribute("fileCountMap", fileCountMap);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", posts.getTotalPages());
        model.addAttribute("board", boardService.getBoard(boardId));
        model.addAttribute("canWrite", canWrite);
        model.addAttribute("type", type);
        model.addAttribute("keyword", keyword);

        // =========================
        // 다운로드 breadcrumb용
        // 다운로드 게시판일 때만 세팅
        // =========================
        if (boardId == 61L || boardId == 62L || boardId == 63L || boardId == 64L) {
            model.addAttribute("rootUrl", "/downloader");
            model.addAttribute("rootName", "다운로드");
            model.addAttribute("parentUrl", "/downloader/program");
            model.addAttribute("parentName", "프로그램");

        } else if (boardId == 65L || boardId == 66L || boardId == 67L || boardId == 68L || boardId == 69L) {
            model.addAttribute("rootUrl", "/downloader");
            model.addAttribute("rootName", "다운로드");
            model.addAttribute("parentUrl", "/downloader/manual");
            model.addAttribute("parentName", "매뉴얼");

        } else if (boardId == 70L || boardId == 71L || boardId == 72L) {
            model.addAttribute("rootUrl", "/downloader");
            model.addAttribute("rootName", "다운로드");
            model.addAttribute("parentUrl", "/downloader/document");
            model.addAttribute("parentName", "문서");

        } else if (boardId == 73L) {
            model.addAttribute("rootUrl", "/downloader");
            model.addAttribute("rootName", "다운로드");
            model.addAttribute("parentUrl", "/downloader/edu");
            model.addAttribute("parentName", "교육실");

        } else if (boardId == 74L) {
            model.addAttribute("rootUrl", "/downloader");
            model.addAttribute("rootName", "다운로드");
            model.addAttribute("parentUrl", "/downloader/video");
            model.addAttribute("parentName", "영상자료");

        } else if (boardId == 75L || boardId == 76L) {
            model.addAttribute("rootUrl", "/downloader");
            model.addAttribute("rootName", "다운로드");
            model.addAttribute("parentUrl", "/downloader/venture");
            model.addAttribute("parentName", "사내벤처");
        }

        return "board/post_list";
    }

    /* =========================
       게시글 상세
     ========================= */

    @GetMapping("/post/{postId}")
    public String postDetail(@PathVariable Long postId,
                             Model model,//Controller 에서 Tymeleaf 로 데이터를 전달하는 상자
                             Authentication auth, //Spring Security 가 주는 로그인 정보
                            HttpSession session) { //서버 세션, 비밀글 인증 여부 저장/조회 용

        BoardPost post = postService.getPost(postId);

        String userId = auth.getName();
        String role = extractRole(auth);

        if (!boardService.canRead(userId, post.getBoardId(), role)) {
            return returnDenied(model, "게시글 조회 권한이 없습니다.");
        }

        boolean isAdmin = hasAdminRole(auth);
        boolean isOwner = userId.equals(post.getWriterId());

        //  비밀글 접근 제어
        if (post.isSecret() && !isAdmin && !isOwner) {
            Boolean authed =
                (Boolean) session.getAttribute("POST_AUTH_" + postId);
            
            if (authed == null || !authed) {
                model.addAttribute("postId", postId);
                return "board/post_password";
            }
        }

        model.addAttribute("post", post);
        model.addAttribute("comments", commentService.getComments(postId));
        model.addAttribute("files", fileService.getFiles(postId));
        model.addAttribute("loginUserId", userId);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("canWrite",
                boardService.canWrite(userId, post.getBoardId(), role));
        model.addAttribute("canEdit", isAdmin || isOwner);
        model.addAttribute("canRead", true);

        return "board/post_detail";
    }

    /* ==========================================================
       글쓰기 화면
       URL 에서 boardId를 받고
       화면에 데이터(Model)를 담고
       로그인 사용자(Authentication)를 받아서
       HTML 화면 이름(String)을 반환한다
       
       Handler Method Arguments Resolver
       :    컨트롤러 메서드의 파라미터는 타입과 어노테이션을 보고 
            스프링이 자동으로 채워준다
            파라미터 순서는 규칙이 아님            
     ============================================================== */
    @GetMapping("/{boardId}/write")
    public String writeForm(@PathVariable Long boardId,
                            Model model,
                            Authentication auth) {

        String userId = auth.getName();
        String role = extractRole(auth);

        if (!boardService.canWrite(userId, boardId, role)) {
            return returnDenied(model, "글쓰기 권한이 없습니다.");
        }

        model.addAttribute("boardId", boardId);
        return "board/post_write";
    }

    /* ===========================================================
       글 저장
       
       글쓰기 폼에서 넘어온 데이터를 받아서 
       권한을 확인하고 
       게시글을 저장한 뒤
       다시 게시글 목록으로 돌려보냄
     ============================================================= */
    @PostMapping("/write")
    public String writePost(BoardPost post,
                            @RequestParam(required = false) String secretPw,
                            @RequestParam(required = false) List<MultipartFile> files,
                            Authentication auth,
                            HttpSession session,
                            Model model) throws Exception {

        String userId = auth.getName();
        String role = extractRole(auth);
        boolean isAdmin = hasAdminRole(auth);

        if (!boardService.canWrite(userId, post.getBoardId(), role)) {
            return returnDenied(model, "글쓰기 권한이 없습니다.");
        }

        if (post.isSecret()) {
            if (!org.springframework.util.StringUtils.hasText(secretPw)) {
                throw new IllegalArgumentException("비밀글은 비밀번호가 필요합니다.");
            }
            post.setSecretPw(passwordEncoder.encode(secretPw));
        }

        String kname = (String) session.getAttribute("kname");
        if (kname == null) kname = userId;

        post.setWriterId(userId);
        post.setWriter(kname);
        post.setWriteDt(new Date());
        post.setCreatedAt(new Date());
        post.setUpdatedAt(new Date());

        BoardPost saved = postService.save(post);

        
        if (files != null && !files.isEmpty()) {
            fileService.uploadFiles(saved.getPostId(), files, isAdmin);
        }

        return "redirect:/board/" + post.getBoardId();
    }


    /* ==========================================================================
       댓글
       
        1. BoardComment comment
            HTML form 데이터가 자동으로 BoardComment 객체에 바인딩 됨 
            <input type="hidden" name="postId" th:value="${post.postId}">
            spring 이 내부적으로 자동으로 바인딩
                comment.setPostId
                comment.setconent

            좀 도 직관적으로 아래와 같이 Method 를 구현해도 됨
            public String writeComment( @RequestParam Long postId, 
                                        @RequestParam String content,
                                        Authentication auth,
                                        HttpSession session) {
                BoardComment comment = new boardComment
            
     ============================================================================= */
    @PostMapping("/comment/write")
    public String writeComment(BoardComment comment, 
                               Authentication auth,
                               HttpSession session) {

        String userId = auth.getName();
        String kname = (String) session.getAttribute("kname");
        if (kname == null) kname = userId;

        comment.setWriterId(userId);
        comment.setWriter(kname);
        comment.setWriteDt(new Date());

        commentService.save(comment);
        return "redirect:/board/post/" + comment.getPostId();
    }


    @PostMapping("/comment/delete/{commentId}")
    public String deleteComment(@PathVariable Long commentId,
                                @RequestParam Long postId,
                                Authentication auth) {

        BoardComment comment = commentService.getComment(commentId);

        if (!hasAdminRole(auth) &&
            !auth.getName().equals(comment.getWriterId())) {
            throw new RuntimeException("댓글 삭제 권한 없음");
        }

        commentService.delete(commentId);
        return "redirect:/board/post/" + postId;
    }


    @PostMapping("/post/{postId}/check")
    public String checkSecretPw(@PathVariable Long postId,
                                @RequestParam String password,
                                HttpSession session,
                                Model model) {

        BoardPost post = postService.getPost(postId);

        if (!passwordEncoder.matches(password, post.getSecretPw())) {
            model.addAttribute("error", "비밀번호가 일치하지 않습니다.");
            model.addAttribute("postId", postId);
            return "board/post_password";
        }

        //  게시글 인증 성공 → 세션 저장
        session.setAttribute("POST_AUTH_" + postId, true);
        return "redirect:/board/post/" + postId;
    }

    /* =========================
        게시글 수정 화면
    ========================= */
    @GetMapping("/post/edit/{postId}")
    public String editPostForm(@PathVariable Long postId,
                            Model model,
                            Authentication auth,
                            HttpSession session) {

        // 1. 게시글 조회
        BoardPost post = postService.getPost(postId);

        String userId = auth.getName();
        boolean isAdmin = hasAdminRole(auth);
        boolean isOwner = userId.equals(post.getWriterId());

        // 2. 수정 권한 체크
        if (!isAdmin && !isOwner) {
            return returnDenied(model, "게시글 수정 권한이 없습니다.");
        }

        // 3. 비밀글 접근 제어 (수정 화면도 동일 정책)
        if (post.isSecret() && !isAdmin && !isOwner) {
            Boolean authed =
                (Boolean) session.getAttribute("POST_AUTH_" + postId);

            if (authed == null || !authed) {
                model.addAttribute("postId", postId);
                return "board/post_password";
            }
        }

        // 4. 화면 데이터 전달
        model.addAttribute("post", post);
        model.addAttribute("files", fileService.getFiles(postId));

        return "board/post_edit";
    }

    @PostMapping("/post/update")
    public String updatePost(BoardPost form,
                            @RequestParam(required = false) String secretPw,
                            Authentication auth,
                            HttpSession session,
                            Model model) {

        // 1. 기존 게시글 조회
        BoardPost post = postService.getPost(form.getPostId());

        String userId = auth.getName();
        boolean isAdmin = hasAdminRole(auth);
        boolean isOwner = userId.equals(post.getWriterId());

        // 2. 수정 권한 체크 (관리자 or 작성자)
        if (!isAdmin && !isOwner) {
            return returnDenied(model, "게시글 수정 권한이 없습니다.");
        }

        // 3. 제목 / 내용 수정
        post.setTitle(form.getTitle());
        post.setContent(form.getContent());
        post.setUpdatedAt(new Date());

        // 4.  비밀글 처리
        post.setSecret(form.isSecret());

        if (form.isSecret()) {
            // 비밀글 유지 / 전환
            if (org.springframework.util.StringUtils.hasText(secretPw)) {
                post.setSecretPw(passwordEncoder.encode(secretPw));
            }
            // 비밀번호 미입력 시 --> 기존 비밀번호 유지
        } else {
            //  비밀글 해제
            post.setSecretPw(null);
            session.removeAttribute("POST_AUTH_" + post.getPostId());
        }

        // 5. 저장
        postService.save(post);

        return "redirect:/board/post/" + post.getPostId();
    }

    @GetMapping({"sms"})
    public String sms(Model model) {
        return "menu/sms";
    }

    @GetMapping({"crm"})
    public String crm(Model model) {
        return "menu/crm";
    }

    @GetMapping({"discard"})
    public String discard(Model model) {
        return "menu/discard";
    }

    @GetMapping({"accept"})
    public String accept(Model model) {
        return "menu/accept";
    }




}
