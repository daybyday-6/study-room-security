-- ============================================================
-- 校园自习室信息安全访问控制系统  数据库初始化脚本
-- MySQL 8.1  /  数据库: study_room_security
-- ============================================================
CREATE DATABASE IF NOT EXISTS study_room_security
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE study_room_security;

-- ---------- 1. 角色表 ----------
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  role_code   VARCHAR(32) NOT NULL UNIQUE COMMENT '角色编码 STUDENT/TEACHER/ADMIN',
  role_name   VARCHAR(64) NOT NULL COMMENT '角色名称',
  description VARCHAR(255),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ---------- 2. 用户表 ----------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT,
  username     VARCHAR(64) NOT NULL UNIQUE COMMENT '登录账号',
  password     VARCHAR(128) NOT NULL COMMENT 'BCrypt密码',
  real_name    VARCHAR(64) NOT NULL COMMENT '姓名',
  student_no   VARCHAR(64) COMMENT '学号/工号(敏感字段)',
  phone        VARCHAR(64) COMMENT '手机号(敏感字段)',
  role_code    VARCHAR(32) NOT NULL DEFAULT 'STUDENT',
  status       TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 0禁用',
  last_ip      VARCHAR(64),
  create_time  DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_role (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ---------- 3. 目录/资源权限表 ----------
DROP TABLE IF EXISTS access_rule;
CREATE TABLE access_rule (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT,
  role_code    VARCHAR(32) NOT NULL COMMENT '角色',
  resource_key VARCHAR(128) NOT NULL COMMENT '资源标识(菜单/接口/目录)',
  resource_name VARCHAR(128),
  allowed      TINYINT NOT NULL DEFAULT 1 COMMENT '1允许 0拒绝',
  description  VARCHAR(255),
  UNIQUE KEY uk_role_res (role_code, resource_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='目录与资源访问权限表';

-- ---------- 4. 自习室表 ----------
DROP TABLE IF EXISTS study_room;
CREATE TABLE study_room (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  room_name   VARCHAR(100) NOT NULL,
  location    VARCHAR(200),
  capacity    INT DEFAULT 0,
  open_time   VARCHAR(32) DEFAULT '07:00',
  close_time  VARCHAR(32) DEFAULT '22:30',
  status      TINYINT DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='自习室表';

-- ---------- 5. 座位表 ----------
DROP TABLE IF EXISTS seat;
CREATE TABLE seat (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  room_id     BIGINT NOT NULL,
  seat_no     VARCHAR(32) NOT NULL,
  status      TINYINT NOT NULL DEFAULT 1 COMMENT '1可用 0维护',
  UNIQUE KEY uk_room_seat (room_id, seat_no),
  INDEX idx_room (room_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='座位表';

-- ---------- 6. 预约表 ----------
DROP TABLE IF EXISTS reservation;
CREATE TABLE reservation (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id      BIGINT NOT NULL,
  username     VARCHAR(64),
  seat_id      BIGINT NOT NULL,
  room_id      BIGINT NOT NULL,
  seat_no      VARCHAR(32),
  room_name    VARCHAR(100),
  reserve_date DATE NOT NULL,
  time_slot    VARCHAR(32) NOT NULL COMMENT '时间段 如 08:00-10:00',
  status       VARCHAR(16) NOT NULL DEFAULT 'BOOKED' COMMENT 'BOOKED/CANCELLED/CHECKED_IN',
  client_ip    VARCHAR(64),
  create_time  DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user (user_id),
  INDEX idx_seat_date (seat_id, reserve_date),
  INDEX idx_create (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约记录表';

-- ---------- 7. 操作审计日志 ----------
DROP TABLE IF EXISTS audit_log;
CREATE TABLE audit_log (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  username    VARCHAR(64),
  operation   VARCHAR(64) NOT NULL COMMENT '操作类型 LOGIN/RESERVE/CANCEL/CHECKIN/PERMISSION_CHANGE',
  module      VARCHAR(64),
  detail      VARCHAR(500),
  ip          VARCHAR(64),
  user_agent  VARCHAR(255),
  status      VARCHAR(16) DEFAULT 'SUCCESS',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user (username),
  INDEX idx_time (create_time),
  INDEX idx_op (operation)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作审计日志表';

-- ---------- 8. 攻击(SQL注入)日志 ----------
DROP TABLE IF EXISTS attack_log;
CREATE TABLE attack_log (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  username    VARCHAR(64),
  ip          VARCHAR(64),
  uri         VARCHAR(255),
  param_name   VARCHAR(128),
  param_value  VARCHAR(500),
  pattern     VARCHAR(255) COMMENT '命中的注入特征',
  action      VARCHAR(32) DEFAULT 'BLOCKED',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='攻击拦截日志表';

-- ---------- 9. 异常行为检测规则 ----------
DROP TABLE IF EXISTS detect_rule;
CREATE TABLE detect_rule (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  rule_code   VARCHAR(64) NOT NULL UNIQUE,
  rule_name   VARCHAR(128) NOT NULL,
  rule_type   VARCHAR(64) NOT NULL COMMENT 'FREQUENT_CANCEL / MULTI_ACCOUNT_SAME_IP',
  threshold   INT NOT NULL COMMENT '阈值',
  window_minutes INT NOT NULL COMMENT '时间窗口(分钟)',
  enabled     TINYINT DEFAULT 1,
  description VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='异常检测规则表';

-- ---------- 10. 异常告警记录 ----------
DROP TABLE IF EXISTS anomaly_alert;
CREATE TABLE anomaly_alert (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  rule_code   VARCHAR(64),
  rule_name   VARCHAR(128),
  username    VARCHAR(64),
  ip          VARCHAR(64),
  detail      VARCHAR(500),
  level       VARCHAR(16) DEFAULT 'MEDIUM',
  status      VARCHAR(16) DEFAULT 'PENDING' COMMENT 'PENDING/RESOLVED/IGNORED',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_status (status),
  INDEX idx_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='异常行为告警表';

-- ============================================================
-- 初始数据
-- ============================================================

-- 角色
INSERT INTO sys_role(role_code, role_name, description) VALUES
('STUDENT','学生','普通学生，仅能访问本人预约相关数据'),
('TEACHER','教师','教师，可查看所辖范围预约'),
('ADMIN','管理员','管理员，拥有全部权限，可见完整敏感字段');

-- 用户（密码统一为 123456 的 BCrypt 值）
INSERT INTO sys_user(username,password,real_name,student_no,phone,role_code) VALUES
('admin',   '__BCRYPT_123456__','系统管理员','T20260001','13800000001','ADMIN'),
('teacher', '__BCRYPT_123456__','张老师','T20260002','13800000002','TEACHER'),
('student', '__BCRYPT_123456__','李同学','2026001001','13900001001','STUDENT'),
('student2','__BCRYPT_123456__','王同学','2026001002','13900001002','STUDENT'),
('demo',    '__BCRYPT_123456__','演示账号',NULL,'13800000000','STUDENT');

-- 目录/资源权限
INSERT INTO access_rule(role_code,resource_key,resource_name,allowed,description) VALUES
('STUDENT','menu:reserve','自习室预约',1,'学生可预约'),
('STUDENT','menu:myreservation','我的预约',1,'仅本人数据'),
('STUDENT','api:audit:list','审计日志',0,'禁止访问审计'),
('STUDENT','api:security:*','安全中心',0,'禁止访问安全中心'),
('STUDENT','dir:profile','个人信息目录',1,'仅本人'),
('STUDENT','dir:others','他人信息目录',0,'禁止越权访问他人信息'),
('TEACHER','menu:reserve','自习室预约',1,NULL),
('TEACHER','menu:myreservation','我的预约',1,NULL),
('TEACHER','api:reservation:all','全部预约查询',1,'教师可查所辖范围'),
('TEACHER','api:security:*','安全中心',0,NULL),
('ADMIN','menu:reserve','自习室预约',1,NULL),
('ADMIN','api:audit:list','审计日志',1,NULL),
('ADMIN','api:security:*','安全中心',1,NULL),
('ADMIN','api:reservation:all','全部预约查询',1,NULL),
('ADMIN','dir:*','全部目录',1,'管理员可访问全部目录');

-- 自习室
INSERT INTO study_room(room_name,location,capacity) VALUES
('第一自习室','图书馆三楼 A 区',60),
('第二自习室','图书馆三楼 B 区',48),
('第三自习室','教学楼 5-301',36);

-- 座位
INSERT INTO seat(room_id,seat_no) VALUES
(1,'A01'),(1,'A02'),(1,'A03'),(1,'A04'),(1,'A05'),(1,'A06'),
(2,'B01'),(2,'B02'),(2,'B03'),(2,'B04'),
(3,'C01'),(3,'C02'),(3,'C03');

-- 检测规则
INSERT INTO detect_rule(rule_code,rule_name,rule_type,threshold,window_minutes,description) VALUES
('FREQUENT_CANCEL','短时间频繁预约取消','FREQUENT_CANCEL',3,10,'10分钟内取消预约>=3次触发告警'),
('MULTI_ACCOUNT_SAME_IP','同一IP多账号操作','MULTI_ACCOUNT_SAME_IP',3,10,'同一IP 10分钟内>=3个账号登录触发告警');

SELECT '=== INIT DONE ===' AS result;
SELECT COUNT(*) AS users FROM sys_user;
SELECT COUNT(*) AS seats FROM seat;
