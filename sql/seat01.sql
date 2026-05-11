-- MySQL dump 10.16  Distrib 10.1.23-MariaDB, for Win64 (AMD64)
--
-- Host: 127.0.0.1    Database: seat_selection
-- ------------------------------------------------------
-- Server version	8.0.34

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `notice`
--

DROP TABLE IF EXISTS `notice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `notice` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `title` varchar(200) NOT NULL COMMENT '标题',
  `content` text COMMENT '内容',
  `publisher_id` int DEFAULT NULL COMMENT '发布人ID',
  `publish_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-下架,1-发布中)',
  PRIMARY KEY (`id`),
  KEY `publisher_id` (`publisher_id`),
  CONSTRAINT `notice_ibfk_1` FOREIGN KEY (`publisher_id`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='公告表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notice`
--

LOCK TABLES `notice` WRITE;
/*!40000 ALTER TABLE `notice` DISABLE KEYS */;
INSERT INTO `notice` VALUES (1,'自习室使用须知','请同学们爱护自习室环境，保持安静，禁止占座。预约后请及时签到，超时未签到将记为违约。',1,'2026-05-11 13:50:50',1),(2,'关于期末期间延长开放时间的通知','期末考试期间(6月15日-6月30日)，所有自习室开放时间延长至24:00，请同学们合理安排学习时间。',1,'2026-05-11 13:50:50',1);
/*!40000 ALTER TABLE `notice` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reservation`
--

DROP TABLE IF EXISTS `reservation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `reservation` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `user_id` int NOT NULL COMMENT '用户ID',
  `seat_id` int NOT NULL COMMENT '座位ID',
  `reserve_date` date NOT NULL COMMENT '预约日期',
  `start_hour` int NOT NULL COMMENT '开始小时(如:8)',
  `end_hour` int NOT NULL COMMENT '结束小时(如:12)',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-已取消,1-待使用,2-使用中,3-已完成,4-已违约)',
  `check_in_time` datetime DEFAULT NULL COMMENT '签到时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '预约时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `cancel_time` datetime DEFAULT NULL COMMENT '取消时间',
  PRIMARY KEY (`id`),
  KEY `idx_reservation_user_date` (`user_id`,`reserve_date`),
  KEY `idx_reservation_seat_date` (`seat_id`,`reserve_date`),
  KEY `idx_reservation_status` (`status`),
  CONSTRAINT `reservation_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `reservation_ibfk_2` FOREIGN KEY (`seat_id`) REFERENCES `seat` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='预约记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reservation`
--

LOCK TABLES `reservation` WRITE;
/*!40000 ALTER TABLE `reservation` DISABLE KEYS */;
/*!40000 ALTER TABLE `reservation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `room`
--

DROP TABLE IF EXISTS `room`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `room` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '自习室ID',
  `room_name` varchar(100) NOT NULL COMMENT '自习室名称',
  `building` varchar(50) DEFAULT NULL COMMENT '楼栋(如:A栋)',
  `floor` int DEFAULT NULL COMMENT '楼层',
  `total_seats` int NOT NULL DEFAULT '0' COMMENT '总座位数',
  `open_time` time NOT NULL DEFAULT '08:00:00' COMMENT '开放时间',
  `close_time` time NOT NULL DEFAULT '22:00:00' COMMENT '关闭时间',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-关闭,1-开放)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='自习室表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `room`
--

LOCK TABLES `room` WRITE;
/*!40000 ALTER TABLE `room` DISABLE KEYS */;
INSERT INTO `room` VALUES (1,'A栋一楼自习室','A栋',1,50,'08:00:00','22:00:00',1,'2026-05-11 13:50:50','2026-05-11 13:50:50'),(2,'A栋二楼自习室','A栋',2,60,'08:00:00','22:00:00',1,'2026-05-11 13:50:50','2026-05-11 13:50:50'),(3,'B栋一楼自习室','B栋',1,40,'08:00:00','22:00:00',1,'2026-05-11 13:50:50','2026-05-11 13:50:50');
/*!40000 ALTER TABLE `room` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `seat`
--

DROP TABLE IF EXISTS `seat`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `seat` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '座位ID',
  `room_id` int NOT NULL COMMENT '所属自习室ID',
  `seat_number` varchar(20) NOT NULL COMMENT '座位编号(如:A-03-01)',
  `zone` varchar(20) DEFAULT NULL COMMENT '区域(如:A区,B区)',
  `row_num` int DEFAULT NULL COMMENT '行号',
  `col_num` int DEFAULT NULL COMMENT '列号',
  `has_socket` tinyint NOT NULL DEFAULT '0' COMMENT '是否有插座(0-无,1-有)',
  `is_window` tinyint NOT NULL DEFAULT '0' COMMENT '是否靠窗(0-否,1-是)',
  `qr_code` varchar(200) DEFAULT NULL COMMENT '二维码内容/路径',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-维护中,1-可用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `room_id` (`room_id`),
  CONSTRAINT `seat_ibfk_1` FOREIGN KEY (`room_id`) REFERENCES `room` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='座位表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `seat`
--

LOCK TABLES `seat` WRITE;
/*!40000 ALTER TABLE `seat` DISABLE KEYS */;
INSERT INTO `seat` VALUES (1,1,'A-01-01','A区',1,1,1,1,'seat://1',1,'2026-05-11 13:50:50','2026-05-11 13:50:50'),(2,1,'A-01-02','A区',1,2,1,0,'seat://2',1,'2026-05-11 13:50:50','2026-05-11 13:50:50'),(3,1,'A-01-03','A区',1,3,0,0,'seat://3',1,'2026-05-11 13:50:50','2026-05-11 13:50:50'),(4,1,'A-01-04','A区',1,4,0,1,'seat://4',1,'2026-05-11 13:50:50','2026-05-11 13:50:50'),(5,1,'A-01-05','A区',1,5,1,0,'seat://5',1,'2026-05-11 13:50:50','2026-05-11 13:50:50'),(6,1,'A-02-01','A区',2,1,1,0,'seat://6',1,'2026-05-11 13:50:50','2026-05-11 13:50:50'),(7,1,'A-02-02','A区',2,2,1,1,'seat://7',1,'2026-05-11 13:50:50','2026-05-11 13:50:50'),(8,1,'A-02-03','A区',2,3,0,0,'seat://8',1,'2026-05-11 13:50:50','2026-05-11 13:50:50'),(9,1,'A-02-04','A区',2,4,0,0,'seat://9',1,'2026-05-11 13:50:50','2026-05-11 13:50:50'),(10,1,'A-02-05','A区',2,5,1,1,'seat://10',1,'2026-05-11 13:50:50','2026-05-11 13:50:50');
/*!40000 ALTER TABLE `seat` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `user` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名/学号',
  `password` varchar(100) NOT NULL COMMENT '密码(加密存储)',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `role` tinyint NOT NULL DEFAULT '0' COMMENT '角色(0-普通用户,1-管理员)',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-禁用,1-正常)',
  `violation_count` int NOT NULL DEFAULT '0' COMMENT '违约次数',
  `ban_until` datetime DEFAULT NULL COMMENT '禁止预约截止时间(NULL表示未封禁)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  KEY `idx_user_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'admin','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','系统管理员',NULL,NULL,1,1,0,NULL,'2026-05-11 13:50:50','2026-05-11 13:50:50'),(2,'2024001','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','张三','13800138001','zhangsan@test.com',0,1,0,NULL,'2026-05-11 13:50:50','2026-05-11 13:50:50'),(3,'2024002','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','李四','13800138002','lisi@test.com',0,1,0,NULL,'2026-05-11 13:50:50','2026-05-11 13:50:50');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `violation_record`
--

DROP TABLE IF EXISTS `violation_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `violation_record` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` int NOT NULL COMMENT '用户ID',
  `reservation_id` int DEFAULT NULL COMMENT '关联的预约ID',
  `violation_type` tinyint NOT NULL COMMENT '违约类型(1-超时未签到,2-超时取消)',
  `violation_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '违约时间',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `reservation_id` (`reservation_id`),
  KEY `idx_violation_user` (`user_id`),
  CONSTRAINT `violation_record_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `violation_record_ibfk_2` FOREIGN KEY (`reservation_id`) REFERENCES `reservation` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='违约记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `violation_record`
--

LOCK TABLES `violation_record` WRITE;
/*!40000 ALTER TABLE `violation_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `violation_record` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-05-11 14:41:58
