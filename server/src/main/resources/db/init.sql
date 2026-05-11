-- 高校行政事务中心管理系统
-- Database: affairshub

-- 创建数据库
CREATE DATABASE IF NOT EXISTS affairshub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE affairshub;

-- ===================== 1. 部门表 =====================
DROP TABLE IF EXISTS sys_department;
CREATE TABLE sys_department (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '部门ID',
    parent_id BIGINT NOT NULL DEFAULT 0 COMMENT '父部门ID',
    name VARCHAR(50) NOT NULL COMMENT '部门名称',
    code VARCHAR(50) COMMENT '部门编码',
    leader VARCHAR(50) COMMENT '负责人',
    phone VARCHAR(20) COMMENT '联系电话',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态(1正常 0停用)',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_parent_id (parent_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- ===================== 2. 角色表 =====================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    name VARCHAR(50) NOT NULL COMMENT '角色名称',
    code VARCHAR(50) NOT NULL COMMENT '角色编码',
    description VARCHAR(200) COMMENT '角色描述',
    sort INT DEFAULT 0 COMMENT '排序',
    permissions VARCHAR(2000) COMMENT '权限标识(JSON)',
    status TINYINT DEFAULT 1 COMMENT '状态(1正常 0停用)',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_code (code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ===================== 3. 用户表 =====================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    avatar VARCHAR(255) COMMENT '头像URL',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    gender TINYINT DEFAULT 0 COMMENT '性别(0未知 1男 2女)',
    student_no VARCHAR(50) COMMENT '学号/工号',
    department_id BIGINT COMMENT '所属部门ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    status TINYINT DEFAULT 1 COMMENT '状态(1正常 0停用)',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_username (username),
    INDEX idx_department_id (department_id),
    INDEX idx_role_id (role_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ===================== 4. 表单类型表 =====================
DROP TABLE IF EXISTS form_type;
CREATE TABLE form_type (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '类型ID',
    name VARCHAR(50) NOT NULL COMMENT '类型名称',
    code VARCHAR(50) NOT NULL COMMENT '类型编码',
    icon VARCHAR(100) COMMENT '图标',
    color VARCHAR(20) DEFAULT '#1890ff' COMMENT '颜色',
    description VARCHAR(500) COMMENT '描述',
    form_config VARCHAR(2000) COMMENT '表单配置(JSON)',
    priority TINYINT DEFAULT 1 COMMENT '优先级(1低 2中 3高)',
    sort INT DEFAULT 0 COMMENT '排序号',
    estimated_hours INT DEFAULT 24 COMMENT '预计处理时长(小时)',
    status TINYINT DEFAULT 1 COMMENT '状态(1启用 0禁用)',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_code (code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表单类型表';

-- ===================== 5. 工单表 =====================
DROP TABLE IF EXISTS work_order;
CREATE TABLE work_order (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '工单ID',
    order_no VARCHAR(20) NOT NULL COMMENT '工单编号',
    title VARCHAR(200) NOT NULL COMMENT '工单标题',
    content TEXT COMMENT '工单内容',
    form_type_id BIGINT NOT NULL COMMENT '表单类型ID',
    creator_id BIGINT NOT NULL COMMENT '创建人ID',
    creator_name VARCHAR(50) COMMENT '创建人姓名',
    creator_department VARCHAR(50) COMMENT '创建人部门',
    current_handler_id BIGINT COMMENT '当前处理人ID',
    current_handler_name VARCHAR(50) COMMENT '当前处理人姓名',
    current_handler_department VARCHAR(50) COMMENT '当前处理人部门',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态(1待受理 2处理中 3待确认 4已完成 5已取消)',
    priority TINYINT DEFAULT 1 COMMENT '优先级(1低 2中 3高)',
    attachments VARCHAR(1000) COMMENT '附件(JSON数组)',
    deadline DATETIME COMMENT '截止时间',
    start_time DATETIME COMMENT '开始时间',
    finish_time DATETIME COMMENT '完成时间',
    score TINYINT COMMENT '评分(1-5)',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_order_no (order_no),
    INDEX idx_form_type_id (form_type_id),
    INDEX idx_creator_id (creator_id),
    INDEX idx_current_handler_id (current_handler_id),
    INDEX idx_status (status),
    INDEX idx_priority (priority),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单表';

-- ===================== 6. 处理记录表 =====================
DROP TABLE IF EXISTS handle_record;
CREATE TABLE handle_record (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    work_order_id BIGINT NOT NULL COMMENT '工单ID',
    operator_id BIGINT NOT NULL COMMENT '操作人ID',
    operator_name VARCHAR(50) NOT NULL COMMENT '操作人姓名',
    operator_department VARCHAR(50) COMMENT '操作人部门',
    action VARCHAR(20) NOT NULL COMMENT '操作类型(accept/reject/process/complete/cancel/transfer)',
    content TEXT COMMENT '处理说明',
    attachments VARCHAR(1000) COMMENT '附件(JSON数组)',
    from_handler_id BIGINT COMMENT '转交人ID(Transfer时)',
    to_handler_id BIGINT COMMENT '接收人ID(Transfer时)',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_work_order_id (work_order_id),
    INDEX idx_operator_id (operator_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处理记录表';

-- ===================== 7. 评价表 =====================
DROP TABLE IF EXISTS review;
CREATE TABLE review (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
    work_order_id BIGINT NOT NULL COMMENT '工单ID',
    reviewer_id BIGINT NOT NULL COMMENT '评价人ID',
    score TINYINT NOT NULL COMMENT '评分(1-5)',
    content VARCHAR(500) COMMENT '评价内容',
    is_anonymous TINYINT DEFAULT 0 COMMENT '是否匿名',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_work_order_id (work_order_id),
    INDEX idx_reviewer_id (reviewer_id),
    INDEX idx_score (score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- ===================== 8. 公告表 =====================
DROP TABLE IF EXISTS announcement;
CREATE TABLE announcement (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    type TINYINT DEFAULT 1 COMMENT '类型(1通知 2公告 3动态)',
    cover_image VARCHAR(255) COMMENT '封面图片',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶',
    is_banner TINYINT DEFAULT 0 COMMENT '是否Banner展示',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    status TINYINT DEFAULT 1 COMMENT '状态(1发布 0草稿)',
    publish_time DATETIME COMMENT '发布时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_status (status),
    INDEX idx_is_top (is_top),
    INDEX idx_publish_time (publish_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ===================== 9. 站内消息表 =====================
DROP TABLE IF EXISTS message;
CREATE TABLE message (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    user_id BIGINT NOT NULL COMMENT '接收用户ID',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    type VARCHAR(20) DEFAULT 'system' COMMENT '类型(system/work_order/announcement)',
    related_id BIGINT COMMENT '关联ID(工单ID/公告ID等)',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读',
    read_time DATETIME COMMENT '阅读时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_user_id (user_id),
    INDEX idx_is_read (is_read),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内消息表';

-- ===================== 10. 系统配置表 =====================
DROP TABLE IF EXISTS system_config;
CREATE TABLE system_config (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    config_key VARCHAR(100) NOT NULL COMMENT '配置键',
    config_value VARCHAR(500) COMMENT '配置值',
    config_name VARCHAR(100) COMMENT '配置名称',
    config_type VARCHAR(20) DEFAULT 'string' COMMENT '类型(string/int/boolean/json)',
    description VARCHAR(200) COMMENT '描述',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_config_key (config_key),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- ===================== 11. 操作日志表 =====================
DROP TABLE IF EXISTS operation_log;
CREATE TABLE operation_log (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '用户名',
    module VARCHAR(50) COMMENT '模块',
    operation VARCHAR(50) COMMENT '操作类型',
    method VARCHAR(200) COMMENT '请求方法',
    request_url VARCHAR(500) COMMENT '请求URL',
    request_params TEXT COMMENT '请求参数',
    request_method VARCHAR(10) COMMENT '请求方式',
    ip VARCHAR(50) COMMENT 'IP地址',
    location VARCHAR(100) COMMENT '操作地点',
    response_result TEXT COMMENT '响应结果',
    status TINYINT DEFAULT 1 COMMENT '状态(1成功 0失败)',
    error_msg TEXT COMMENT '错误信息',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_user_id (user_id),
    INDEX idx_module (module),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ===================== 12. 分发规则表 =====================
DROP TABLE IF EXISTS dispatch_rule;
CREATE TABLE dispatch_rule (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '规则ID',
    form_type_id BIGINT NOT NULL COMMENT '表单类型ID',
    department_id BIGINT COMMENT '指定部门ID',
    handler_id BIGINT COMMENT '指定处理人ID',
    priority TINYINT DEFAULT 1 COMMENT '优先级',
    conditions VARCHAR(500) COMMENT '匹配条件(JSON)',
    status TINYINT DEFAULT 1 COMMENT '状态(1启用 0禁用)',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_form_type_id (form_type_id),
    INDEX idx_department_id (department_id),
    INDEX idx_handler_id (handler_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分发规则表';

-- ===================== 初始化数据 =====================

-- 部门数据
INSERT INTO sys_department (id, parent_id, name, code, leader, phone, sort) VALUES
(1, 0, '行政办公室', 'ADMIN', '张主任', '010-12345601', 1),
(2, 0, '信息中心', 'IT', '李主任', '010-12345602', 2),
(3, 0, '后勤处', 'LOGISTICS', '王主任', '010-12345603', 3),
(4, 1, '人事科', 'ADMIN_HR', '刘科长', '010-12345611', 1),
(5, 1, '财务科', 'ADMIN_FIN', '陈科长', '010-12345612', 2),
(6, 2, '网络中心', 'IT_NET', '周工', '010-12345621', 1),
(7, 2, '数据中心', 'IT_DATA', '吴工', '010-12345622', 2),
(8, 3, '物业管理', 'LOG_PROP', '郑主管', '010-12345631', 1),
(9, 3, '餐饮管理', 'LOG_CANTEEN', '孙主管', '010-12345632', 2);

-- 角色数据 (权限用JSON数组格式)
INSERT INTO sys_role (id, name, code, description, sort, permissions, status) VALUES
(1, '超级管理员', 'SUPER_ADMIN', '系统超级管理员，拥有所有权限', 1, 
 '["*:*:*"]', 1),
(2, '行政人员', 'ADMIN_STAFF', '行政办公室工作人员', 2, 
 '["work_order:view","work_order:handle","department:manage","user:manage","announcement:publish"]', 1),
(3, 'IT运维', 'IT_STAFF', '信息中心IT运维人员', 3, 
 '["work_order:view","work_order:handle","form_type:manage"]', 1),
(4, '后勤人员', 'LOGISTICS_STAFF', '后勤处工作人员', 4, 
 '["work_order:view","work_order:handle"]', 1),
(5, '教师', 'TEACHER', '学校教师，可提交工单', 5, 
 '["work_order:create","work_order:view:own","announcement:view"]', 1),
(6, '学生', 'STUDENT', '在校学生，可提交工单', 6, 
 '["work_order:create","work_order:view:own","announcement:view"]', 1);

-- 用户数据 (密码都是 123456, BCrypt加密后)
INSERT INTO sys_user (id, username, password, real_name, phone, email, student_no, department_id, role_id, status) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', '13800000001', 'admin@college.edu', 'ADMIN001', 1, 1, 1),
(2, 'zhang_admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张明华', '13800000002', 'zhang@college.edu', 'EMP002', 1, 2, 1),
(3, 'li_it', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李伟', '13800000003', 'li@college.edu', 'EMP003', 2, 3, 1),
(4, 'wang_log', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王强', '13800000004', 'wang@college.edu', 'EMP004', 3, 4, 1),
(5, 'zhou_it', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '周杰', '13800000005', 'zhou@college.edu', 'EMP005', 6, 3, 1),
(6, 'zheng_log', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '郑海', '13800000006', 'zheng@college.edu', 'EMP006', 8, 4, 1),
(7, 'chen_teacher', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '陈思远', '13800000007', 'chen@college.edu', 'T2020001', 4, 5, 1),
(8, 'wang_teacher', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王丽', '13800000008', 'wangl@college.edu', 'T2020002', 5, 5, 1),
(9, 'liu_student', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '刘洋', '13800000009', 'liuy@college.edu', '2020010001', 2, 6, 1),
(10, 'zhao_student', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '赵敏', '13800000010', 'zhao@college.edu', '2020010002', 3, 6, 1),
(11, 'sun_student', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '孙浩', '13800000011', 'sun@college.edu', '2020010003', 1, 6, 1),
(12, 'wu_it', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '吴昊', '13800000012', 'wu@college.edu', 'EMP007', 7, 3, 1);

-- 表单类型数据
INSERT INTO form_type (id, name, code, icon, color, description, priority, estimated_hours, status) VALUES
(1, '设备报修', 'DEVICE_REPAIR', 'tool', '#1890ff', '教室、办公室设备故障报修', 2, 24, 1),
(2, '会议室申请', 'MEETING_ROOM', 'schedule', '#52c41a', '会议室预约使用申请', 1, 2, 1),
(3, '用印申请', 'STAMP_USE', 'file-text', '#fa8c16', '公章、法人章使用申请', 3, 48, 1),
(4, '网络问题', 'NETWORK_ISSUE', 'wifi', '#f5222d', '校园网故障、带宽申请', 2, 8, 1),
(5, '物业报修', 'PROPERTY_REPAIR', 'home', '#722ed1', '水电、门窗、空调等物业维修', 1, 24, 1),
(6, '其他咨询', 'OTHER_CONSULT', 'message', '#8c8c8c', '其他行政事务咨询', 1, 24, 1);

-- 分发规则数据
INSERT INTO dispatch_rule (id, form_type_id, department_id, handler_id, priority, status) VALUES
(1, 1, NULL, 3, 1, 1),
(2, 2, 1, 2, 1, 1),
(3, 3, 1, 2, 1, 1),
(4, 4, 6, 5, 1, 1),
(5, 5, 8, 6, 1, 1),
(6, 6, NULL, 2, 1, 1);

-- 公告数据
INSERT INTO announcement (id, title, content, type, is_top, is_banner, view_count, status, publish_time) VALUES
(1, '关于2024年暑假期间值班安排的通知', '各部门：根据学校统一安排，现就2024年暑假期间行政值班工作通知如下...', 1, 1, 1, 156, 1, NOW()),
(2, '行政事务中心系统升级公告', '尊敬的用户：为提升服务质量，行政事务中心系统将于本周六进行升级维护...', 2, 1, 0, 89, 1, NOW()),
(3, '新增网络故障快速报修通道', '为提高网络问题处理效率，现新增网络故障快速报修通道，IT运维人员将在2小时内响应...', 3, 0, 0, 45, 1, NOW());

-- 系统配置数据
INSERT INTO system_config (id, config_key, config_value, config_name, config_type, description, sort) VALUES
(1, 'work_order.auto_assign', 'true', '工单自动派发', 'boolean', '是否开启工单自动派发', 1),
(2, 'work_order.timeout_hours', '48', '工单超时时间', 'int', '工单未处理超时时间（小时）', 2),
(3, 'work_order.sla_enabled', 'true', '启用SLA', 'boolean', '是否启用服务等级协议', 3),
(4, 'message.email_enabled', 'false', '邮件通知', 'boolean', '是否启用邮件通知', 4),
(5, 'message.sms_enabled', 'false', '短信通知', 'boolean', '是否启用短信通知', 5),
(6, 'system.site_name', '高校行政事务中心', '系统名称', 'string', '系统显示名称', 0);

-- 工单数据
INSERT INTO work_order (id, order_no, title, content, form_type_id, creator_id, creator_name, creator_department, current_handler_id, current_handler_name, current_handler_department, status, priority, deadline) VALUES
(1, '2024050800001', 'A栋302教室投影仪故障', 'A栋302教室投影仪无法开机，请尽快安排维修。', 1, 9, '刘洋', '计算机学院', 3, '李伟', '信息中心', 2, 2, DATE_ADD(NOW(), INTERVAL 1 DAY)),
(2, '2024050700001', '申请使用第一会议室', '下周一上午9:00-11:00需使用第一会议室召开部门会议，预计15人参加。', 2, 7, '陈思远', '人事科', 2, '张明华', '行政办公室', 2, 1, DATE_ADD(NOW(), INTERVAL 2 DAY)),
(3, '2024050600001', '校园网无法连接', '学生宿舍区网络频繁掉线，影响正常学习和上网课。', 4, 10, '赵敏', '计算机学院', 5, '周杰', '网络中心', 2, 3, DATE_ADD(NOW(), INTERVAL 4 HOUR)),
(4, '2024050500001', '办公室空调不制冷', '行政楼501办公室空调不制冷，天气炎热急需维修。', 5, 11, '孙浩', '信息中心', 6, '郑海', '物业管理', 3, 2, DATE_ADD(NOW(), INTERVAL 12 HOUR));

-- 处理记录数据
INSERT INTO handle_record (id, work_order_id, operator_id, operator_name, operator_department, action, content) VALUES
(1, 1, 9, '刘洋', '计算机学院', 'create', '提交设备报修工单'),
(2, 2, 7, '陈思远', '人事科', 'create', '提交会议室申请'),
(3, 2, 2, '张明华', '行政办公室', 'accept', '已受理，正在处理'),
(4, 3, 10, '赵敏', '计算机学院', 'create', '提交网络问题工单'),
(5, 3, 5, '周杰', '网络中心', 'accept', '已收到，正在排查问题'),
(6, 4, 11, '孙浩', '信息中心', 'create', '提交物业报修工单'),
(7, 4, 6, '郑海', '物业管理', 'accept', '已受理，稍后安排师傅上门'),
(8, 4, 6, '郑海', '物业管理', 'process', '已完成初步检查，需要更换压缩机零件');

-- 评价数据
INSERT INTO review (id, work_order_id, reviewer_id, score, content, is_anonymous) VALUES
(1, 1, 9, 5, '处理速度很快，维修师傅很专业！', 0);

-- 消息数据
INSERT INTO message (id, user_id, title, content, type, related_id) VALUES
(1, 9, '工单已受理', '您提交的工单[A栋302教室投影仪故障]已被处理人李伟受理', 'work_order', 1),
(2, 10, '工单已受理', '您提交的工单[校园网无法连接]已被处理人周杰受理', 'work_order', 3),
(3, 11, '工单处理中', '您提交的工单[办公室空调不制冷]正在处理中', 'work_order', 4);

-- 操作员日志示例
INSERT INTO operation_log (id, user_id, username, module, operation, method, request_url, status) VALUES
(1, 1, 'admin', '用户管理', '登录', 'POST', '/api/auth/login', 1),
(2, 1, 'admin', '工单管理', '查看', 'GET', '/api/admin/work-orders', 1);

-- ===================== 视图 =====================

-- 工单完整信息视图
DROP VIEW IF EXISTS v_work_order_full;
CREATE VIEW v_work_order_full AS
SELECT 
    w.id, w.order_no, w.title, w.content,
    w.status, w.priority, w.score,
    f.name AS form_type_name, f.color AS form_type_color,
    c.real_name AS creator_name, c.phone AS creator_phone,
    d.name AS creator_department,
    h.real_name AS handler_name,
    hd.name AS handler_department,
    w.create_time, w.update_time, w.finish_time
FROM work_order w
LEFT JOIN form_type f ON w.form_type_id = f.id
LEFT JOIN sys_user c ON w.creator_id = c.id
LEFT JOIN sys_department d ON c.department_id = d.id
LEFT JOIN sys_user h ON w.current_handler_id = h.id
LEFT JOIN sys_department hd ON h.department_id = hd.id
WHERE w.deleted = 0;

-- 用户完整信息视图
DROP VIEW IF EXISTS v_user_full;
CREATE VIEW v_user_full AS
SELECT 
    u.id, u.username, u.real_name, u.phone, u.email,
    u.student_no, u.status, u.last_login_time,
    r.name AS role_name, r.code AS role_code,
    d.name AS department_name,
    u.create_time
FROM sys_user u
LEFT JOIN sys_role r ON u.role_id = r.id
LEFT JOIN sys_department d ON u.department_id = d.id
WHERE u.deleted = 0;

-- ===================== 存储过程 =====================

-- 生成工单编号
DROP PROCEDURE IF EXISTS generate_order_no;
DELIMITER //
CREATE PROCEDURE generate_order_no(OUT out_order_no VARCHAR(20))
BEGIN
    DECLARE today_str VARCHAR(8);
    DECLARE max_seq INT;
    
    SET today_str = DATE_FORMAT(NOW(), '%Y%m%d');
    
    SELECT IFNULL(MAX(CAST(RIGHT(order_no, 6) AS UNSIGNED)), 0) 
    INTO max_seq 
    FROM work_order 
    WHERE LEFT(order_no, 8) = today_str AND deleted = 0;
    
    SET out_order_no = CONCAT(today_str, LPAD(max_seq + 1, 6, '0'));
END //
DELIMITER ;
