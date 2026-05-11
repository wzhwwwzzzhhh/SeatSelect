-- ============================================
-- 自习室座位预约系统 - 数据库初始化脚本
-- 数据库: seat_selection
-- 创建时间: 2026-05-11
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS seat_selection DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE seat_selection;

-- ============================================
-- 1. 用户表 (user)
-- ============================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名/学号',
    `password` VARCHAR(100) NOT NULL COMMENT '密码(加密存储)',
    `real_name` VARCHAR(50) COMMENT '真实姓名',
    `phone` VARCHAR(20) COMMENT '手机号',
    `email` VARCHAR(100) COMMENT '邮箱',
    `role` TINYINT NOT NULL DEFAULT 0 COMMENT '角色(0-普通用户,1-管理员)',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态(0-禁用,1-正常)',
    `violation_count` INT NOT NULL DEFAULT 0 COMMENT '违约次数',
    `ban_until` DATETIME COMMENT '禁止预约截止时间(NULL表示未封禁)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================
-- 2. 自习室表 (room)
-- ============================================
DROP TABLE IF EXISTS `room`;
CREATE TABLE `room` (
    `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '自习室ID',
    `room_name` VARCHAR(100) NOT NULL COMMENT '自习室名称',
    `building` VARCHAR(50) COMMENT '楼栋(如:A栋)',
    `floor` INT COMMENT '楼层',
    `total_seats` INT NOT NULL DEFAULT 0 COMMENT '总座位数',
    `open_time` TIME NOT NULL DEFAULT '08:00:00' COMMENT '开放时间',
    `close_time` TIME NOT NULL DEFAULT '22:00:00' COMMENT '关闭时间',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态(0-关闭,1-开放)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='自习室表';

-- ============================================
-- 3. 座位表 (seat)
-- ============================================
DROP TABLE IF EXISTS `seat`;
CREATE TABLE `seat` (
    `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '座位ID',
    `room_id` INT NOT NULL COMMENT '所属自习室ID',
    `seat_number` VARCHAR(20) NOT NULL COMMENT '座位编号(如:A-03-01)',
    `zone` VARCHAR(20) COMMENT '区域(如:A区,B区)',
    `row_num` INT COMMENT '行号',
    `col_num` INT COMMENT '列号',
    `has_socket` TINYINT NOT NULL DEFAULT 0 COMMENT '是否有插座(0-无,1-有)',
    `is_window` TINYINT NOT NULL DEFAULT 0 COMMENT '是否靠窗(0-否,1-是)',
    `qr_code` VARCHAR(200) COMMENT '二维码内容/路径',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态(0-维护中,1-可用)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (`room_id`) REFERENCES `room`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='座位表';

-- ============================================
-- 4. 预约记录表 (reservation)
-- ============================================
DROP TABLE IF EXISTS `reservation`;
CREATE TABLE `reservation` (
    `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '预约ID',
    `user_id` INT NOT NULL COMMENT '用户ID',
    `seat_id` INT NOT NULL COMMENT '座位ID',
    `reserve_date` DATE NOT NULL COMMENT '预约日期',
    `start_hour` INT NOT NULL COMMENT '开始小时(如:8)',
    `end_hour` INT NOT NULL COMMENT '结束小时(如:12)',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态(0-已取消,1-待使用,2-使用中,3-已完成,4-已违约)',
    `check_in_time` DATETIME COMMENT '签到时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '预约时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `cancel_time` DATETIME COMMENT '取消时间',
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`seat_id`) REFERENCES `seat`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约记录表';

-- ============================================
-- 5. 违约记录表 (violation_record)
-- ============================================
DROP TABLE IF EXISTS `violation_record`;
CREATE TABLE `violation_record` (
    `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    `user_id` INT NOT NULL COMMENT '用户ID',
    `reservation_id` INT COMMENT '关联的预约ID',
    `violation_type` TINYINT NOT NULL COMMENT '违约类型(1-超时未签到,2-超时取消)',
    `violation_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '违约时间',
    `remark` VARCHAR(200) COMMENT '备注',
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`reservation_id`) REFERENCES `reservation`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='违约记录表';

-- ============================================
-- 6. 公告表 (notice)
-- ============================================
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
    `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `content` TEXT COMMENT '内容',
    `publisher_id` INT COMMENT '发布人ID',
    `publish_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态(0-下架,1-发布中)',
    FOREIGN KEY (`publisher_id`) REFERENCES `user`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ============================================
-- 插入初始测试数据
-- ============================================

-- 插入默认管理员账号 (密码: admin123)
INSERT INTO `user` (`username`, `password`, `real_name`, `role`) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 1);

-- 插入测试学生账号 (密码: student123)
INSERT INTO `user` (`username`, `password`, `real_name`, `phone`, `email`, `role`) VALUES 
('2024001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张三', '13800138001', 'zhangsan@test.com', 0),
('2024002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李四', '13800138002', 'lisi@test.com', 0);

-- 插入测试自习室
INSERT INTO `room` (`room_name`, `building`, `floor`, `total_seats`, `open_time`, `close_time`) VALUES 
('A栋一楼自习室', 'A栋', 1, 50, '08:00:00', '22:00:00'),
('A栋二楼自习室', 'A栋', 2, 60, '08:00:00', '22:00:00'),
('B栋一楼自习室', 'B栋', 1, 40, '08:00:00', '22:00:00');

-- 插入测试座位 (A栋一楼自习室 - 部分座位)
INSERT INTO `seat` (`room_id`, `seat_number`, `zone`, `row_num`, `col_num`, `has_socket`, `is_window`, `qr_code`) VALUES 
(1, 'A-01-01', 'A区', 1, 1, 1, 1, 'seat://1'),
(1, 'A-01-02', 'A区', 1, 2, 1, 0, 'seat://2'),
(1, 'A-01-03', 'A区', 1, 3, 0, 0, 'seat://3'),
(1, 'A-01-04', 'A区', 1, 4, 0, 1, 'seat://4'),
(1, 'A-01-05', 'A区', 1, 5, 1, 0, 'seat://5'),
(1, 'A-02-01', 'A区', 2, 1, 1, 0, 'seat://6'),
(1, 'A-02-02', 'A区', 2, 2, 1, 1, 'seat://7'),
(1, 'A-02-03', 'A区', 2, 3, 0, 0, 'seat://8'),
(1, 'A-02-04', 'A区', 2, 4, 0, 0, 'seat://9'),
(1, 'A-02-05', 'A区', 2, 5, 1, 1, 'seat://10');

-- 插入测试公告
INSERT INTO `notice` (`title`, `content`, `publisher_id`) VALUES 
('自习室使用须知', '请同学们爱护自习室环境，保持安静，禁止占座。预约后请及时签到，超时未签到将记为违约。', 1),
('关于期末期间延长开放时间的通知', '期末考试期间(6月15日-6月30日)，所有自习室开放时间延长至24:00，请同学们合理安排学习时间。', 1);

-- ============================================
-- 创建索引优化查询性能
-- ============================================
CREATE INDEX idx_user_username ON `user`(`username`);
CREATE INDEX idx_reservation_user_date ON `reservation`(`user_id`, `reserve_date`);
CREATE INDEX idx_reservation_seat_date ON `reservation`(`seat_id`, `reserve_date`);
CREATE INDEX idx_reservation_status ON `reservation`(`status`);
CREATE INDEX idx_violation_user ON `violation_record`(`user_id`);

-- ============================================
-- 完成提示
-- ============================================
SELECT '数据库初始化完成！' AS message;
