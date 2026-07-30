USE BridgeInspectionDB;
GO

IF NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin')
BEGIN
    INSERT INTO users (username, password_hash, real_name, role, created_at)
    VALUES ('admin', '47c6623f1470d0c59bc484c3b825b8a1cbf9c6f9fc97865954ecebdca259c040', N'系统管理员', 'admin', GETDATE());
END
GO

IF NOT EXISTS (SELECT 1 FROM bridges WHERE bridge_no = 'B-001')
BEGIN
    INSERT INTO bridges (
      route_no, route_name, bridge_stake_no, bridge_no, bridge_name, crossed_road_name,
      crossed_road_stake_no, bridge_length, max_span, main_span_structure, bridge_type,
      road_grade, bridge_scale, maintenance_unit, built_date, design_unit, construction_unit,
      supervision_unit, maintenance_check_level, technical_condition_level, remark, created_at, updated_at
    )
    VALUES (
      'G001', N'示例高速公路', 'K12+345', 'B-001', N'示例大桥', N'示例连接通道',
      'K0+120', 86.50, 20.00, N'预应力混凝土连续箱梁', N'梁式桥',
      N'一级公路', N'大桥', N'某公路养护中心', '2026-05-01', N'示例设计院', N'示例施工单位',
      N'示例监理单位', N'一级', N'1类', N'示例数据，用于系统演示。', GETDATE(), GETDATE()
    );
END
GO
