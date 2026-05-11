-- =====================================================
-- 学院事务"一站式"反馈与办事平台 - 数据库建表脚本
-- 数据库名：affairshub
-- 版本：v1.0
-- 创建日期：2026-05-08
-- =====================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `affairshub` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `affairshub`;

-- =====================================================
-- 一、系统管理模块
-- =====================================================

-- ----------------------------
-- 1. 部门表 sys_department
-- ----------------------------
DROP TABLE IF EXISTS `sys_department`;
CREATE TABLE `sys_department` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '部门ID',
    `name` VARCHAR(100) NOT NULL COMMENT '部门名称',
    `code` VARCHAR(50) NOT NULL COMMENT '部门编码（唯一）',
    `parent_id` BIGINT NOT NULL DEFAULT 0 COMMENT '上级部门ID，0为顶级',
    `leader_id` BIGINT DEFAULT NULL COMMENT '负责人用户ID',
    `leader_name` VARCHAR(50) DEFAULT NULL COMMENT '负责人姓名',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序号',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门表';

-- ----------------------------
-- 2. 角色表 sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `code` VARCHAR(50) NOT NULL COMMENT '角色编码（唯一）',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    `permissions` TEXT COMMENT '权限标识JSON数组',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序号',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- ----------------------------
-- 3. 用户表 sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名/学号/工号',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `dept_id` BIGINT DEFAULT NULL COMMENT '部门ID',
    `role_id` BIGINT DEFAULT NULL COMMENT '角色ID',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1启用',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人ID',
    `delete_flag` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标志：0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_dept_id` (`dept_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_status` (`status`),
    KEY `idx_phone` (`phone`),
    CONSTRAINT `fk_user_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_department` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_user_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =====================================================
-- 二、表单与流程配置模块
-- =====================================================

-- ----------------------------
-- 4. 表单类型表 form_type
-- ----------------------------
DROP TABLE IF EXISTS `form_type`;
CREATE TABLE `form_type` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '表单类型ID',
    `name` VARCHAR(100) NOT NULL COMMENT '类型名称',
    `code` VARCHAR(50) NOT NULL COMMENT '类型编码（唯一）',
    `icon` VARCHAR(50) DEFAULT NULL COMMENT '图标名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '类型描述',
    `form_config` TEXT COMMENT '表单配置JSON（字段定义）',
    `workflow_config` TEXT COMMENT '流程配置JSON（分发规则）',
    `default_handler_dept_id` BIGINT DEFAULT NULL COMMENT '默认处理部门ID',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序号',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_status` (`status`),
    KEY `idx_handler_dept` (`default_handler_dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='表单类型表';

-- =====================================================
-- 三、工单业务模块
-- =====================================================

-- ----------------------------
-- 5. 工单表 work_order
-- ----------------------------
DROP TABLE IF EXISTS `work_order`;
CREATE TABLE `work_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '工单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '工单编号（YYYYMMDD+6位序号）',
    `form_type_id` BIGINT NOT NULL COMMENT '表单类型ID',
    `title` VARCHAR(200) NOT NULL COMMENT '工单标题',
    `form_data` TEXT COMMENT '表单数据JSON',
    `applicant_id` BIGINT NOT NULL COMMENT '申请人ID',
    `handler_dept_id` BIGINT DEFAULT NULL COMMENT '处理部门ID',
    `current_handler_id` BIGINT DEFAULT NULL COMMENT '当前处理人ID',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1待受理 2处理中 3已完成 4已评价 5已关闭 6已拒绝',
    `urgency` TINYINT NOT NULL DEFAULT 1 COMMENT '紧急程度：1一般 2紧急 3非常紧急',
    `attachments` TEXT COMMENT '附件路径JSON数组',
    `reject_reason` VARCHAR(500) DEFAULT NULL COMMENT '拒绝原因',
    `cancel_reason` VARCHAR(500) DEFAULT NULL COMMENT '取消原因',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `accept_time` DATETIME DEFAULT NULL COMMENT '受理时间',
    `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
    `close_time` DATETIME DEFAULT NULL COMMENT '关闭时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_form_type` (`form_type_id`),
    KEY `idx_applicant` (`applicant_id`),
    KEY `idx_handler_dept` (`handler_dept_id`),
    KEY `idx_current_handler` (`current_handler_id`),
    KEY `idx_status` (`status`),
    KEY `idx_urgency` (`urgency`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_status_handler` (`status`, `current_handler_id`),
    CONSTRAINT `fk_order_form_type` FOREIGN KEY (`form_type_id`) REFERENCES `form_type` (`id`),
    CONSTRAINT `fk_order_applicant` FOREIGN KEY (`applicant_id`) REFERENCES `sys_user` (`id`),
    CONSTRAINT `fk_order_handler_dept` FOREIGN KEY (`handler_dept_id`) REFERENCES `sys_department` (`id`),
    CONSTRAINT `fk_order_handler` FOREIGN KEY (`current_handler_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工单表';

-- ----------------------------
-- 6. 处理记录表 handle_record
-- ----------------------------
DROP TABLE IF EXISTS `handle_record`;
CREATE TABLE `handle_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `work_order_id` BIGINT NOT NULL COMMENT '工单ID',
    `handler_id` BIGINT NOT NULL COMMENT '处理人ID',
    `handler_name` VARCHAR(50) DEFAULT NULL COMMENT '处理人姓名（冗余）',
    `action` VARCHAR(50) NOT NULL COMMENT '操作类型：create/accept/reject/process/complete/cancel/transfer/review',
    `content` TEXT COMMENT '处理说明/备注',
    `attachments` TEXT COMMENT '处理结果附件',
    `target_user_id` BIGINT DEFAULT NULL COMMENT '转交目标用户ID（转交操作时）',
    `target_user_name` VARCHAR(50) DEFAULT NULL COMMENT '转交目标用户姓名',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_work_order` (`work_order_id`),
    KEY `idx_handler` (`handler_id`),
    KEY `idx_action` (`action`),
    KEY `idx_create_time` (`create_time`),
    CONSTRAINT `fk_record_order` FOREIGN KEY (`work_order_id`) REFERENCES `work_order` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_record_handler` FOREIGN KEY (`handler_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='处理记录表';

-- ----------------------------
-- 7. 评价表 review
-- ----------------------------
DROP TABLE IF EXISTS `review`;
CREATE TABLE `review` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
    `work_order_id` BIGINT NOT NULL COMMENT '工单ID',
    `reviewer_id` BIGINT NOT NULL COMMENT '评价人ID（申请人）',
    `handler_id` BIGINT DEFAULT NULL COMMENT '被评价处理人ID',
    `rating` TINYINT NOT NULL COMMENT '评分：1-5星',
    `content` VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
    `is_anonymous` TINYINT NOT NULL DEFAULT 0 COMMENT '是否匿名：0否 1是',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order` (`work_order_id`),
    KEY `idx_reviewer` (`reviewer_id`),
    KEY `idx_handler` (`handler_id`),
    KEY `idx_rating` (`rating`),
    KEY `idx_create_time` (`create_time`),
    CONSTRAINT `fk_review_order` FOREIGN KEY (`work_order_id`) REFERENCES `work_order` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_review_reviewer` FOREIGN KEY (`reviewer_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';

-- =====================================================
-- 四、公共模块
-- =====================================================

-- ----------------------------
-- 8. 公告表 announcement
-- ----------------------------
DROP TABLE IF EXISTS `announcement`;
CREATE TABLE `announcement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
    `content` TEXT COMMENT '公告内容（支持HTML）',
    `summary` VARCHAR(500) DEFAULT NULL COMMENT '摘要',
    `publisher_id` BIGINT NOT NULL COMMENT '发布人ID',
    `publisher_name` VARCHAR(50) DEFAULT NULL COMMENT '发布人姓名（冗余）',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `top_flag` TINYINT NOT NULL DEFAULT 0 COMMENT '是否置顶：0否 1是',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0草稿 1已发布 2已下架',
    `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览次数',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_publisher` (`publisher_id`),
    KEY `idx_publish_time` (`publish_time`),
    KEY `idx_status` (`status`),
    KEY `idx_top_flag` (`top_flag`),
    CONSTRAINT `fk_announce_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告表';

-- ----------------------------
-- 9. 站内消息表 message
-- ----------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `user_id` BIGINT NOT NULL COMMENT '接收人ID',
    `title` VARCHAR(200) NOT NULL COMMENT '消息标题',
    `content` TEXT COMMENT '消息内容',
    `type` TINYINT NOT NULL DEFAULT 1 COMMENT '消息类型：1工单提醒 2状态变更 3系统通知',
    `related_order_id` BIGINT DEFAULT NULL COMMENT '关联工单ID',
    `related_order_no` VARCHAR(50) DEFAULT NULL COMMENT '关联工单编号（冗余）',
    `is_read` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读：0否 1是',
    `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`),
    KEY `idx_type` (`type`),
    KEY `idx_is_read` (`is_read`),
    KEY `idx_related_order` (`related_order_id`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_user_read` (`user_id`, `is_read`),
    CONSTRAINT `fk_message_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='站内消息表';

-- ----------------------------
-- 10. 系统配置表 system_config
-- ----------------------------
DROP TABLE IF EXISTS `system_config`;
CREATE TABLE `system_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键（唯一）',
    `config_value` TEXT COMMENT '配置值',
    `config_type` VARCHAR(50) DEFAULT NULL COMMENT '配置类型：string/number/boolean/json',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '配置说明',
    `group_name` VARCHAR(50) DEFAULT NULL COMMENT '配置分组',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序号',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`),
    KEY `idx_group` (`group_name`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- ----------------------------
-- 11. 操作日志表 operation_log
-- ----------------------------
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '操作用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '操作用户名',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
    `module` VARCHAR(50) DEFAULT NULL COMMENT '操作模块',
    `action` VARCHAR(100) DEFAULT NULL COMMENT '操作动作',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '操作描述',
    `request_method` VARCHAR(10) DEFAULT NULL COMMENT '请求方法',
    `request_url` VARCHAR(500) DEFAULT NULL COMMENT '请求URL',
    `request_params` TEXT COMMENT '请求参数',
    `response_code` VARCHAR(10) DEFAULT NULL COMMENT '响应状态码',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `user_agent` VARCHAR(500) DEFAULT NULL COMMENT '用户代理',
    `execution_time` INT DEFAULT NULL COMMENT '执行时长（毫秒）',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0失败 1成功',
    `error_message` TEXT COMMENT '错误信息',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`),
    KEY `idx_module` (`module`),
    KEY `idx_action` (`action`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- =====================================================
-- 五、初始化数据
-- =====================================================

-- ----------------------------
-- 1. 初始化部门数据
-- ----------------------------
INSERT INTO `sys_department` (`id`, `name`, `code`, `parent_id`, `sort_order`, `status`, `create_time`) VALUES
(1, '行政办公室', 'ADMIN', 0, 1, 1, NOW()),
(2, '信息中心', 'IT', 0, 2, 1, NOW()),
(3, '后勤处', 'LOGISTICS', 0, 3, 1, NOW()),
(4, '人事科', 'HR', 1, 1, 1, NOW()),
(5, '财务科', 'FINANCE', 1, 2, 1, NOW()),
(6, '网络运维组', 'IT_NETWORK', 2, 1, 1, NOW()),
(7, '设备维修组', 'IT_DEVICE', 3, 1, 1, NOW()),
(8, '物业服务组', 'LOGISTICS_PROPERTY', 3, 2, 1, NOW());

-- ----------------------------
-- 2. 初始化角色数据
-- ----------------------------
INSERT INTO `sys_role` (`id`, `name`, `code`, `description`, `permissions`, `sort_order`, `status`, `create_time`) VALUES
(1, '超级管理员', 'admin_super', '系统超级管理员，拥有所有权限', '["*"]', 1, 1, NOW()),

(2, '行政人员', 'admin_staff', '行政办公室工作人员，可管理工单、公告等', '["workorder:view_all","workorder:handle","handler:accept","handler:reject","handler:process","handler:complete","handler:transfer","admin:order","admin:announce","admin:stat"]', 2, 1, NOW()),

(3, 'IT运维', 'handler_it', 'IT运维人员，负责网络、设备等IT相关工单', '["workorder:view","workorder:create","workorder:cancel","workorder:review","handler:view","handler:accept","handler:reject","handler:process","handler:complete","handler:transfer"]', 3, 1, NOW()),

(4, '后勤人员', 'handler_logistics', '后勤处工作人员，负责设备维修、物业等工单', '["workorder:view","workorder:create","workorder:cancel","workorder:review","handler:view","handler:accept","handler:reject","handler:process","handler:complete","handler:transfer"]', 4, 1, NOW()),

(5, '教师', 'teacher', '学院教师，可提交工单和查看进度', '["workorder:create","workorder:view","workorder:cancel","workorder:review"]', 5, 1, NOW()),

(6, '学生', 'student', '在校学生，可提交工单和查看进度', '["workorder:create","workorder:view","workorder:cancel","workorder:review"]', 6, 1, NOW());

-- ----------------------------
-- 3. 初始化用户数据（密码均为 123456，BCrypt加密）
-- ----------------------------
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `phone`, `email`, `dept_id`, `role_id`, `status`, `create_time`) VALUES
-- 管理员（密码：123456）
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', '13800000000', 'admin@college.edu', 1, 1, 1, NOW()),

-- 行政人员（密码：123456）
(2, 'zhangwei', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '张伟', '13800000001', 'zhangwei@college.edu', 1, 2, 1, NOW()),

-- IT运维人员（密码：123456）
(3, 'lishimin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '李师敏', '13800000002', 'lishimin@college.edu', 2, 3, 1, NOW()),
(4, 'wangqiang', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '王强', '13800000003', 'wangqiang@college.edu', 6, 3, 1, NOW()),

-- 后勤人员（密码：123456）
(5, 'wangshifu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '王师傅', '13800000004', 'wangshifu@college.edu', 3, 4, 1, NOW()),
(6, 'zhaoliu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '赵六', '13800000005', 'zhaoliu@college.edu', 7, 4, 1, NOW()),
(7, 'sunba', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '孙八', '13800000006', 'sunba@college.edu', 8, 4, 1, NOW()),

-- 教师（密码：123456）
(8, '2020001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '陈教授', '13900000001', 'chen@college.edu', 1, 5, 1, NOW()),
(9, '2020002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '刘讲师', '13900000002', 'liu@college.edu', 1, 5, 1, NOW()),

-- 学生（密码：123456）
(10, '2021001001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '张三', '13700000001', 'zhangsan@student.edu', 1, 6, 1, NOW()),
(11, '2021001002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '李四', '13700000002', 'lisi@student.edu', 1, 6, 1, NOW()),
(12, '2021001003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '王五', '13700000003', 'wangwu@student.edu', 1, 6, 1, NOW());

-- 更新部门负责人
UPDATE `sys_department` SET `leader_id` = 2 WHERE `id` = 1;  -- 行政办公室负责人：张伟
UPDATE `sys_department` SET `leader_id` = 3 WHERE `id` = 2;  -- 信息中心负责人：李师敏
UPDATE `sys_department` SET `leader_id` = 5 WHERE `id` = 3;  -- 后勤处负责人：王师傅

-- ----------------------------
-- 4. 初始化表单类型数据
-- ----------------------------
INSERT INTO `form_type` (`id`, `name`, `code`, `icon`, `description`, `form_config`, `workflow_config`, `default_handler_dept_id`, `sort_order`, `status`, `create_time`) VALUES
(
    1, '设备报修', 'equipment_repair', 'repair',
    '空调、投影仪、桌椅、网络设备等报修',
    '{"fields": [
        {"name": "category", "type": "select", "label": "报修类型", "required": true, "placeholder": "请选择报修类型", "options": [
            {"label": "空调", "value": "air_conditioner"},
            {"label": "投影仪", "value": "projector"},
            {"label": "桌椅", "value": "desk_chair"},
            {"label": "网络设备", "value": "network_device"},
            {"label": "门锁", "value": "door_lock"},
            {"label": "其他", "value": "other"}
        ]},
        {"name": "location", "type": "text", "label": "位置", "required": true, "placeholder": "如：教学楼A栋 301教室"},
        {"name": "description", "type": "textarea", "label": "问题描述", "required": true, "placeholder": "请详细描述故障情况", "maxLength": 500},
        {"name": "urgency", "type": "radio", "label": "紧急程度", "required": true, "options": [
            {"label": "一般（24小时内处理）", "value": 1},
            {"label": "紧急（4小时内处理）", "value": 2},
            {"label": "非常紧急（立即处理）", "value": 3}
        ]},
        {"name": "attachments", "type": "file", "label": "附件图片", "required": false, "accept": "image/*", "maxSize": 5, "maxCount": 3}
    ]}',
    '{"rules": [
        {"type": "form_field", "field": "category", "value": "network_device", "assignToDept": 2},
        {"type": "form_field", "field": "category", "value": "air_conditioner", "assignToDept": 3},
        {"type": "form_field", "field": "category", "value": "projector", "assignToDept": 3},
        {"type": "default", "assignToDept": 3}
    ], "assignMode": "dept_leader"}',
    3, 1, 1, NOW()
),
(
    2, '会议室申请', 'meeting_room', 'meeting',
    '会议室预约使用申请',
    '{"fields": [
        {"name": "room_name", "type": "select", "label": "会议室", "required": true, "options": [
            {"label": "A301会议室（20人）", "value": "A301"},
            {"label": "A302会议室（30人）", "value": "A302"},
            {"label": "B101会议室（50人）", "value": "B101"},
            {"label": "学术报告厅（200人）", "value": "report"}
        ]},
        {"name": "use_date", "type": "date", "label": "使用日期", "required": true},
        {"name": "use_time_start", "type": "time", "label": "开始时间", "required": true},
        {"name": "use_time_end", "type": "time", "label": "结束时间", "required": true},
        {"name": "attendees", "type": "number", "label": "预计人数", "required": true, "min": 1},
        {"name": "purpose", "type": "textarea", "label": "使用用途", "required": true, "maxLength": 200},
        {"name": "equipment", "type": "checkbox", "label": "需要的设备", "required": false, "options": [
            {"label": "投影仪", "value": "projector"},
            {"label": "音响设备", "value": "audio"},
            {"label": "白板", "value": "whiteboard"},
            {"label": "视频会议设备", "value": "video_conf"}
        ]}
    ]}',
    '{"rules": [
        {"type": "default", "assignToDept": 1}
    ], "assignMode": "dept_leader"}',
    1, 2, 1, NOW()
),
(
    3, '用印申请', 'seal_application', 'stamp',
    '公章使用申请（证明、介绍信等）',
    '{"fields": [
        {"name": "seal_type", "type": "select", "label": "用印类型", "required": true, "options": [
            {"label": "公章", "value": "official_seal"},
            {"label": "法人章", "value": "legal_seal"},
            {"label": "合同专用章", "value": "contract_seal"}
        ]},
        {"name": "document_type", "type": "select", "label": "文件类型", "required": true, "options": [
            {"label": "证明材料", "value": "certificate"},
            {"label": "介绍信", "value": "letter_intro"},
            {"label": "合同协议", "value": "contract"},
            {"label": "其他文件", "value": "other"}
        ]},
        {"name": "document_name", "type": "text", "label": "文件名称", "required": true, "placeholder": "请输入需要盖章的文件名称"},
        {"name": "copies", "type": "number", "label": "份数", "required": true, "min": 1, "max": 10},
        {"name": "reason", "type": "textarea", "label": "用印事由", "required": true, "maxLength": 300},
        {"name": "attachments", "type": "file", "label": "相关材料", "required": false, "accept": ".pdf,.doc,.docx,.jpg,.png", "maxSize": 10, "maxCount": 5}
    ]}',
    '{"rules": [
        {"type": "default", "assignToDept": 1}
    ], "assignMode": "dept_leader"}',
    1, 3, 1, NOW()
),
(
    4, '网络问题', 'network_issue', 'wifi',
    '校园网络故障报修',
    '{"fields": [
        {"name": "net_type", "type": "select", "label": "网络类型", "required": true, "options": [
            {"label": "有线网络", "value": "wired"},
            {"label": "无线网络(WiFi)", "value": "wifi"},
            {"label": "VPN连接", "value": "vpn"},
            {"label": "校园网账号", "value": "account"}
        ]},
        {"name": "location", "type": "text", "label": "故障位置", "required": true, "placeholder": "如：教学楼A栋 3楼走廊"},
        {"name": "description", "type": "textarea", "label": "问题描述", "required": true, "placeholder": "请详细描述网络故障现象", "maxLength": 500},
        {"name": "urgency", "type": "radio", "label": "紧急程度", "required": true, "options": [
            {"label": "一般", "value": 1},
            {"label": "紧急（影响教学）", "value": 2},
            {"label": "非常紧急（全楼断网）", "value": 3}
        ]},
        {"name": "contact_phone", "type": "text", "label": "联系电话", "required": true, "placeholder": "方便维修人员联系您"},
        {"name": "attachments", "type": "file", "label": "截图", "required": false, "accept": "image/*", "maxSize": 5, "maxCount": 3}
    ]}',
    '{"rules": [
        {"type": "form_field", "field": "net_type", "value": "wired", "assignToDept": 6},
        {"type": "form_field", "field": "net_type", "value": "wifi", "assignToDept": 6},
        {"type": "form_field", "field": "net_type", "value": "vpn", "assignToDept": 6},
        {"type": "form_field", "field": "net_type", "value": "account", "assignToDept": 6},
        {"type": "default", "assignToDept": 6}
    ], "assignMode": "dept_leader"}',
    2, 4, 1, NOW()
),
(
    5, '物业报修', 'property_repair', 'property',
    '门窗、水电、卫生间等物业维修',
    '{"fields": [
        {"name": "repair_type", "type": "select", "label": "维修类型", "required": true, "options": [
            {"label": "水管漏水", "value": "water_leak"},
            {"label": "马桶故障", "value": "toilet"},
            {"label": "灯不亮", "value": "light"},
            {"label": "门窗损坏", "value": "door_window"},
            {"label": "墙面/地面损坏", "value": "wall_floor"},
            {"label": "其他", "value": "other"}
        ]},
        {"name": "location", "type": "text", "label": "位置", "required": true, "placeholder": "如：教学楼A栋 301教室 卫生间"},
        {"name": "description", "type": "textarea", "label": "问题描述", "required": true, "placeholder": "请详细描述损坏情况"},
        {"name": "urgency", "type": "radio", "label": "紧急程度", "required": true, "options": [
            {"label": "一般", "value": 1},
            {"label": "紧急", "value": 2},
            {"label": "非常紧急", "value": 3}
        ]},
        {"name": "attachments", "type": "file", "label": "现场照片", "required": false, "accept": "image/*", "maxSize": 5, "maxCount": 3}
    ]}',
    '{"rules": [
        {"type": "default", "assignToDept": 8}
    ], "assignMode": "dept_leader"}',
    8, 5, 1, NOW()
),
(
    6, '其他咨询', 'other_consult', 'consult',
    '其他问题咨询与建议',
    '{"fields": [
        {"name": "consult_type", "type": "select", "label": "咨询类型", "required": true, "options": [
            {"label": "教学相关", "value": "teaching"},
            {"label": "行政事务", "value": "admin"},
            {"label": "后勤服务", "value": "logistics"},
            {"label": "IT服务", "value": "it"},
            {"label": "意见建议", "value": "suggestion"},
            {"label": "其他", "value": "other"}
        ]},
        {"name": "title", "type": "text", "label": "咨询标题", "required": true, "placeholder": "请简要描述您的问题"},
        {"name": "content", "type": "textarea", "label": "详细内容", "required": true, "placeholder": "请详细描述您的问题或建议", "maxLength": 1000},
        {"name": "contact", "type": "text", "label": "联系方式", "required": false, "placeholder": "留下您的联系方式，方便回复"}
    ]}',
    '{"rules": [
        {"type": "form_field", "field": "consult_type", "value": "it", "assignToDept": 2},
        {"type": "form_field", "field": "consult_type", "value": "logistics", "assignToDept": 3},
        {"type": "form_field", "field": "consult_type", "value": "teaching", "assignToDept": 1},
        {"type": "form_field", "field": "consult_type", "value": "admin", "assignToDept": 1},
        {"type": "default", "assignToDept": 1}
    ], "assignMode": "dept_leader"}',
    1, 6, 1, NOW()
);

-- ----------------------------
-- 5. 初始化系统配置数据
-- ----------------------------
INSERT INTO `system_config` (`config_key`, `config_value`, `config_type`, `description`, `group_name`, `sort_order`, `status`) VALUES
-- 系统基础配置
('system_name', '学院事务一站式服务平台', 'string', '系统名称', 'system', 1, 1),
('system_logo', '/uploads/logo.png', 'string', '系统Logo', 'system', 2, 1),
('system_version', 'v1.0.0', 'string', '系统版本', 'system', 3, 1),

-- 安全配置
('password_min_length', '6', 'number', '密码最小长度', 'security', 1, 1),
('password_max_length', '20', 'number', '密码最大长度', 'security', 2, 1),
('token_expire_hours', '24', 'number', 'Token有效期（小时）', 'security', 3, 1),
('refresh_token_expire_days', '7', 'number', 'RefreshToken有效期（天）', 'security', 4, 1),
('captcha_enabled', 'true', 'boolean', '是否启用验证码', 'security', 5, 1),
('max_login_attempts', '5', 'number', '最大登录失败次数', 'security', 6, 1),

-- 文件上传配置
('upload_max_size', '5242880', 'number', '单文件最大上传大小（字节）5MB', 'upload', 1, 1),
('upload_allowed_types', 'jpg,jpeg,png,gif,webp,pdf,doc,docx,xls,xlsx', 'string', '允许上传的文件类型', 'upload', 2, 1),
('upload_image_max_count', '3', 'number', '图片最大上传数量', 'upload', 3, 1),

-- 工单配置
('order_auto_assign', 'true', 'boolean', '是否自动分配工单', 'order', 1, 1),
('order_reminder_hours', '24', 'number', '工单超时提醒时间（小时）', 'order', 2, 1),
('order_close_days', '30', 'number', '工单自动关闭时间（天）', 'order', 3, 1),

-- 评价配置
('review_enabled', 'true', 'boolean', '是否启用评价功能', 'review', 1, 1),
('review_reminder_days', '7', 'number', '完成后评价提醒天数', 'review', 2, 1);

-- ----------------------------
-- 6. 初始化公告数据
-- ----------------------------
INSERT INTO `announcement` (`title`, `content`, `summary`, `publisher_id`, `publisher_name`, `publish_time`, `top_flag`, `status`, `view_count`) VALUES
(
    '欢迎使用学院事务一站式服务平台',
    '<p>各位老师、同学们：</p><p>为方便大家办事，提高工作效率，学院现推出「学院事务一站式服务平台」。</p><p>您可以在这里：</p><ul><li>提交设备报修申请</li><li>预约会议室</li><li>申请用印服务</li><li>反馈网络问题</li><li>提交其他咨询建议</li></ul><p>所有工单均可实时跟踪处理进度，感谢您的使用！</p>',
    '平台上线通知，提供报修、预约、咨询等一站式服务',
    1, '系统管理员', NOW(), 1, 1, 128
),
(
    '五一劳动节放假安排',
    '<p>根据学校通知，2026年劳动节放假安排如下：</p><p>5月1日（周五）至5月5日（周二）放假调休，共5天。</p><p>4月27日（周日）、5月9日（周六）上班上课。</p><p>放假期间，后勤处和信息中心安排值班，如有紧急维修需求，请联系值班人员。</p>',
    '五一放假5天，4月27日和5月9日上班',
    2, '张伟', NOW(), 0, 1, 256
),
(
    '网络维护通知',
    '<p>信息中心将于本周六（5月10日）22:00至次日6:00进行网络设备维护，届时校园网络服务将暂时中断。</p><p>请各位老师和同学提前做好准备，如有紧急工作需求，请提前处理。</p><p>给您带来不便，敬请谅解！</p>',
    '周六晚网络维护，请提前做好准备',
    3, '李师敏', NOW(), 0, 1, 89
);

-- ----------------------------
-- 7. 创建演示工单数据
-- ----------------------------
INSERT INTO `work_order` (`order_no`, `form_type_id`, `title`, `form_data`, `applicant_id`, `handler_dept_id`, `current_handler_id`, `status`, `urgency`, `attachments`, `create_time`, `accept_time`, `complete_time`) VALUES
('20260508000001', 1, '教学楼A栋301空调不制冷', '{"category":"air_conditioner","categoryName":"空调","location":"教学楼A栋301教室","description":"空调不制冷，无法正常使用，室内温度很高","urgency":2}', 10, 3, 5, 2, 2, NULL, NOW(), DATE_ADD(NOW(), INTERVAL 10 MINUTE), NULL),
('20260508000002', 4, '图书馆无线网络无法连接', '{"net_type":"wifi","location":"图书馆2楼阅览室","description":"无线网络信号弱，无法正常连接使用","urgency":1,"contact_phone":"13700000001"}', 11, 2, 4, 1, 1, NULL, NOW(), NULL, NULL),
('20260508000003', 2, '预约A301会议室召开组会', '{"room_name":"A301","use_date":"2026-05-12","use_time_start":"14:00","use_time_end":"17:00","attendees":15,"purpose":"课题组周会","equipment":["projector","whiteboard"]}', 8, 1, 2, 1, 1, NULL, NOW(), NULL, NULL),
('20260508000004', 3, '学生成绩证明用印申请', '{"seal_type":"official_seal","document_type":"certificate","document_name":"学生成绩证明","copies":1,"reason":"学生申请出国需要成绩证明","attachments":["/uploads/demo/certificate.pdf"]}', 9, 1, 2, 3, 1, NULL, NOW(), DATE_ADD(NOW(), INTERVAL 30 MINUTE), NOW());

-- 处理记录
INSERT INTO `handle_record` (`work_order_id`, `handler_id`, `handler_name`, `action`, `content`) VALUES
(1, 10, '张三', 'create', '提交空调报修申请'),
(1, 5, '王师傅', 'accept', '已受理，正在安排维修人员'),
(2, 10, '张三', 'create', '提交网络问题反馈'),
(3, 8, '陈教授', 'create', '提交会议室预约申请'),
(4, 9, '刘讲师', 'create', '提交用印申请'),
(4, 2, '张伟', 'accept', '已受理用印申请'),
(4, 2, '张伟', 'complete', '公章已盖好，请到行政办公室领取');

-- 评价记录
INSERT INTO `review` (`work_order_id`, `reviewer_id`, `handler_id`, `rating`, `content`, `is_anonymous`, `create_time`) VALUES
(4, 9, 2, 5, '处理非常及时，服务态度很好！', 0, NOW());

-- 消息记录
INSERT INTO `message` (`user_id`, `title`, `content`, `type`, `related_order_id`, `related_order_no`, `is_read`, `create_time`) VALUES
(5, '您有新的工单待处理', '【设备报修】教学楼A栋301空调不制冷，请及时处理', 1, 1, '20260508000001', 0, NOW()),
(10, '工单已受理通知', '您提交的工单#20260508000001已被受理，处理人：王师傅', 2, 1, '20260508000001', 1, NOW()),
(4, '您有新的工单待处理', '【网络问题】图书馆无线网络无法连接，请及时处理', 1, 2, '20260508000002', 0, NOW()),
(2, '您有新的工单待处理', '【会议室申请】预约A301会议室召开组会，请及时处理', 1, 3, '20260508000003', 0, NOW()),
(2, '工单已完成通知', '您提交的工单#20260508000004【用印申请】已完成处理', 2, 4, '20260508000004', 0, NOW()),
(9, '待评价提醒', '您有一张已完成的工单等待评价，请点击查看', 2, 4, '20260508000004', 0, DATE_ADD(NOW(), INTERVAL 5 MINUTE));

-- =====================================================
-- 六、创建视图（方便查询）
-- =====================================================

-- 工单视图（包含关联信息）
CREATE OR REPLACE VIEW `v_work_order` AS
SELECT
    w.id,
    w.order_no,
    w.title,
    w.status,
    w.urgency,
    w.create_time,
    w.accept_time,
    w.complete_time,
    f.id AS form_type_id,
    f.name AS form_type_name,
    f.icon AS form_type_icon,
    a.id AS applicant_id,
    a.username AS applicant_username,
    a.real_name AS applicant_name,
    d.id AS handler_dept_id,
    d.name AS handler_dept_name,
    h.id AS current_handler_id,
    h.real_name AS current_handler_name
FROM work_order w
LEFT JOIN form_type f ON w.form_type_id = f.id
LEFT JOIN sys_user a ON w.applicant_id = a.id
LEFT JOIN sys_department d ON w.handler_dept_id = d.id
LEFT JOIN sys_user h ON w.current_handler_id = h.id;

-- 用户视图（包含部门角色信息）
CREATE OR REPLACE VIEW `v_user` AS
SELECT
    u.id,
    u.username,
    u.real_name,
    u.avatar,
    u.phone,
    u.email,
    u.status,
    u.last_login_time,
    u.create_time,
    d.id AS dept_id,
    d.name AS dept_name,
    d.code AS dept_code,
    r.id AS role_id,
    r.name AS role_name,
    r.code AS role_code
FROM sys_user u
LEFT JOIN sys_department d ON u.dept_id = d.id
LEFT JOIN sys_role r ON u.role_id = r.id
WHERE u.delete_flag = 0;

-- =====================================================
-- 七、创建存储过程
-- =====================================================

-- 生成工单编号的存储过程
DROP PROCEDURE IF EXISTS `sp_generate_order_no`;
DELIMITER //
CREATE PROCEDURE `sp_generate_order_no`(OUT out_order_no VARCHAR(50))
BEGIN
    DECLARE today_str VARCHAR(8);
    DECLARE max_seq INT;
    DECLARE new_seq INT;

    -- 获取今天日期字符串
    SET today_str = DATE_FORMAT(NOW(), '%Y%m%d');

    -- 获取今天最大的序号
    SELECT COALESCE(MAX(CAST(RIGHT(order_no, 6) AS UNSIGNED)), 0)
    INTO max_seq
    FROM work_order
    WHERE LEFT(order_no, 8) = today_str;

    -- 生成新序号
    SET new_seq = max_seq + 1;

    -- 拼接工单编号
    SET out_order_no = CONCAT(today_str, LPAD(new_seq, 6, '0'));
END //
DELIMITER ;

-- =====================================================
-- 八、创建定时任务事件（可按需启用）
-- =====================================================

-- 启用事件调度器
-- SET GLOBAL event_scheduler = ON;

-- 每日凌晨重置序号表（如果有序号表的话）
-- CREATE EVENT IF NOT EXISTS `e_reset_daily_seq`
-- ON SCHEDULE EVERY 1 DAY STARTS '00:00:00'
-- DO
--     UPDATE sys_config SET config_value = '0' WHERE config_key = 'daily_order_seq';

-- =====================================================
-- 九、索引优化建议
-- =====================================================

-- 如果数据量较大，可以考虑添加以下复合索引
-- ALTER TABLE `work_order` ADD INDEX `idx_status_create` (`status`, `create_time`);
-- ALTER TABLE `work_order` ADD INDEX `idx_handler_status` (`current_handler_id`, `status`);
-- ALTER TABLE `message` ADD INDEX `idx_user_type_read` (`user_id`, `type`, `is_read`);
-- ALTER TABLE `handle_record` ADD INDEX `idx_order_action` (`work_order_id`, `action`);

-- =====================================================
-- 十、初始化完成提示
-- =====================================================

-- 提示信息
SELECT '========================================' AS '';
SELECT '  数据库初始化完成！' AS '消息';
SELECT '========================================' AS '';
SELECT '' AS '';
SELECT '默认账号密码（建议首次登录后修改）：' AS '';
SELECT '----------------------------------------' AS '';
SELECT '  超级管理员: admin / 123456' AS '';
SELECT '  行政人员: zhangwei / 123456' AS '';
SELECT '  IT运维: lishimin / 123456' AS '';
SELECT '  后勤人员: wangshifu / 123456' AS '';
SELECT '  教师: 2020001 / 123456' AS '';
SELECT '  学生: 2021001001 / 123456' AS '';
SELECT '----------------------------------------' AS '';
SELECT '' AS '';
SELECT '初始化数据统计：' AS '';
SELECT CONCAT('  部门: ', (SELECT COUNT(*) FROM sys_department)) AS '';
SELECT CONCAT('  角色: ', (SELECT COUNT(*) FROM sys_role)) AS '';
SELECT CONCAT('  用户: ', (SELECT COUNT(*) FROM sys_user)) AS '';
SELECT CONCAT('  表单类型: ', (SELECT COUNT(*) FROM form_type)) AS '';
SELECT CONCAT('  演示工单: ', (SELECT COUNT(*) FROM work_order)) AS '';
SELECT CONCAT('  公告: ', (SELECT COUNT(*) FROM announcement)) AS '';
