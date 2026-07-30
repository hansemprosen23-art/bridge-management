package com.codex.bridge.controller;

import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private final JdbcTemplate jdbc;

    public DashboardController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/dashboard")
    public String index(Model model) {
        Map<String, Object> stats = jdbc.queryForMap("""
            SELECT
              (SELECT COUNT(1) FROM bridges) AS bridge_count,
              (SELECT COUNT(1) FROM bridge_basic_cards) AS card_count,
              (SELECT COUNT(1) FROM initial_inspections) AS initial_count,
              (SELECT COUNT(1) FROM periodic_inspections) AS periodic_count
        """);
        model.addAttribute("title", "工作台");
        model.addAttribute("stats", stats);
        model.addAttribute("latest", jdbc.queryForList("""
            SELECT TOP 8 id, bridge_name, route_no, maintenance_check_level, technical_condition_level, updated_at
            FROM bridges ORDER BY updated_at DESC, id DESC
        """));
        return "dashboard/index";
    }
}
