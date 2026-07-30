IF DB_ID('BridgeInspectionDB') IS NULL
BEGIN
    CREATE DATABASE BridgeInspectionDB;
END
GO

USE BridgeInspectionDB;
GO

IF OBJECT_ID('operation_logs', 'U') IS NOT NULL DROP TABLE operation_logs;
IF OBJECT_ID('attachments', 'U') IS NOT NULL DROP TABLE attachments;
IF OBJECT_ID('periodic_inspection_items', 'U') IS NOT NULL DROP TABLE periodic_inspection_items;
IF OBJECT_ID('periodic_inspections', 'U') IS NOT NULL DROP TABLE periodic_inspections;
IF OBJECT_ID('initial_inspections', 'U') IS NOT NULL DROP TABLE initial_inspections;
IF OBJECT_ID('bridge_basic_cards', 'U') IS NOT NULL DROP TABLE bridge_basic_cards;
IF OBJECT_ID('bridges', 'U') IS NOT NULL DROP TABLE bridges;
IF OBJECT_ID('users', 'U') IS NOT NULL DROP TABLE users;
GO

CREATE TABLE users (
    id INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    username NVARCHAR(50) NOT NULL UNIQUE,
    password_hash NVARCHAR(128) NOT NULL,
    real_name NVARCHAR(50) NOT NULL,
    role NVARCHAR(20) NOT NULL DEFAULT 'inspector',
    created_at DATETIME NOT NULL DEFAULT GETDATE()
);
GO

CREATE TABLE bridges (
    id INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    route_no NVARCHAR(50) NOT NULL,
    route_name NVARCHAR(100) NOT NULL,
    bridge_stake_no NVARCHAR(50) NULL,
    bridge_no NVARCHAR(50) NOT NULL,
    bridge_name NVARCHAR(100) NOT NULL,
    crossed_road_name NVARCHAR(100) NULL,
    crossed_road_stake_no NVARCHAR(50) NULL,
    bridge_length DECIMAL(10,2) NOT NULL DEFAULT 0,
    max_span DECIMAL(10,2) NOT NULL DEFAULT 0,
    main_span_structure NVARCHAR(100) NULL,
    bridge_type NVARCHAR(100) NULL,
    road_grade NVARCHAR(50) NULL,
    bridge_scale NVARCHAR(50) NULL,
    maintenance_unit NVARCHAR(100) NULL,
    built_date NVARCHAR(20) NULL,
    design_unit NVARCHAR(100) NULL,
    construction_unit NVARCHAR(100) NULL,
    supervision_unit NVARCHAR(100) NULL,
    maintenance_check_level NVARCHAR(20) NULL,
    technical_condition_level NVARCHAR(20) NULL,
    remark NVARCHAR(MAX) NULL,
    created_at DATETIME NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME NOT NULL DEFAULT GETDATE()
);
GO

CREATE INDEX IX_bridges_name ON bridges(bridge_name);
CREATE INDEX IX_bridges_no ON bridges(bridge_no);
GO

CREATE TABLE bridge_basic_cards (
    id INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    bridge_id INT NOT NULL,
    card_no NVARCHAR(50) NULL,
    administrative_data NVARCHAR(MAX) NULL,
    technical_index_data NVARCHAR(MAX) NULL,
    structure_data NVARCHAR(MAX) NULL,
    archive_data NVARCHAR(MAX) NULL,
    maintenance_data NVARCHAR(MAX) NULL,
    remark NVARCHAR(MAX) NULL,
    created_at DATETIME NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_bridge_basic_cards_bridges FOREIGN KEY (bridge_id) REFERENCES bridges(id)
);
GO

CREATE TABLE initial_inspections (
    id INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    bridge_id INT NOT NULL,
    route_no_snapshot NVARCHAR(100) NULL,
    route_name_snapshot NVARCHAR(200) NULL,
    bridge_stake_no_snapshot NVARCHAR(100) NULL,
    bridge_no_snapshot NVARCHAR(100) NULL,
    bridge_name_snapshot NVARCHAR(200) NULL,
    crossed_road_name_snapshot NVARCHAR(200) NULL,
    crossed_road_stake_no_snapshot NVARCHAR(100) NULL,
    bridge_length_snapshot NVARCHAR(50) NULL,
    max_span_snapshot NVARCHAR(50) NULL,
    design_unit_snapshot NVARCHAR(200) NULL,
    construction_unit_snapshot NVARCHAR(200) NULL,
    maintenance_unit_snapshot NVARCHAR(200) NULL,
    organization_name NVARCHAR(MAX) NULL,
    handover_date NVARCHAR(MAX) NULL,
    inspection_date NVARCHAR(MAX) NULL,
    weather_temperature NVARCHAR(MAX) NULL,
    structure_form NVARCHAR(MAX) NULL,
    span_combination NVARCHAR(MAX) NULL,
    construction_method NVARCHAR(MAX) NULL,
    construction_repair_info NVARCHAR(MAX) NULL,
    reinforcement_info NVARCHAR(MAX) NULL,
    archive_missing_repair_info NVARCHAR(MAX) NULL,
    deck_elevation NVARCHAR(MAX) NULL,
    arch_axis NVARCHAR(MAX) NULL,
    main_cable_alignment NVARCHAR(MAX) NULL,
    pier_abutment_anchor_elevation NVARCHAR(MAX) NULL,
    pier_tower_inclination NVARCHAR(MAX) NULL,
    tower_displacement_elevation NVARCHAR(MAX) NULL,
    arch_abutment_anchor_displacement NVARCHAR(MAX) NULL,
    cable_clamp_bolt_force NVARCHAR(MAX) NULL,
    underwater_foundation NVARCHAR(MAX) NULL,
    stay_cable_or_hanger_force NVARCHAR(MAX) NULL,
    bearing_component_size NVARCHAR(MAX) NULL,
    material_strength NVARCHAR(MAX) NULL,
    cover_thickness NVARCHAR(MAX) NULL,
    concrete_filled_steel_tube_density NVARCHAR(MAX) NULL,
    static_load_test_result NVARCHAR(MAX) NULL,
    dynamic_load_test_result NVARCHAR(MAX) NULL,
    recorder NVARCHAR(MAX) NULL,
    bridge_engineer NVARCHAR(MAX) NULL,
    inspection_agency NVARCHAR(MAX) NULL,
    created_at DATETIME NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_initial_inspections_bridges FOREIGN KEY (bridge_id) REFERENCES bridges(id)
);
GO

CREATE TABLE periodic_inspections (
    id INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    bridge_id INT NOT NULL,
    route_no_snapshot NVARCHAR(100) NULL,
    route_name_snapshot NVARCHAR(200) NULL,
    bridge_stake_no_snapshot NVARCHAR(100) NULL,
    bridge_no_snapshot NVARCHAR(100) NULL,
    bridge_name_snapshot NVARCHAR(200) NULL,
    crossed_road_name_snapshot NVARCHAR(200) NULL,
    bridge_length_snapshot NVARCHAR(50) NULL,
    main_span_structure_snapshot NVARCHAR(200) NULL,
    max_span_snapshot NVARCHAR(50) NULL,
    maintenance_unit_snapshot NVARCHAR(200) NULL,
    built_date_snapshot NVARCHAR(50) NULL,
    organization_name NVARCHAR(MAX) NULL,
    bridge_type_template NVARCHAR(MAX) NULL,
    last_repair_date NVARCHAR(MAX) NULL,
    last_inspection_date NVARCHAR(MAX) NULL,
    current_inspection_date NVARCHAR(MAX) NULL,
    weather_temperature NVARCHAR(MAX) NULL,
    technical_condition_level NVARCHAR(MAX) NULL,
    clean_condition NVARCHAR(MAX) NULL,
    preventive_repair_condition NVARCHAR(MAX) NULL,
    recorder NVARCHAR(MAX) NULL,
    responsible_person NVARCHAR(MAX) NULL,
    next_inspection_date NVARCHAR(MAX) NULL,
    created_at DATETIME NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_periodic_inspections_bridges FOREIGN KEY (bridge_id) REFERENCES bridges(id)
);
GO

CREATE TABLE periodic_inspection_items (
    id INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    periodic_inspection_id INT NOT NULL,
    item_no INT NOT NULL,
    part_name NVARCHAR(100) NULL,
    component_name NVARCHAR(100) NULL,
    score DECIMAL(5,2) NOT NULL DEFAULT 0,
    defect_type NVARCHAR(200) NULL,
    defect_position NVARCHAR(200) NULL,
    defect_range NVARCHAR(200) NULL,
    photo_reference NVARCHAR(500) NULL,
    worst_component NVARCHAR(100) NULL,
    maintenance_suggestion NVARCHAR(MAX) NULL,
    need_special_inspection BIT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_periodic_items_periodic FOREIGN KEY (periodic_inspection_id) REFERENCES periodic_inspections(id)
);
GO

CREATE TABLE attachments (
    id INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    related_type NVARCHAR(50) NOT NULL,
    related_id INT NOT NULL,
    file_name NVARCHAR(255) NOT NULL,
    file_path NVARCHAR(500) NOT NULL,
    file_type NVARCHAR(100) NULL,
    description NVARCHAR(500) NULL,
    uploaded_at DATETIME NOT NULL DEFAULT GETDATE()
);
GO

CREATE TABLE operation_logs (
    id INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    user_id INT NULL,
    operation_type NVARCHAR(50) NOT NULL,
    operation_content NVARCHAR(500) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_operation_logs_users FOREIGN KEY (user_id) REFERENCES users(id)
);
GO
