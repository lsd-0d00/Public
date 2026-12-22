-- =============================================================
-- 社团活动报名与签到管理系统 数据库初始化脚本
-- 适用：MySQL 8.0.16+（CHECK 约束生效）；字符集 utf8mb4
-- 文件：sql/init.sql
-- 说明：脚本会重建 7 张业务表并写入演示数据，请勿在生产库直接执行
-- =============================================================
CREATE DATABASE IF NOT EXISTS club_activity
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
USE club_activity;
SET NAMES utf8mb4;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS audit_log;
DROP TABLE IF EXISTS checkin_session;
DROP TABLE IF EXISTS activity_registration;
DROP TABLE IF EXISTS club_publish_apply;
DROP TABLE IF EXISTS activity;
DROP TABLE IF EXISTS club;
DROP TABLE IF EXISTS sys_user;
SET FOREIGN_KEY_CHECKS = 1;

-- -------------------------------------------------------------
-- 1. 系统用户表
-- -------------------------------------------------------------
CREATE TABLE sys_user (
  user_id        BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  username       VARCHAR(32)  NOT NULL COMMENT '登录名：学生学号/负责人账号/管理员账号',
  password_hash  VARCHAR(255) NOT NULL COMMENT 'PBKDF2 密码：迭代次数$Base64盐$Base64摘要',
  real_name      VARCHAR(50)  NOT NULL COMMENT '真实姓名',
  role           VARCHAR(16)  NOT NULL COMMENT 'STUDENT 学生 / LEADER 社团负责人 / ADMIN 社团管理员',
  status         TINYINT      NOT NULL DEFAULT 1 COMMENT '1 启用，0 停用',
  last_login_at  DATETIME     NULL COMMENT '最近登录时间',
  created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id),
  UNIQUE KEY uk_user_username (username),
  KEY idx_user_role_status (role, status),
  CONSTRAINT chk_user_role CHECK (role IN ('STUDENT','LEADER','ADMIN')),
  CONSTRAINT chk_user_status CHECK (status IN (0,1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统用户表';

-- -------------------------------------------------------------
-- 2. 社团表（一个社团对应一个负责人账号）
-- -------------------------------------------------------------
CREATE TABLE club (
  club_id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '社团ID',
  leader_id       BIGINT UNSIGNED NOT NULL COMMENT '负责人用户ID（唯一，一个账号负责一个社团）',
  club_name       VARCHAR(60)  NOT NULL COMMENT '社团名称',
  category        VARCHAR(20)  NOT NULL COMMENT '学术科技/文化艺术/体育竞技/志愿公益/创新创业',
  description     VARCHAR(500) NULL COMMENT '社团简介',
  account_status  VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE 启用 / DISABLED 停用',
  publish_status  VARCHAR(16)  NOT NULL DEFAULT 'NONE' COMMENT 'NONE/PENDING/APPROVED/REJECTED/REVOKED',
  created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (club_id),
  UNIQUE KEY uk_club_name (club_name),
  UNIQUE KEY uk_club_leader (leader_id),
  KEY idx_club_publish_status (publish_status),
  CONSTRAINT fk_club_leader FOREIGN KEY (leader_id) REFERENCES sys_user (user_id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT chk_club_account CHECK (account_status IN ('ACTIVE','DISABLED')),
  CONSTRAINT chk_club_publish CHECK (publish_status IN ('NONE','PENDING','APPROVED','REJECTED','REVOKED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='社团表';

-- -------------------------------------------------------------
-- 3. 社团发布权限申请表
-- -------------------------------------------------------------
CREATE TABLE club_publish_apply (
  apply_id        BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  club_id         BIGINT UNSIGNED NOT NULL COMMENT '申请社团ID',
  apply_reason    VARCHAR(500) NOT NULL COMMENT '申请说明',
  status          VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
  reviewer_id     BIGINT UNSIGNED NULL COMMENT '审核管理员ID',
  review_comment  VARCHAR(500) NULL COMMENT '审核意见（驳回时必填）',
  applied_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  reviewed_at     DATETIME     NULL,
  PRIMARY KEY (apply_id),
  KEY idx_apply_club_status (club_id, status),
  KEY idx_apply_status_time (status, applied_at),
  CONSTRAINT fk_apply_club FOREIGN KEY (club_id) REFERENCES club (club_id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_apply_reviewer FOREIGN KEY (reviewer_id) REFERENCES sys_user (user_id)
    ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT chk_apply_status CHECK (status IN ('PENDING','APPROVED','REJECTED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='社团发布权限申请表';

-- -------------------------------------------------------------
-- 4. 活动表
-- -------------------------------------------------------------
CREATE TABLE activity (
  activity_id       BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  club_id           BIGINT UNSIGNED NOT NULL COMMENT '发布社团ID',
  title             VARCHAR(100) NOT NULL COMMENT '活动名称',
  description       TEXT         NOT NULL COMMENT '活动说明（纯文本）',
  location          VARCHAR(100) NOT NULL COMMENT '活动地点',
  start_time        DATETIME     NOT NULL COMMENT '活动开始时间',
  end_time          DATETIME     NOT NULL COMMENT '活动结束时间',
  reg_start_time    DATETIME     NOT NULL COMMENT '报名开始时间',
  reg_end_time      DATETIME     NOT NULL COMMENT '报名截止时间',
  capacity          INT UNSIGNED NOT NULL COMMENT '名额上限（1-500）',
  registered_count  INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '当前有效报名人数（原子维护）',
  checkin_mode      VARCHAR(8)   NOT NULL COMMENT 'CODE 签到码 / FORM 表单签到',
  status            VARCHAR(16)  NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/PUBLISHED/CANCELLED/ENDED/ARCHIVED',
  cancel_reason     VARCHAR(300) NULL COMMENT '取消理由（取消时必填）',
  created_by        BIGINT UNSIGNED NOT NULL COMMENT '创建人（负责人）',
  published_at      DATETIME     NULL COMMENT '发布时间',
  archived_at       DATETIME     NULL COMMENT '归档时间',
  created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (activity_id),
  KEY idx_activity_club_status (club_id, status),
  KEY idx_activity_status_reg (status, reg_start_time, reg_end_time),
  KEY idx_activity_status_end (status, end_time),
  CONSTRAINT fk_activity_club FOREIGN KEY (club_id) REFERENCES club (club_id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_activity_creator FOREIGN KEY (created_by) REFERENCES sys_user (user_id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT chk_activity_status CHECK (status IN ('DRAFT','PUBLISHED','CANCELLED','ENDED','ARCHIVED')),
  CONSTRAINT chk_activity_mode CHECK (checkin_mode IN ('CODE','FORM')),
  CONSTRAINT chk_activity_capacity CHECK (capacity BETWEEN 1 AND 500),
  CONSTRAINT chk_activity_count CHECK (registered_count <= capacity),
  CONSTRAINT chk_activity_time CHECK (
    end_time > start_time
    AND reg_start_time < reg_end_time
    AND reg_end_time <= start_time
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='社团活动表';

-- -------------------------------------------------------------
-- 5. 活动报名表
-- -------------------------------------------------------------
CREATE TABLE activity_registration (
  reg_id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '报名记录ID',
  activity_id          BIGINT UNSIGNED NOT NULL COMMENT '活动ID',
  student_id           BIGINT UNSIGNED NOT NULL COMMENT '学生用户ID',
  status               VARCHAR(16)  NOT NULL DEFAULT 'SIGNED' COMMENT 'SIGNED/CHECKED_IN/ABSENT/CANCELLED',
  registered_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '首次报名时间',
  cancelled_at         DATETIME     NULL COMMENT '取消时间',
  checkin_time         DATETIME     NULL COMMENT '签到时间',
  checkin_method       VARCHAR(8)   NULL COMMENT 'CODE/FORM/MANUAL',
  checkin_operator_id  BIGINT UNSIGNED NULL COMMENT '补签操作人（负责人）',
  updated_at           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (reg_id),
  UNIQUE KEY uk_reg_activity_student (activity_id, student_id),
  KEY idx_reg_student_status (student_id, status),
  KEY idx_reg_activity_status (activity_id, status),
  CONSTRAINT fk_reg_activity FOREIGN KEY (activity_id) REFERENCES activity (activity_id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_reg_student FOREIGN KEY (student_id) REFERENCES sys_user (user_id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_reg_operator FOREIGN KEY (checkin_operator_id) REFERENCES sys_user (user_id)
    ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT chk_reg_status CHECK (status IN ('SIGNED','CHECKED_IN','ABSENT','CANCELLED')),
  CONSTRAINT chk_reg_method CHECK (checkin_method IS NULL OR checkin_method IN ('CODE','FORM','MANUAL'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='活动报名表（同时保存考勤结果）';

-- -------------------------------------------------------------
-- 6. 签到会话表（一个活动一条会话记录，保存当前签到码摘要）
-- -------------------------------------------------------------
CREATE TABLE checkin_session (
  session_id      BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '签到会话ID',
  activity_id     BIGINT UNSIGNED NOT NULL COMMENT '活动ID（一个活动仅一条会话）',
  status          VARCHAR(8)   NOT NULL DEFAULT 'CLOSED' COMMENT 'OPEN/CLOSED',
  code_hash       CHAR(64)     NULL COMMENT 'SHA-256(签到码:活动ID)，仅 CODE 模式',
  code_expire_at  DATETIME     NULL COMMENT '当前签到码过期时间',
  opened_by       BIGINT UNSIGNED NULL COMMENT '开启人（负责人）',
  opened_at       DATETIME     NULL COMMENT '本次开启时间',
  closed_at       DATETIME     NULL COMMENT '关闭时间',
  updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (session_id),
  UNIQUE KEY uk_session_activity (activity_id),
  KEY idx_session_status (status),
  CONSTRAINT fk_session_activity FOREIGN KEY (activity_id) REFERENCES activity (activity_id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_session_opener FOREIGN KEY (opened_by) REFERENCES sys_user (user_id)
    ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT chk_session_status CHECK (status IN ('OPEN','CLOSED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='签到会话表';

-- -------------------------------------------------------------
-- 7. 操作审计日志表
-- -------------------------------------------------------------
CREATE TABLE audit_log (
  log_id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  operator_id    BIGINT UNSIGNED NULL COMMENT '操作人ID；系统任务为 NULL',
  operator_role  VARCHAR(16)  NOT NULL COMMENT 'STUDENT/LEADER/ADMIN/SYSTEM',
  action         VARCHAR(40)  NOT NULL COMMENT '动作编码，如 APPROVE_PERMISSION / PUBLISH_ACTIVITY',
  target_type    VARCHAR(20)  NOT NULL COMMENT '对象类型：CLUB/APPLY/ACTIVITY/REGISTRATION/USER',
  target_id      BIGINT UNSIGNED NULL COMMENT '对象ID',
  detail         VARCHAR(500) NULL COMMENT '操作说明 / 变更摘要',
  ip             VARCHAR(45)  NULL COMMENT '操作人IP（兼容 IPv6）',
  created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (log_id),
  KEY idx_audit_operator (operator_id, created_at),
  KEY idx_audit_target (target_type, target_id),
  KEY idx_audit_action_time (action, created_at),
  CONSTRAINT fk_audit_operator FOREIGN KEY (operator_id) REFERENCES sys_user (user_id)
    ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='操作审计日志表';

-- =============================================================
-- 演示数据（所有演示账号密码仅用于本地验收，上线前必须修改）
-- 管理员   admin      / Admin@123
-- 负责人   leader01   / Leader@123
-- 学生     student01  / Student@123
-- 学生     student02  / Student@123
-- =============================================================
INSERT INTO sys_user (username, password_hash, real_name, role, status) VALUES
('admin', '120000$L7QBKfxDN668acRzy4KvRA==$HmxZ4aAss/N/4urXHWP7klTBtREY0WZtiuilz5RYfsA=', '系统管理员', 'ADMIN', 1),
('student01', '120000$fkFvrzlph/P3F7kiFtAZxw==$yROYZNKgdsVjXhT68kvgU9nvVVnxLEazbJ0nhkw52Yg=', '陈思远', 'STUDENT', 1),
('student02', '120000$H93/OYgL8L2Myak1YP4jUA==$yFvKLdTxe47mgs5ZPyjtTScQK91F5Rssq/nUsWnYEao=', '周雨桐', 'STUDENT', 1),
('leader01', '120000$iCFEgtqNQNnafaNQfix2AQ==$5kGFbw4UFbmZeGSCrSY4L1eE3nTp2/CBR4Ur1Rk3uPw=', '林晓岚', 'LEADER', 1);

SET @admin_id := (SELECT user_id FROM sys_user WHERE username = 'admin');
SET @leader_id := (SELECT user_id FROM sys_user WHERE username = 'leader01');
SET @student1_id := (SELECT user_id FROM sys_user WHERE username = 'student01');
SET @student2_id := (SELECT user_id FROM sys_user WHERE username = 'student02');

INSERT INTO club (leader_id, club_name, category, description, account_status, publish_status) VALUES
(@leader_id, '程序设计协会', '学术科技', '组织开展编程训练营、算法分享与校园编程竞赛的学术科技类社团。', 'ACTIVE', 'APPROVED');
SET @club_id := LAST_INSERT_ID();

INSERT INTO club_publish_apply (club_id, apply_reason, status, reviewer_id, review_comment, applied_at, reviewed_at) VALUES
(@club_id, '协会现有在册成员 86 人，每学期开展编程训练营与校赛选拔，申请开通活动发布权限。', 'APPROVED', @admin_id, '材料完整，同意开通发布权限。', DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY));

INSERT INTO activity
(club_id, title, description, location, start_time, end_time, reg_start_time, reg_end_time, capacity, registered_count, checkin_mode, status, created_by, published_at)
VALUES
(@club_id, '第四届校园编程马拉松', '面向全校学生的 8 小时编程马拉松，3 人组队完成指定主题项目，现场提供评审与交流环节。', '图书馆报告厅',
 DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 7 DAY), INTERVAL 8 HOUR),
 DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 5 DAY),
 60, 2, 'CODE', 'PUBLISHED', @leader_id, DATE_SUB(NOW(), INTERVAL 1 DAY));
SET @activity_id := LAST_INSERT_ID();

INSERT INTO activity_registration (activity_id, student_id, status, registered_at, checkin_time, checkin_method) VALUES
(@activity_id, @student1_id, 'SIGNED', DATE_SUB(NOW(), INTERVAL 6 HOUR), NULL, NULL),
(@activity_id, @student2_id, 'SIGNED', DATE_SUB(NOW(), INTERVAL 3 HOUR), NULL, NULL);

INSERT INTO checkin_session (activity_id, status, code_hash, code_expire_at, opened_by, opened_at, closed_at) VALUES
(@activity_id, 'CLOSED', NULL, NULL, NULL, NULL, NULL);

INSERT INTO audit_log (operator_id, operator_role, action, target_type, target_id, detail, ip) VALUES
(@admin_id, 'ADMIN', 'APPROVE_PERMISSION', 'APPLY', 1, '通过程序设计协会发布权限申请', '127.0.0.1'),
(@leader_id, 'LEADER', 'PUBLISH_ACTIVITY', 'ACTIVITY', @activity_id, '发布活动：第四届校园编程马拉松', '127.0.0.1');
