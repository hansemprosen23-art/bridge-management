package com.codex.bridge.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Adds Appendix B/C bridge-header snapshots without replacing existing records. */
@Component
public class InspectionHeaderSnapshotMigration implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    public InspectionHeaderSnapshotMigration(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        addInitialColumns();
        addPeriodicColumns();
    }

    private void addInitialColumns() {
        addColumn("initial_inspections", "route_no_snapshot", "NVARCHAR(100)");
        addColumn("initial_inspections", "route_name_snapshot", "NVARCHAR(200)");
        addColumn("initial_inspections", "bridge_stake_no_snapshot", "NVARCHAR(100)");
        addColumn("initial_inspections", "bridge_no_snapshot", "NVARCHAR(100)");
        addColumn("initial_inspections", "bridge_name_snapshot", "NVARCHAR(200)");
        addColumn("initial_inspections", "crossed_road_name_snapshot", "NVARCHAR(200)");
        addColumn("initial_inspections", "crossed_road_stake_no_snapshot", "NVARCHAR(100)");
        addColumn("initial_inspections", "bridge_length_snapshot", "NVARCHAR(50)");
        addColumn("initial_inspections", "max_span_snapshot", "NVARCHAR(50)");
        addColumn("initial_inspections", "design_unit_snapshot", "NVARCHAR(200)");
        addColumn("initial_inspections", "construction_unit_snapshot", "NVARCHAR(200)");
        addColumn("initial_inspections", "maintenance_unit_snapshot", "NVARCHAR(200)");
    }

    private void addPeriodicColumns() {
        addColumn("periodic_inspections", "route_no_snapshot", "NVARCHAR(100)");
        addColumn("periodic_inspections", "route_name_snapshot", "NVARCHAR(200)");
        addColumn("periodic_inspections", "bridge_stake_no_snapshot", "NVARCHAR(100)");
        addColumn("periodic_inspections", "bridge_no_snapshot", "NVARCHAR(100)");
        addColumn("periodic_inspections", "bridge_name_snapshot", "NVARCHAR(200)");
        addColumn("periodic_inspections", "crossed_road_name_snapshot", "NVARCHAR(200)");
        addColumn("periodic_inspections", "bridge_length_snapshot", "NVARCHAR(50)");
        addColumn("periodic_inspections", "main_span_structure_snapshot", "NVARCHAR(200)");
        addColumn("periodic_inspections", "max_span_snapshot", "NVARCHAR(50)");
        addColumn("periodic_inspections", "maintenance_unit_snapshot", "NVARCHAR(200)");
        addColumn("periodic_inspections", "built_date_snapshot", "NVARCHAR(50)");
    }

    private void addColumn(String table, String column, String definition) {
        jdbc.execute("IF COL_LENGTH('" + table + "', '" + column + "') IS NULL ALTER TABLE " + table + " ADD " + column + " " + definition + " NULL;");
    }
}
