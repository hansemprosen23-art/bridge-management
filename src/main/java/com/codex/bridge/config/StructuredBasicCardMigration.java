package com.codex.bridge.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Adds the tables used by the JTG 5120-2021 Appendix A basic card without
 * rebuilding the database or removing legacy card text.
 */
@Component
public class StructuredBasicCardMigration implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    public StructuredBasicCardMigration(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbc.execute("""
            IF OBJECT_ID('bridge_basic_card_values', 'U') IS NULL
            BEGIN
                CREATE TABLE bridge_basic_card_values (
                    id INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
                    bridge_basic_card_id INT NOT NULL,
                    field_code NVARCHAR(80) NOT NULL,
                    field_value NVARCHAR(MAX) NULL,
                    updated_at DATETIME NOT NULL DEFAULT GETDATE(),
                    CONSTRAINT FK_basic_card_values_card FOREIGN KEY (bridge_basic_card_id)
                        REFERENCES bridge_basic_cards(id)
                );
            END
            IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'UX_basic_card_values_card_field'
                           AND object_id = OBJECT_ID('bridge_basic_card_values'))
            BEGIN
                CREATE UNIQUE INDEX UX_basic_card_values_card_field
                    ON bridge_basic_card_values(bridge_basic_card_id, field_code);
            END
        """);
        jdbc.execute("""
            IF OBJECT_ID('bridge_basic_card_assessments', 'U') IS NULL
            BEGIN
                CREATE TABLE bridge_basic_card_assessments (
                    id INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
                    bridge_basic_card_id INT NOT NULL,
                    assessment_date NVARCHAR(30) NULL,
                    inspection_type NVARCHAR(100) NULL,
                    assessment_result NVARCHAR(MAX) NULL,
                    action_plan NVARCHAR(MAX) NULL,
                    next_assessment_date NVARCHAR(30) NULL,
                    sort_order INT NOT NULL DEFAULT 0,
                    CONSTRAINT FK_basic_card_assessments_card FOREIGN KEY (bridge_basic_card_id)
                        REFERENCES bridge_basic_cards(id)
                );
            END
        """);
        jdbc.execute("""
            IF OBJECT_ID('bridge_basic_card_treatments', 'U') IS NULL
            BEGIN
                CREATE TABLE bridge_basic_card_treatments (
                    id INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
                    bridge_basic_card_id INT NOT NULL,
                    treatment_period NVARCHAR(100) NULL,
                    treatment_type NVARCHAR(100) NULL,
                    treatment_reason NVARCHAR(MAX) NULL,
                    treatment_scope NVARCHAR(MAX) NULL,
                    cost_amount NVARCHAR(50) NULL,
                    funding_source NVARCHAR(100) NULL,
                    owner_unit NVARCHAR(200) NULL,
                    design_unit NVARCHAR(200) NULL,
                    construction_unit NVARCHAR(200) NULL,
                    supervision_unit NVARCHAR(200) NULL,
                    quality_assessment NVARCHAR(MAX) NULL,
                    sort_order INT NOT NULL DEFAULT 0,
                    CONSTRAINT FK_basic_card_treatments_card FOREIGN KEY (bridge_basic_card_id)
                        REFERENCES bridge_basic_cards(id)
                );
            END
        """);
    }
}
