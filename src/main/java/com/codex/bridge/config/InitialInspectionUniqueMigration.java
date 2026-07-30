package com.codex.bridge.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Ensures the business rule that each bridge has one initial inspection. */
@Component
public class InitialInspectionUniqueMigration implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    public InitialInspectionUniqueMigration(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbc.execute("""
            IF NOT EXISTS (
                SELECT 1 FROM sys.indexes
                WHERE name = 'UX_initial_inspections_bridge_id'
                  AND object_id = OBJECT_ID('initial_inspections')
            )
            BEGIN
                CREATE UNIQUE INDEX UX_initial_inspections_bridge_id
                    ON initial_inspections(bridge_id);
            END
        """);
    }
}
