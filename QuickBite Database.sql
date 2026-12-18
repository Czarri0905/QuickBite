/*
SQLyog Community v13.1.5  (64 bit)
MySQL - 8.1.0 : Database - quickbite
*********************************************************************
*/

/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
CREATE DATABASE /*!32312 IF NOT EXISTS*/`quickbite` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `quickbite`;

/*Table structure for table `add_on` */

DROP TABLE IF EXISTS `add_on`;

CREATE TABLE `add_on` (
  `addon_id` int NOT NULL AUTO_INCREMENT,
  `NAME` varchar(50) NOT NULL,
  `extra_price` decimal(10,2) NOT NULL,
  `available` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`addon_id`),
  UNIQUE KEY `NAME` (`NAME`),
  CONSTRAINT `add_on_ch_2` CHECK ((`available` in (0,1))),
  CONSTRAINT `add_on_chk_1` CHECK ((`extra_price` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `add_on` */

insert  into `add_on`(`addon_id`,`NAME`,`extra_price`,`available`) values 
(1,'Extra rice',15.00,1),
(2,'Extra sauce',10.00,1),
(3,'Egg',20.00,1);

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
