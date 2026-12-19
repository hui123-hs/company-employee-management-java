-- ============================================================
-- 公司员工管理系统 数据库脚本
-- 数据库：company_manage     DBMS：MySQL 8.4
-- 使用 Navicat Premium Lite 17 运行本脚本即可完成建库、建表、
-- 建索引、建视图以及初始数据的导入。
-- 说明：所有口令均以 SHA2('company_salt:' + 明文, 256) 保存，
--       初始账号 admin/admin123、hr_li/hr123456、staff_wj/emp123456。
-- ============================================================

DROP DATABASE IF EXISTS company_manage;
CREATE DATABASE company_manage
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;
USE company_manage;

-- ------------------------------------------------------------
-- 1. 部门信息表 department（自关联，用于表示上下级部门）
-- ------------------------------------------------------------
CREATE TABLE department (
    dno         CHAR(4)      NOT NULL COMMENT '部门编号',
    dname       VARCHAR(40)  NOT NULL COMMENT '部门名称',
    parent_dno  CHAR(4)      NULL     COMMENT '上级部门编号',
    dphone      VARCHAR(20)  NULL     COMMENT '部门联系电话',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (dno),
    UNIQUE KEY uk_department_name (dname),
    KEY idx_department_parent (parent_dno),
    CONSTRAINT fk_department_parent
        FOREIGN KEY (parent_dno) REFERENCES department (dno)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB COMMENT='部门信息表';

-- ------------------------------------------------------------
-- 2. 岗位信息表 position
-- ------------------------------------------------------------
CREATE TABLE position (
    posno    CHAR(4)       NOT NULL COMMENT '岗位编号',
    posname  VARCHAR(30)   NOT NULL COMMENT '岗位名称',
    poslevel TINYINT       NOT NULL COMMENT '岗位职级(1-10)',
    posbase  DECIMAL(10,2) NOT NULL COMMENT '岗位基本工资',
    PRIMARY KEY (posno),
    UNIQUE KEY uk_position_name (posname),
    CONSTRAINT chk_position_level CHECK (poslevel BETWEEN 1 AND 10),
    CONSTRAINT chk_position_base  CHECK (posbase > 0)
) ENGINE=InnoDB COMMENT='岗位信息表';

-- ------------------------------------------------------------
-- 3. 员工信息表 employee
-- ------------------------------------------------------------
CREATE TABLE employee (
    eno        CHAR(5)      NOT NULL COMMENT '员工工号',
    ename      VARCHAR(30)  NOT NULL COMMENT '员工姓名',
    gender     CHAR(1)      NOT NULL COMMENT '性别(男/女)',
    birth_date DATE         NOT NULL COMMENT '出生日期',
    idcard     CHAR(18)     NOT NULL COMMENT '身份证号',
    phone      VARCHAR(20)  NULL     COMMENT '联系电话',
    email      VARCHAR(50)  NULL     COMMENT '电子邮箱',
    dno        CHAR(4)      NOT NULL COMMENT '所属部门编号',
    posno      CHAR(4)      NOT NULL COMMENT '岗位编号',
    hire_date  DATE         NOT NULL COMMENT '入职日期',
    status     VARCHAR(6)   NOT NULL DEFAULT '在职' COMMENT '状态(试用/在职/离职)',
    leave_date DATE         NULL     COMMENT '离职日期',
    PRIMARY KEY (eno),
    UNIQUE KEY uk_employee_idcard (idcard),
    KEY idx_employee_dno (dno),
    KEY idx_employee_posno (posno),
    KEY idx_employee_hire (hire_date),
    CONSTRAINT fk_employee_dept
        FOREIGN KEY (dno) REFERENCES department (dno)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_employee_pos
        FOREIGN KEY (posno) REFERENCES position (posno)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_employee_gender CHECK (gender IN ('男','女')),
    CONSTRAINT chk_employee_status CHECK (status IN ('试用','在职','离职')),
    CONSTRAINT chk_employee_leave  CHECK (leave_date IS NULL OR leave_date >= hire_date)
) ENGINE=InnoDB COMMENT='员工信息表';

-- ------------------------------------------------------------
-- 4. 任职变动记录表 employment_history
-- ------------------------------------------------------------
CREATE TABLE employment_history (
    hno         INT          NOT NULL AUTO_INCREMENT COMMENT '变动记录编号',
    eno         CHAR(5)      NOT NULL COMMENT '员工工号',
    dno         CHAR(4)      NOT NULL COMMENT '部门编号',
    posno       CHAR(4)      NOT NULL COMMENT '岗位编号',
    change_type VARCHAR(6)   NOT NULL COMMENT '变动类型(入职/转正/调岗/晋升/离职)',
    start_date  DATE         NOT NULL COMMENT '变动开始日期',
    end_date    DATE         NULL     COMMENT '变动结束日期',
    remark      VARCHAR(200) NULL     COMMENT '备注',
    PRIMARY KEY (hno),
    KEY idx_history_eno (eno),
    KEY idx_history_dno (dno),
    KEY idx_history_posno (posno),
    KEY idx_history_date (start_date),
    CONSTRAINT fk_history_emp
        FOREIGN KEY (eno) REFERENCES employee (eno)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_history_dept
        FOREIGN KEY (dno) REFERENCES department (dno)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_history_pos
        FOREIGN KEY (posno) REFERENCES position (posno)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_history_type CHECK (change_type IN ('入职','转正','调岗','晋升','离职')),
    CONSTRAINT chk_history_date CHECK (end_date IS NULL OR end_date >= start_date)
) ENGINE=InnoDB COMMENT='任职变动记录表';

-- ------------------------------------------------------------
-- 5. 系统用户表 sys_user
-- ------------------------------------------------------------
CREATE TABLE sys_user (
    uid         INT          NOT NULL AUTO_INCREMENT COMMENT '用户编号',
    username    VARCHAR(30)  NOT NULL COMMENT '登录用户名',
    pwd_hash    CHAR(64)     NOT NULL COMMENT '口令散列值(SHA-256)',
    role        VARCHAR(10)  NOT NULL DEFAULT 'staff' COMMENT '角色(admin/hr/staff)',
    eno         CHAR(5)      NULL     COMMENT '绑定员工工号',
    last_login  DATETIME     NULL     COMMENT '最近登录时间',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (uid),
    UNIQUE KEY uk_user_username (username),
    KEY idx_user_eno (eno),
    CONSTRAINT fk_user_emp
        FOREIGN KEY (eno) REFERENCES employee (eno)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT chk_user_role CHECK (role IN ('admin','hr','staff'))
) ENGINE=InnoDB COMMENT='系统用户表';

-- ------------------------------------------------------------
-- 6. 视图：员工综合信息、部门在职人数、任职变动明细
-- ------------------------------------------------------------
CREATE OR REPLACE VIEW v_emp_detail AS
SELECT e.eno,
       e.ename,
       e.gender,
       e.birth_date,
       TIMESTAMPDIFF(YEAR, e.birth_date, CURDATE()) AS age,
       e.idcard,
       e.phone,
       e.email,
       e.dno,
       d.dname,
       e.posno,
       p.posname,
       p.poslevel,
       e.hire_date,
       TIMESTAMPDIFF(YEAR, e.hire_date, CURDATE()) AS work_years,
       e.status,
       e.leave_date
FROM employee e
JOIN department d ON e.dno = d.dno
JOIN position p ON e.posno = p.posno;

CREATE OR REPLACE VIEW v_dept_headcount AS
SELECT d.dno,
       d.dname,
       d.parent_dno,
       COUNT(e.eno) AS headcount
FROM department d
LEFT JOIN employee e
       ON e.dno = d.dno AND e.status <> '离职'
GROUP BY d.dno, d.dname, d.parent_dno;

CREATE OR REPLACE VIEW v_emp_history AS
SELECT h.hno,
       h.eno,
       e.ename,
       h.dno,
       d.dname,
       h.posno,
       p.posname,
       h.change_type,
       h.start_date,
       h.end_date,
       h.remark
FROM employment_history h
JOIN employee e ON h.eno = e.eno
JOIN department d ON h.dno = d.dno
JOIN position p ON h.posno = p.posno;

-- ------------------------------------------------------------
-- 7. 初始数据
-- ------------------------------------------------------------
INSERT INTO department (dno, dname, parent_dno, dphone, create_time) VALUES
('D001', '总经理办公室', NULL,  '0510-88880001', '2015-01-01 09:00:00'),
('D002', '技术研发部',   'D001','0510-88880002', '2015-01-01 09:00:00'),
('D003', '市场部',       'D001','0510-88880003', '2015-01-01 09:00:00'),
('D004', '财务部',       'D001','0510-88880004', '2015-01-01 09:00:00'),
('D005', '人力资源部',   'D001','0510-88880005', '2015-01-01 09:00:00'),
('D006', '前端开发组',   'D002','0510-88880006', '2016-01-05 09:00:00'),
('D007', '后端开发组',   'D002','0510-88880007', '2016-01-05 09:00:00'),
('D008', '测试组',       'D002','0510-88880008', '2017-03-01 09:00:00'),
('D009', '华东销售组',   'D003','0510-88880009', '2016-06-01 09:00:00'),
('D010', '华北销售组',   'D003','0510-88880010', '2016-06-01 09:00:00');

INSERT INTO position (posno, posname, poslevel, posbase) VALUES
('P001', '总经理',     10, 35000.00),
('P002', '部门经理',    8, 20000.00),
('P003', '组长',        6, 15000.00),
('P004', '高级工程师',  5, 12000.00),
('P005', '工程师',      4,  9000.00),
('P006', '助理工程师',  2,  6000.00),
('P007', '销售专员',    3,  7000.00),
('P008', '会计',        4,  8000.00),
('P009', '人事专员',    3,  6500.00),
('P010', '测试工程师',  4,  8500.00);

INSERT INTO employee
(eno, ename, gender, birth_date, idcard, phone, email, dno, posno, hire_date, status, leave_date) VALUES
('E0001', '张建国', '男', '1975-03-15', '320201197503150011', '13911000001', 'zhangjianguo@company.com', 'D001', 'P001', '2015-03-01', '在职', NULL),
('E0002', '李慧',   '女', '1988-07-22', '320201198807220028', '13911000002', 'lihui@company.com',       'D005', 'P009', '2018-07-15', '在职', NULL),
('E0003', '王志强', '男', '1982-06-15', '320201198206150035', '13911000003', 'wangzhiqiang@company.com', 'D002', 'P002', '2016-05-20', '在职', NULL),
('E0004', '刘芳',   '女', '1990-02-08', '320201199002080046', '13911000004', 'liufang@company.com',      'D003', 'P002', '2017-09-01', '在职', NULL),
('E0005', '陈刚',   '男', '1985-11-30', '320201198511300057', '13911000005', 'chengang@company.com',     'D004', 'P008', '2018-01-10', '在职', NULL),
('E0006', '赵敏',   '女', '1993-10-12', '320201199310120068', '13911000006', 'zhaomin@company.com',      'D006', 'P003', '2019-04-01', '在职', NULL),
('E0007', '孙伟',   '男', '1995-05-06', '320201199505060079', '13911000007', 'sunwei@company.com',       'D006', 'P004', '2019-08-15', '在职', NULL),
('E0008', '周磊',   '男', '1997-06-20', '320201199706200080', '13911000008', 'zhoulei@company.com',      'D007', 'P003', '2020-03-05', '在职', NULL),
('E0009', '吴静',   '女', '1998-08-17', '320201199808170091', '13911000009', 'wujing@company.com',       'D007', 'P005', '2020-07-01', '在职', NULL),
('E0010', '郑洋',   '男', '1999-12-01', '320201199912010102', '13911000010', 'zhengyang@company.com',    'D008', 'P010', '2021-03-20', '在职', NULL),
('E0011', '冯雪',   '女', '1996-09-25', '320201199609250113', '13911000011', 'fengxue@company.com',      'D009', 'P007', '2019-11-11', '在职', NULL),
('E0012', '陈晨',   '男', '2000-01-05', '320201200001050124', '13911000012', 'chenchen@company.com',     'D010', 'P007', '2021-07-01', '在职', NULL),
('E0013', '林涛',   '男', '2001-02-18', '320201200102180135', '13911000013', 'lintao@company.com',       'D006', 'P006', '2024-07-01', '试用', NULL),
('E0014', '何雨',   '女', '2002-04-26', '320201200204260146', '13911000014', 'heyu@company.com',         'D007', 'P006', '2025-02-17', '试用', NULL),
('E0015', '高翔',   '男', '1993-08-13', '320201199308130157', '13911000015', 'gaoxiang@company.com',     'D003', 'P007', '2018-02-01', '离职', '2023-06-30'),
('E0016', '马丽',   '女', '1996-04-19', '320201199604190168', '13911000016', 'mali@company.com',         'D005', 'P009', '2020-10-12', '在职', NULL);

INSERT INTO employment_history
(eno, dno, posno, change_type, start_date, end_date, remark) VALUES
('E0001', 'D001', 'P001', '入职', '2015-03-01', NULL,         '公司成立初期入职'),
('E0002', 'D005', 'P009', '入职', '2018-07-15', '2019-01-14', '试用期'),
('E0002', 'D005', 'P009', '转正', '2019-01-15', NULL,         '试用期满转正'),
('E0003', 'D002', 'P005', '入职', '2016-05-20', '2016-11-19', '试用期'),
('E0003', 'D002', 'P005', '转正', '2016-11-20', '2017-12-31', NULL),
('E0003', 'D002', 'P003', '晋升', '2018-01-01', '2019-12-31', '晋升为后端开发组组长'),
('E0003', 'D002', 'P002', '晋升', '2020-01-01', NULL,         '晋升为技术研发部经理'),
('E0004', 'D003', 'P007', '入职', '2017-09-01', '2018-02-28', '试用期'),
('E0004', 'D003', 'P007', '转正', '2018-03-01', '2019-08-31', NULL),
('E0004', 'D003', 'P002', '晋升', '2019-09-01', NULL,         '晋升为市场部经理'),
('E0005', 'D004', 'P008', '入职', '2018-01-10', NULL,         '财务部会计'),
('E0006', 'D006', 'P004', '入职', '2019-04-01', '2019-09-30', '前端开发组试用期'),
('E0006', 'D006', 'P004', '转正', '2019-10-01', '2021-03-31', NULL),
('E0006', 'D006', 'P003', '晋升', '2021-04-01', NULL,         '晋升为前端开发组组长'),
('E0007', 'D006', 'P005', '入职', '2019-08-15', '2020-02-14', '试用期'),
('E0007', 'D006', 'P005', '转正', '2020-02-15', '2022-12-31', NULL),
('E0007', 'D006', 'P004', '晋升', '2023-01-01', NULL,         '晋升为高级工程师'),
('E0008', 'D007', 'P005', '入职', '2020-03-05', '2020-09-04', '试用期'),
('E0008', 'D007', 'P005', '转正', '2020-09-05', '2021-12-31', NULL),
('E0008', 'D007', 'P003', '晋升', '2022-01-01', NULL,         '晋升为后端开发组组长'),
('E0009', 'D007', 'P005', '入职', '2020-07-01', NULL,         '后端开发工程师'),
('E0010', 'D008', 'P010', '入职', '2021-03-20', NULL,         '测试工程师'),
('E0011', 'D009', 'P007', '入职', '2019-11-11', NULL,         '华东销售组销售专员'),
('E0012', 'D010', 'P007', '入职', '2021-07-01', NULL,         '华北销售组销售专员'),
('E0013', 'D006', 'P006', '入职', '2024-07-01', NULL,         '应届生入职，试用期'),
('E0014', 'D007', 'P006', '入职', '2025-02-17', NULL,         '应届生入职，试用期'),
('E0015', 'D003', 'P007', '入职', '2018-02-01', '2023-06-30', '2023年6月离职'),
('E0015', 'D003', 'P007', '离职', '2023-06-30', NULL,         '与公司协商解除劳动合同'),
('E0016', 'D005', 'P009', '入职', '2020-10-12', NULL,         '人事专员');

INSERT INTO sys_user (username, pwd_hash, role, eno, last_login, create_time) VALUES
('admin',    SHA2(CONCAT('company_salt:', 'admin123'), 256),  'admin', 'E0001', '2026-12-15 09:12:33', '2025-01-01 08:00:00'),
('hr_li',    SHA2(CONCAT('company_salt:', 'hr123456'), 256), 'hr',    'E0002', '2026-12-14 17:20:08', '2025-02-10 09:00:00'),
('staff_wj', SHA2(CONCAT('company_salt:', 'emp123456'), 256),'staff', 'E0009', NULL,                  '2025-03-01 09:00:00');

-- ------------------------------------------------------------
-- 8. 数据核对（在 Navicat 中可看到以下统计结果）
-- ------------------------------------------------------------
SELECT '部门' AS 表名, COUNT(*) AS 行数 FROM department
UNION ALL SELECT '岗位', COUNT(*) FROM position
UNION ALL SELECT '员工', COUNT(*) FROM employee
UNION ALL SELECT '任职记录', COUNT(*) FROM employment_history
UNION ALL SELECT '系统用户', COUNT(*) FROM sys_user;

SELECT dno, dname, headcount FROM v_dept_headcount ORDER BY dno;
