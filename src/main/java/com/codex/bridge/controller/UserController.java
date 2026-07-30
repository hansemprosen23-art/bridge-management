package com.codex.bridge.controller;

import com.codex.bridge.util.PasswordUtil;
import com.codex.bridge.util.SecurityUtil;
import java.util.Map;
import java.util.Set;
import javax.servlet.http.HttpSession;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/users")
public class UserController {
    private final JdbcTemplate jdbc;

    public UserController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        if (!SecurityUtil.isAdmin(session)) return "redirect:/dashboard";
        model.addAttribute("title", "用户管理");
        model.addAttribute("users", jdbc.queryForList("SELECT id, username, real_name, role, created_at FROM users ORDER BY id"));
        return "users/list";
    }

    @GetMapping("/new")
    public String create(HttpSession session, Model model) {
        if (!SecurityUtil.isAdmin(session)) return "redirect:/dashboard";
        model.addAttribute("title", "新增用户");
        model.addAttribute("user", Map.of());
        return "users/form";
    }

    @PostMapping
    public String store(@RequestParam String username, @RequestParam String password, @RequestParam String real_name,
                        @RequestParam String role, HttpSession session, RedirectAttributes redirect) {
        if (!SecurityUtil.isAdmin(session)) return "redirect:/dashboard";
        if (!Set.of("admin", "inspector", "viewer").contains(role)) {
            redirect.addFlashAttribute("flashType", "danger");
            redirect.addFlashAttribute("flashMessage", "不支持的用户角色。");
            return "redirect:/users/new";
        }
        jdbc.update("""
            INSERT INTO users (username, password_hash, real_name, role, created_at)
            VALUES (?, ?, ?, ?, GETDATE())
        """, username, PasswordUtil.hash(username, password), real_name, role);
        redirect.addFlashAttribute("flashType", "success");
        redirect.addFlashAttribute("flashMessage", "用户已创建。");
        return "redirect:/users";
    }

}
