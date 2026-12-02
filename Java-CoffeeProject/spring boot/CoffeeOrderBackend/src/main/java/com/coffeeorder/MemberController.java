/*
 * 會員 API 控制器：
 * 接收會員註冊請求，將帳號與密碼雜湊存入資料庫。
 */
package com.coffeeorder;

import java.nio.charset.StandardCharsets;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
@RestController
@RequestMapping("/members")
public class MemberController {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    // 由 Spring 提供會員資料存取介面與密碼工具
    public MemberController(
            MemberRepository memberRepository,
            PasswordEncoder passwordEncoder) {

        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 接收 POST /members/register 的註冊請求
    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody MemberRequest request) {

        // 1. 檢查帳號與密碼是否有填寫
        if (request.getUsername() == null
                || request.getUsername().isBlank()
                || request.getPassword() == null
                || request.getPassword().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("請填寫帳號與密碼");
        }

        // 帳號去除前後空白，密碼則保留原始輸入
        String username = request.getUsername().trim();
        String password = request.getPassword();

        // 2. 帳號限制為 3～50 個字元
        if (username.length() < 3 || username.length() > 50) {
            return ResponseEntity.badRequest()
                    .body("帳號長度須為 3～50 個字元");
        }

        // 3. 密碼至少 8 個字元，UTF-8 編碼不可超過 72 bytes
        if (password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {

            return ResponseEntity.badRequest()
                    .body("密碼至少需要 8 個字元，且不可超過 72 bytes");
        }

        // 4. 檢查帳號是否已經被使用
        if (memberRepository.existsByUsername(username)) {
            return ResponseEntity.badRequest()
                    .body("這個帳號已被使用");
        }

        // 5. 建立會員，將密碼雜湊後再放入會員資料
        Member member = new Member();
        member.setUsername(username);
        member.setPasswordHash(passwordEncoder.encode(password)); //最重要的一行!!

        // 6. 儲存到資料庫
        memberRepository.save(member);

        return ResponseEntity.status(201)
                .body("會員註冊成功");
    }
    // 接收 POST /members/login 的登入請求
    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestBody MemberRequest request,
            HttpServletRequest httpRequest) {

        // 1. 檢查是否填寫帳號與密碼
        if (request.getUsername() == null
                || request.getUsername().isBlank()
                || request.getPassword() == null
                || request.getPassword().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("請填寫帳號與密碼");
        }

        String username = request.getUsername().trim();
        String password = request.getPassword();

        // 2. 限制輸入長度
        if (username.length() < 3 || username.length() > 50
                || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {

            return ResponseEntity.status(401)
                    .body("帳號或密碼錯誤");
        }

        // 3. 根據帳號查詢會員
        Member member = memberRepository.findByUsername(username)
                .orElse(null);

        // 4. 驗證密碼；帳號不存在時也回傳相同訊息
        if (member == null
                || !passwordEncoder.matches(
                        password, member.getPasswordHash())) {

            return ResponseEntity.status(401)
                    .body("帳號或密碼錯誤");
        }

        // 5. 驗證成功後，清除舊 Session
        HttpSession oldSession = httpRequest.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        // 6. 建立新 Session，記住會員編號與帳號
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute("memberId", member.getId());
        session.setAttribute("username", member.getUsername());

        return ResponseEntity.ok("登入成功");
    }
    // 查詢目前登入的會員
    @GetMapping("/me")
    public ResponseEntity<String> getCurrentMember(
            HttpServletRequest httpRequest) {

        // 取得現有 Session，沒有就回傳 null，不建立新的
        HttpSession session = httpRequest.getSession(false);

        if (session == null
                || session.getAttribute("memberId") == null) {

            return ResponseEntity.status(401)
                    .body("尚未登入");
        }

        return ResponseEntity.ok(
                "目前登入會員：" + session.getAttribute("username"));
    }

    // 登出：讓目前的 Session 失效
    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return ResponseEntity.ok("已登出");
    }
}