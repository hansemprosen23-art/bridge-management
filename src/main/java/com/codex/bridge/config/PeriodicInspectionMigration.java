package com.codex.bridge.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Adds the Appendix C photo reference column without rebuilding existing data. */
@Component
public class PeriodicInspectionMigration implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    public PeriodicInspectionMigration(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbc.execute("""
            IF COL_LENGTH('periodic_inspection_items', 'photo_reference') IS NULL
            BEGIN
                ALTER TABLE periodic_inspection_items ADD photo_reference NVARCHAR(500) NULL;
            END
        """);
    }
}
