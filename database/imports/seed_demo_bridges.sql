/*
  Adds ten complete demonstration bridges (B-002 to B-011).
  This script is intentionally additive and leaves all existing data untouched.
*/
USE BridgeInspectionDB;
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;

BEGIN TRANSACTION;
BEGIN TRY
    IF EXISTS (SELECT 1 FROM bridges WHERE bridge_no BETWEEN N'B-002' AND N'B-011')
        THROW 51000, N'演示桥 B-002～B-011 已存在；为防止重复导入，操作已取消。', 1;

    DECLARE @seed TABLE (
        bridge_no NVARCHAR(50) PRIMARY KEY, route_no NVARCHAR(50), route_name NVARCHAR(100), bridge_stake_no NVARCHAR(50),
        bridge_name NVARCHAR(100), crossed_road_name NVARCHAR(100), crossed_road_stake_no NVARCHAR(50), bridge_length DECIMAL(10,2),
        max_span DECIMAL(10,2), main_span_structure NVARCHAR(100), bridge_type NVARCHAR(100), built_date NVARCHAR(20),
        template_code NVARCHAR(10), technical_level NVARCHAR(20), source_slot INT
    );
    INSERT INTO @seed VALUES
      (N'B-002',N'G201',N'清河公路',N'K18+260',N'清河梁桥',N'清河',N'K0+000', 96.00,24.00,N'预应力混凝土T梁',N'梁式桥',N'2014-10-18',N'C-1',N'1类',1),
      (N'B-003',N'G202',N'南岭大道',N'K42+780',N'南岭预应力梁桥',N'南岭沟谷',N'K3+120',158.00,40.00,N'预应力混凝土连续箱梁',N'梁式桥',N'2017-06-30',N'C-1',N'1类',2),
      (N'B-004',N'G203',N'云溪公路',N'K7+540',N'云溪板拱桥',N'云溪',N'K1+460',78.00,32.00,N'钢筋混凝土板拱',N'板拱桥',N'2012-09-15',N'C-2',N'1类',3),
      (N'B-005',N'G204',N'龙潭旅游路',N'K15+900',N'龙潭肋拱桥',N'龙潭河',N'K4+860',112.00,38.00,N'钢筋混凝土肋拱',N'肋拱桥',N'2015-11-08',N'C-2',N'1类',1),
      (N'B-006',N'G205',N'望江干线',N'K26+430',N'望江刚架拱桥',N'望江',N'K6+510',145.00,50.00,N'钢筋混凝土刚架拱',N'刚架拱桥',N'2016-05-20',N'C-3',N'1类',2),
      (N'B-007',N'G206',N'松林公路',N'K33+680',N'松林桁架拱桥',N'松林峡谷',N'K2+760',128.00,42.00,N'钢桁架拱',N'桁架拱桥',N'2018-08-12',N'C-3',N'1类',3),
      (N'B-008',N'G207',N'海湾环线',N'K9+350',N'海湾组合拱桥',N'海湾水道',N'K0+880',186.00,60.00,N'钢管混凝土组合拱',N'钢-混凝土组合拱桥',N'2019-12-28',N'C-4',N'1类',1),
      (N'B-009',N'G208',N'江城快速路',N'K51+240',N'江城斜拉桥',N'江城航道',N'K12+400',468.00,180.00,N'双塔双索面斜拉桥',N'斜拉桥',N'2020-10-16',N'C-5',N'2类',2),
      (N'B-010',N'G209',N'天河大道',N'K64+120',N'天河斜拉桥',N'天河',N'K8+600',526.00,220.00,N'独塔单索面斜拉桥',N'斜拉桥',N'2021-07-09',N'C-5',N'2类',3),
      (N'B-011',N'G210',N'远山省道',N'K88+560',N'远山悬索桥',N'远山峡谷',N'K16+200',638.00,260.00,N'双塔单跨悬索桥',N'悬索桥',N'2022-09-22',N'C-6',N'2类',1);

    DECLARE @bridges TABLE (bridge_id INT PRIMARY KEY, bridge_no NVARCHAR(50), template_code NVARCHAR(10), source_slot INT);
    INSERT INTO bridges (route_no,route_name,bridge_stake_no,bridge_no,bridge_name,crossed_road_name,crossed_road_stake_no,bridge_length,max_span,main_span_structure,bridge_type,road_grade,bridge_scale,maintenance_unit,built_date,design_unit,construction_unit,supervision_unit,maintenance_check_level,technical_condition_level,remark,created_at,updated_at)
    OUTPUT inserted.id,inserted.bridge_no,NULL,NULL INTO @bridges
    SELECT route_no,route_name,bridge_stake_no,bridge_no,bridge_name,crossed_road_name,crossed_road_stake_no,bridge_length,max_span,main_span_structure,bridge_type,N'一级公路',N'大型桥梁',N'示范区公路事业发展中心',built_date,N'华路桥梁设计院',N'路桥建设集团',N'交通工程监理有限公司',N'Ⅱ级',technical_level,N'系统演示数据，非实际桥梁档案。',GETDATE(),GETDATE()
    FROM @seed s;
    UPDATE b SET template_code=s.template_code,source_slot=s.source_slot
    FROM @bridges b JOIN @seed s ON s.bridge_no=b.bridge_no;

    DECLARE @cards TABLE (card_id INT PRIMARY KEY, bridge_id INT);
    INSERT INTO bridge_basic_cards (bridge_id,card_no,created_at,updated_at)
    OUTPUT inserted.id,inserted.bridge_id INTO @cards
    SELECT b.bridge_id,N'A-' + b.bridge_no,GETDATE(),GETDATE() FROM @bridges b;

    DECLARE @fields TABLE (field_code NVARCHAR(80) PRIMARY KEY);
    INSERT INTO @fields VALUES
      (N'administrative_area_code'),(N'route_no'),(N'route_name'),(N'road_grade'),(N'bridge_no'),(N'bridge_name'),(N'bridge_stake_no'),(N'function_type'),(N'crossed_road_name'),(N'crossed_road_stake_no'),(N'design_load'),(N'bridge_grade'),(N'curve_radius'),(N'built_date'),(N'design_unit'),(N'construction_unit'),(N'supervision_unit'),(N'owner_unit'),(N'maintenance_unit'),
      (N'bridge_length'),(N'deck_total_width'),(N'lane_width'),(N'sidewalk_width'),(N'barrier_height'),(N'median_width'),(N'deck_standard_clearance'),(N'deck_actual_clearance'),(N'navigation_standard_clearance'),(N'under_bridge_clearance'),(N'approach_total_width'),(N'approach_alignment_radius'),(N'design_flood_frequency_level'),(N'historical_flood_level'),(N'design_seismic_peak_acceleration'),(N'deck_elevation'),
      (N'span_configuration'),(N'structure_system'),(N'main_girder'),(N'main_arch_ring'),(N'tower'),(N'arch_superstructure'),(N'main_cable'),(N'stay_cables'),(N'hanger_rods'),(N'tie_rods'),(N'deck_pavement'),(N'expansion_joint'),(N'sidewalk_curb'),(N'railings_barriers'),(N'lighting_signage'),(N'abutments'),(N'piers'),(N'cone_slope'),(N'wing_ear_walls'),(N'foundations'),(N'anchorages'),(N'bearings'),(N'collision_protection'),(N'navigation_aids_drainage'),(N'regulation_structures'),
      (N'design_drawings'),(N'design_documents'),(N'completion_drawings'),(N'construction_documents_defect_treatment'),(N'acceptance_documents'),(N'administrative_approvals'),(N'periodic_inspection_materials'),(N'special_inspection_materials'),(N'repair_reinforcement_materials'),(N'other_archives'),(N'archive_format'),(N'archive_created_at'),(N'explanatory_notes'),(N'bridge_overall_photo'),(N'bridge_front_photo'),(N'bridge_engineer'),(N'card_filler'),(N'card_fill_date');

    INSERT INTO bridge_basic_card_values (bridge_basic_card_id,field_code,field_value,updated_at)
    SELECT c.card_id,f.field_code,
      CASE f.field_code
        WHEN N'administrative_area_code' THEN N'440100（演示）'
        WHEN N'route_no' THEN br.route_no WHEN N'route_name' THEN br.route_name WHEN N'road_grade' THEN br.road_grade
        WHEN N'bridge_no' THEN br.bridge_no WHEN N'bridge_name' THEN br.bridge_name WHEN N'bridge_stake_no' THEN br.bridge_stake_no
        WHEN N'function_type' THEN N'公路桥' WHEN N'crossed_road_name' THEN br.crossed_road_name WHEN N'crossed_road_stake_no' THEN br.crossed_road_stake_no
        WHEN N'design_load' THEN N'公路-I级' WHEN N'bridge_grade' THEN N'纵坡 1.0%' WHEN N'curve_radius' THEN N'R=1200m'
        WHEN N'built_date' THEN br.built_date WHEN N'design_unit' THEN br.design_unit WHEN N'construction_unit' THEN br.construction_unit WHEN N'supervision_unit' THEN br.supervision_unit
        WHEN N'owner_unit' THEN N'示范区交通运输局' WHEN N'maintenance_unit' THEN br.maintenance_unit
        WHEN N'bridge_length' THEN CONVERT(NVARCHAR(30),br.bridge_length) WHEN N'deck_total_width' THEN N'12.0m' WHEN N'lane_width' THEN N'2×3.75m'
        WHEN N'sidewalk_width' THEN N'2×1.50m' WHEN N'barrier_height' THEN N'1.10m' WHEN N'median_width' THEN N'不设'
        WHEN N'deck_standard_clearance' THEN N'5.0m' WHEN N'deck_actual_clearance' THEN N'5.2m' WHEN N'navigation_standard_clearance' THEN N'不通航'
        WHEN N'under_bridge_clearance' THEN N'满足设计要求' WHEN N'approach_total_width' THEN N'12.0m' WHEN N'approach_alignment_radius' THEN N'R=1200m'
        WHEN N'design_flood_frequency_level' THEN N'1/100，设计水位 18.50m' WHEN N'historical_flood_level' THEN N'17.80m' WHEN N'design_seismic_peak_acceleration' THEN N'0.10g'
        WHEN N'deck_elevation' THEN N'测点A：25.36m；测点B：25.34m' WHEN N'span_configuration' THEN N'按设计跨径组合布置；主跨 ' + CONVERT(NVARCHAR(30),br.max_span) + N'm'
        WHEN N'structure_system' THEN br.bridge_type WHEN N'main_girder' THEN br.main_span_structure
        WHEN N'main_arch_ring' THEN CASE WHEN br.bridge_type LIKE N'%拱桥%' THEN N'结构完整，演示数据' ELSE N'演示数据：不适用' END
        WHEN N'tower' THEN CASE WHEN br.bridge_type LIKE N'%斜拉%' OR br.bridge_type LIKE N'%悬索%' THEN N'混凝土索塔，状态正常（演示）' ELSE N'演示数据：不适用' END
        WHEN N'arch_superstructure' THEN CASE WHEN br.bridge_type LIKE N'%拱桥%' THEN N'拱上结构完整，演示数据' ELSE N'演示数据：不适用' END
        WHEN N'main_cable' THEN CASE WHEN br.bridge_type LIKE N'%悬索%' THEN N'主缆防护完好，索力满足设计（演示）' ELSE N'演示数据：不适用' END
        WHEN N'stay_cables' THEN CASE WHEN br.bridge_type LIKE N'%斜拉%' THEN N'斜拉索及锚具外观完好（演示）' ELSE N'演示数据：不适用' END
        WHEN N'hanger_rods' THEN CASE WHEN br.bridge_type LIKE N'%拱桥%' OR br.bridge_type LIKE N'%悬索%' THEN N'吊杆系统状态正常（演示）' ELSE N'演示数据：不适用' END
        WHEN N'tie_rods' THEN CASE WHEN br.bridge_type LIKE N'%组合拱%' THEN N'系杆及锚具状态正常（演示）' ELSE N'演示数据：不适用' END
        WHEN N'deck_pavement' THEN N'沥青混凝土铺装，状态正常（演示）' WHEN N'expansion_joint' THEN N'模数式伸缩缝，状态正常（演示）'
        WHEN N'sidewalk_curb' THEN N'人行道及路缘石完整（演示）' WHEN N'railings_barriers' THEN N'钢筋混凝土防撞护栏完整（演示）'
        WHEN N'lighting_signage' THEN N'照明、标志齐全（演示）' WHEN N'abutments' THEN N'桥台外观正常（演示）' WHEN N'piers' THEN N'桥墩外观正常（演示）'
        WHEN N'cone_slope' THEN N'锥坡、护坡稳定（演示）' WHEN N'wing_ear_walls' THEN N'翼墙、耳墙完整（演示）' WHEN N'foundations' THEN N'基础稳定（演示）'
        WHEN N'anchorages' THEN CASE WHEN br.bridge_type LIKE N'%悬索%' THEN N'锚碇外观正常（演示）' ELSE N'演示数据：不适用' END
        WHEN N'bearings' THEN N'支座工作正常（演示）' WHEN N'collision_protection' THEN N'防撞设施齐全（演示）'
        WHEN N'navigation_aids_drainage' THEN N'排水系统通畅；航标不适用（演示）' WHEN N'regulation_structures' THEN N'调治构造物不适用（演示）'
        WHEN N'design_drawings' THEN N'全' WHEN N'design_documents' THEN N'全' WHEN N'completion_drawings' THEN N'全' WHEN N'construction_documents_defect_treatment' THEN N'全'
        WHEN N'acceptance_documents' THEN N'全' WHEN N'administrative_approvals' THEN N'全' WHEN N'periodic_inspection_materials' THEN N'全'
        WHEN N'special_inspection_materials' THEN N'无' WHEN N'repair_reinforcement_materials' THEN N'无' WHEN N'other_archives' THEN N'地质、水文及计算书齐全（演示）'
        WHEN N'archive_format' THEN N'纸质+电子文件' WHEN N'archive_created_at' THEN N'2026/07' WHEN N'explanatory_notes' THEN N'系统演示数据，不作为实际工程依据。'
        WHEN N'bridge_overall_photo' THEN N'桥梁档案附件中的总体示意图（演示）' WHEN N'bridge_front_photo' THEN N'桥梁档案附件中的总体示意图（演示）'
        WHEN N'bridge_engineer' THEN N'演示桥梁工程师' WHEN N'card_filler' THEN N'系统管理员' WHEN N'card_fill_date' THEN N'2026-07-13'
        ELSE N'演示数据：状态正常'
      END,GETDATE()
    FROM @cards c JOIN bridges br ON br.id=c.bridge_id CROSS JOIN @fields f;

    INSERT INTO bridge_basic_card_assessments (bridge_basic_card_id,assessment_date,inspection_type,assessment_result,action_plan,next_assessment_date,sort_order)
    SELECT card_id,N'2026-07-13',N'定期检查',N'技术状况评定为 ' + br.technical_condition_level + N'（演示）',N'实施日常养护和巡查',N'2027-07-13',1 FROM @cards c JOIN bridges br ON br.id=c.bridge_id;
    INSERT INTO bridge_basic_card_treatments (bridge_basic_card_id,treatment_period,treatment_type,treatment_reason,treatment_scope,cost_amount,funding_source,owner_unit,design_unit,construction_unit,supervision_unit,quality_assessment,sort_order)
    SELECT card_id,N'2026-07',N'预防性养护',N'日常保洁与排水维护（演示）',N'全桥',N'2.00',N'养护经费',N'示范区交通运输局',br.design_unit,br.construction_unit,br.supervision_unit,N'合格（演示）',1 FROM @cards c JOIN bridges br ON br.id=c.bridge_id;

    INSERT INTO initial_inspections (bridge_id,route_no_snapshot,route_name_snapshot,bridge_stake_no_snapshot,bridge_no_snapshot,bridge_name_snapshot,crossed_road_name_snapshot,crossed_road_stake_no_snapshot,bridge_length_snapshot,max_span_snapshot,design_unit_snapshot,construction_unit_snapshot,maintenance_unit_snapshot,organization_name,handover_date,inspection_date,weather_temperature,structure_form,span_combination,construction_method,construction_repair_info,reinforcement_info,archive_missing_repair_info,deck_elevation,arch_axis,main_cable_alignment,pier_abutment_anchor_elevation,pier_tower_inclination,tower_displacement_elevation,arch_abutment_anchor_displacement,cable_clamp_bolt_force,underwater_foundation,stay_cable_or_hanger_force,bearing_component_size,material_strength,cover_thickness,concrete_filled_steel_tube_density,static_load_test_result,dynamic_load_test_result,recorder,bridge_engineer,inspection_agency,created_at,updated_at)
    SELECT br.id,br.route_no,br.route_name,br.bridge_stake_no,br.bridge_no,br.bridge_name,br.crossed_road_name,br.crossed_road_stake_no,CONVERT(NVARCHAR(50),br.bridge_length),CONVERT(NVARCHAR(50),br.max_span),br.design_unit,br.construction_unit,br.maintenance_unit,
      N'示范区公路事业发展中心',br.built_date,N'2026-06-18',N'晴，26℃',br.bridge_type,N'主跨 ' + CONVERT(NVARCHAR(30),br.max_span) + N'm，跨径组合满足设计',N'常规施工法（演示）',N'无返工、维修或加固记录',N'无加固改造记录',N'档案齐全',N'桥面高程满足设计（演示）',N'演示数据：不适用',CASE WHEN br.bridge_type LIKE N'%悬索%' THEN N'主缆线形正常（演示）' ELSE N'演示数据：不适用' END,N'墩台高程正常（演示）',N'墩台、索塔倾斜度满足要求（演示）',N'索塔变位正常（演示）',N'演示数据：不适用',N'演示数据：不适用',N'水中基础外观正常（演示）',N'演示数据：不适用',N'主要承重构件尺寸符合设计（演示）',N'材料强度满足设计（演示）',N'保护层厚度满足要求（演示）',N'演示数据：不适用',N'静载试验合格（演示）',N'动载试验合格（演示）',N'系统管理员',N'演示桥梁工程师',N'示范桥梁检测中心',GETDATE(),GETDATE()
    FROM bridges br JOIN @bridges b ON b.bridge_id=br.id;

    DECLARE @periodics TABLE (periodic_id INT PRIMARY KEY, bridge_id INT, template_code NVARCHAR(10));
    INSERT INTO periodic_inspections (bridge_id,route_no_snapshot,route_name_snapshot,bridge_stake_no_snapshot,bridge_no_snapshot,bridge_name_snapshot,crossed_road_name_snapshot,bridge_length_snapshot,main_span_structure_snapshot,max_span_snapshot,maintenance_unit_snapshot,built_date_snapshot,organization_name,bridge_type_template,last_repair_date,last_inspection_date,current_inspection_date,weather_temperature,technical_condition_level,clean_condition,preventive_repair_condition,recorder,responsible_person,next_inspection_date,created_at,updated_at)
    OUTPUT inserted.id,inserted.bridge_id,NULL INTO @periodics
    SELECT br.id,br.route_no,br.route_name,br.bridge_stake_no,br.bridge_no,br.bridge_name,br.crossed_road_name,CONVERT(NVARCHAR(50),br.bridge_length),br.main_span_structure,CONVERT(NVARCHAR(50),br.max_span),br.maintenance_unit,br.built_date,
      N'示范区公路事业发展中心',b.template_code,N'2025-10-15',N'2025-07-10',N'2026-07-13',N'晴，28℃',br.technical_condition_level,N'全桥清洁，排水通畅（演示）',N'日常养护按计划实施（演示）',N'系统管理员',N'演示桥梁工程师',N'2027-07-13',GETDATE(),GETDATE()
    FROM bridges br JOIN @bridges b ON b.bridge_id=br.id;
    UPDATE p SET template_code=b.template_code
    FROM @periodics p JOIN @bridges b ON b.bridge_id=p.bridge_id;

    DECLARE @components TABLE (template_code NVARCHAR(10), item_no INT, part_name NVARCHAR(100), component_name NVARCHAR(200), PRIMARY KEY(template_code,item_no));
    INSERT INTO @components VALUES
      (N'C-1',1,N'桥面系',N'桥面铺装'),(N'C-1',2,N'桥面系',N'伸缩装置'),(N'C-1',3,N'桥面系',N'排水系统'),(N'C-1',4,N'桥面系',N'人行道'),(N'C-1',5,N'桥面系',N'栏杆、护栏'),(N'C-1',6,N'桥面系',N'照明、标志'),(N'C-1',7,N'桥面系',N'桥路连接处'),(N'C-1',8,N'上部结构',N'主要承重构件'),(N'C-1',9,N'上部结构',N'一般构件'),(N'C-1',10,N'下部结构',N'桥墩及基础'),(N'C-1',11,N'下部结构',N'桥台及基础'),(N'C-1',12,N'下部结构',N'翼墙、耳墙'),(N'C-1',13,N'下部结构',N'锥坡、护坡'),(N'C-1',14,N'支座',N'支座'),(N'C-1',15,N'附属设施',N'防撞设施'),(N'C-1',16,N'附属设施',N'防雷设施'),(N'C-1',17,N'附属设施',N'防抛网、声屏障'),(N'C-1',18,N'附属设施',N'检修设施'),(N'C-1',19,N'附属设施',N'监测系统、永久观测点'),(N'C-1',20,N'附属设施',N'调治构造物'),(N'C-1',21,N'附属设施',N'其他'),
      (N'C-2',1,N'桥面系',N'桥面铺装'),(N'C-2',2,N'桥面系',N'伸缩装置'),(N'C-2',3,N'桥面系',N'排水系统'),(N'C-2',4,N'桥面系',N'人行道'),(N'C-2',5,N'桥面系',N'栏杆、护栏'),(N'C-2',6,N'桥面系',N'照明、标志'),(N'C-2',7,N'桥面系',N'桥路连接处'),(N'C-2',8,N'上部结构',N'主拱圈'),(N'C-2',9,N'上部结构',N'拱上结构'),(N'C-2',10,N'上部结构',N'桥面板'),(N'C-2',11,N'下部结构',N'桥墩及基础'),(N'C-2',12,N'下部结构',N'桥台及基础'),(N'C-2',13,N'下部结构',N'翼墙、耳墙'),(N'C-2',14,N'下部结构',N'锥坡、护坡'),(N'C-2',15,N'附属设施',N'防撞设施'),(N'C-2',16,N'附属设施',N'防雷设施'),(N'C-2',17,N'附属设施',N'防抛网、声屏障'),(N'C-2',18,N'附属设施',N'检修设施'),(N'C-2',19,N'附属设施',N'监测系统、永久观测点'),(N'C-2',20,N'附属设施',N'调治构造物'),(N'C-2',21,N'附属设施',N'其他'),
      (N'C-3',1,N'桥面系',N'桥面铺装'),(N'C-3',2,N'桥面系',N'伸缩装置'),(N'C-3',3,N'桥面系',N'排水系统'),(N'C-3',4,N'桥面系',N'人行道'),(N'C-3',5,N'桥面系',N'栏杆、护栏'),(N'C-3',6,N'桥面系',N'照明、标志'),(N'C-3',7,N'桥面系',N'桥路连接处'),(N'C-3',8,N'上部结构',N'拱片'),(N'C-3',9,N'上部结构',N'横向联结系'),(N'C-3',10,N'上部结构',N'桥面板'),(N'C-3',11,N'下部结构',N'桥墩及基础'),(N'C-3',12,N'下部结构',N'桥台及基础'),(N'C-3',13,N'下部结构',N'翼墙、耳墙'),(N'C-3',14,N'下部结构',N'锥坡、护坡'),(N'C-3',15,N'附属设施',N'防撞设施'),(N'C-3',16,N'附属设施',N'防雷设施'),(N'C-3',17,N'附属设施',N'防抛网、声屏障'),(N'C-3',18,N'附属设施',N'检修设施'),(N'C-3',19,N'附属设施',N'监测系统、永久观测点'),(N'C-3',20,N'附属设施',N'调治构造物'),(N'C-3',21,N'附属设施',N'其他'),
      (N'C-4',1,N'桥面系',N'桥面铺装'),(N'C-4',2,N'桥面系',N'伸缩装置'),(N'C-4',3,N'桥面系',N'排水系统'),(N'C-4',4,N'桥面系',N'人行道'),(N'C-4',5,N'桥面系',N'栏杆、护栏'),(N'C-4',6,N'桥面系',N'照明、标志'),(N'C-4',7,N'桥面系',N'桥路连接处'),(N'C-4',8,N'上部结构',N'拱肋'),(N'C-4',9,N'上部结构',N'横向联结系'),(N'C-4',10,N'上部结构',N'吊杆'),(N'C-4',11,N'上部结构',N'立柱'),(N'C-4',12,N'上部结构',N'系杆'),(N'C-4',13,N'上部结构',N'桥面板'),(N'C-4',14,N'上部结构',N'支座'),(N'C-4',15,N'下部结构',N'桥墩及基础'),(N'C-4',16,N'下部结构',N'桥台及基础'),(N'C-4',17,N'下部结构',N'翼墙、耳墙'),(N'C-4',18,N'下部结构',N'锥坡、护坡'),(N'C-4',19,N'附属设施',N'防撞设施'),(N'C-4',20,N'附属设施',N'防雷设施'),(N'C-4',21,N'附属设施',N'防抛网、声屏障'),(N'C-4',22,N'附属设施',N'检修设施'),(N'C-4',23,N'附属设施',N'监测系统、永久观测点'),(N'C-4',24,N'附属设施',N'调治构造物'),(N'C-4',25,N'附属设施',N'其他'),
      (N'C-5',1,N'桥面系',N'桥面铺装'),(N'C-5',2,N'桥面系',N'伸缩装置'),(N'C-5',3,N'桥面系',N'排水系统'),(N'C-5',4,N'桥面系',N'人行道'),(N'C-5',5,N'桥面系',N'栏杆、护栏'),(N'C-5',6,N'桥面系',N'照明、标志'),(N'C-5',7,N'桥面系',N'桥路连接处'),(N'C-5',8,N'上部结构',N'主梁'),(N'C-5',9,N'上部结构',N'斜拉索系统（斜拉索、锚具、拉索护套、减振装置等）'),(N'C-5',10,N'上部结构',N'索塔'),(N'C-5',11,N'上部结构',N'支座'),(N'C-5',12,N'下部结构',N'桥墩及基础'),(N'C-5',13,N'下部结构',N'桥台及基础'),(N'C-5',14,N'下部结构',N'翼墙、耳墙'),(N'C-5',15,N'下部结构',N'锥坡、护坡'),(N'C-5',16,N'附属设施',N'防撞设施'),(N'C-5',17,N'附属设施',N'防雷设施'),(N'C-5',18,N'附属设施',N'防抛网、声屏障'),(N'C-5',19,N'附属设施',N'检修设施'),(N'C-5',20,N'附属设施',N'监测系统、永久观测点'),(N'C-5',21,N'附属设施',N'调治构造物'),(N'C-5',22,N'附属设施',N'其他'),
      (N'C-6',1,N'桥面系',N'桥面铺装'),(N'C-6',2,N'桥面系',N'伸缩装置'),(N'C-6',3,N'桥面系',N'排水系统'),(N'C-6',4,N'桥面系',N'人行道'),(N'C-6',5,N'桥面系',N'栏杆、护栏'),(N'C-6',6,N'桥面系',N'照明、标志'),(N'C-6',7,N'桥面系',N'桥路连接处'),(N'C-6',8,N'上部结构',N'加劲梁'),(N'C-6',9,N'上部结构',N'索塔'),(N'C-6',10,N'上部结构',N'主缆'),(N'C-6',11,N'上部结构',N'索鞍'),(N'C-6',12,N'上部结构',N'索夹'),(N'C-6',13,N'上部结构',N'吊杆系统（吊杆、锚具、护套）'),(N'C-6',14,N'上部结构',N'锚碇'),(N'C-6',15,N'下部结构',N'墩身及基础'),(N'C-6',16,N'下部结构',N'散索鞍'),(N'C-6',17,N'下部结构',N'锚杆'),(N'C-6',18,N'下部结构',N'桥台及基础'),(N'C-6',19,N'下部结构',N'翼墙、耳墙'),(N'C-6',20,N'下部结构',N'锥坡、护坡'),(N'C-6',21,N'附属设施',N'防撞设施'),(N'C-6',22,N'附属设施',N'防雷设施'),(N'C-6',23,N'附属设施',N'防抛网、声屏障'),(N'C-6',24,N'附属设施',N'检修设施'),(N'C-6',25,N'附属设施',N'监测系统、永久观测点'),(N'C-6',26,N'附属设施',N'调治构造物'),(N'C-6',27,N'附属设施',N'其他');

    INSERT INTO periodic_inspection_items (periodic_inspection_id,item_no,part_name,component_name,score,defect_type,defect_position,defect_range,photo_reference,worst_component,maintenance_suggestion,need_special_inspection,created_at)
    SELECT p.periodic_id,c.item_no,c.part_name,c.component_name,CASE WHEN c.item_no=1 THEN 1.00 ELSE 0.00 END,
      CASE WHEN c.item_no=1 THEN N'局部污渍（演示）' ELSE N'未发现明显缺损' END,N'全桥抽检',N'抽检范围内',N'',N'无',N'日常养护、保持排水通畅（演示）',0,GETDATE()
    FROM @periodics p JOIN @components c ON c.template_code=p.template_code;

    COMMIT TRANSACTION;
    SELECT b.bridge_id,b.bridge_no,b.template_code,b.source_slot FROM @bridges b ORDER BY b.bridge_no;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
GO
