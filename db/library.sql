-- =============================================================
-- 校园图书借阅管理系统 数据库脚本
-- 数据库：MySQL 8.0（字符集 utf8mb4）
-- 说明：本脚本可在全新环境中一次执行成功，包含 建库 -> 建表 -> 初始数据
-- 执行方式：mysql -uroot -p123456 < library.sql  或 在 Navicat / IDEA 中整体运行
-- =============================================================

DROP DATABASE IF EXISTS library_db;
CREATE DATABASE library_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE library_db;

-- -------------------------------------------------------------
-- 1. 系统用户表：仅用于后台登录（管理员）
-- -------------------------------------------------------------
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(64)  NOT NULL COMMENT '密码（MD5 摘要，不存明文）',
    real_name   VARCHAR(50)  NOT NULL COMMENT '姓名',
    role        VARCHAR(20)  NOT NULL DEFAULT 'ADMIN' COMMENT '角色：ADMIN 管理员 / READER 普通用户',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='系统用户表';

-- -------------------------------------------------------------
-- 2. 图书表
--    uk_isbn：同一 ISBN 不可重复登记（数据库层兜底，应用层再校验一次）
--    chk_stock：可借数量必须落在 [0, 馆藏总数] 之间
-- -------------------------------------------------------------
CREATE TABLE book (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    isbn            VARCHAR(20)  NOT NULL COMMENT 'ISBN（唯一，同一本书只登记一次）',
    title           VARCHAR(100) NOT NULL COMMENT '书名',
    author          VARCHAR(50)  NOT NULL COMMENT '作者',
    publisher       VARCHAR(80)  DEFAULT NULL COMMENT '出版社',
    category        VARCHAR(20)  DEFAULT NULL COMMENT '分类',
    price           DECIMAL(8,2) DEFAULT NULL COMMENT '定价',
    total_stock     INT          NOT NULL DEFAULT 1 COMMENT '馆藏总册数',
    available_stock INT          NOT NULL DEFAULT 1 COMMENT '当前可借册数',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_isbn (isbn),
    KEY idx_title (title),
    CONSTRAINT chk_stock CHECK (available_stock >= 0 AND available_stock <= total_stock)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='图书表';

-- -------------------------------------------------------------
-- 3. 读者表
-- -------------------------------------------------------------
CREATE TABLE reader (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    reader_no   VARCHAR(20) NOT NULL COMMENT '借书证号（唯一）',
    name        VARCHAR(50) NOT NULL COMMENT '姓名',
    gender      VARCHAR(4)  NOT NULL DEFAULT '男' COMMENT '性别',
    phone       VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    department  VARCHAR(50) DEFAULT NULL COMMENT '院系/班级',
    max_borrow  INT         NOT NULL DEFAULT 5 COMMENT '最多可同时借阅册数',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '1正常 0停用（停用后不可借书）',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_reader_no (reader_no)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='读者表';

-- -------------------------------------------------------------
-- 4. 借阅记录表（图书 1 --- n 借阅记录 n --- 1 读者）
--    active_key 为生成列：只在“在借(0)”时生成 '读者id_图书id'，归还后变为 NULL。
--    uk_active_borrow 利用唯一索引 + NULL 不参与比较的特性，
--    在数据库层保证“同一读者同一本书同时只能有一条在借记录”。
-- -------------------------------------------------------------
CREATE TABLE borrow_record (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    book_id     BIGINT      NOT NULL COMMENT '图书id',
    reader_id   BIGINT      NOT NULL COMMENT '读者id',
    borrow_date DATE        NOT NULL COMMENT '借出日期',
    due_date    DATE        NOT NULL COMMENT '应还日期（借出日 + 30 天）',
    return_date DATE        DEFAULT NULL COMMENT '实际归还日期，未还为 NULL',
    status      TINYINT     NOT NULL DEFAULT 0 COMMENT '0在借 1已归还',
    operator    VARCHAR(50) DEFAULT NULL COMMENT '经办人',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    active_key  VARCHAR(40) GENERATED ALWAYS AS (IF(status = 0, CONCAT(reader_id, '_', book_id), NULL)) STORED COMMENT '在借唯一键',
    PRIMARY KEY (id),
    UNIQUE KEY uk_active_borrow (active_key),
    KEY idx_book (book_id),
    KEY idx_reader (reader_id),
    KEY idx_status (status),
    KEY idx_borrow_date (borrow_date),
    CONSTRAINT fk_borrow_book FOREIGN KEY (book_id) REFERENCES book (id),
    CONSTRAINT fk_borrow_reader FOREIGN KEY (reader_id) REFERENCES reader (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='借阅记录表';

-- -------------------------------------------------------------
-- 5. 操作日志表：记录登录、借书、还书、增删改等关键操作，便于追溯审计
-- -------------------------------------------------------------
CREATE TABLE operation_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  DEFAULT NULL COMMENT '操作人账号',
    operator    VARCHAR(50)  DEFAULT NULL COMMENT '操作人姓名',
    operation   VARCHAR(30)  NOT NULL COMMENT '操作类型：LOGIN/LOGOUT/BORROW/RETURN/BOOK_ADD/BOOK_UPDATE/BOOK_DELETE/READER_ADD/READER_UPDATE/READER_DELETE',
    detail      VARCHAR(255) DEFAULT NULL COMMENT '操作内容描述',
    result      VARCHAR(10)  NOT NULL DEFAULT 'SUCCESS' COMMENT '结果：SUCCESS / FAIL',
    method      VARCHAR(60)  DEFAULT NULL COMMENT '请求方法与接口路径',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (id),
    KEY idx_op (operation),
    KEY idx_result (result),
    KEY idx_create_time (create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='操作日志表';

-- -------------------------------------------------------------
-- 初始数据
-- -------------------------------------------------------------

-- 管理员：admin / 123456（数据库中存 MD5：e10adc3949ba59abbe56e057f20f883e）
-- 普通用户：reader / 123456（只能浏览图书和借阅记录，不能做管理操作）
INSERT INTO sys_user (username, password, real_name, role, status) VALUES
('admin',  'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 'ADMIN', 1),
('reader', 'e10adc3949ba59abbe56e057f20f883e', '普通读者',   'READER', 1);

-- 图书（available_stock 已按下方在借记录扣减，保证“馆藏总数 = 可借 + 在借”）
INSERT INTO book (isbn, title, author, publisher, category, price, total_stock, available_stock, status) VALUES
('9787020002207', '红楼梦', '曹雪芹', '人民文学出版社', '文学', 59.70, 5, 5, 1),
('9787536692930', '三体', '刘慈欣', '重庆出版社', '科幻', 23.00, 6, 6, 1),
('9787115428028', 'Java编程思想（第4版）', 'Bruce Eckel', '人民邮电出版社', '计算机', 99.00, 4, 3, 1),
('9787111544937', '深入理解Java虚拟机（第3版）', '周志明', '机械工业出版社', '计算机', 129.00, 3, 2, 1),
('9787115546081', 'MySQL技术内幕：InnoDB存储引擎', '姜承尧', '机械工业出版社', '计算机', 99.00, 3, 3, 1),
('9787111213826', '算法导论（原书第3版）', 'Thomas H. Cormen', '机械工业出版社', '计算机', 128.00, 4, 3, 1),
('9787506365437', '活着', '余华', '作家出版社', '文学', 28.00, 5, 5, 1),
('9787544253994', '百年孤独', '加西亚·马尔克斯', '南海出版公司', '文学', 39.50, 3, 3, 1),
('9787302555186', '软件工程导论（第6版）', '张海藩', '清华大学出版社', '教材', 45.00, 8, 8, 1),
('9787040396638', '高等数学（第七版）上册', '同济大学数学系', '高等教育出版社', '教材', 48.60, 10, 10, 1),
('9787302561231', '数据库系统概论（第5版）', '王珊', '高等教育出版社', '教材', 39.00, 6, 5, 1),
('9787115473806', '计算机网络（第7版）', '谢希仁', '电子工业出版社', '教材', 45.00, 5, 5, 1);

-- 读者
INSERT INTO reader (reader_no, name, gender, phone, department, max_borrow, status) VALUES
('2023010101', '李明', '男', '13800000001', '软件工程2301', 5, 1),
('2023010102', '王芳', '女', '13800000002', '软件工程2301', 5, 1),
('2023020105', '张伟', '男', '13800000003', '计算机2302', 5, 1),
('2023030112', '刘娜', '女', '13800000004', '网络工程2301', 5, 1),
('2024010103', '陈晨', '男', '13800000005', '软件工程2401', 5, 1),
('2024020233', '赵敏', '女', '13800000006', '计算机2402', 3, 0);

-- 借阅记录（日期以“今天”为基准，保证演示时既能看到在借、也能看到逾期）
-- 与 book.available_stock 对应关系：每有一条“在借”记录，对应图书可借数已减 1
INSERT INTO borrow_record (book_id, reader_id, borrow_date, due_date, return_date, status, operator) VALUES
-- id=1 Java编程思想：李明在借，未到期
(3, 1, DATE_SUB(CURDATE(), INTERVAL 19 DAY), DATE_ADD(DATE_SUB(CURDATE(), INTERVAL 19 DAY), INTERVAL 30 DAY), NULL, 0, 'admin'),
-- id=2 算法导论：王芳在借，已逾期
(6, 2, DATE_SUB(CURDATE(), INTERVAL 40 DAY), DATE_SUB(CURDATE(), INTERVAL 10 DAY), NULL, 0, 'admin'),
-- id=3 三体：张伟已归还
(2, 3, DATE_SUB(CURDATE(), INTERVAL 50 DAY), DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 25 DAY), 1, 'admin'),
-- id=4 深入理解Java虚拟机：刘娜在借
(4, 4, DATE_SUB(CURDATE(), INTERVAL 6 DAY), DATE_ADD(DATE_SUB(CURDATE(), INTERVAL 6 DAY), INTERVAL 30 DAY), NULL, 0, 'admin'),
-- id=5 软件工程导论：陈晨已归还
(9, 5, DATE_SUB(CURDATE(), INTERVAL 30 DAY), CURDATE(), DATE_SUB(CURDATE(), INTERVAL 5 DAY), 1, 'admin'),
-- id=6 数据库系统概论：李明在借
(11, 1, DATE_SUB(CURDATE(), INTERVAL 3 DAY), DATE_ADD(DATE_SUB(CURDATE(), INTERVAL 3 DAY), INTERVAL 30 DAY), NULL, 0, 'admin');

-- 数据一致性自检：下面两条查询应返回 0 行（若返回行说明初始数据有错）
-- SELECT b.id, b.title FROM book b
--   WHERE b.available_stock <> b.total_stock - (SELECT COUNT(*) FROM borrow_record r WHERE r.book_id = b.id AND r.status = 0);
