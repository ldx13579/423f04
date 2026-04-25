-- 助农扶贫系统数据库脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS poverty_alleviation DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE poverty_alleviation;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `role` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色：ADMIN-管理员, FARMER-农户, USER-普通用户, ENTERPRISE-企业用户',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用, 1-启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 农户信息表
CREATE TABLE IF NOT EXISTS `farmer` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '关联用户ID',
    `real_name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `id_card` VARCHAR(18) DEFAULT NULL COMMENT '身份证号',
    `phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
    `gender` TINYINT DEFAULT 1 COMMENT '性别：1-男, 2-女',
    `birthday` DATE DEFAULT NULL COMMENT '出生日期',
    `address` VARCHAR(500) NOT NULL COMMENT '家庭住址',
    `village` VARCHAR(100) DEFAULT NULL COMMENT '所属村庄',
    `poverty_level` VARCHAR(20) NOT NULL DEFAULT 'GENERAL' COMMENT '贫困等级：GENERAL-一般贫困, MEDIUM-中度贫困, SEVERE-重度贫困',
    `family_size` INT DEFAULT 1 COMMENT '家庭人口数',
    `income_source` VARCHAR(255) DEFAULT NULL COMMENT '收入来源',
    `annual_income` DECIMAL(10,2) DEFAULT 0.00 COMMENT '年收入（元）',
    `work_status` VARCHAR(50) DEFAULT NULL COMMENT '务工情况',
    `health_status` VARCHAR(255) DEFAULT NULL COMMENT '健康状况',
    `housing_condition` VARCHAR(255) DEFAULT NULL COMMENT '住房条件',
    `description` TEXT COMMENT '补充说明',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用, 1-启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_poverty_level` (`poverty_level`),
    KEY `idx_village` (`village`),
    CONSTRAINT `fk_farmer_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农户信息表';

-- 帮扶历史表
CREATE TABLE IF NOT EXISTS `assistance_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `farmer_id` BIGINT NOT NULL COMMENT '关联农户ID',
    `farmer_name` VARCHAR(50) DEFAULT NULL COMMENT '农户姓名（冗余字段，历史快照）',
    `farmer_id_card` VARCHAR(18) DEFAULT NULL COMMENT '农户身份证号（冗余字段，历史快照）',
    `assistance_date` DATE NOT NULL COMMENT '帮扶日期',
    `assistance_type` VARCHAR(50) NOT NULL COMMENT '帮扶类型：资金帮扶、技术帮扶、物资帮扶、政策帮扶、就业帮扶',
    `assistance_content` TEXT NOT NULL COMMENT '帮扶内容',
    `assistance_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '帮扶金额（元）',
    `assistance_unit` VARCHAR(100) DEFAULT NULL COMMENT '帮扶单位/部门',
    `assistance_person` VARCHAR(50) DEFAULT NULL COMMENT '帮扶责任人',
    `project_id` BIGINT DEFAULT NULL COMMENT '关联扶贫项目ID',
    `effect_description` TEXT COMMENT '帮扶效果描述',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-无效, 1-有效',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_farmer_id` (`farmer_id`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_assistance_date` (`assistance_date`),
    KEY `idx_assistance_type` (`assistance_type`),
    CONSTRAINT `fk_assistance_farmer` FOREIGN KEY (`farmer_id`) REFERENCES `farmer` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帮扶历史表';

-- 农产品分类表
CREATE TABLE IF NOT EXISTS `product_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID，0表示顶级分类',
    `sort` INT NOT NULL DEFAULT 0 COMMENT '排序',
    `icon` VARCHAR(500) DEFAULT NULL COMMENT '分类图标',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用, 1-启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_sort` (`sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农产品分类表';

-- 农产品表
CREATE TABLE IF NOT EXISTS `product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `farmer_id` BIGINT NOT NULL COMMENT '关联农户ID',
    `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
    `name` VARCHAR(100) NOT NULL COMMENT '产品名称',
    `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图片URL',
    `images` TEXT COMMENT '产品图片JSON数组',
    `description` TEXT COMMENT '产品描述',
    `origin` VARCHAR(200) NOT NULL COMMENT '产地',
    `price` DECIMAL(10,2) NOT NULL COMMENT '单价（元）',
    `original_price` DECIMAL(10,2) DEFAULT NULL COMMENT '原价（元）',
    `stock` INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    `unit` VARCHAR(20) NOT NULL DEFAULT '斤' COMMENT '计量单位：斤、公斤、个、箱等',
    `specifications` VARCHAR(255) DEFAULT NULL COMMENT '规格说明',
    `quality_certificate` VARCHAR(500) DEFAULT NULL COMMENT '质检证明URL',
    `is_qualified` TINYINT NOT NULL DEFAULT 1 COMMENT '是否合格：0-不合格, 1-合格',
    `shelf_life` VARCHAR(50) DEFAULT NULL COMMENT '保质期',
    `storage_condition` VARCHAR(255) DEFAULT NULL COMMENT '储存条件',
    `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览次数',
    `sales_count` INT NOT NULL DEFAULT 0 COMMENT '销量',
    `is_recommended` TINYINT NOT NULL DEFAULT 0 COMMENT '是否推荐：0-否, 1-是',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-下架, 1-上架',
    `audit_status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '审核状态：PENDING-待审核, APPROVED-已通过, REJECTED-已拒绝',
    `audit_comment` VARCHAR(255) DEFAULT NULL COMMENT '审核意见',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_farmer_id` (`farmer_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`),
    KEY `idx_audit_status` (`audit_status`),
    KEY `idx_is_recommended` (`is_recommended`),
    KEY `idx_sales_count` (`sales_count`),
    CONSTRAINT `fk_product_farmer` FOREIGN KEY (`farmer_id`) REFERENCES `farmer` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_product_category` FOREIGN KEY (`category_id`) REFERENCES `product_category` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农产品表';

-- 扶贫项目表
CREATE TABLE IF NOT EXISTS `poverty_project` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `project_name` VARCHAR(200) NOT NULL COMMENT '项目名称',
    `project_code` VARCHAR(50) DEFAULT NULL COMMENT '项目编号',
    `project_type` VARCHAR(50) NOT NULL COMMENT '项目类型：产业扶贫、基础设施、教育扶贫、医疗扶贫、就业扶贫',
    `description` TEXT COMMENT '项目描述',
    `total_budget` DECIMAL(15,2) NOT NULL COMMENT '项目总预算（元）',
    `allocated_amount` DECIMAL(15,2) NOT NULL DEFAULT 0.00 COMMENT '已拨付金额（元）',
    `used_amount` DECIMAL(15,2) NOT NULL DEFAULT 0.00 COMMENT '已使用金额（元）',
    `start_date` DATE NOT NULL COMMENT '项目开始日期',
    `end_date` DATE DEFAULT NULL COMMENT '项目结束日期',
    `responsible_department` VARCHAR(100) DEFAULT NULL COMMENT '责任部门',
    `responsible_person` VARCHAR(50) DEFAULT NULL COMMENT '责任人',
    `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `coverage_area` VARCHAR(500) DEFAULT NULL COMMENT '覆盖区域',
    `benefited_farmers` INT DEFAULT 0 COMMENT '受益农户数',
    `progress` INT NOT NULL DEFAULT 0 COMMENT '项目进度（百分比：0-100）',
    `status` VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT-草稿, APPROVED-已立项, IN_PROGRESS-进行中, COMPLETED-已完成, SUSPENDED-已暂停, CANCELLED-已取消',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_project_code` (`project_code`),
    KEY `idx_project_type` (`project_type`),
    KEY `idx_status` (`status`),
    KEY `idx_start_date` (`start_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='扶贫项目表';

-- 资金拨付记录表
CREATE TABLE IF NOT EXISTS `fund_allocation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `project_id` BIGINT NOT NULL COMMENT '关联项目ID',
    `allocation_no` VARCHAR(50) NOT NULL COMMENT '拨付单号',
    `allocation_date` DATE NOT NULL COMMENT '拨付日期',
    `amount` DECIMAL(15,2) NOT NULL COMMENT '拨付金额（元）',
    `frozen_amount` DECIMAL(15,2) DEFAULT 0.00 COMMENT '冻结金额（元），审批通过后转为已拨付',
    `purpose` VARCHAR(500) NOT NULL COMMENT '资金用途',
    `payer_account` VARCHAR(50) DEFAULT NULL COMMENT '付款账户',
    `payee_account` VARCHAR(50) DEFAULT NULL COMMENT '收款账户',
    `payee_name` VARCHAR(100) DEFAULT NULL COMMENT '收款人名称',
    `approval_status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '审批状态：PENDING-待审批, APPROVED-已审批, REJECTED-已拒绝',
    `approver` VARCHAR(50) DEFAULT NULL COMMENT '审批人',
    `approval_time` DATETIME DEFAULT NULL COMMENT '审批时间',
    `approval_comment` VARCHAR(255) DEFAULT NULL COMMENT '审批意见',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-无效, 1-有效',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_allocation_no` (`allocation_no`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_allocation_date` (`allocation_date`),
    KEY `idx_approval_status` (`approval_status`),
    CONSTRAINT `fk_allocation_project` FOREIGN KEY (`project_id`) REFERENCES `poverty_project` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资金拨付记录表';

-- 资金使用记录表
CREATE TABLE IF NOT EXISTS `fund_usage` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `allocation_id` BIGINT NOT NULL COMMENT '关联拨付记录ID',
    `project_id` BIGINT NOT NULL COMMENT '关联项目ID',
    `usage_date` DATE NOT NULL COMMENT '使用日期',
    `amount` DECIMAL(15,2) NOT NULL COMMENT '使用金额（元）',
    `usage_content` TEXT NOT NULL COMMENT '使用内容',
    `voucher_url` VARCHAR(500) DEFAULT NULL COMMENT '凭证图片URL',
    `operator` VARCHAR(50) DEFAULT NULL COMMENT '操作人',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-无效, 1-有效',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_allocation_id` (`allocation_id`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_usage_date` (`usage_date`),
    CONSTRAINT `fk_usage_allocation` FOREIGN KEY (`allocation_id`) REFERENCES `fund_allocation` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_usage_project` FOREIGN KEY (`project_id`) REFERENCES `poverty_project` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资金使用记录表';

-- 项目进度记录表
CREATE TABLE IF NOT EXISTS `project_progress` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `project_id` BIGINT NOT NULL COMMENT '关联项目ID',
    `progress_date` DATE NOT NULL COMMENT '进度记录日期',
    `progress_value` INT NOT NULL COMMENT '进度值（百分比）',
    `progress_content` TEXT NOT NULL COMMENT '进度内容描述',
    `attachment_url` VARCHAR(500) DEFAULT NULL COMMENT '附件URL',
    `recorder` VARCHAR(50) DEFAULT NULL COMMENT '记录人',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-无效, 1-有效',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_progress_date` (`progress_date`),
    CONSTRAINT `fk_progress_project` FOREIGN KEY (`project_id`) REFERENCES `poverty_project` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目进度记录表';

-- 订单表
CREATE TABLE IF NOT EXISTS `orders` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单编号',
    `user_id` BIGINT NOT NULL COMMENT '下单用户ID',
    `user_type` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '用户类型：USER-个人用户, ENTERPRISE-企业用户',
    `enterprise_name` VARCHAR(100) DEFAULT NULL COMMENT '企业名称（企业用户专用）',
    `enterprise_contact` VARCHAR(50) DEFAULT NULL COMMENT '企业联系人（企业用户专用）',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额（元）',
    `discount_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额（元）',
    `payable_amount` DECIMAL(10,2) NOT NULL COMMENT '应付金额（元）',
    `paid_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '实付金额（元）',
    `freight_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '运费（元）',
    `quantity` INT NOT NULL COMMENT '商品总数量',
    `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人电话',
    `receiver_province` VARCHAR(50) DEFAULT NULL COMMENT '省',
    `receiver_city` VARCHAR(50) DEFAULT NULL COMMENT '市',
    `receiver_district` VARCHAR(50) DEFAULT NULL COMMENT '区/县',
    `receiver_address` VARCHAR(500) NOT NULL COMMENT '详细地址',
    `full_address` VARCHAR(600) NOT NULL COMMENT '完整地址',
    `logistics_company` VARCHAR(50) DEFAULT NULL COMMENT '物流公司',
    `logistics_no` VARCHAR(50) DEFAULT NULL COMMENT '物流单号',
    `order_status` VARCHAR(20) NOT NULL DEFAULT 'PENDING_PAYMENT' COMMENT '订单状态：PENDING_PAYMENT-待付款, PAID-已付款待发货, SHIPPED-已发货, DELIVERED-已签收, CANCELLED-已取消, REFUNDING-退款中, REFUNDED-已退款',
    `pay_type` VARCHAR(20) DEFAULT NULL COMMENT '支付方式：ALIPAY-支付宝, WECHAT-微信支付, BANK-银行转账',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `ship_time` DATETIME DEFAULT NULL COMMENT '发货时间',
    `receive_time` DATETIME DEFAULT NULL COMMENT '签收时间',
    `cancel_time` DATETIME DEFAULT NULL COMMENT '取消时间',
    `cancel_reason` VARCHAR(255) DEFAULT NULL COMMENT '取消原因',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '订单备注',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-无效, 1-有效',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_order_status` (`order_status`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_pay_time` (`pay_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单明细表
CREATE TABLE IF NOT EXISTS `order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单编号',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `farmer_id` BIGINT NOT NULL COMMENT '农户ID',
    `product_name` VARCHAR(100) NOT NULL COMMENT '商品名称',
    `product_image` VARCHAR(500) DEFAULT NULL COMMENT '商品图片',
    `unit_price` DECIMAL(10,2) NOT NULL COMMENT '商品单价（元）',
    `quantity` INT NOT NULL COMMENT '购买数量',
    `unit` VARCHAR(20) NOT NULL COMMENT '计量单位',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '小计金额（元）',
    `specifications` VARCHAR(255) DEFAULT NULL COMMENT '商品规格',
    `origin` VARCHAR(200) DEFAULT NULL COMMENT '商品产地',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-无效, 1-有效',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_farmer_id` (`farmer_id`),
    CONSTRAINT `fk_item_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- 购物车表
CREATE TABLE IF NOT EXISTS `cart` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `specifications` VARCHAR(255) DEFAULT NULL COMMENT '商品规格',
    `quantity` INT NOT NULL DEFAULT 1 COMMENT '商品数量',
    `selected` TINYINT NOT NULL DEFAULT 1 COMMENT '是否选中：0-未选中, 1-选中',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-无效, 1-有效',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_product_id` (`product_id`),
    UNIQUE KEY `uk_user_product_spec` (`user_id`, `product_id`, `specifications`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 收货地址表
CREATE TABLE IF NOT EXISTS `address` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人电话',
    `province` VARCHAR(50) DEFAULT NULL COMMENT '省',
    `city` VARCHAR(50) DEFAULT NULL COMMENT '市',
    `district` VARCHAR(50) DEFAULT NULL COMMENT '区/县',
    `detail_address` VARCHAR(500) NOT NULL COMMENT '详细地址',
    `full_address` VARCHAR(600) NOT NULL COMMENT '完整地址',
    `is_default` TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认：0-否, 1-是',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-无效, 1-有效',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_default` (`is_default`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- 订单状态流转日志表
CREATE TABLE IF NOT EXISTS `order_status_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单编号',
    `from_status` VARCHAR(20) DEFAULT NULL COMMENT '原状态',
    `to_status` VARCHAR(20) NOT NULL COMMENT '目标状态',
    `operator_type` VARCHAR(20) NOT NULL COMMENT '操作人类型：USER-用户, ADMIN-管理员, SYSTEM-系统',
    `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
    `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '操作人名称',
    `operation_desc` VARCHAR(255) DEFAULT NULL COMMENT '操作描述',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-无效, 1-有效',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_create_time` (`create_time`),
    CONSTRAINT `fk_log_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单状态流转日志表';

-- 插入默认数据

-- 插入默认分类
INSERT INTO `product_category` (`id`, `name`, `parent_id`, `sort`, `status`) VALUES
(1, '新鲜蔬菜', 0, 1, 1),
(2, '时令水果', 0, 2, 1),
(3, '五谷杂粮', 0, 3, 1),
(4, '禽肉蛋类', 0, 4, 1),
(5, '水产海鲜', 0, 5, 1),
(6, '干货特产', 0, 6, 1),
(7, '茶叶', 0, 7, 1),
(8, '食用油', 0, 8, 1);

-- 插入子分类
INSERT INTO `product_category` (`id`, `name`, `parent_id`, `sort`, `status`) VALUES
(101, '叶菜类', 1, 1, 1),
(102, '根茎类', 1, 2, 1),
(103, '茄果类', 1, 3, 1),
(201, '核果类', 2, 1, 1),
(202, '仁果类', 2, 2, 1),
(203, '柑橘类', 2, 3, 1),
(301, '大米', 3, 1, 1),
(302, '面粉', 3, 2, 1),
(303, '杂粮', 3, 3, 1);

-- 插入默认管理员账号（密码：admin123，BCrypt加密）
INSERT INTO `user` (`id`, `username`, `password`, `real_name`, `phone`, `role`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', '13800138000', 'ADMIN', 1);

-- ============================================
-- 数据库升级脚本（用于已有数据库）
-- ============================================

-- 1. 帮扶历史表添加冗余字段
-- ALTER TABLE `assistance_history` ADD COLUMN `farmer_name` VARCHAR(50) DEFAULT NULL COMMENT '农户姓名（冗余字段，历史快照）' AFTER `farmer_id`;
-- ALTER TABLE `assistance_history` ADD COLUMN `farmer_id_card` VARCHAR(18) DEFAULT NULL COMMENT '农户身份证号（冗余字段，历史快照）' AFTER `farmer_name`;

-- 2. 资金拨付记录表添加冻结金额字段
-- ALTER TABLE `fund_allocation` ADD COLUMN `frozen_amount` DECIMAL(15,2) DEFAULT 0.00 COMMENT '冻结金额（元），审批通过后转为已拨付' AFTER `amount`;

-- 3. 购物车表添加规格字段并修改唯一约束
-- ALTER TABLE `cart` ADD COLUMN `specifications` VARCHAR(255) DEFAULT NULL COMMENT '商品规格' AFTER `product_id`;
-- ALTER TABLE `cart` DROP KEY `uk_user_product`;
-- ALTER TABLE `cart` ADD UNIQUE KEY `uk_user_product_spec` (`user_id`, `product_id`, `specifications`);

-- 4. 地址表移除完整地址字段（不再存储，改为动态拼接）
-- 注意：执行此操作前请确认数据已备份
-- ALTER TABLE `address` DROP COLUMN `full_address`;
