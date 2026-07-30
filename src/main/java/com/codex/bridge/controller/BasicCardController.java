package com.codex.bridge.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/basic-cards")
public class BasicCardController {
    private static final Map<String, String> BRIDGE_DEFAULT_FIELDS = Map.ofEntries(
        Map.entry("route_no", "route_no"),
        Map.entry("route_name", "route_name"),
        Map.entry("road_grade", "road_grade"),
        Map.entry("bridge_no", "bridge_no"),
        Map.entry("bridge_name", "bridge_name"),
        Map.entry("bridge_stake_no", "bridge_stake_no"),
        Map.entry("crossed_road_name", "crossed_road_name"),
        Map.entry("crossed_road_stake_no", "crossed_road_stake_no"),
        Map.entry("built_date", "built_date"),
        Map.entry("design_unit", "design_unit"),
        Map.entry("construction_unit", "construction_unit"),
        Map.entry("supervision_unit", "supervision_unit"),
        Map.entry("maintenance_unit", "maintenance_unit"),
        Map.entry("bridge_length", "bridge_length"),
        Map.entry("structure_system", "bridge_type"),
        Map.entry("main_girder", "main_span_structure")
    );

    private static final List<CardSection> SECTIONS = List.of(
        section("A、B 行政识别数据",
            field("administrative_area_code", "A", "桥梁所处行政区划代码"),
            field("route_no", "1", "路线编号"), field("route_name", "2", "路线名称"),
            field("road_grade", "3", "路线等级"), field("bridge_no", "4", "桥梁编号"),
            field("bridge_name", "5", "桥梁名称"), field("bridge_stake_no", "6", "桥位桩号"),
            field("function_type", "7", "功能类型（公路、公铁两用）"),
            field("crossed_road_name", "8", "被跨越道路（通道）名称"),
            field("crossed_road_stake_no", "9", "被跨越道路（通道）桩号"),
            field("design_load", "10", "设计荷载"), field("bridge_grade", "11", "桥梁坡度"),
            field("curve_radius", "12", "桥梁平曲线半径"), field("built_date", "13", "建成时间"),
            field("design_unit", "14", "设计单位"), field("construction_unit", "15", "施工单位"),
            field("supervision_unit", "16", "监理单位"), field("owner_unit", "17", "业主单位"),
            field("maintenance_unit", "18", "管养单位")
        ),
        section("C 桥梁技术指标",
            field("bridge_length", "19", "桥梁全长（m）"), field("deck_total_width", "20", "桥面总宽（m）"),
            field("lane_width", "21", "车道宽度（m）"), field("sidewalk_width", "22", "人行道宽度（m）"),
            field("barrier_height", "23", "护栏或防撞墙高度（m）"), field("median_width", "24", "中央分隔带宽度（m）"),
            field("deck_standard_clearance", "25", "桥面标准净空（m）"), field("deck_actual_clearance", "26", "桥面实际净空（m）"),
            field("navigation_standard_clearance", "27", "桥下通航等级及标准净空（m）"),
            field("under_bridge_clearance", "28", "桥下实际净空（m）"), field("approach_total_width", "29", "引道总宽（m）"),
            field("approach_alignment_radius", "30", "引道线形或曲线半径（m）"),
            field("design_flood_frequency_level", "31", "设计洪水频率及其水位"), field("historical_flood_level", "32", "历史洪水位"),
            field("design_seismic_peak_acceleration", "33", "设计地震动峰值加速度系数"),
            field("deck_elevation", "34", "桥面高程（m，可按测点填写）", true)
        ),
        section("D 桥梁结构信息",
            field("span_configuration", "35", "桥梁分孔（m，可按孔号填写）", true),
            field("structure_system", "36", "结构体系（可按种类填写）", true),
            field("main_girder", "37", "主梁", true), field("main_arch_ring", "38", "主拱圈", true),
            field("tower", "39", "桥（索）塔", true), field("arch_superstructure", "40", "拱上建筑", true),
            field("main_cable", "41", "主缆", true), field("stay_cables", "42", "斜拉索（含索力，可按索号填写）", true),
            field("hanger_rods", "43", "吊杆（含索力，可按吊杆号填写）", true),
            field("tie_rods", "44", "系杆（含索力）", true), field("deck_pavement", "45", "桥面铺装", true),
            field("expansion_joint", "46", "伸缩缝（可按孔号填写）", true), field("sidewalk_curb", "47", "人行道、路缘", true),
            field("railings_barriers", "48", "栏杆、护栏（可按部位填写）", true), field("lighting_signage", "49", "照明、标志", true),
            field("abutments", "50", "桥台（可按桥台号填写）", true), field("piers", "51", "桥墩（可按桥墩号填写）", true),
            field("cone_slope", "52", "锥坡、护坡", true), field("wing_ear_walls", "53", "翼墙、耳墙", true),
            field("foundations", "54", "基础", true), field("anchorages", "55", "锚碇（可按锚碇号填写）", true),
            field("bearings", "56", "支座", true), field("collision_protection", "57", "桥梁防撞设施", true),
            field("navigation_aids_drainage", "58", "航标及排水系统", true), field("regulation_structures", "59", "调治构造物", true)
        ),
        section("E 桥梁档案资料",
            field("design_drawings", "60", "设计图纸（全、不全或无）"), field("design_documents", "61", "设计文件（全、不全或无）"),
            field("completion_drawings", "62", "竣工图纸（全、不全或无）"),
            field("construction_documents_defect_treatment", "63", "施工文件（含施工缺陷处理）"),
            field("acceptance_documents", "64", "验收文件（全、不全或无）"), field("administrative_approvals", "65", "行政审批文件（全、不全或无）"),
            field("periodic_inspection_materials", "66", "定期检查资料（全、不全或无）"), field("special_inspection_materials", "67", "特殊检查资料（全、不全或无）"),
            field("repair_reinforcement_materials", "68", "历次维修、加固资料（全、不全或无）"),
            field("other_archives", "69", "其他档案（计算书、专题研究、地质水文勘测等）", true),
            field("archive_format", "70", "档案形式（纸质、电子文件）"), field("archive_created_at", "71", "建档时间（年/月）")
        ),
        section("H 需要说明的事项",
            field("explanatory_notes", "88", "需要说明的事项（含桥梁管养单位变更情况）", true)
        ),
        section("I 其他",
            field("bridge_overall_photo", "89", "桥梁总体照片（附件编号或说明）"), field("bridge_front_photo", "90", "桥梁正面照片（附件编号或说明）"),
            field("bridge_engineer", "91", "桥梁工程师"), field("card_filler", "92", "填卡人"), field("card_fill_date", "93", "填卡日期（年-月-日）")
        )
    );

    private final JdbcTemplate jdbc;

    public BasicCardController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/bridge/{bridgeId}")
    public String detail(@PathVariable int bridgeId, Model model) {
        loadCardModel(bridgeId, model);
        model.addAttribute("title", "桥梁基本状况卡片");
        return "basicCards/detail";
    }

    @GetMapping("/bridge/{bridgeId}/edit")
    public String edit(@PathVariable int bridgeId, Model model) {
        loadCardModel(bridgeId, model);
        model.addAttribute("title", "桥梁基本状况卡片");
        return "basicCards/form";
    }

    @PostMapping("/bridge/{bridgeId}")
    @Transactional
    public String save(@PathVariable int bridgeId, HttpServletRequest request, RedirectAttributes redirect) {
        Map<String, Object> card = findCard(bridgeId);
        int cardId;
        String cardNo = value(request.getParameter("card_no"));
        if (card == null) {
            jdbc.update("""
                INSERT INTO bridge_basic_cards (bridge_id, card_no, created_at, updated_at)
                VALUES (?, ?, GETDATE(), GETDATE())
            """, bridgeId, cardNo);
            cardId = jdbc.queryForObject("SELECT TOP 1 id FROM bridge_basic_cards WHERE bridge_id = ? ORDER BY id DESC", Integer.class, bridgeId);
        } else {
            cardId = ((Number) card.get("id")).intValue();
            jdbc.update("UPDATE bridge_basic_cards SET card_no=?, updated_at=GETDATE() WHERE id=?", cardNo, cardId);
        }

        for (CardSection section : SECTIONS) {
            for (CardField field : section.getFields()) {
                saveField(cardId, field.getCode(), value(request.getParameter(field.getCode())));
            }
        }
        replaceAssessments(cardId, request);
        replaceTreatments(cardId, request);

        redirect.addFlashAttribute("flashType", "success");
        redirect.addFlashAttribute("flashMessage", "已按 JTG 5120-2021 附录 A 的结构化字段保存基本状况卡片。");
        return "redirect:/basic-cards/bridge/" + bridgeId;
    }

    private void loadCardModel(int bridgeId, Model model) {
        Map<String, Object> bridge = jdbc.queryForMap("SELECT * FROM bridges WHERE id = ?", bridgeId);
        Map<String, Object> card = findCard(bridgeId);
        Map<String, String> values = card == null ? new HashMap<>() : loadValues(((Number) card.get("id")).intValue());

        model.addAttribute("bridge", bridge);
        model.addAttribute("card", card == null ? emptyCard() : card);
        model.addAttribute("sections", populatedSections(values, bridge));
        model.addAttribute("assessments", card == null ? List.of(emptyAssessment()) : rows("SELECT assessment_date, inspection_type, assessment_result, action_plan, next_assessment_date FROM bridge_basic_card_assessments WHERE bridge_basic_card_id=? ORDER BY sort_order, id", ((Number) card.get("id")).intValue(), this::emptyAssessment));
        model.addAttribute("treatments", card == null ? List.of(emptyTreatment()) : rows("SELECT treatment_period, treatment_type, treatment_reason, treatment_scope, cost_amount, funding_source, owner_unit, design_unit, construction_unit, supervision_unit, quality_assessment FROM bridge_basic_card_treatments WHERE bridge_basic_card_id=? ORDER BY sort_order, id", ((Number) card.get("id")).intValue(), this::emptyTreatment));
        model.addAttribute("legacyItems", legacyItems(card));
    }

    private List<Map<String, Object>> rows(String sql, int cardId, java.util.function.Supplier<Map<String, Object>> emptyRow) {
        List<Map<String, Object>> result = jdbc.queryForList(sql, cardId);
        return result.isEmpty() ? List.of(emptyRow.get()) : result;
    }

    private Map<String, Object> findCard(int bridgeId) {
        List<Map<String, Object>> cards = jdbc.queryForList("SELECT TOP 1 * FROM bridge_basic_cards WHERE bridge_id = ? ORDER BY id DESC", bridgeId);
        return cards.isEmpty() ? null : cards.get(0);
    }

    private Map<String, String> loadValues(int cardId) {
        Map<String, String> values = new HashMap<>();
        jdbc.query("SELECT field_code, field_value FROM bridge_basic_card_values WHERE bridge_basic_card_id=?",
            (RowCallbackHandler) rs -> values.put(rs.getString(1), rs.getString(2)), cardId);
        return values;
    }

    private List<CardSection> populatedSections(Map<String, String> values, Map<String, Object> bridge) {
        List<CardSection> result = new ArrayList<>();
        for (CardSection section : SECTIONS) {
            List<CardField> fields = new ArrayList<>();
            for (CardField field : section.getFields()) {
                String fieldValue = values.containsKey(field.getCode()) ? values.get(field.getCode()) : bridgeDefault(field.getCode(), bridge);
                fields.add(new CardField(field.getCode(), field.getNo(), field.getLabel(), field.isMultiline(), fieldValue));
            }
            result.add(new CardSection(section.getTitle(), fields));
        }
        return result;
    }

    private String bridgeDefault(String fieldCode, Map<String, Object> bridge) {
        String bridgeField = BRIDGE_DEFAULT_FIELDS.get(fieldCode);
        Object bridgeValue = bridgeField == null ? null : bridge.get(bridgeField);
        return bridgeValue == null ? "" : String.valueOf(bridgeValue);
    }

    private void saveField(int cardId, String code, String fieldValue) {
        int updated = jdbc.update("UPDATE bridge_basic_card_values SET field_value=?, updated_at=GETDATE() WHERE bridge_basic_card_id=? AND field_code=?", fieldValue, cardId, code);
        if (updated == 0) {
            jdbc.update("INSERT INTO bridge_basic_card_values (bridge_basic_card_id, field_code, field_value, updated_at) VALUES (?, ?, ?, GETDATE())", cardId, code, fieldValue);
        }
    }

    private void replaceAssessments(int cardId, HttpServletRequest request) {
        jdbc.update("DELETE FROM bridge_basic_card_assessments WHERE bridge_basic_card_id=?", cardId);
        String[] dates = request.getParameterValues("assessment_date");
        String[] types = request.getParameterValues("inspection_type");
        String[] results = request.getParameterValues("assessment_result");
        String[] plans = request.getParameterValues("action_plan");
        String[] nextDates = request.getParameterValues("next_assessment_date");
        int size = maxSize(dates, types, results, plans, nextDates);
        for (int i = 0; i < size; i++) {
            String date = at(dates, i), type = at(types, i), result = at(results, i), plan = at(plans, i), nextDate = at(nextDates, i);
            if (hasContent(date, type, result, plan, nextDate)) {
                jdbc.update("""
                    INSERT INTO bridge_basic_card_assessments
                    (bridge_basic_card_id, assessment_date, inspection_type, assessment_result, action_plan, next_assessment_date, sort_order)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                """, cardId, date, type, result, plan, nextDate, i + 1);
            }
        }
    }

    private void replaceTreatments(int cardId, HttpServletRequest request) {
        jdbc.update("DELETE FROM bridge_basic_card_treatments WHERE bridge_basic_card_id=?", cardId);
        String[] periods = request.getParameterValues("treatment_period");
        String[] types = request.getParameterValues("treatment_type");
        String[] reasons = request.getParameterValues("treatment_reason");
        String[] scopes = request.getParameterValues("treatment_scope");
        String[] costs = request.getParameterValues("cost_amount");
        String[] funds = request.getParameterValues("funding_source");
        String[] owners = request.getParameterValues("owner_unit");
        String[] designs = request.getParameterValues("treatment_design_unit");
        String[] constructions = request.getParameterValues("treatment_construction_unit");
        String[] supervisions = request.getParameterValues("treatment_supervision_unit");
        String[] qualities = request.getParameterValues("quality_assessment");
        int size = maxSize(periods, types, reasons, scopes, costs, funds, owners, designs, constructions, supervisions, qualities);
        for (int i = 0; i < size; i++) {
            String period = at(periods, i), type = at(types, i), reason = at(reasons, i), scope = at(scopes, i), cost = at(costs, i);
            String fund = at(funds, i), owner = at(owners, i), design = at(designs, i), construction = at(constructions, i);
            String supervision = at(supervisions, i), quality = at(qualities, i);
            if (hasContent(period, type, reason, scope, cost, fund, owner, design, construction, supervision, quality)) {
                jdbc.update("""
                    INSERT INTO bridge_basic_card_treatments
                    (bridge_basic_card_id, treatment_period, treatment_type, treatment_reason, treatment_scope, cost_amount,
                     funding_source, owner_unit, design_unit, construction_unit, supervision_unit, quality_assessment, sort_order)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, cardId, period, type, reason, scope, cost, fund, owner, design, construction, supervision, quality, i + 1);
            }
        }
    }

    private List<LegacyItem> legacyItems(Map<String, Object> card) {
        if (card == null) return List.of();
        List<LegacyItem> items = new ArrayList<>();
        addLegacy(items, "原行政识别数据", card.get("administrative_data"));
        addLegacy(items, "原技术指标数据", card.get("technical_index_data"));
        addLegacy(items, "原结构数据", card.get("structure_data"));
        addLegacy(items, "原档案资料", card.get("archive_data"));
        addLegacy(items, "原养护管理资料", card.get("maintenance_data"));
        addLegacy(items, "原备注", card.get("remark"));
        return items;
    }

    private void addLegacy(List<LegacyItem> items, String title, Object content) {
        if (content != null && !String.valueOf(content).isBlank()) items.add(new LegacyItem(title, String.valueOf(content)));
    }

    private Map<String, Object> emptyCard() {
        Map<String, Object> card = new HashMap<>();
        card.put("card_no", "");
        return card;
    }

    private Map<String, Object> emptyAssessment() {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("assessment_date", ""); row.put("inspection_type", ""); row.put("assessment_result", "");
        row.put("action_plan", ""); row.put("next_assessment_date", "");
        return row;
    }

    private Map<String, Object> emptyTreatment() {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("treatment_period", ""); row.put("treatment_type", ""); row.put("treatment_reason", "");
        row.put("treatment_scope", ""); row.put("cost_amount", ""); row.put("funding_source", ""); row.put("owner_unit", "");
        row.put("design_unit", ""); row.put("construction_unit", ""); row.put("supervision_unit", ""); row.put("quality_assessment", "");
        return row;
    }

    private String value(String source) { return source == null ? "" : source.trim(); }
    private String at(String[] values, int index) { return values != null && index < values.length ? value(values[index]) : ""; }
    private int maxSize(String[]... arrays) {
        int max = 0;
        for (String[] array : arrays) if (array != null) max = Math.max(max, array.length);
        return max;
    }
    private boolean hasContent(String... values) {
        for (String item : values) if (item != null && !item.isBlank()) return true;
        return false;
    }

    private static CardSection section(String title, CardField... fields) { return new CardSection(title, List.of(fields)); }
    private static CardField field(String code, String no, String label) { return field(code, no, label, false); }
    private static CardField field(String code, String no, String label, boolean multiline) { return new CardField(code, no, label, multiline, ""); }

    public static final class CardSection {
        private final String title;
        private final List<CardField> fields;
        public CardSection(String title, List<CardField> fields) { this.title = title; this.fields = fields; }
        public String getTitle() { return title; }
        public List<CardField> getFields() { return fields; }
    }

    public static final class CardField {
        private final String code, no, label, value;
        private final boolean multiline;
        public CardField(String code, String no, String label, boolean multiline, String value) {
            this.code = code; this.no = no; this.label = label; this.multiline = multiline; this.value = value == null ? "" : value;
        }
        public String getCode() { return code; }
        public String getNo() { return no; }
        public String getLabel() { return label; }
        public String getValue() { return value; }
        public boolean isMultiline() { return multiline; }
    }

    public static final class LegacyItem {
        private final String title, content;
        public LegacyItem(String title, String content) { this.title = title; this.content = content; }
        public String getTitle() { return title; }
        public String getContent() { return content; }
    }
}
