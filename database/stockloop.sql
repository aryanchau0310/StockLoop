-- MySQL dump 10.13  Distrib 8.0.39, for Win64 (x86_64)
--
-- Host: localhost    Database: stockloop
-- ------------------------------------------------------
-- Server version	8.0.39

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `ai_recommendations`
--

DROP TABLE IF EXISTS `ai_recommendations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ai_recommendations` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `confidence` double DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `model_name` varchar(255) DEFAULT NULL,
  `recommendation_text` text,
  `recommendation_type` varchar(50) NOT NULL,
  `inventory_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKognfy0fcjicoo4rlh9u7cncla` (`inventory_id`),
  CONSTRAINT `FKognfy0fcjicoo4rlh9u7cncla` FOREIGN KEY (`inventory_id`) REFERENCES `inventory` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_recommendations`
--

LOCK TABLES `ai_recommendations` WRITE;
/*!40000 ALTER TABLE `ai_recommendations` DISABLE KEYS */;
INSERT INTO `ai_recommendations` VALUES (1,NULL,'2026-12-13 00:19:21.099061','qwen3.5-397b','Immediately prioritize selling or rescuing the 10 surplus units of Parle-G Biscuits. Action is required within the next 7 days to recover the estimated 350.00 value before expiry.','INVENTORY_RISK_ANALYSIS',1),(2,NULL,'2026-12-13 00:25:19.562258','qwen3.5-397b','Increase the selling price to 42.00 immediately. Prioritize selling all 80 units within the next 7 days to avoid expiry. Do not apply any discounts.','SMART_PRICING_ADVICE',1),(3,NULL,'2026-12-13 00:39:48.457718','qwen3.5-397b','Consider matching this order for 30 units of Parle-G Biscuits. A partial transfer is recommended over fulfilling the full requirement.','MATCH_EXPLANATION_1',1),(4,NULL,'2026-12-13 11:35:33.751090','qwen3.5-397b','**Inventory Risk Analysis: Parle-G Biscuits**\n\n**1. Main Inventory Risk**\nThe primary risk is expiry. The system classifies this stock as HIGH risk with only 7 days remaining before the expiry date.\n\n**2. Why This Stock Needs Attention**\nThe expiry risk score is 75.00/100, driving the overall risk score to 61.00/100. There is a surplus quantity of 10 units within the total','INVENTORY_RISK_ANALYSIS',1);
/*!40000 ALTER TABLE `ai_recommendations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `demand_records`
--

DROP TABLE IF EXISTS `demand_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `demand_records` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `max_price` decimal(10,2) NOT NULL,
  `required_quantity` int NOT NULL,
  `status` enum('ACTIVE','CANCELLED','FULFILLED') NOT NULL,
  `product_id` bigint NOT NULL,
  `shop_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKn6smqwqcjituem2i9qwj20y51` (`product_id`),
  KEY `FKd76au77786gc2af53kjyoww75` (`shop_id`),
  CONSTRAINT `FKd76au77786gc2af53kjyoww75` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`),
  CONSTRAINT `FKn6smqwqcjituem2i9qwj20y51` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `demand_records`
--

LOCK TABLES `demand_records` WRITE;
/*!40000 ALTER TABLE `demand_records` DISABLE KEYS */;
INSERT INTO `demand_records` VALUES (1,'2026-12-12 20:11:09.799103',40.00,75,'ACTIVE',1,2);
/*!40000 ALTER TABLE `demand_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inventory`
--

DROP TABLE IF EXISTS `inventory`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `condition_status` enum('DAMAGED','EXPIRED','GOOD') NOT NULL,
  `expiry_date` date DEFAULT NULL,
  `purchase_price` decimal(10,2) NOT NULL,
  `quantity` int NOT NULL,
  `reserved_quantity` int NOT NULL,
  `selling_price` decimal(10,2) NOT NULL,
  `surplus_quantity` int NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `product_id` bigint NOT NULL,
  `shop_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKq2yge7ebtfuvwufr6lwfwqy9l` (`product_id`),
  KEY `FKr2veas1ma3aihjkjocdb6yu7h` (`shop_id`),
  CONSTRAINT `FKq2yge7ebtfuvwufr6lwfwqy9l` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
  CONSTRAINT `FKr2veas1ma3aihjkjocdb6yu7h` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inventory`
--

LOCK TABLES `inventory` WRITE;
/*!40000 ALTER TABLE `inventory` DISABLE KEYS */;
INSERT INTO `inventory` VALUES (1,'GOOD','2026-12-20',40.00,80,0,35.00,10,'2026-12-12 23:30:21.815977',1,1),(2,'GOOD','2026-12-20',35.00,20,0,35.00,0,'2026-12-12 23:30:21.860975',1,2),(3,'GOOD','2026-12-31',30.00,50,0,35.00,10,'2026-12-13 13:04:44.434570',3,1);
/*!40000 ALTER TABLE `inventory` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inventory_movements`
--

DROP TABLE IF EXISTS `inventory_movements`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory_movements` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `movement_type` enum('ADD','RELEASE','REMOVE','RESERVE','TRANSFER_IN','TRANSFER_OUT') NOT NULL,
  `quantity` int NOT NULL,
  `inventory_id` bigint NOT NULL,
  `transfer_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK4yugrlniwfg71ydfp0c5g2fy0` (`inventory_id`),
  KEY `FK61jwgtoecqfpj2nao6lodk5i1` (`transfer_id`),
  CONSTRAINT `FK4yugrlniwfg71ydfp0c5g2fy0` FOREIGN KEY (`inventory_id`) REFERENCES `inventory` (`id`),
  CONSTRAINT `FK61jwgtoecqfpj2nao6lodk5i1` FOREIGN KEY (`transfer_id`) REFERENCES `transfers` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inventory_movements`
--

LOCK TABLES `inventory_movements` WRITE;
/*!40000 ALTER TABLE `inventory_movements` DISABLE KEYS */;
INSERT INTO `inventory_movements` VALUES (1,'2026-12-12 23:29:17.989107','RESERVE',20,1,1),(2,'2026-12-12 23:30:21.816887','TRANSFER_OUT',20,1,1),(3,'2026-12-12 23:30:21.871896','TRANSFER_IN',20,2,1);
/*!40000 ALTER TABLE `inventory_movements` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `offers`
--

DROP TABLE IF EXISTS `offers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `offers` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `quantity` int NOT NULL,
  `status` enum('ACCEPTED','CANCELLED','COUNTERED','PENDING','REJECTED') NOT NULL,
  `total_price` decimal(12,2) NOT NULL,
  `unit_price` decimal(10,2) NOT NULL,
  `buyer_shop_id` bigint NOT NULL,
  `created_by` bigint NOT NULL,
  `match_id` bigint NOT NULL,
  `seller_shop_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK6konyy0fgddgkj6txg8lq769w` (`buyer_shop_id`),
  KEY `FKhfwmp9cg73oybg237y7ue2nkx` (`created_by`),
  KEY `FKcilrpq76fian8uf4bxh74oac1` (`match_id`),
  KEY `FKjvh6qctfi6hutm0r154kvvego` (`seller_shop_id`),
  CONSTRAINT `FK6konyy0fgddgkj6txg8lq769w` FOREIGN KEY (`buyer_shop_id`) REFERENCES `shops` (`id`),
  CONSTRAINT `FKcilrpq76fian8uf4bxh74oac1` FOREIGN KEY (`match_id`) REFERENCES `rescue_matches` (`id`),
  CONSTRAINT `FKhfwmp9cg73oybg237y7ue2nkx` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`),
  CONSTRAINT `FKjvh6qctfi6hutm0r154kvvego` FOREIGN KEY (`seller_shop_id`) REFERENCES `shops` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `offers`
--

LOCK TABLES `offers` WRITE;
/*!40000 ALTER TABLE `offers` DISABLE KEYS */;
INSERT INTO `offers` VALUES (1,'2026-12-12 20:37:28.655860',20,'ACCEPTED',700.00,35.00,2,1,1,1),(2,'2026-12-13 11:48:20.707578',5,'ACCEPTED',175.00,35.00,2,2,1,1);
/*!40000 ALTER TABLE `offers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `barcode` varchar(100) DEFAULT NULL,
  `brand` varchar(100) DEFAULT NULL,
  `category` varchar(100) NOT NULL,
  `product_name` varchar(150) NOT NULL,
  `unit` varchar(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKqfr8vf85k3q1xinifvsl1eynf` (`barcode`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES (1,'8901719100013','Parle','Biscuits','Parle-G Biscuits','packet'),(2,'8901063001234','Britannia','Biscuits','Good Day Biscuits','packet'),(3,NULL,'parle','cookies','oreo','piece');
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rescue_matches`
--

DROP TABLE IF EXISTS `rescue_matches`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rescue_matches` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `explanation` text,
  `match_score` decimal(5,2) DEFAULT NULL,
  `recommended_quantity` int DEFAULT NULL,
  `status` enum('CLOSED','NEW','OFFERED') NOT NULL,
  `demand_id` bigint NOT NULL,
  `inventory_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKa20mwjhvxq0c0nluvsxve7r2g` (`demand_id`),
  KEY `FKsgdj6lnny6jw7mpen9fp0mcuf` (`inventory_id`),
  CONSTRAINT `FKa20mwjhvxq0c0nluvsxve7r2g` FOREIGN KEY (`demand_id`) REFERENCES `demand_records` (`id`),
  CONSTRAINT `FKsgdj6lnny6jw7mpen9fp0mcuf` FOREIGN KEY (`inventory_id`) REFERENCES `inventory` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rescue_matches`
--

LOCK TABLES `rescue_matches` WRITE;
/*!40000 ALTER TABLE `rescue_matches` DISABLE KEYS */;
INSERT INTO `rescue_matches` VALUES (1,'2026-12-12 20:36:37.122783','Same product matched. Seller has 30 units available for the buyer\'s demand. Seller price is within the buyer\'s maximum price. Match score: 42.13/100.',42.13,30,'OFFERED',1,1);
/*!40000 ALTER TABLE `rescue_matches` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shops`
--

DROP TABLE IF EXISTS `shops`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `shops` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `address` varchar(255) DEFAULT NULL,
  `city` varchar(255) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `latitude` double DEFAULT NULL,
  `longitude` double DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `shop_name` varchar(150) NOT NULL,
  `owner_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6x3im56qg96va2stnwgkk7vtm` (`owner_id`),
  CONSTRAINT `FKrduswa89ayj0poad3l70nag19` FOREIGN KEY (`owner_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shops`
--

LOCK TABLES `shops` WRITE;
/*!40000 ALTER TABLE `shops` DISABLE KEYS */;
INSERT INTO `shops` VALUES (1,'Navi Mumbai',NULL,'2026-12-12 19:39:17.425139',NULL,NULL,'9876543210','Green Basket',1),(2,'Navi Mumbai',NULL,'2026-12-12 19:39:46.945868',NULL,NULL,'9876543211','Daily Needs',2),(3,'Thane',NULL,'2026-12-13 00:58:01.203835',NULL,NULL,'1234567890','Demo',3);
/*!40000 ALTER TABLE `shops` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `transfers`
--

DROP TABLE IF EXISTS `transfers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transfers` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `buyer_confirmed` bit(1) NOT NULL,
  `completed_at` datetime(6) DEFAULT NULL,
  `quantity` int NOT NULL,
  `seller_confirmed` bit(1) NOT NULL,
  `status` enum('AWAITING_CONFIRMATION','CANCELLED','COMPLETED') NOT NULL,
  `total_value` decimal(12,2) NOT NULL,
  `unit_price` decimal(10,2) NOT NULL,
  `buyer_shop_id` bigint NOT NULL,
  `offer_id` bigint NOT NULL,
  `seller_shop_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKc7ekdem5bkdaoytwovtm7wdt1` (`offer_id`),
  KEY `FKr3x0uijjsidejhurvc59bv2uc` (`buyer_shop_id`),
  KEY `FK4len9396dror2e709ov5qj17f` (`seller_shop_id`),
  CONSTRAINT `FK4len9396dror2e709ov5qj17f` FOREIGN KEY (`seller_shop_id`) REFERENCES `shops` (`id`),
  CONSTRAINT `FKr3x0uijjsidejhurvc59bv2uc` FOREIGN KEY (`buyer_shop_id`) REFERENCES `shops` (`id`),
  CONSTRAINT `FKskf1fw1tgkjs4j3qa1rmlx5j3` FOREIGN KEY (`offer_id`) REFERENCES `offers` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transfers`
--

LOCK TABLES `transfers` WRITE;
/*!40000 ALTER TABLE `transfers` DISABLE KEYS */;
INSERT INTO `transfers` VALUES (1,_binary '','2026-12-12 23:30:21.884880',20,_binary '','COMPLETED',700.00,35.00,2,1,1);
/*!40000 ALTER TABLE `transfers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `email` varchar(150) NOT NULL,
  `name` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('ADMIN','BUYER','SELLER') NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,_binary '','2026-12-12 19:39:17.142335','greenbasket@stockloop.demo','Green Basket Owner','$2a$10$ldfruuzh3iTunlaYqB.PTOS6kz/GG6wZeSqqDDS1pWDgKX8vsQ1ae','SELLER'),(2,_binary '','2026-12-12 19:39:46.816772','dailyneeds@stockloop.demo','Daily Needs Owner','$2a$10$JAblsjqLubRioy9UaAZXNecvHl3yrGoM8I9CcTo6h99ZVm5/lKzSG','BUYER'),(3,_binary '','2026-12-13 00:58:00.899030','aryan@gmail.com','Aryan Chaudhary','$2a$10$5fkCCqE9Y4IVNg9IUTz7L.cvfarUpslBfsK0an0vrHXv8qwRvOfkm','SELLER'),(4,_binary '','2026-12-13 10:44:37.000000','admin@stockloop.demo','StockLoop Admin','$2a$10$4onsSjnZuQiU.TbTCaNGI.JjOkK2mnqYPXOkWVIFDf/Sn1DWNh9xi','ADMIN');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-13 13:11:52
