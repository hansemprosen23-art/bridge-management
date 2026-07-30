package com.codex.bridge.controller;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/periodic-inspections")
public class PeriodicInspectionController {
    private static final String[] HEADERS = {
        "organization_name", "bridge_type_template", "last_repair_date", "last_inspection_date",
        "current_inspection_date", "weather_temperature", "technical_condition_level",
        "clean_condition", "preventive_repair_condition", "recorder", "responsible_person",
        "next_inspection_date"
    };

    private static final List<SnapshotField> SNAPSHOT_FIELDS = List.of(
        snapshot("route_no_snapshot", "1 路线编号", "route_no"), snapshot("route_name_snapshot", "2 路线名称", "route_name"),
        snapshot("bridge_stake_no_snapshot", "3 桥位桩号", "bridge_stake_no"), snapshot("bridge_no_snapshot", "4 桥梁编号", "bridge_no"),
        snapshot("bridge_name_snapshot", "5 桥梁名称", "bridge_name"), snapshot("crossed_road_name_snapshot", "6 被跨越道路名称", "crossed_road_name"),
        snapshot("bridge_length_snapshot", "7 桥梁全长（m）", "bridge_length"), snapshot("main_span_structure_snapshot", "8 主跨结构", "main_span_structure"),
        snapshot("max_span_snapshot", "9 最大跨径（m）", "max_span"), snapshot("maintenance_unit_snapshot", "10 管养单位", "maintenance_unit"),
        snapshot("built_date_snapshot", "11 建成时间", "built_date")
    );
    private static final String[] INSERT_COLUMNS = insertColumns();

    /** JTG 5120-2021, Appendix C, tables C-1 through C-6. */
    private static final List<PeriodicTemplate> TEMPLATES = List.of(
        template("C-1", "表 C-1 梁式桥", 
            item("桥面系", "桥面铺装"), item("桥面系", "伸缩装置"), item("桥面系", "排水系统"),
            item("桥面系", "人行道"), item("桥面系", "栏杆、护栏"), item("桥面系", "照明、标志"), item("桥面系", "桥路连接处"),
            item("上部结构", "主要承重构件"), item("上部结构", "一般构件"),
            item("下部结构", "桥墩及基础"), item("下部结构", "桥台及基础"), item("下部结构", "翼墙、耳墙"), item("下部结构", "锥坡、护坡"),
            item("支座", "支座"), item("附属设施", "防撞设施"), item("附属设施", "防雷设施"), item("附属设施", "防抛网、声屏障"),
            item("附属设施", "检修设施"), item("附属设施", "监测系统、永久观测点"), item("附属设施", "调治构造物"), item("附属设施", "其他")
        ),
        template("C-2", "表 C-2 板拱桥、肋拱桥、箱形拱桥、双曲拱桥",
            item("桥面系", "桥面铺装"), item("桥面系", "伸缩装置"), item("桥面系", "排水系统"),
            item("桥面系", "人行道"), item("桥面系", "栏杆、护栏"), item("桥面系", "照明、标志"), item("桥面系", "桥路连接处"),
            item("上部结构", "主拱圈"), item("上部结构", "拱上结构"), item("上部结构", "桥面板"),
            item("下部结构", "桥墩及基础"), item("下部结构", "桥台及基础"), item("下部结构", "翼墙、耳墙"), item("下部结构", "锥坡、护坡"),
            item("附属设施", "防撞设施"), item("附属设施", "防雷设施"), item("附属设施", "防抛网、声屏障"),
            item("附属设施", "检修设施"), item("附属设施", "监测系统、永久观测点"), item("附属设施", "调治构造物"), item("附属设施", "其他")
        ),
        template("C-3", "表 C-3 刚架拱桥、桁架拱桥",
            item("桥面系", "桥面铺装"), item("桥面系", "伸缩装置"), item("桥面系", "排水系统"),
            item("桥面系", "人行道"), item("桥面系", "栏杆、护栏"), item("桥面系", "照明、标志"), item("桥面系", "桥路连接处"),
            item("上部结构", "拱片"), item("上部结构", "横向联结系"), item("上部结构", "桥面板"),
            item("下部结构", "桥墩及基础"), item("下部结构", "桥台及基础"), item("下部结构", "翼墙、耳墙"), item("下部结构", "锥坡、护坡"),
            item("附属设施", "防撞设施"), item("附属设施", "防雷设施"), item("附属设施", "防抛网、声屏障"),
            item("附属设施", "检修设施"), item("附属设施", "监测系统、永久观测点"), item("附属设施", "调治构造物"), item("附属设施", "其他")
        ),
        template("C-4", "表 C-4 钢-混凝土组合拱桥",
            item("桥面系", "桥面铺装"), item("桥面系", "伸缩装置"), item("桥面系", "排水系统"),
            item("桥面系", "人行道"), item("桥面系", "栏杆、护栏"), item("桥面系", "照明、标志"), item("桥面系", "桥路连接处"),
            item("上部结构", "拱肋"), item("上部结构", "横向联结系"), item("上部结构", "吊杆"), item("上部结构", "立柱"),
            item("上部结构", "系杆"), item("上部结构", "桥面板"), item("上部结构", "支座"),
            item("下部结构", "桥墩及基础"), item("下部结构", "桥台及基础"), item("下部结构", "翼墙、耳墙"), item("下部结构", "锥坡、护坡"),
            item("附属设施", "防撞设施"), item("附属设施", "防雷设施"), item("附属设施", "防抛网、声屏障"),
            item("附属设施", "检修设施"), item("附属设施", "监测系统、永久观测点"), item("附属设施", "调治构造物"), item("附属设施", "其他")
        ),
        template("C-5", "表 C-5 斜拉桥",
            item("桥面系", "桥面铺装"), item("桥面系", "伸缩装置"), item("桥面系", "排水系统"),
            item("桥面系", "人行道"), item("桥面系", "栏杆、护栏"), item("桥面系", "照明、标志"), item("桥面系", "桥路连接处"),
            item("上部结构", "主梁"), item("上部结构", "斜拉索系统（斜拉索、锚具、拉索护套、减振装置等）"), item("上部结构", "索塔"), item("上部结构", "支座"),
            item("下部结构", "桥墩及基础"), item("下部结构", "桥台及基础"), item("下部结构", "翼墙、耳墙"), item("下部结构", "锥坡、护坡"),
            item("附属设施", "防撞设施"), item("附属设施", "防雷设施"), item("附属设施", "防抛网、声屏障"),
            item("附属设施", "检修设施"), item("附属设施", "监测系统、永久观测点"), item("附属设施", "调治构造物"), item("附属设施", "其他")
        ),
        template("C-6", "表 C-6 悬索桥",
            item("桥面系", "桥面铺装"), item("桥面系", "伸缩装置"), item("桥面系", "排水系统"),
            item("桥面系", "人行道"), item("桥面系", "栏杆、护栏"), item("桥面系", "照明、标志"), item("桥面系", "桥路连接处"),
            item("上部结构", "加劲梁"), item("上部结构", "索塔"), item("上部结构", "主缆"), item("上部结构", "索鞍"), item("上部结构", "索夹"),
            item("上部结构", "吊杆系统（吊杆、锚具、护套）"), item("上部结构", "锚碇"),
            item("下部结构", "墩身及基础"), item("下部结构", "散索鞍"), item("下部结构", "锚杆"), item("下部结构", "桥台及基础"), item("下部结构", "翼墙、耳墙"), item("下部结构", "锥坡、护坡"),
            item("附属设施", "防撞设施"), item("附属设施", "防雷设施"), item("附属设施", "防抛网、声屏障"),
            item("附属设施", "检修设施"), item("附属设施", "监测系统、永久观测点"), item("附属设施", "调治构造物"), item("附属设施", "其他")
        )
    );

    private final JdbcTemplate jdbc;

    public PeriodicInspectionController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/bridge/{bridgeId}/latest/edit")
    public String editLatest(@PathVariable int bridgeId) {
        List<Integer> ids = jdbc.queryForList("""
            SELECT TOP 1 id FROM periodic_inspections
            WHERE bridge_id = ?
            ORDER BY current_inspection_date DESC, id DESC
        """, Integer.class, bridgeId);
        return ids.isEmpty()
            ? "redirect:/periodic-inspections/bridge/" + bridgeId + "/new"
            : "redirect:/periodic-inspections/" + ids.get(0) + "/edit";
    }

    @GetMapping("/bridge/{bridgeId}/new")
    public String create(@PathVariable int bridgeId, Model model) {
        Map<String, Object> bridge = jdbc.queryForMap("SELECT * FROM bridges WHERE id = ?", bridgeId);
        PeriodicTemplate template = templateForBridge(String.valueOf(bridge.get("bridge_type")));
        Map<String, Object> inspection = new HashMap<>();
        inspection.put("bridge_type_template", template.getCode());
        formModel(model, bridge, inspection, defaultItems(template), "/periodic-inspections/bridge/" + bridgeId, template, null);
        model.addAttribute("title", "桥梁定期检查记录表");
        return "periodicInspections/form";
    }

    @Transactional
    @PostMapping("/bridge/{bridgeId}")
    public String store(@PathVariable int bridgeId, HttpServletRequest request, RedirectAttributes redirect) {
        Map<String, Object> bridge = jdbc.queryForMap("SELECT * FROM bridges WHERE id = ?", bridgeId);
        int id = new SimpleJdbcInsert(jdbc).withTableName("periodic_inspections").usingColumns(INSERT_COLUMNS).usingGeneratedKeyColumns("id")
            .executeAndReturnKey(recordData(bridgeId, bridge, Map.of(), request)).intValue();
        saveItems(id, request);
        redirect.addFlashAttribute("flashType", "success");
        redirect.addFlashAttribute("flashMessage", "定期检查记录已按所选附录 C 桥型表单保存。");
        return "redirect:/periodic-inspections/" + id + "/edit";
    }

    @GetMapping("/templates/{code}")
    @ResponseBody
    public List<ItemTemplate> templateItems(@PathVariable String code) {
        return templateForCode(code).getItems();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable int id, Model model) {
        Map<String, Object> inspection = jdbc.queryForMap("SELECT * FROM periodic_inspections WHERE id = ?", id);
        Map<String, Object> bridge = jdbc.queryForMap("SELECT * FROM bridges WHERE id = ?", inspection.get("bridge_id"));
        PeriodicTemplate template = selectedTemplate(inspection, bridge);
        model.addAttribute("title", "定期检查详情");
        model.addAttribute("inspection", inspection);
        model.addAttribute("bridge", bridge);
        model.addAttribute("template", template);
        model.addAttribute("snapshotFields", snapshotViews(inspection, bridge));
        model.addAttribute("items", withItemAttachments(jdbc.queryForList("SELECT * FROM periodic_inspection_items WHERE periodic_inspection_id = ? ORDER BY item_no", id), id));
        return "periodicInspections/detail";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable int id, Model model) {
        Map<String, Object> inspection = new HashMap<>(jdbc.queryForMap("SELECT * FROM periodic_inspections WHERE id = ?", id));
        Map<String, Object> bridge = jdbc.queryForMap("SELECT * FROM bridges WHERE id = ?", inspection.get("bridge_id"));
        PeriodicTemplate template = selectedTemplate(inspection, bridge);
        inspection.put("bridge_type_template", template.getCode());
        List<Map<String, Object>> items = jdbc.queryForList("SELECT * FROM periodic_inspection_items WHERE periodic_inspection_id = ? ORDER BY item_no", id);
        formModel(model, bridge, inspection, items.isEmpty() ? defaultItems(template) : items, "/periodic-inspections/" + id, template, id);
        model.addAttribute("title", "编辑定期检查记录");
        model.addAttribute("isExistingRecord", true);
        return "periodicInspections/form";
    }

    @Transactional
    @PostMapping("/{id}")
    public String update(@PathVariable int id, HttpServletRequest request, RedirectAttributes redirect) {
        Map<String, Object> current = jdbc.queryForMap("SELECT * FROM periodic_inspections WHERE id=?", id);
        int bridgeId = ((Number) current.get("bridge_id")).intValue();
        Map<String, Object> bridge = jdbc.queryForMap("SELECT * FROM bridges WHERE id=?", bridgeId);
        Map<String, Object> data = recordData(bridgeId, bridge, current, request);
        List<Object> params = new ArrayList<>();
        for (SnapshotField field : SNAPSHOT_FIELDS) params.add(data.get(field.getCode()));
        for (String field : HEADERS) params.add(data.get(field));
        params.add(id);
        jdbc.update(updateSql(), params.toArray());
        jdbc.update("DELETE FROM periodic_inspection_items WHERE periodic_inspection_id = ?", id);
        saveItems(id, request);
        redirect.addFlashAttribute("flashType", "success");
        redirect.addFlashAttribute("flashMessage", "定期检查记录已更新。");
        return "redirect:/periodic-inspections/" + id + "/edit";
    }

    private void formModel(Model model, Map<String, Object> bridge, Map<String, Object> inspection, List<Map<String, Object>> items, String action, PeriodicTemplate template, Integer inspectionId) {
        model.addAttribute("bridge", bridge);
        model.addAttribute("inspection", inspection);
        model.addAttribute("items", inspectionId == null ? items : withItemAttachments(items, inspectionId));
        model.addAttribute("action", action);
        model.addAttribute("snapshotFields", snapshotViews(inspection, bridge));
        model.addAttribute("preItemLabels", preItemLabels());
        model.addAttribute("postItemLabels", postItemLabels());
        model.addAttribute("templates", TEMPLATES);
        model.addAttribute("selectedTemplate", template);
        model.addAttribute("canUploadImages", inspectionId != null);
        model.addAttribute("imageUploadUrl", inspectionId == null ? "" : "/attachments/periodic-inspection/" + inspectionId + "/images");
        model.addAttribute("imageManagerUrl", inspectionId == null ? "" : "/attachments/periodic-inspection/" + inspectionId);
        model.addAttribute("imageAttachments", inspectionId == null ? List.of() : jdbc.queryForList("""
            SELECT id, file_name, file_path FROM attachments
            WHERE related_type='periodic-inspection' AND related_id=? ORDER BY id DESC
        """, inspectionId));
    }

    private List<Map<String, Object>> withItemAttachments(List<Map<String, Object>> items, int inspectionId) {
        List<Map<String, Object>> attachments = jdbc.queryForList("""
            SELECT id, file_name, file_path, description FROM attachments
            WHERE related_type='periodic-inspection' AND related_id=? ORDER BY id
        """, inspectionId);
        for (Map<String, Object> item : items) {
            String references = String.valueOf(item.getOrDefault("photo_reference", ""));
            List<Map<String, Object>> selected = new ArrayList<>();
            for (Map<String, Object> attachment : attachments) {
                int attachmentId = ((Number) attachment.get("id")).intValue();
                String reference = AttachmentController.attachmentReference(attachmentId);
                if (containsReference(references, reference)) {
                    Map<String, Object> file = new HashMap<>(attachment);
                    file.put("reference", reference);
                    file.put("delete_url", "/attachments/periodic-inspection/" + inspectionId + "/" + attachmentId);
                    selected.add(file);
                }
            }
            item.put("photoAttachments", selected);
        }
        return items;
    }

    private boolean containsReference(String references, String reference) {
        for (String token : references.split("[,;\\s]+")) {
            if (token.equals(reference)) return true;
        }
        return false;
    }

    private Map<String, Object> recordData(int bridgeId, Map<String, Object> bridge, Map<String, Object> existing, HttpServletRequest request) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("bridge_id", bridgeId);
        for (SnapshotField field : SNAPSHOT_FIELDS) data.put(field.getCode(), snapshotValue(field, existing, bridge));
        for (String field : HEADERS) data.put(field, request.getParameter(field));
        return data;
    }

    private List<SnapshotView> snapshotViews(Map<String, Object> inspection, Map<String, Object> bridge) {
        List<SnapshotView> views = new ArrayList<>();
        for (SnapshotField field : SNAPSHOT_FIELDS) views.add(new SnapshotView(field.getLabel(), snapshotValue(field, inspection, bridge)));
        return views;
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
        for (String field : HEADERS) columns.add(field + "=?");
        return "UPDATE periodic_inspections SET " + String.join(", ", columns) + ", updated_at=GETDATE() WHERE id=?";
    }

    private static String[] insertColumns() {
        List<String> columns = new ArrayList<>();
        columns.add("bridge_id");
        for (SnapshotField field : SNAPSHOT_FIELDS) columns.add(field.getCode());
        for (String field : HEADERS) columns.add(field);
        return columns.toArray(new String[0]);
    }

    private void saveItems(int inspectionId, HttpServletRequest request) {
        String[] itemNo = values(request, "item_no");
        if (itemNo.length == 0) return;
        String[] partName = values(request, "part_name");
        String[] componentName = values(request, "component_name");
        String[] score = values(request, "score");
        String[] defectType = values(request, "defect_type");
        String[] defectPosition = values(request, "defect_position");
        String[] defectRange = values(request, "defect_range");
        String[] photoReference = values(request, "photo_reference");
        String[] worstComponent = values(request, "worst_component");
        String[] suggestion = values(request, "maintenance_suggestion");
        List<String> special = List.of(values(request, "need_special_inspection"));
        jdbc.batchUpdate("""
            INSERT INTO periodic_inspection_items
            (periodic_inspection_id, item_no, part_name, component_name, score, defect_type, defect_position,
             defect_range, photo_reference, worst_component, maintenance_suggestion, need_special_inspection, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, GETDATE())
        """, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws java.sql.SQLException {
                ps.setInt(1, inspectionId);
                ps.setInt(2, integer(itemNo, i, i + 1));
                ps.setString(3, get(partName, i));
                ps.setString(4, get(componentName, i));
                ps.setBigDecimal(5, decimal(score, i));
                ps.setString(6, get(defectType, i));
                ps.setString(7, get(defectPosition, i));
                ps.setString(8, get(defectRange, i));
                ps.setString(9, get(photoReference, i));
                ps.setString(10, get(worstComponent, i));
                ps.setString(11, get(suggestion, i));
                ps.setBoolean(12, special.contains(String.valueOf(i)));
            }
            @Override public int getBatchSize() { return itemNo.length; }
        });
    }

    private List<Map<String, Object>> defaultItems(PeriodicTemplate template) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (ItemTemplate item : template.getItems()) {
            rows.add(defaultItem(item.getItemNo(), item.getPartName(), item.getComponentName()));
        }
        return rows;
    }

    private Map<String, Object> defaultItem(int no, String part, String component) {
        Map<String, Object> row = new HashMap<>();
        row.put("item_no", no); row.put("part_name", part); row.put("component_name", component); row.put("score", BigDecimal.ZERO);
        row.put("defect_type", ""); row.put("defect_position", ""); row.put("defect_range", ""); row.put("photo_reference", ""); row.put("worst_component", "");
        row.put("maintenance_suggestion", ""); row.put("need_special_inspection", false);
        row.put("photoAttachments", List.of());
        return row;
    }

    private PeriodicTemplate selectedTemplate(Map<String, Object> inspection, Map<String, Object> bridge) {
        Object selected = inspection.get("bridge_type_template");
        String code = selected == null ? "" : String.valueOf(selected);
        return isKnownTemplate(code) ? templateForCode(code) : templateForBridge(String.valueOf(bridge.get("bridge_type")));
    }

    private PeriodicTemplate templateForBridge(String bridgeType) {
        String type = bridgeType == null ? "" : bridgeType;
        if (type.contains("悬索")) return templateForCode("C-6");
        if (type.contains("斜拉")) return templateForCode("C-5");
        if (type.contains("钢-混凝土组合拱") || type.contains("钢混组合拱")) return templateForCode("C-4");
        if (type.contains("刚架拱") || type.contains("桁架拱")) return templateForCode("C-3");
        if (type.contains("板拱") || type.contains("肋拱") || type.contains("箱形拱") || type.contains("双曲拱")) return templateForCode("C-2");
        return templateForCode("C-1");
    }

    private boolean isKnownTemplate(String code) {
        return TEMPLATES.stream().anyMatch(template -> template.getCode().equals(code));
    }

    private PeriodicTemplate templateForCode(String code) {
        return TEMPLATES.stream().filter(template -> template.getCode().equals(code)).findFirst().orElse(TEMPLATES.get(0));
    }

    private String[] values(HttpServletRequest request, String name) {
        String[] values = request.getParameterValues(name);
        return values == null ? new String[0] : values;
    }

    private List<String[]> preItemLabels() {
        return List.of(
            new String[]{"last_repair_date", "12 上次修复养护时间"}, new String[]{"last_inspection_date", "13 上次检查时间"},
            new String[]{"current_inspection_date", "14 本次检查时间"}, new String[]{"weather_temperature", "15 本次检查时气候及环境温度"}
        );
    }

    private List<String[]> postItemLabels() {
        return List.of(
            new String[]{"technical_condition_level", "22 桥梁技术状况评定等级"}, new String[]{"clean_condition", "23 全桥清洁状况"},
            new String[]{"preventive_repair_condition", "24 预防及修复养护状况"}, new String[]{"recorder", "25 记录人"},
            new String[]{"responsible_person", "26 负责人"}, new String[]{"next_inspection_date", "27 下次检查时间"}
        );
    }

    private String get(String[] values, int index) { return index < values.length ? values[index] : ""; }
    private int integer(String[] values, int index, int fallback) { try { return Integer.parseInt(get(values, index)); } catch (Exception ex) { return fallback; } }
    private BigDecimal decimal(String[] values, int index) { try { return new BigDecimal(get(values, index)); } catch (Exception ex) { return BigDecimal.ZERO; } }

    private static String[] item(String partName, String componentName) { return new String[]{partName, componentName}; }
    private static SnapshotField snapshot(String code, String label, String bridgeColumn) { return new SnapshotField(code, label, bridgeColumn); }
    private static PeriodicTemplate template(String code, String name, String[]... entries) {
        List<ItemTemplate> items = new ArrayList<>();
        for (int i = 0; i < entries.length; i++) items.add(new ItemTemplate(i + 1, entries[i][0], entries[i][1]));
        return new PeriodicTemplate(code, name, items);
    }

    public static final class PeriodicTemplate {
        private final String code, name;
        private final List<ItemTemplate> items;
        public PeriodicTemplate(String code, String name, List<ItemTemplate> items) { this.code = code; this.name = name; this.items = items; }
        public String getCode() { return code; }
        public String getName() { return name; }
        public List<ItemTemplate> getItems() { return items; }
    }

    public static final class ItemTemplate {
        private final int itemNo;
        private final String partName, componentName;
        public ItemTemplate(int itemNo, String partName, String componentName) { this.itemNo = itemNo; this.partName = partName; this.componentName = componentName; }
        public int getItemNo() { return itemNo; }
        public String getPartName() { return partName; }
        public String getComponentName() { return componentName; }
    }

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
