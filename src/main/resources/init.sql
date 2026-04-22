-- 使用 application.properties 中配置的 test 库
USE test;

-- 创建用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id       BIGINT      NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(64) NOT NULL COMMENT 'MD5 加密后的密码',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入测试用户
-- 密码 "123456" 的 MD5 值为 e10adc3949ba59abbe56e057f20f883e
-- 密码 "123pwd" 的 MD5 值为 ecab1401d16166ed797bf21900ec09ad
INSERT INTO sys_user (username, password)
VALUES ('admin', 'e10adc3949ba59abbe56e057f20f883e')
ON DUPLICATE KEY UPDATE password = VALUES(password);
INSERT INTO sys_user (username, password)
VALUES ('twl', 'ecab1401d16166ed797bf21900ec09ad')
ON DUPLICATE KEY UPDATE password = VALUES(password);
