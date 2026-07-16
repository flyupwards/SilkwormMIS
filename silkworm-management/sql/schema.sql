-- ============================================================
-- 蚕种信息管理系统 数据库设计
-- 数据库: MySQL 8.0
-- 创建时间: 2024
-- ============================================================

CREATE DATABASE IF NOT EXISTS silkworm_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE silkworm_db;

-- ============================================================
-- 1. 用户与权限模块
-- ============================================================

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    avatar VARCHAR(255) COMMENT '头像',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    role VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT '角色: admin-管理员, worker-工作人员, farmer-农户',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================================
-- 2. 蚕种品系模块
-- ============================================================

DROP TABLE IF EXISTS silkworm_strain;
CREATE TABLE silkworm_strain (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    strain_code VARCHAR(50) NOT NULL UNIQUE COMMENT '品系编号',
    strain_name VARCHAR(100) NOT NULL COMMENT '品系名称',
    strain_type VARCHAR(50) COMMENT '品系类型: 日系、中系、欧系',
    origin VARCHAR(100) COMMENT '原产地',
    breed_year INT COMMENT '育成年份',
    breeder VARCHAR(50) COMMENT '育种人/单位',
    characteristics TEXT COMMENT '特征特性',
    suitable_area VARCHAR(255) COMMENT '适宜区域',
    cocoon_quality VARCHAR(255) COMMENT '茧质性状',
    silk_quality VARCHAR(255) COMMENT '丝质性状',
    disease_resistance VARCHAR(255) COMMENT '抗病性',
    description TEXT COMMENT '详细描述',
    images TEXT COMMENT '品系图片(JSON数组)',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-停用, 1-启用',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    creator BIGINT COMMENT '创建人',
    INDEX idx_strain_code (strain_code),
    INDEX idx_strain_name (strain_name),
    INDEX idx_strain_type (strain_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='蚕种品系表';

-- ============================================================
-- 3. 繁育批次模块
-- ============================================================

DROP TABLE IF EXISTS breeding_batch;
CREATE TABLE breeding_batch (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    batch_no VARCHAR(50) NOT NULL UNIQUE COMMENT '批次编号',
    strain_id BIGINT NOT NULL COMMENT '品系ID',
    strain_name VARCHAR(100) COMMENT '品系名称(冗余)',
    parent_male VARCHAR(50) COMMENT '父本',
    parent_female VARCHAR(50) COMMENT '母本',
    breeding_type VARCHAR(20) COMMENT '繁育类型: 杂交、纯种',
    breed_date DATE COMMENT '繁育日期',
    expected_hatch_date DATE COMMENT '预计孵化日期',
    actual_hatch_date DATE COMMENT '实际孵化日期',
    egg_quantity INT COMMENT '蚕卵数量(张)',
    hatch_rate DECIMAL(5,2) COMMENT '孵化率(%)',
    breeding_base VARCHAR(100) COMMENT '繁育基地',
    breeder VARCHAR(50) COMMENT '负责人',
    temperature DECIMAL(5,2) COMMENT '养殖温度(℃)',
    humidity DECIMAL(5,2) COMMENT '养殖湿度(%)',
    feed_type VARCHAR(50) COMMENT '饲料类型',
    growth_stage VARCHAR(20) DEFAULT 'egg' COMMENT '生长阶段: egg-蚕卵, instar1-1龄, instar2-2龄, instar3-3龄, instar4-4龄, instar5-5龄, cocoon-蚕茧, moth-蚕蛾',
    status VARCHAR(20) DEFAULT 'breeding' COMMENT '状态: breeding-繁育中, completed-已完成, abnormal-异常',
    remark TEXT COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    creator BIGINT COMMENT '创建人',
    INDEX idx_batch_no (batch_no),
    INDEX idx_strain_id (strain_id),
    INDEX idx_status (status),
    INDEX idx_breed_date (breed_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='繁育批次表';

-- 繁育记录表
DROP TABLE IF EXISTS breeding_record;
CREATE TABLE breeding_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    batch_id BIGINT NOT NULL COMMENT '批次ID',
    record_date DATE COMMENT '记录日期',
    growth_stage VARCHAR(20) COMMENT '生长阶段',
    temperature DECIMAL(5,2) COMMENT '温度(℃)',
    humidity DECIMAL(5,2) COMMENT '湿度(%)',
    feed_quantity DECIMAL(10,2) COMMENT '给桑量(kg)',
    mortality INT DEFAULT 0 COMMENT '死亡数量',
    abnormal_situation TEXT COMMENT '异常情况',
    operator VARCHAR(50) COMMENT '操作人员',
    images TEXT COMMENT '记录图片(JSON数组)',
    remark TEXT COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_batch_id (batch_id),
    INDEX idx_record_date (record_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='繁育记录表';

-- ============================================================
-- 4. 入库出库模块
-- ============================================================

DROP TABLE IF EXISTS inventory;
CREATE TABLE inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    batch_id BIGINT NOT NULL COMMENT '批次ID',
    batch_no VARCHAR(50) COMMENT '批次编号(冗余)',
    strain_id BIGINT COMMENT '品系ID',
    strain_name VARCHAR(100) COMMENT '品系名称(冗余)',
    product_type VARCHAR(20) COMMENT '产品类型: egg-蚕卵, cocoon-蚕茧, silk-蚕丝',
    spec VARCHAR(50) COMMENT '规格',
    unit VARCHAR(20) DEFAULT '张' COMMENT '单位: 张、kg、盒',
    quantity DECIMAL(12,2) DEFAULT 0 COMMENT '库存数量',
    warn_quantity DECIMAL(12,2) DEFAULT 100 COMMENT '预警数量',
    warehouse_id BIGINT COMMENT '仓库ID',
    warehouse_name VARCHAR(100) COMMENT '仓库名称(冗余)',
    location VARCHAR(50) COMMENT '库位',
    production_date DATE COMMENT '生产日期',
    expiry_date DATE COMMENT '保质期',
    status VARCHAR(20) DEFAULT 'normal' COMMENT '状态: normal-正常, warning-预警, shortage-缺货, expired-过期',
    remark TEXT COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_batch_warehouse (batch_id, warehouse_id, product_type),
    INDEX idx_strain_id (strain_id),
    INDEX idx_status (status),
    INDEX idx_warehouse_id (warehouse_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- 仓库表
DROP TABLE IF EXISTS warehouse;
CREATE TABLE warehouse (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    warehouse_name VARCHAR(100) NOT NULL COMMENT '仓库名称',
    warehouse_code VARCHAR(50) NOT NULL UNIQUE COMMENT '仓库编号',
    address VARCHAR(255) COMMENT '仓库地址',
    manager VARCHAR(50) COMMENT '管理员',
    phone VARCHAR(20) COMMENT '联系电话',
    area DECIMAL(10,2) COMMENT '面积(㎡)',
    temperature DECIMAL(5,2) COMMENT '温度(℃)',
    humidity DECIMAL(5,2) COMMENT '湿度(%)',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-停用, 1-启用',
    remark TEXT COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库表';

-- 入库单
DROP TABLE IF EXISTS stock_in;
CREATE TABLE stock_in (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    in_no VARCHAR(50) NOT NULL UNIQUE COMMENT '入库单号',
    in_type VARCHAR(20) COMMENT '入库类型: produce-生产入库, purchase-采购入库, return-退货入库, other-其他',
    batch_id BIGINT COMMENT '批次ID',
    batch_no VARCHAR(50) COMMENT '批次编号',
    strain_id BIGINT COMMENT '品系ID',
    strain_name VARCHAR(100) COMMENT '品系名称',
    product_type VARCHAR(20) COMMENT '产品类型',
    spec VARCHAR(50) COMMENT '规格',
    unit VARCHAR(20) COMMENT '单位',
    quantity DECIMAL(12,2) COMMENT '入库数量',
    warehouse_id BIGINT COMMENT '仓库ID',
    warehouse_name VARCHAR(100) COMMENT '仓库名称',
    location VARCHAR(50) COMMENT '库位',
    supplier_id BIGINT COMMENT '供应商ID',
    supplier_name VARCHAR(100) COMMENT '供应商名称',
    in_date DATE COMMENT '入库日期',
    operator VARCHAR(50) COMMENT '经办人',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态: pending-待审核, approved-已审核, rejected-已驳回',
    auditor VARCHAR(50) COMMENT '审核人',
    audit_time DATETIME COMMENT '审核时间',
    remark TEXT COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    creator BIGINT COMMENT '创建人',
    INDEX idx_in_no (in_no),
    INDEX idx_in_date (in_date),
    INDEX idx_status (status),
    INDEX idx_batch_id (batch_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库单表';

-- 出库单
DROP TABLE IF EXISTS stock_out;
CREATE TABLE stock_out (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    out_no VARCHAR(50) NOT NULL UNIQUE COMMENT '出库单号',
    out_type VARCHAR(20) COMMENT '出库类型: sale-销售出库, dispatch-调拨出库, return-退货出库, other-其他',
    batch_id BIGINT COMMENT '批次ID',
    batch_no VARCHAR(50) COMMENT '批次编号',
    strain_id BIGINT COMMENT '品系ID',
    strain_name VARCHAR(100) COMMENT '品系名称',
    product_type VARCHAR(20) COMMENT '产品类型',
    spec VARCHAR(50) COMMENT '规格',
    unit VARCHAR(20) COMMENT '单位',
    quantity DECIMAL(12,2) COMMENT '出库数量',
    warehouse_id BIGINT COMMENT '仓库ID',
    warehouse_name VARCHAR(100) COMMENT '仓库名称',
    receiver_id BIGINT COMMENT '接收方ID(农户)',
    receiver_name VARCHAR(100) COMMENT '接收方名称',
    out_date DATE COMMENT '出库日期',
    operator VARCHAR(50) COMMENT '经办人',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态: pending-待审核, approved-已审核, rejected-已驳回',
    auditor VARCHAR(50) COMMENT '审核人',
    audit_time DATETIME COMMENT '审核时间',
    remark TEXT COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    creator BIGINT COMMENT '创建人',
    INDEX idx_out_no (out_no),
    INDEX idx_out_date (out_date),
    INDEX idx_status (status),
    INDEX idx_batch_id (batch_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库单表';

-- ============================================================
-- 5. 库存盘点模块
-- ============================================================

DROP TABLE IF EXISTS stock_take;
CREATE TABLE stock_take (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    take_no VARCHAR(50) NOT NULL UNIQUE COMMENT '盘点单号',
    warehouse_id BIGINT COMMENT '仓库ID',
    warehouse_name VARCHAR(100) COMMENT '仓库名称',
    take_type VARCHAR(20) COMMENT '盘点类型: full-全盘, partial-抽盘',
    take_date DATE COMMENT '盘点日期',
    total_sku INT COMMENT 'SKU总数',
    diff_sku INT COMMENT '差异SKU数',
    operator VARCHAR(50) COMMENT '盘点人',
    status VARCHAR(20) DEFAULT 'draft' COMMENT '状态: draft-草稿, processing-进行中, completed-已完成',
    remark TEXT COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    creator BIGINT COMMENT '创建人',
    INDEX idx_take_no (take_no),
    INDEX idx_take_date (take_date),
    INDEX idx_warehouse_id (warehouse_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存盘点表';

-- 盘点明细表
DROP TABLE IF EXISTS stock_take_item;
CREATE TABLE stock_take_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    take_id BIGINT NOT NULL COMMENT '盘点单ID',
    inventory_id BIGINT COMMENT '库存ID',
    batch_id BIGINT COMMENT '批次ID',
    batch_no VARCHAR(50) COMMENT '批次编号',
    strain_name VARCHAR(100) COMMENT '品系名称',
    product_type VARCHAR(20) COMMENT '产品类型',
    spec VARCHAR(50) COMMENT '规格',
    system_quantity DECIMAL(12,2) COMMENT '系统数量',
    actual_quantity DECIMAL(12,2) COMMENT '实际数量',
    diff_quantity DECIMAL(12,2) COMMENT '差异数量',
    diff_type VARCHAR(20) COMMENT '差异类型: profit-盘盈, loss-盘亏, normal-正常',
    remark TEXT COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_take_id (take_id),
    INDEX idx_inventory_id (inventory_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='盘点明细表';

-- ============================================================
-- 6. 质量质检模块
-- ============================================================

DROP TABLE IF EXISTS quality_inspection;
CREATE TABLE quality_inspection (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    inspection_no VARCHAR(50) NOT NULL UNIQUE COMMENT '质检单号',
    batch_id BIGINT NOT NULL COMMENT '批次ID',
    batch_no VARCHAR(50) COMMENT '批次编号(冗余)',
    strain_id BIGINT COMMENT '品系ID',
    strain_name VARCHAR(100) COMMENT '品系名称(冗余)',
    inspection_type VARCHAR(20) COMMENT '质检类型: egg-蚕卵质检, cocoon-蚕茧质检, silk-生丝质检',
    sample_quantity DECIMAL(12,2) COMMENT '抽检数量',
    inspection_date DATE COMMENT '质检日期',
    inspector VARCHAR(50) COMMENT '质检员',
    
    egg_hatch_rate DECIMAL(5,2) COMMENT '蚕卵-孵化率(%)',
    egg_purity DECIMAL(5,2) COMMENT '蚕卵-良卵率(%)',
    egg_uniformity DECIMAL(5,2) COMMENT '蚕卵-匀整度(%)',
    
    cocoon_weight DECIMAL(10,4) COMMENT '蚕茧-全茧量(g)',
    cocoon_shell_weight DECIMAL(10,4) COMMENT '蚕茧-茧层量(g)',
    cocoon_shell_rate DECIMAL(5,2) COMMENT '蚕茧-茧层率(%)',
    cocoon_length DECIMAL(10,2) COMMENT '蚕茧-茧长(mm)',
    cocoon_width DECIMAL(10,2) COMMENT '蚕茧-茧幅(mm)',
    
    silk_length DECIMAL(10,2) COMMENT '生丝-解舒丝长(m)',
    silk_fineness DECIMAL(10,2) COMMENT '生丝-纤度(D)',
    silk_strength DECIMAL(10,2) COMMENT '生丝-强力(cN)',
    silk_elonation DECIMAL(5,2) COMMENT '生丝-伸长率(%)',
    silk_cleanliness DECIMAL(5,2) COMMENT '生丝-洁净度(分)',
    
    result VARCHAR(20) COMMENT '质检结果: qualified-合格, unqualified-不合格',
    grade VARCHAR(20) COMMENT '等级: 特级、一级、二级、三级',
    conclusion TEXT COMMENT '质检结论',
    images TEXT COMMENT '质检图片(JSON数组)',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态: pending-待审核, approved-已审核, rejected-已驳回',
    auditor VARCHAR(50) COMMENT '审核人',
    audit_time DATETIME COMMENT '审核时间',
    remark TEXT COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    creator BIGINT COMMENT '创建人',
    INDEX idx_inspection_no (inspection_no),
    INDEX idx_batch_id (batch_id),
    INDEX idx_inspection_date (inspection_date),
    INDEX idx_result (result)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质量质检表';

-- ============================================================
-- 7. 农户档案模块
-- ============================================================

DROP TABLE IF EXISTS farmer;
CREATE TABLE farmer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    farmer_no VARCHAR(50) NOT NULL UNIQUE COMMENT '农户编号',
    farmer_name VARCHAR(50) NOT NULL COMMENT '户主姓名',
    id_card VARCHAR(18) COMMENT '身份证号',
    phone VARCHAR(20) COMMENT '联系电话',
    gender VARCHAR(10) COMMENT '性别',
    age INT COMMENT '年龄',
    avatar VARCHAR(255) COMMENT '头像',
    province VARCHAR(50) COMMENT '省',
    city VARCHAR(50) COMMENT '市',
    district VARCHAR(50) COMMENT '区/县',
    town VARCHAR(50) COMMENT '乡镇',
    village VARCHAR(50) COMMENT '村',
    address VARCHAR(255) COMMENT '详细地址',
    household_size INT COMMENT '家庭人口数',
    breeding_area DECIMAL(10,2) COMMENT '养殖面积(㎡)',
    rearing_house INT COMMENT '蚕室数量',
    experience_years INT COMMENT '养殖年限',
    breeding_scale VARCHAR(20) COMMENT '养殖规模: small-小户, medium-中户, large-大户',
    cooperatives VARCHAR(100) COMMENT '所属合作社',
    bank_name VARCHAR(100) COMMENT '开户银行',
    bank_account VARCHAR(50) COMMENT '银行账号',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    remark TEXT COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    creator BIGINT COMMENT '创建人',
    INDEX idx_farmer_no (farmer_no),
    INDEX idx_farmer_name (farmer_name),
    INDEX idx_phone (phone),
    INDEX idx_district (district)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农户档案表';

-- 农户养殖记录表
DROP TABLE IF EXISTS farmer_breeding;
CREATE TABLE farmer_breeding (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    farmer_id BIGINT NOT NULL COMMENT '农户ID',
    farmer_name VARCHAR(50) COMMENT '农户姓名(冗余)',
    batch_id BIGINT COMMENT '批次ID',
    batch_no VARCHAR(50) COMMENT '批次编号',
    strain_id BIGINT COMMENT '品系ID',
    strain_name VARCHAR(100) COMMENT '品系名称',
    receive_date DATE COMMENT '领取日期',
    receive_quantity DECIMAL(12,2) COMMENT '领取数量(张)',
    start_date DATE COMMENT '开始养殖日期',
    expected_end_date DATE COMMENT '预计结束日期',
    actual_end_date DATE COMMENT '实际结束日期',
    cocoon_quantity DECIMAL(12,2) COMMENT '蚕茧产量(kg)',
    cocoon_grade VARCHAR(20) COMMENT '蚕茧等级',
    income_amount DECIMAL(12,2) COMMENT '收入金额(元)',
    status VARCHAR(20) DEFAULT 'breeding' COMMENT '状态: breeding-养殖中, completed-已完成, failed-失败',
    remark TEXT COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_farmer_id (farmer_id),
    INDEX idx_batch_id (batch_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农户养殖记录表';

-- ============================================================
-- 8. 蚕种溯源模块
-- ============================================================

DROP TABLE IF EXISTS traceability;
CREATE TABLE traceability (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    trace_code VARCHAR(100) NOT NULL UNIQUE COMMENT '溯源码',
    qr_code_url VARCHAR(255) COMMENT '二维码图片地址',
    batch_id BIGINT NOT NULL COMMENT '批次ID',
    batch_no VARCHAR(50) COMMENT '批次编号(冗余)',
    strain_id BIGINT COMMENT '品系ID',
    strain_name VARCHAR(100) COMMENT '品系名称(冗余)',
    product_type VARCHAR(20) COMMENT '产品类型',
    spec VARCHAR(50) COMMENT '规格',
    quantity DECIMAL(12,2) COMMENT '数量',
    unit VARCHAR(20) COMMENT '单位',
    breeding_base VARCHAR(100) COMMENT '繁育基地',
    breeder VARCHAR(50) COMMENT '育种人',
    breed_date DATE COMMENT '繁育日期',
    production_date DATE COMMENT '生产日期',
    quality_grade VARCHAR(20) COMMENT '质量等级',
    inspection_no VARCHAR(50) COMMENT '质检单号',
    current_owner_type VARCHAR(20) COMMENT '当前持有方类型: company-公司, farmer-农户',
    current_owner_id BIGINT COMMENT '当前持有方ID',
    current_owner_name VARCHAR(100) COMMENT '当前持有方名称',
    status VARCHAR(20) DEFAULT 'active' COMMENT '状态: active-有效, used-已使用, expired-已过期, recalled-已召回',
    scan_count INT DEFAULT 0 COMMENT '扫码次数',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_trace_code (trace_code),
    INDEX idx_batch_id (batch_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='蚕种溯源表';

-- 溯源流转记录
DROP TABLE IF EXISTS traceability_log;
CREATE TABLE traceability_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    trace_id BIGINT NOT NULL COMMENT '溯源ID',
    trace_code VARCHAR(100) COMMENT '溯源码(冗余)',
    operation_type VARCHAR(20) COMMENT '操作类型: produce-生产, warehouse-入库, out-出库, distribute-分发, breed-养殖, harvest-收获, sell-销售',
    operation_time DATETIME COMMENT '操作时间',
    operator_type VARCHAR(20) COMMENT '操作方类型: company-公司, farmer-农户',
    operator_id BIGINT COMMENT '操作方ID',
    operator_name VARCHAR(100) COMMENT '操作方名称',
    location VARCHAR(255) COMMENT '操作地点',
    description TEXT COMMENT '操作描述',
    images TEXT COMMENT '图片(JSON数组)',
    longitude DECIMAL(10,6) COMMENT '经度',
    latitude DECIMAL(10,6) COMMENT '纬度',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_trace_id (trace_id),
    INDEX idx_trace_code (trace_code),
    INDEX idx_operation_time (operation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='溯源流转记录表';

-- 扫码记录
DROP TABLE IF EXISTS scan_record;
CREATE TABLE scan_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    trace_id BIGINT COMMENT '溯源ID',
    trace_code VARCHAR(100) COMMENT '溯源码',
    scan_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '扫码时间',
    scan_type VARCHAR(20) COMMENT '扫码方式: miniapp-小程序, app-APP, web-网页',
    user_id BIGINT COMMENT '用户ID',
    user_type VARCHAR(20) COMMENT '用户类型',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    device_info VARCHAR(255) COMMENT '设备信息',
    longitude DECIMAL(10,6) COMMENT '经度',
    latitude DECIMAL(10,6) COMMENT '纬度',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_trace_id (trace_id),
    INDEX idx_scan_time (scan_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='扫码记录表';

-- ============================================================
-- 9. 养殖情况上报模块
-- ============================================================

DROP TABLE IF EXISTS breeding_report;
CREATE TABLE breeding_report (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    report_no VARCHAR(50) NOT NULL UNIQUE COMMENT '上报编号',
    farmer_id BIGINT NOT NULL COMMENT '农户ID',
    farmer_name VARCHAR(50) COMMENT '农户姓名(冗余)',
    breeding_id BIGINT COMMENT '养殖记录ID',
    batch_id BIGINT COMMENT '批次ID',
    batch_no VARCHAR(50) COMMENT '批次编号',
    strain_id BIGINT COMMENT '品系ID',
    strain_name VARCHAR(100) COMMENT '品系名称',
    report_date DATE COMMENT '上报日期',
    growth_stage VARCHAR(20) COMMENT '生长阶段',
    feeding_amount DECIMAL(10,2) COMMENT '给桑量(kg)',
    temperature DECIMAL(5,2) COMMENT '温度(℃)',
    humidity DECIMAL(5,2) COMMENT '湿度(%)',
    mortality INT DEFAULT 0 COMMENT '死亡数量',
    disease_situation TEXT COMMENT '发病情况',
    disease_type VARCHAR(50) COMMENT '病害类型',
    is_emergency TINYINT DEFAULT 0 COMMENT '是否紧急: 0-否, 1-是',
    images TEXT COMMENT '上报图片(JSON数组)',
    voice_url VARCHAR(255) COMMENT '语音录入URL',
    remark TEXT COMMENT '备注',
    status VARCHAR(20) DEFAULT 'submitted' COMMENT '状态: submitted-已提交, processing-处理中, resolved-已解决',
    handler VARCHAR(50) COMMENT '处理人',
    handle_result TEXT COMMENT '处理结果',
    handle_time DATETIME COMMENT '处理时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_report_no (report_no),
    INDEX idx_farmer_id (farmer_id),
    INDEX idx_report_date (report_date),
    INDEX idx_status (status),
    INDEX idx_is_emergency (is_emergency)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='养殖情况上报表';

-- ============================================================
-- 10. 消息通知模块
-- ============================================================

DROP TABLE IF EXISTS sys_message;
CREATE TABLE sys_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '消息标题',
    content TEXT COMMENT '消息内容',
    message_type VARCHAR(20) COMMENT '消息类型: system-系统通知, warning-库存预警, quality-质量提醒, breeding-养殖提醒, emergency-紧急通知',
    priority VARCHAR(20) DEFAULT 'normal' COMMENT '优先级: low-低, normal-普通, high-高, urgent-紧急',
    target_type VARCHAR(20) COMMENT '目标类型: all-全部, role-按角色, user-指定用户, farmer-指定农户',
    target_ids TEXT COMMENT '目标ID列表(JSON数组)',
    sender VARCHAR(50) COMMENT '发送人',
    send_time DATETIME COMMENT '发送时间',
    status VARCHAR(20) DEFAULT 'draft' COMMENT '状态: draft-草稿, sent-已发送, read-已读',
    read_count INT DEFAULT 0 COMMENT '已读数量',
    total_count INT DEFAULT 0 COMMENT '接收总人数',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    creator BIGINT COMMENT '创建人',
    INDEX idx_message_type (message_type),
    INDEX idx_send_time (send_time),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统消息表';

-- 消息接收表
DROP TABLE IF EXISTS sys_message_receiver;
CREATE TABLE sys_message_receiver (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    message_id BIGINT NOT NULL COMMENT '消息ID',
    receiver_id BIGINT NOT NULL COMMENT '接收人ID',
    receiver_type VARCHAR(20) COMMENT '接收人类型: user-用户, farmer-农户',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读: 0-未读, 1-已读',
    read_time DATETIME COMMENT '阅读时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_msg_receiver (message_id, receiver_id, receiver_type),
    INDEX idx_receiver_id (receiver_id, receiver_type),
    INDEX idx_is_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息接收表';

-- ============================================================
-- 11. 操作日志表
-- ============================================================

DROP TABLE IF EXISTS sys_operation_log;
CREATE TABLE sys_operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    module VARCHAR(50) COMMENT '模块名称',
    operation VARCHAR(100) COMMENT '操作描述',
    method VARCHAR(255) COMMENT '方法名',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    operation_type VARCHAR(20) COMMENT '操作类型: create, update, delete, query, export, import',
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '操作用户名',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    cost_time BIGINT COMMENT '耗时(ms)',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-失败, 1-成功',
    error_msg TEXT COMMENT '错误信息',
    INDEX idx_module (module),
    INDEX idx_user_id (user_id),
    INDEX idx_operation_time (operation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 初始化管理员用户 (密码: admin123, BCrypt加密)
INSERT INTO sys_user (username, password, real_name, role, status) VALUES
('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', 'admin', 1),
('worker1', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '工作人员01', 'worker', 1);

-- 初始化仓库
INSERT INTO warehouse (warehouse_name, warehouse_code, address, manager, phone, area, temperature, humidity, status) VALUES
('一号蚕种库', 'WH001', '江苏省苏州市吴江区蚕种场路1号', '张仓库', '13800138001', 500.00, 25.00, 75.00, 1),
('二号蚕茧库', 'WH002', '江苏省苏州市吴江区蚕种场路2号', '李仓库', '13800138002', 800.00, 20.00, 70.00, 1);

-- 初始化蚕种品系示例数据
INSERT INTO silkworm_strain (strain_code, strain_name, strain_type, origin, breed_year, breeder, characteristics, suitable_area, status, creator) VALUES
('HQ001', '华康1号', '中系', '中国江苏', 2020, '江苏蚕业研究所', '体质强健、茧丝质优、适应性广', '长江流域、黄河流域', 1, 1),
('HQ002', '华康2号', '日系', '中国浙江', 2021, '浙江蚕业研究院', '茧层率高、丝质优良、解舒好', '华东地区、华南地区', 1, 1),
('JY001', '菁松×皓月', '杂交', '中国四川', 2019, '四川蚕业科学研究院', '杂交优势强、产量高、抗病性强', '西南地区、西北地区', 1, 1);

-- 初始化农户示例数据
INSERT INTO farmer (farmer_no, farmer_name, id_card, phone, gender, age, province, city, district, town, village, address, household_size, breeding_area, rearing_house, experience_years, breeding_scale, status, creator) VALUES
('F2024001', '王养蚕', '320525198001010011', '13900139001', '男', 44, '江苏省', '苏州市', '吴江区', '盛泽镇', '蚕花村', '蚕花村1组1号', 4, 200.00, 3, 20, 'large', 1, 1),
('F2024002', '李蚕娘', '320525198502020022', '13900139002', '女', 39, '江苏省', '苏州市', '吴江区', '平望镇', '桑叶村', '桑叶村5组8号', 3, 150.00, 2, 15, 'medium', 1, 1),
('F2024003', '张蚕农', '320525199003030033', '13900139003', '男', 34, '江苏省', '苏州市', '吴江区', '震泽镇', '蚕丝村', '蚕丝村3组15号', 5, 300.00, 4, 10, 'large', 1, 1);
