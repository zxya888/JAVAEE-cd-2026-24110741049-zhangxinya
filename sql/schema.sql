-- 校园实验室设备借用管理系统 数据库建表脚本
-- MySQL 5.7 / 8.0，字符集 utf8mb4
CREATE DATABASE IF NOT EXISTS lab_equipment DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE lab_equipment;

DROP TABLE IF EXISTS operation_log;
DROP TABLE IF EXISTS notice;
DROP TABLE IF EXISTS borrow_record;
DROP TABLE IF EXISTS device;
DROP TABLE IF EXISTS device_category;
DROP TABLE IF EXISTS lab_user;

-- 用户表：学生 / 教师 / 管理员
CREATE TABLE lab_user (
    id              BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    username        VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录账号',
    password        VARCHAR(64)  NOT NULL COMMENT 'MD5 密码',
    real_name       VARCHAR(50)  NOT NULL COMMENT '姓名',
    role            VARCHAR(20)  NOT NULL DEFAULT 'STUDENT' COMMENT 'STUDENT/TEACHER/ADMIN',
    student_no      VARCHAR(30)  NULL COMMENT '学号/工号',
    phone           VARCHAR(20)  NULL COMMENT '联系电话',
    email           VARCHAR(100) NULL COMMENT '邮箱',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login_time DATETIME     NULL,
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户';

-- 设备分类
CREATE TABLE device_category (
    id          BIGINT      PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(50) NOT NULL UNIQUE COMMENT '分类名称',
    description VARCHAR(300) NULL,
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备分类';

-- 设备台账
CREATE TABLE device (
    id            BIGINT       PRIMARY KEY AUTO_INCREMENT,
    asset_no      VARCHAR(50)  NOT NULL UNIQUE COMMENT '资产编号',
    name          VARCHAR(100) NOT NULL COMMENT '设备名称',
    category_id   BIGINT       NOT NULL COMMENT '分类ID',
    model         VARCHAR(100) NULL COMMENT '规格型号',
    location      VARCHAR(100) NULL COMMENT '存放位置',
    total_qty     INT          NOT NULL DEFAULT 1 COMMENT '库存总量',
    available_qty INT          NOT NULL DEFAULT 1 COMMENT '可借数量',
    status        VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE' COMMENT 'AVAILABLE可借/MAINTENANCE维修/SCRAPPED报废',
    purchase_date DATE         NULL COMMENT '购置日期',
    price         DECIMAL(10,2) NULL COMMENT '单价',
    description   VARCHAR(500) NULL COMMENT '备注说明',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验室设备';

-- 借用单
CREATE TABLE borrow_record (
    id              BIGINT       PRIMARY KEY AUTO_INCREMENT,
    borrow_no       VARCHAR(40)  NOT NULL UNIQUE COMMENT '借用单号',
    user_id         BIGINT       NOT NULL COMMENT '借用人',
    device_id       BIGINT       NOT NULL COMMENT '设备',
    quantity        INT          NOT NULL DEFAULT 1 COMMENT '借用数量',
    purpose         VARCHAR(300) NULL COMMENT '借用用途',
    borrow_date     DATETIME     NULL COMMENT '借出(审批通过)时间',
    due_date        DATETIME     NOT NULL COMMENT '应还时间',
    return_date     DATETIME     NULL COMMENT '实际归还时间',
    status          VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING待审批/APPROVED借出中/REJECTED驳回/CANCELLED取消/OVERDUE逾期未还/RETURNED已归还',
    approve_user_id BIGINT       NULL COMMENT '审批人',
    approve_time    DATETIME     NULL,
    approve_remark  VARCHAR(300) NULL,
    return_remark   VARCHAR(300) NULL COMMENT '归还备注',
    damaged         TINYINT      NOT NULL DEFAULT 0 COMMENT '归还时是否有损坏',
    damage_qty      INT          NOT NULL DEFAULT 0 COMMENT '损坏/丢失数量',
    overdue_days    INT          NOT NULL DEFAULT 0 COMMENT '逾期天数',
    fine            DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '逾期罚金',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user (user_id),
    INDEX idx_device (device_id),
    INDEX idx_status_due (status, due_date),
    INDEX idx_create (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借用记录';

-- 站内通知（逾期提醒、审批结果、到期预警等）
CREATE TABLE notice (
    id          BIGINT      PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT      NOT NULL COMMENT '接收人',
    title       VARCHAR(150) NOT NULL,
    content     VARCHAR(600) NULL,
    type        VARCHAR(20) NOT NULL DEFAULT 'SYSTEM' COMMENT 'SYSTEM/APPLY/APPROVE/REJECT/OVERDUE/DUE_SOON/RETURN',
    related_id  BIGINT      NULL COMMENT '关联借用单ID，用于去重',
    read_status TINYINT     NOT NULL DEFAULT 0 COMMENT '0未读 1已读',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_read (user_id, read_status),
    INDEX idx_dedup (type, related_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知';

-- 操作日志
CREATE TABLE operation_log (
    id          BIGINT      PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT      NULL,
    real_name   VARCHAR(50) NULL,
    module      VARCHAR(30) NULL,
    action      VARCHAR(100) NULL,
    detail      VARCHAR(500) NULL,
    ip          VARCHAR(64) NULL,
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_create (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';
