-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 03, 2026 at 10:54 PM
-- Server version: 10.11.16-MariaDB
-- PHP Version: 8.3.36

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `event_portal`
--

-- --------------------------------------------------------

--
-- Table structure for table `attendance_logs`
--

DROP TABLE IF EXISTS `attendance_logs`;
CREATE TABLE `attendance_logs` (
  `log_id` bigint(20) NOT NULL,
  `checkin_status` enum('ATTENDED') NOT NULL,
  `checkin_time` datetime(6) NOT NULL,
  `booking_id` bigint(20) NOT NULL,
  `scanned_by` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `bookings`
--

DROP TABLE IF EXISTS `bookings`;
CREATE TABLE `bookings` (
  `booking_id` bigint(20) NOT NULL,
  `booking_status` enum('CANCELLED','CONFIRMED','WAITLISTED') NOT NULL,
  `booking_time` datetime(6) NOT NULL,
  `qr_code_hash` varchar(64) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `workshop_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `user_id` bigint(20) NOT NULL,
  `email` varchar(120) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role` enum('COORDINATOR','STUDENT') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `email`, `full_name`, `password_hash`, `role`) VALUES
(1, 'coordinator@uqu.edu.sa', 'Dr. Sarah', '$2a$10$raQ5Aggew1N.F2.j5w3wmeT715nk9i3Oj5IdXrfluLzmZCR3SwSVK', 'COORDINATOR'),
(2, 'student@uqu.edu.sa', 'Durar Al-Hasani', '$2a$10$qF/jn.9mDCJuLpei944umOm77Si7eSuHwV887fJhd2mtcn4hJBPX2', 'STUDENT');

-- --------------------------------------------------------

--
-- Table structure for table `workshops`
--

DROP TABLE IF EXISTS `workshops`;
CREATE TABLE `workshops` (
  `workshop_id` bigint(20) NOT NULL,
  `department` varchar(100) DEFAULT NULL,
  `description` varchar(2000) DEFAULT NULL,
  `end_time` datetime(6) NOT NULL,
  `location` varchar(150) NOT NULL,
  `max_capacity` int(11) NOT NULL,
  `start_time` datetime(6) NOT NULL,
  `status` enum('CANCELLED','DRAFT','PUBLISHED') NOT NULL,
  `title` varchar(150) NOT NULL,
  `coordinator_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `workshops`
--

INSERT INTO `workshops` (`workshop_id`, `department`, `description`, `end_time`, `location`, `max_capacity`, `start_time`, `status`, `title`, `coordinator_id`) VALUES
(3, 'Design', 'Learn the basics of user interface and user experience design.', '2026-12-10 12:00:00.000000', 'Building 12, Hall A', 30, '2026-12-10 10:00:00.000000', 'PUBLISHED', 'UI/UX Design Basics', 1),
(4, 'Computer Science', 'Hands-on introduction to Python for data analysis.', '2026-12-12 12:00:00.000000', 'Lab 3, Building 8', 30, '2026-12-12 10:00:00.000000', 'PUBLISHED', 'Python for Data Science', 1),
(5, 'Research', 'How to write and structure an academic paper.', '2026-12-14 12:00:00.000000', 'Library Hall', 2, '2026-12-14 10:00:00.000000', 'PUBLISHED', 'Research Writing Skills', 1),
(6, 'Computer Science', 'How machine learning is used in healthcare research.', '2026-12-16 12:00:00.000000', 'Innovation Hall C', 30, '2026-12-16 10:00:00.000000', 'PUBLISHED', 'AI & ML in Healthcare Research', 1);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `attendance_logs`
--
ALTER TABLE `attendance_logs`
  ADD PRIMARY KEY (`log_id`),
  ADD UNIQUE KEY `UKjxxwedwxjnrhseva50859xhnc` (`booking_id`),
  ADD KEY `FKpsbvawe5v74net0xpt8vnsom` (`scanned_by`);

--
-- Indexes for table `bookings`
--
ALTER TABLE `bookings`
  ADD PRIMARY KEY (`booking_id`),
  ADD UNIQUE KEY `UK6h45g8uf2wf7xrlddntqmwlfm` (`qr_code_hash`),
  ADD KEY `FKeyog2oic85xg7hsu2je2lx3s6` (`user_id`),
  ADD KEY `FKpnem3vu6bger7oi3tsh9fpdnf` (`workshop_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`);

--
-- Indexes for table `workshops`
--
ALTER TABLE `workshops`
  ADD PRIMARY KEY (`workshop_id`),
  ADD KEY `FKfhdrcl1b5yhyxaacus6poe2cw` (`coordinator_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `attendance_logs`
--
ALTER TABLE `attendance_logs`
  MODIFY `log_id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `bookings`
--
ALTER TABLE `bookings`
  MODIFY `booking_id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `user_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `workshops`
--
ALTER TABLE `workshops`
  MODIFY `workshop_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `attendance_logs`
--
ALTER TABLE `attendance_logs`
  ADD CONSTRAINT `FK6g7ay9x2so65p53qqj4nb6yc9` FOREIGN KEY (`booking_id`) REFERENCES `bookings` (`booking_id`),
  ADD CONSTRAINT `FKpsbvawe5v74net0xpt8vnsom` FOREIGN KEY (`scanned_by`) REFERENCES `users` (`user_id`);

--
-- Constraints for table `bookings`
--
ALTER TABLE `bookings`
  ADD CONSTRAINT `FKeyog2oic85xg7hsu2je2lx3s6` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  ADD CONSTRAINT `FKpnem3vu6bger7oi3tsh9fpdnf` FOREIGN KEY (`workshop_id`) REFERENCES `workshops` (`workshop_id`);

--
-- Constraints for table `workshops`
--
ALTER TABLE `workshops`
  ADD CONSTRAINT `FKfhdrcl1b5yhyxaacus6poe2cw` FOREIGN KEY (`coordinator_id`) REFERENCES `users` (`user_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
