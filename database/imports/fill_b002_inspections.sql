/* Complete the B-002 demonstration inspection forms with field-appropriate values. */
USE BridgeInspectionDB;
GO
SET XACT_ABORT ON;
BEGIN TRANSACTION;
BEGIN TRY
    DECLARE @bridgeId INT = (SELECT id FROM bridges WHERE bridge_no=N'B-002');
    DECLARE @initialId INT = (SELECT TOP 1 id FROM initial_inspections WHERE bridge_id=@bridgeId ORDER BY id);
    DECLARE @periodicId INT = (SELECT TOP 1 id FROM periodic_inspections WHERE bridge_id=@bridgeId ORDER BY id);
    IF @bridgeId IS NULL OR @initialId IS NULL OR @periodicId IS NULL
        THROW 51001, N'未找到 B-002 的桥梁、初始检查或定期检查记录。', 1;

    UPDATE initial_inspections SET
      organization_name=N'示范区公路事业发展中心', handover_date=N'2014-10-18', inspection_date=N'2014-11-06', weather_temperature=N'晴，气温 18℃，相对湿度 55%',
      structure_form=N'上部：预应力混凝土简支 T 梁；下部：柱式桥墩、桩基础', span_combination=N'4×24.0m', construction_method=N'预制 T 梁吊装法',
      construction_repair_info=N'无返工、维修或加固记录', reinforcement_info=N'不适用（新建桥梁，未实施加固改造）', archive_missing_repair_info=N'不适用（档案资料齐全）',
      deck_elevation=N'左幅：36.782m；右幅：36.776m', arch_axis=N'不适用（梁式桥）', main_cable_alignment=N'不适用（梁式桥）',
      pier_abutment_anchor_elevation=N'桥墩顶高程：31.260m；桥台顶高程：32.010m', pier_tower_inclination=N'桥墩倾斜率≤1/5000，满足要求',
      tower_displacement_elevation=N'不适用（无索塔）', arch_abutment_anchor_displacement=N'不适用（无拱座、锚碇）', cable_clamp_bolt_force=N'不适用（无主缆及索夹）',
      underwater_foundation=N'无水中基础', stay_cable_or_hanger_force=N'不适用（无斜拉索、吊杆）', bearing_component_size=N'T 梁高 1.60m、梁宽 2.40m，尺寸符合设计',
      material_strength=N'C50 混凝土；HRB400 钢筋，强度满足设计要求', cover_thickness=N'保护层实测 42mm，满足设计要求',
      concrete_filled_steel_tube_density=N'不适用（无钢管混凝土构件）', static_load_test_result=N'静载挠度及应变校验合格', dynamic_load_test_result=N'动载冲击系数满足规范要求',
      recorder=N'李工', bridge_engineer=N'王桥梁工程师', inspection_agency=N'示范桥梁检测中心', updated_at=GETDATE()
    WHERE id=@initialId;

    UPDATE periodic_inspections SET
      organization_name=N'示范区公路事业发展中心', last_repair_date=N'2025-10-15', last_inspection_date=N'2025-07-10', current_inspection_date=N'2026-07-14',
      weather_temperature=N'多云，气温 29℃，相对湿度 68%', technical_condition_level=N'1类', clean_condition=N'桥面及排水孔清洁，无明显积水',
      preventive_repair_condition=N'2025 年已完成伸缩缝清理及泄水孔疏通', recorder=N'李工', responsible_person=N'王桥梁工程师', next_inspection_date=N'2027-07-14', updated_at=GETDATE()
    WHERE id=@periodicId;

    UPDATE periodic_inspection_items SET
      score=CASE item_no WHEN 1 THEN 1.00 WHEN 3 THEN 1.00 WHEN 14 THEN 1.00 ELSE 0.00 END,
      defect_type=CASE item_no
        WHEN 1 THEN N'局部轻微磨耗'
        WHEN 3 THEN N'泄水孔轻微淤塞'
        WHEN 14 THEN N'表面轻微锈蚀'
        ELSE N'未发现明显缺损'
      END,
      defect_position=CASE item_no
        WHEN 1 THEN N'K18+260～K18+280 右侧车道'
        WHEN 3 THEN N'第 2 跨右侧泄水孔'
        WHEN 14 THEN N'2 号桥墩左侧支座'
        ELSE N'全桥抽检'
      END,
      defect_range=CASE item_no
        WHEN 1 THEN N'约 2m²'
        WHEN 3 THEN N'1 处'
        WHEN 14 THEN N'1 个支座'
        ELSE N'抽检范围内'
      END,
      photo_reference=N'', worst_component=CASE WHEN item_no IN (1,3,14) THEN N'该构件' ELSE N'无' END,
      maintenance_suggestion=CASE item_no
        WHEN 1 THEN N'下次养护时进行局部罩面修补'
        WHEN 3 THEN N'本月内清理泄水孔并复查排水'
        WHEN 14 THEN N'除锈、防腐并跟踪观察'
        ELSE N'保持日常养护和巡查'
      END,
      need_special_inspection=CAST(0 AS BIT)
    WHERE periodic_inspection_id=@periodicId;

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
GO
