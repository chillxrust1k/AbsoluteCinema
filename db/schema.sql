-- Схема БД кинотеатра (MySQL 8). Сервер также создаёт таблицы сам (hibernate.hbm2ddl.auto=update).
-- Роли, места в зале и демо-данные добавляются при первом запуске сервера (DataInitializer).

CREATE DATABASE IF NOT EXISTS cinema CHARACTER SET utf8mb4;
USE cinema;


CREATE TABLE `Role` (
  `role_id` int(11) NOT NULL AUTO_INCREMENT,
  `role_name` varchar(50) NOT NULL,
  PRIMARY KEY (`role_id`),
  UNIQUE KEY `UKltwrim5wenkon6cb48qt459ax` (`role_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE `Person` (
  `person_id` int(11) NOT NULL AUTO_INCREMENT,
  `email` varchar(100) DEFAULT NULL,
  `first_name` varchar(50) NOT NULL,
  `last_name` varchar(50) NOT NULL,
  PRIMARY KEY (`person_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE `User` (
  `user_id` int(11) NOT NULL AUTO_INCREMENT,
  `password` varchar(255) NOT NULL,
  `username` varchar(50) NOT NULL,
  `person_id` int(11) NOT NULL,
  `role_id` int(11) NOT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `UKjreodf78a7pl5qidfh43axdfb` (`username`),
  UNIQUE KEY `UK2mt2vvhqq9j7gcyotuy1j29oi` (`person_id`),
  KEY `FK84qlpfci484r1luck11eno6ec` (`role_id`),
  CONSTRAINT `FK84qlpfci484r1luck11eno6ec` FOREIGN KEY (`role_id`) REFERENCES `Role` (`role_id`),
  CONSTRAINT `FKtjydbpktvifo7uc55n1fm2wet` FOREIGN KEY (`person_id`) REFERENCES `Person` (`person_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE `Movie` (
  `movie_id` int(11) NOT NULL AUTO_INCREMENT,
  `duration_minutes` int(11) NOT NULL,
  `poster_url` varchar(255) DEFAULT NULL,
  `rating` decimal(3,1) DEFAULT NULL,
  `release_year` int(11) NOT NULL,
  `title` varchar(100) NOT NULL,
  PRIMARY KEY (`movie_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE `Screening` (
  `screening_id` int(11) NOT NULL AUTO_INCREMENT,
  `base_price` decimal(10,2) NOT NULL,
  `start_time` datetime(6) NOT NULL,
  `movie_id` int(11) NOT NULL,
  PRIMARY KEY (`screening_id`),
  KEY `FK6mldn8531wv4gmnexu0i6je4c` (`movie_id`),
  CONSTRAINT `FK6mldn8531wv4gmnexu0i6je4c` FOREIGN KEY (`movie_id`) REFERENCES `Movie` (`movie_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE `Seat` (
  `seat_id` int(11) NOT NULL AUTO_INCREMENT,
  `row_num` int(11) NOT NULL,
  `seat_num` int(11) NOT NULL,
  PRIMARY KEY (`seat_id`),
  UNIQUE KEY `UKg6v448gmy49f3qs9239s4jkk4` (`row_num`,`seat_num`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE `Ticket` (
  `ticket_id` int(11) NOT NULL AUTO_INCREMENT,
  `final_price` decimal(10,2) NOT NULL,
  `screening_id` int(11) NOT NULL,
  `seat_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  PRIMARY KEY (`ticket_id`),
  UNIQUE KEY `UKmxce336lswvya1d3ojb79ryhv` (`screening_id`,`seat_id`),
  KEY `FKokajjvg4ha2ltd3xqhs7qjb29` (`seat_id`),
  KEY `FKm1xvucrvrnk55qhem8xmvju6h` (`user_id`),
  CONSTRAINT `FKbk17j2tkghxhihxkflv93acy` FOREIGN KEY (`screening_id`) REFERENCES `Screening` (`screening_id`),
  CONSTRAINT `FKm1xvucrvrnk55qhem8xmvju6h` FOREIGN KEY (`user_id`) REFERENCES `User` (`user_id`),
  CONSTRAINT `FKokajjvg4ha2ltd3xqhs7qjb29` FOREIGN KEY (`seat_id`) REFERENCES `Seat` (`seat_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


