package com.codex.bridge.util;

import java.util.StringJoiner;

public final class SqlConstants {
    public static final String[] BRIDGE_FIELDS = {
        "route_no", "route_name", "bridge_stake_no", "bridge_no", "bridge_name",
        "crossed_road_name", "crossed_road_stake_no", "bridge_length", "max_span",
        "main_span_structure", "bridge_type", "road_grade", "bridge_scale",
        "maintenance_unit", "built_date", "design_unit", "construction_unit",
        "supervision_unit", "maintenance_check_level", "technical_condition_level", "remark"
    };

    private SqlConstants() {}

    public static String bridgeInsertSql() {
        StringJoiner columns = new StringJoiner(", ");
        StringJoiner placeholders = new StringJoiner(", ");
        for (String field : BRIDGE_FIELDS) {
            columns.add(field);
            placeholders.add("?");
        }
        return "INSERT INTO bridges (" + columns + ", created_at, updated_at) VALUES (" + placeholders + ", GETDATE(), GETDATE())";
    }

    public static String bridgeUpdateSql() {
        StringJoiner assignments = new StringJoiner(", ");
        for (String field : BRIDGE_FIELDS) {
            assignments.add(field + "=?");
        }
        return "UPDATE bridges SET " + assignments + ", updated_at=GETDATE() WHERE id=?";
    }
}
