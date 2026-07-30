package com.codex.bridge.controller;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import com.codex.bridge.util.SqlConstants;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/bridges")
public class BridgeController {

    private final JdbcTemplate jdbc;

    public BridgeController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public String list(String keyword, Model model) {
        String search = "%" + (keyword == null ? "" : keyword) + "%";
        model.addAttribute("title", "桥梁档案");
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("bridges", jdbc.queryForList("""
            SELECT TOP 100 * FROM bridges
            WHERE bridge_name LIKE ? OR bridge_no LIKE ? OR route_name LIKE ?
            ORDER BY updated_at DESC, id DESC
        """, search, search, search));
        return "bridges/list";
    }

    @GetMapping("/new")
        public String create(Model model) {
            model.addAttribute("title", "新增桥梁");
            model.addAttribute("bridge", emptyBridge());
            model.addAttribute("action", "/bridges");
            return "bridges/form";
        }

    @PostMapping
    public String store(HttpServletRequest request, RedirectAttributes redirect) {
        jdbc.update(SqlConstants.bridgeInsertSql(), values(request));
        redirect.addFlashAttribute("flashType", "success");
        redirect.addFlashAttribute("flashMessage", "桥梁档案已创建。");
        return "redirect:/bridges";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable int id, Model model) {
        Map<String, Object> bridge = jdbc.queryForMap("SELECT * FROM bridges WHERE id = ?", id);
        model.addAttribute("title", bridge.get("bridge_name"));
        model.addAttribute("bridge", bridge);
        model.addAttribute("card", first("SELECT TOP 1 * FROM bridge_basic_cards WHERE bridge_id = ?", id));
        model.addAttribute("initials", jdbc.queryForList("SELECT TOP 10 * FROM initial_inspections WHERE bridge_id = ? ORDER BY inspection_date DESC, id DESC", id));
        model.addAttribute("periodics", jdbc.queryForList("SELECT TOP 10 * FROM periodic_inspections WHERE bridge_id = ? ORDER BY current_inspection_date DESC, id DESC", id));
        return "bridges/detail";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable int id, Model model) {
        model.addAttribute("title", "编辑桥梁");
        model.addAttribute("bridge", jdbc.queryForMap("SELECT * FROM bridges WHERE id = ?", id));
        model.addAttribute("action", "/bridges/" + id);
        return "bridges/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable int id, HttpServletRequest request, RedirectAttributes redirect) {
        Object[] base = values(request);
        Object[] params = new Object[base.length + 1];
        System.arraycopy(base, 0, params, 0, base.length);
        params[params.length - 1] = id;
        jdbc.update(SqlConstants.bridgeUpdateSql(), params);
        redirect.addFlashAttribute("flashType", "success");
        redirect.addFlashAttribute("flashMessage", "桥梁档案已更新。");
        return "redirect:/bridges/" + id;
    }

    private Map<String, Object> first(String sql, Object... params) {
        var rows = jdbc.queryForList(sql, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private Object[] values(HttpServletRequest request) {
        Object[] values = new Object[SqlConstants.BRIDGE_FIELDS.length];
        for (int i = 0; i < SqlConstants.BRIDGE_FIELDS.length; i++) {
            String field = SqlConstants.BRIDGE_FIELDS[i];
            if ("bridge_length".equals(field) || "max_span".equals(field)) {
                values[i] = number(request.getParameter(field));
            } else {
                values[i] = text(request.getParameter(field));
            }
        }
        return values;
    }

    private String text(String value) {
        return value == null ? "" : value;
    }

        private BigDecimal number(String value) {
            try {
                String cleaned = value == null ? "" : value.trim().replace(",", "");
                return new BigDecimal(cleaned.isBlank() ? "0" : cleaned);
            } catch (Exception ex) {
                return BigDecimal.ZERO;
            }
        }

        private Map<String, Object> emptyBridge() {
            Map<String, Object> bridge = new HashMap<>();
            for (String field : SqlConstants.BRIDGE_FIELDS) bridge.put(field, "");
            bridge.put("bridge_length", BigDecimal.ZERO);
            bridge.put("max_span", BigDecimal.ZERO);
            return bridge;
        }
    }
