USE BridgeInspectionDB;
GO

/* Preserve the numbered Appendix B/C bridge headers at the time of inspection. */
IF COL_LENGTH('initial_inspections', 'route_no_snapshot') IS NULL ALTER TABLE initial_inspections ADD route_no_snapshot NVARCHAR(100) NULL;
IF COL_LENGTH('initial_inspections', 'route_name_snapshot') IS NULL ALTER TABLE initial_inspections ADD route_name_snapshot NVARCHAR(200) NULL;
IF COL_LENGTH('initial_inspections', 'bridge_stake_no_snapshot') IS NULL ALTER TABLE initial_inspections ADD bridge_stake_no_snapshot NVARCHAR(100) NULL;
IF COL_LENGTH('initial_inspections', 'bridge_no_snapshot') IS NULL ALTER TABLE initial_inspections ADD bridge_no_snapshot NVARCHAR(100) NULL;
IF COL_LENGTH('initial_inspections', 'bridge_name_snapshot') IS NULL ALTER TABLE initial_inspections ADD bridge_name_snapshot NVARCHAR(200) NULL;
IF COL_LENGTH('initial_inspections', 'crossed_road_name_snapshot') IS NULL ALTER TABLE initial_inspections ADD crossed_road_name_snapshot NVARCHAR(200) NULL;
IF COL_LENGTH('initial_inspections', 'crossed_road_stake_no_snapshot') IS NULL ALTER TABLE initial_inspections ADD crossed_road_stake_no_snapshot NVARCHAR(100) NULL;
IF COL_LENGTH('initial_inspections', 'bridge_length_snapshot') IS NULL ALTER TABLE initial_inspections ADD bridge_length_snapshot NVARCHAR(50) NULL;
IF COL_LENGTH('initial_inspections', 'max_span_snapshot') IS NULL ALTER TABLE initial_inspections ADD max_span_snapshot NVARCHAR(50) NULL;
IF COL_LENGTH('initial_inspections', 'design_unit_snapshot') IS NULL ALTER TABLE initial_inspections ADD design_unit_snapshot NVARCHAR(200) NULL;
IF COL_LENGTH('initial_inspections', 'construction_unit_snapshot') IS NULL ALTER TABLE initial_inspections ADD construction_unit_snapshot NVARCHAR(200) NULL;
IF COL_LENGTH('initial_inspections', 'maintenance_unit_snapshot') IS NULL ALTER TABLE initial_inspections ADD maintenance_unit_snapshot NVARCHAR(200) NULL;
GO

IF COL_LENGTH('periodic_inspections', 'route_no_snapshot') IS NULL ALTER TABLE periodic_inspections ADD route_no_snapshot NVARCHAR(100) NULL;
IF COL_LENGTH('periodic_inspections', 'route_name_snapshot') IS NULL ALTER TABLE periodic_inspections ADD route_name_snapshot NVARCHAR(200) NULL;
IF COL_LENGTH('periodic_inspections', 'bridge_stake_no_snapshot') IS NULL ALTER TABLE periodic_inspections ADD bridge_stake_no_snapshot NVARCHAR(100) NULL;
IF COL_LENGTH('periodic_inspections', 'bridge_no_snapshot') IS NULL ALTER TABLE periodic_inspections ADD bridge_no_snapshot NVARCHAR(100) NULL;
IF COL_LENGTH('periodic_inspections', 'bridge_name_snapshot') IS NULL ALTER TABLE periodic_inspections ADD bridge_name_snapshot NVARCHAR(200) NULL;
IF COL_LENGTH('periodic_inspections', 'crossed_road_name_snapshot') IS NULL ALTER TABLE periodic_inspections ADD crossed_road_name_snapshot NVARCHAR(200) NULL;
IF COL_LENGTH('periodic_inspections', 'bridge_length_snapshot') IS NULL ALTER TABLE periodic_inspections ADD bridge_length_snapshot NVARCHAR(50) NULL;
IF COL_LENGTH('periodic_inspections', 'main_span_structure_snapshot') IS NULL ALTER TABLE periodic_inspections ADD main_span_structure_snapshot NVARCHAR(200) NULL;
IF COL_LENGTH('periodic_inspections', 'max_span_snapshot') IS NULL ALTER TABLE periodic_inspections ADD max_span_snapshot NVARCHAR(50) NULL;
IF COL_LENGTH('periodic_inspections', 'maintenance_unit_snapshot') IS NULL ALTER TABLE periodic_inspections ADD maintenance_unit_snapshot NVARCHAR(200) NULL;
IF COL_LENGTH('periodic_inspections', 'built_date_snapshot') IS NULL ALTER TABLE periodic_inspections ADD built_date_snapshot NVARCHAR(50) NULL;
GO
