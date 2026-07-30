package com.codex.bridge.controller;

import com.codex.bridge.util.PasswordUtil;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final JdbcTemplate jdbc;

    public AuthController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/")
    public String root(HttpSession session) {
        return session.getAttribute("user") == null ? "redirect:/login" : "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("title", "系统登录");
        return "auth/login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username, @RequestParam String password, HttpSession session, RedirectAttributes redirect) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "SELECT TOP 1 id, username, password_hash, real_name, role FROM users WHERE username = ?",
            username
        );
        if (rows.isEmpty() || !PasswordUtil.hash(username, password).equals(rows.get(0).get("password_hash"))) {
            redirect.addFlashAttribute("flashType", "danger");
            redirect.addFlashAttribute("flashMessage", "用户名或密码错误。");
            return "redirect:/login";
        }
        session.setAttribute("user", rows.get(0));
        return "redirect:/dashboard";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("title", "注册只读查看者");
        return "auth/register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String username, @RequestParam String realName,
                             @RequestParam String password, @RequestParam String confirmPassword,
                             RedirectAttributes redirect) {
        String normalizedUsername = username == null ? "" : username.trim();
        String normalizedRealName = realName == null ? "" : realName.trim();
        if (normalizedUsername.isEmpty() || normalizedUsername.length() > 50
            || normalizedRealName.isEmpty() || normalizedRealName.length() > 50) {
            redirect.addFlashAttribute("flashType", "danger");
            redirect.addFlashAttribute("flashMessage", "用户名和姓名均为必填项，且不能超过 50 个字符。");
            return "redirect:/register";
        }
        if (password == null || password.length() < 6 || password.length() > 100 || !password.equals(confirmPassword)) {
            redirect.addFlashAttribute("flashType", "danger");
            redirect.addFlashAttribute("flashMessage", "密码长度应为 6～100 个字符，且两次输入必须一致。");
            return "redirect:/register";
        }
        Integer existingUserCount = jdbc.queryForObject("SELECT COUNT(1) FROM users WHERE username=?", Integer.class, normalizedUsername);
        if (existingUserCount != null && existingUserCount > 0) {
            redirect.addFlashAttribute("flashType", "danger");
            redirect.addFlashAttribute("flashMessage", "该用户名已被使用，请更换后再注册。");
            return "redirect:/register";
        }
        try {
            jdbc.update("""
                INSERT INTO users (username, password_hash, real_name, role, created_at)
                VALUES (?, ?, ?, 'viewer', GETDATE())
            """, normalizedUsername, PasswordUtil.hash(normalizedUsername, password), normalizedRealName);
        } catch (DataIntegrityViolationException ex) {
            redirect.addFlashAttribute("flashType", "danger");
            redirect.addFlashAttribute("flashMessage", "该用户名已被使用，请更换后再注册。");
            return "redirect:/register";
        }
        redirect.addFlashAttribute("flashType", "success");
        redirect.addFlashAttribute("flashMessage", "注册成功。新账号为只读查看者，请使用账号和密码登录。");
        return "redirect:/login";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
