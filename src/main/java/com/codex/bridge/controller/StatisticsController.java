package com.codex.bridge.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StatisticsController {
    private final JdbcTemplate jdbc;

    public StatisticsController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/statistics")
    public String index(Model model) {
        model.addAttribute("title", "统计分析");
        model.addAttribute("byLevel", jdbc.queryForList("SELECT maintenance_check_level AS label, COUNT(1) AS total FROM bridges GROUP BY maintenance_check_level ORDER BY maintenance_check_level"));
        model.addAttribute("byCondition", jdbc.queryForList("SELECT technical_condition_level AS label, COUNT(1) AS total FROM bridges GROUP BY technical_condition_level ORDER BY technical_condition_level"));
        model.addAttribute("byType", jdbc.queryForList("SELECT bridge_type AS label, COUNT(1) AS total FROM bridges GROUP BY bridge_type ORDER BY bridge_type"));
        return "statistics/index";
    }
}
