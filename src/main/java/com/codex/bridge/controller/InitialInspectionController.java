package com.codex.bridge.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/initial-inspections")
public class InitialInspectionController {
    private static final String[] FIELDS = {
        "organization_name", "handover_date", "inspection_date", "weather_temperature",
        "structure_form", "span_combination", "construction_method", "construction_repair_info",
        "reinforcement_info", "archive_missing_repair_info", "deck_elevation", "arch_axis",
        "main_cable_alignment", "pier_abutment_anchor_elevation", "pier_tower_inclination",
        "tower_displacement_elevation", "arch_abutment_anchor_displacement", "cable_clamp_bolt_force",
        "underwater_foundation", "stay_cable_or_hanger_force", "bearing_component_size",
        "material_strength", "cover_thickness", "concrete_filled_steel_tube_density",
        "static_load_test_result", "dynamic_load_test_result", "recorder", "bridge_engineer",
        "inspection_agency"
    };

    private static final List<SnapshotField> SNAPSHOT_FIELDS = List.of(
        snapshot("route_no_snapshot", "1 路线编号", "route_no"), snapshot("route_name_snapshot", "2 路线名称", "route_name"),
        snapshot("bridge_stake_no_snapshot", "3 桥位桩号", "bridge_stake_no"), snapshot("bridge_no_snapshot", "4 桥梁编号", "bridge_no"),
        snapshot("bridge_name_snapshot", "5 桥梁名称", "bridge_name"), snapshot("crossed_road_name_snapshot", "6 被跨越道路（通道）名称", "crossed_road_name"),
        snapshot("crossed_road_stake_no_snapshot", "7 被跨越道路（通道）桩号", "crossed_road_stake_no"), snapshot("bridge_length_snapshot", "8 桥梁全长（m）", "bridge_length"),
        snapshot("max_span_snapshot", "9 最大跨径（m）", "max_span"), snapshot("design_unit_snapshot", "16 设计单位名称", "design_unit"),
        snapshot("construction_unit_snapshot", "17 施工单位名称", "construction_unit"), snapshot("maintenance_unit_snapshot", "18 管养单位名称", "maintenance_unit")
    );
    private static final String[] INSERT_COLUMNS = insertColumns();

    private final JdbcTemplate jdbc;

    public InitialInspectionController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/bridge/{bridgeId}/new")
    public String create(@PathVariable int bridgeId, Model model) {
        Integer existingId = inspectionIdForBridge(bridgeId);
        if (existingId != null) return "redirect:/initial-inspections/" + existingId + "/edit";
        Map<String, Object> bridge = jdbc.queryForMap("SELECT * FROM bridges WHERE id = ?", bridgeId);
        formModel(model, bridge, new HashMap<>(), "/initial-inspections/bridge/" + bridgeId, null);
        model.addAttribute("title", "桥梁初始检查记录表");
        return "initialInspections/form";
    }

    @PostMapping("/bridge/{bridgeId}")
    public String store(@PathVariable int bridgeId, HttpServletRequest request, RedirectAttributes redirect) {
        Integer existingId = inspectionIdForBridge(bridgeId);
        if (existingId != null) {
            redirect.addFlashAttribute("flashType", "info");
            redirect.addFlashAttribute("flashMessage", "该桥梁已有初始检查记录，已为您打开原记录继续修改。");
            return "redirect:/initial-inspections/" + existingId + "/edit";
        }
        Map<String, Object> bridge = jdbc.queryForMap("SELECT * FROM bridges WHERE id = ?", bridgeId);
        int id = new SimpleJdbcInsert(jdbc).withTableName("initial_inspections").usingColumns(INSERT_COLUMNS)
            .usingGeneratedKeyColumns("id").executeAndReturnKey(recordData(bridgeId, bridge, Map.of(), request)).intValue();
        redirect.addFlashAttribute("flashType", "success");
        redirect.addFlashAttribute("flashMessage", "初始检查记录已按表 B 编号保存，桥梁表头已生成归档快照。");
        return "redirect:/initial-inspections/" + id + "/edit";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable int id, Model model) {
        Map<String, Object> inspection = jdbc.queryForMap("SELECT * FROM initial_inspections WHERE id = ?", id);
        Map<String, Object> bridge = jdbc.queryForMap("SELECT * FROM bridges WHERE id = ?", inspection.get("bridge_id"));
        formModel(model, bridge, inspection, "/initial-inspections/" + id, id);
        model.addAttribute("title", "编辑初始检查记录");
        return "initialInspections/form";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable int id, Model model) {
        Map<String, Object> inspection = jdbc.queryForMap("SELECT * FROM initial_inspections WHERE id = ?", id);
        Map<String, Object> bridge = jdbc.queryForMap("SELECT * FROM bridges WHERE id = ?", inspection.get("bridge_id"));
        formModel(model, bridge, inspection, "", id);
        model.addAttribute("title", "初始检查详情");
        return "initialInspections/detail";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable int id, HttpServletRequest request, RedirectAttributes redirect) {
        Map<String, Object> current = jdbc.queryForMap("SELECT * FROM initial_inspections WHERE id = ?", id);
        int bridgeId = ((Number) current.get("bridge_id")).intValue();
        Map<String, Object> bridge = jdbc.queryForMap("SELECT * FROM bridges WHERE id = ?", bridgeId);
        Map<String, Object> data = recordData(bridgeId, bridge, current, request);
        List<Object> params = new ArrayList<>();
        for (SnapshotField field : SNAPSHOT_FIELDS) params.add(data.get(field.getCode()));
        for (String field : FIELDS) params.add(data.get(field));
        params.add(id);
        jdbc.update(updateSql(), params.toArray());
        redirect.addFlashAttribute("flashType", "success");
        redirect.addFlashAttribute("flashMessage", "初始检查记录已更新；既有表头快照保持不变。");
        return "redirect:/initial-inspections/" + id + "/edit";
    }

    private void formModel(Model model, Map<String, Object> bridge, Map<String, Object> inspection, String action, Integer inspectionId) {
        model.addAttribute("bridge", bridge);
        model.addAttribute("inspection", inspection);
        model.addAttribute("action", action);
        model.addAttribute("snapshotFields", snapshotViews(inspection, bridge));
        model.addAttribute("fieldLabels", fieldLabels());
        model.addAttribute("inspectionId", inspectionId);
        model.addAttribute("isExistingRecord", inspectionId != null);
    }

    private Integer inspectionIdForBridge(int bridgeId) {
        List<Integer> ids = jdbc.queryForList(
            "SELECT id FROM initial_inspections WHERE bridge_id = ? ORDER BY id", Integer.class, bridgeId);
        return ids.isEmpty() ? null : ids.get(0);
    }

    private Map<String, Object> recordData(int bridgeId, Map<String, Object> bridge, Map<String, Object> existing, HttpServletRequest request) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("bridge_id", bridgeId);
        for (SnapshotField field : SNAPSHOT_FIELDS) data.put(field.getCode(), snapshotValue(field, existing, bridge));
        for (String field : FIELDS) data.put(field, request.getParameter(field));
        return data;
    }

    private List<SnapshotView> snapshotViews(Map<String, Object> inspection, Map<String, Object> bridge) {
        List<SnapshotView> result = new ArrayList<>();
        for (SnapshotField field : SNAPSHOT_FIELDS) result.add(new SnapshotView(field.getLabel(), snapshotValue(field, inspection, bridge)));
        return result;
    }

    private String snapshotValue(SnapshotField field, Map<String, Object> existing, Map<String, Object> bridge) {
        Object saved = existing.get(field.getCode());
        if (saved != null && !String.valueOf(saved).isBlank()) return String.valueOf(saved);
        Object bridgeValue = bridge.get(field.getBridgeColumn());
        return bridgeValue == null ? "" : String.valueOf(bridgeValue);
    }

    private String updateSql() {
        List<String> columns = new ArrayList<>();
        for (SnapshotField field : SNAPSHOT_FIELDS) columns.add(field.getCode() + "=?");
        for (String field : FIELDS) columns.add(field + "=?");
        return "UPDATE initial_inspections SET " + String.join(", ", columns) + ", updated_at=GETDATE() WHERE id=?";
    }

    private static String[] insertColumns() {
        List<String> columns = new ArrayList<>();
        columns.add("bridge_id");
        for (SnapshotField field : SNAPSHOT_FIELDS) columns.add(field.getCode());
        for (String field : FIELDS) columns.add(field);
        return columns.toArray(new String[0]);
    }

    private List<String[]> fieldLabels() {
        return List.of(
            new String[]{"structure_form", "10 上、下部结构形式"}, new String[]{"span_combination", "11 桥梁分联及跨径组合"},
            new String[]{"construction_method", "12 桥梁施工方法"}, new String[]{"construction_repair_info", "13 新建桥梁施工过程中的返工、维修或加固情况"},
            new String[]{"reinforcement_info", "14 加固改造后的桥梁加固改造情况"}, new String[]{"archive_missing_repair_info", "15 档案资料不齐全桥梁的维修加固情况"},
            new String[]{"handover_date", "19 交工时间（年 月 日）"}, new String[]{"inspection_date", "20 初始检查（年 月 日）"},
            new String[]{"weather_temperature", "21 初始检查时的气候及环境温度"}, new String[]{"deck_elevation", "22 桥面高程"},
            new String[]{"arch_axis", "23 拱轴线"}, new String[]{"main_cable_alignment", "24 主缆线形"},
            new String[]{"pier_abutment_anchor_elevation", "25 墩、台身、锚碇的高程"}, new String[]{"pier_tower_inclination", "26 墩、台身、索塔倾斜度"},
            new String[]{"tower_displacement_elevation", "27 索塔水平变位、高程"}, new String[]{"arch_abutment_anchor_displacement", "28 拱桥桥台、悬索桥锚碇水平位移"},
            new String[]{"cable_clamp_bolt_force", "29 悬索桥索夹螺栓紧固力"}, new String[]{"underwater_foundation", "30 水中基础"},
            new String[]{"stay_cable_or_hanger_force", "31 斜拉索或吊杆索力"}, new String[]{"bearing_component_size", "32 主要承重构件尺寸"},
            new String[]{"material_strength", "33 材质强度"}, new String[]{"cover_thickness", "34 保护层厚度"},
            new String[]{"concrete_filled_steel_tube_density", "35 钢管混凝土管内混凝土密实度"}, new String[]{"static_load_test_result", "36 静载试验结果"},
            new String[]{"dynamic_load_test_result", "37 动载试验结果"}, new String[]{"recorder", "38 记录人"},
            new String[]{"bridge_engineer", "39 桥梁工程师"}, new String[]{"inspection_agency", "40 桥梁初始检查机构"}
        );
    }

    private static SnapshotField snapshot(String code, String label, String bridgeColumn) { return new SnapshotField(code, label, bridgeColumn); }

    private static final class SnapshotField {
        private final String code, label, bridgeColumn;
        private SnapshotField(String code, String label, String bridgeColumn) { this.code = code; this.label = label; this.bridgeColumn = bridgeColumn; }
        public String getCode() { return code; }
        public String getLabel() { return label; }
        public String getBridgeColumn() { return bridgeColumn; }
    }

    public static final class SnapshotView {
        private final String label, value;
        private SnapshotView(String label, String value) { this.label = label; this.value = value; }
        public String getLabel() { return label; }
        public String getValue() { return value; }
    }
}
