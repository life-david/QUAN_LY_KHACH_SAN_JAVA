-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Máy chủ: 127.0.0.1
-- Thời gian đã tạo: Th4 13, 2026 lúc 01:34 PM
-- Phiên bản máy phục vụ: 10.4.32-MariaDB
-- Phiên bản PHP: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Cơ sở dữ liệu: `hung_db`
--

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `booking_room`
--

CREATE TABLE `booking_room` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `roomtype_id` int(11) NOT NULL,
  `check_in_date` date NOT NULL,
  `check_out_date` date NOT NULL,
  `create_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Đang đổ dữ liệu cho bảng `booking_room`
--

INSERT INTO `booking_room` (`id`, `user_id`, `roomtype_id`, `check_in_date`, `check_out_date`, `create_at`) VALUES
(1, 9, 6, '2026-04-11', '2026-04-14', '2026-04-10 17:42:33'),
(3, 17, 6, '2026-12-02', '2026-12-28', '2026-04-12 14:55:57'),
(4, 2, 6, '2025-03-03', '2025-04-03', '2026-04-12 15:13:14'),
(6, 10, 7, '2026-05-20', '2026-05-25', '2026-04-12 17:37:58'),
(7, 10, 6, '2026-05-02', '2026-05-25', '2026-04-12 17:56:44'),
(8, 9, 7, '2026-04-14', '2026-04-16', '2026-04-13 00:35:07');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `booking_service`
--

CREATE TABLE `booking_service` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `service_id` int(11) NOT NULL,
  `quantity` int(11) NOT NULL,
  `create_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Đang đổ dữ liệu cho bảng `booking_service`
--

INSERT INTO `booking_service` (`id`, `user_id`, `service_id`, `quantity`, `create_at`) VALUES
(4, 9, 2, 2, '2026-04-10 16:42:45'),
(5, 9, 3, 2, '2026-04-10 16:42:45'),
(6, 9, 6, 1, '2026-04-10 16:45:59'),
(7, 2, 3, 2, '2026-04-12 00:41:57'),
(8, 17, 3, 2, '2026-04-12 01:12:57'),
(9, 17, 1, 2, '2026-04-12 01:13:06'),
(10, 9, 1, 2, '2026-04-12 01:17:55'),
(11, 17, 3, 5, '2026-04-12 14:56:50'),
(15, 10, 3, 2, '2026-04-12 17:51:26'),
(17, 10, 3, 2, '2026-04-12 17:55:09'),
(19, 10, 3, 1, '2026-04-12 17:55:49');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `customers`
--

CREATE TABLE `customers` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `address` varchar(255) DEFAULT NULL,
  `membership_level` varchar(50) DEFAULT 'Standard',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Đang đổ dữ liệu cho bảng `customers`
--

INSERT INTO `customers` (`id`, `user_id`, `address`, `membership_level`, `created_at`) VALUES
(7, 9, 'Thanh Hoa', 'Standard', '2026-04-07 08:17:46'),
(8, 10, 'Hai Phong', 'Standard', '2026-04-09 17:00:12'),
(9, 11, 'Thanh Hoa', 'Standard', '2026-04-09 17:01:04'),
(10, 12, 'Bac Ninh', 'Standard', '2026-04-09 17:02:00'),
(11, 13, 'Thanh Hoa', 'Standard', '2026-04-09 17:03:38'),
(12, 14, 'Thanh Hoa', 'Standard', '2026-04-09 17:04:32'),
(13, 15, 'Bac Ninh', 'Standard', '2026-04-09 17:05:22'),
(14, 16, 'Ha Noi', 'Standard', '2026-04-09 17:06:23'),
(15, 17, 'Bắc Ninh', 'Gold', '2026-04-11 16:23:51');

-- --------------------------------------------------------

--
-- Cấu trúc đóng vai cho view `daily_paid_revenue`
-- (See below for the actual view)
--
CREATE TABLE `daily_paid_revenue` (
`report_date` date
,`paid_invoice_count` bigint(21)
,`total_paid_revenue` decimal(34,2)
);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `invoices`
--

CREATE TABLE `invoices` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `booking_room_id` int(11) NOT NULL,
  `total_room_price` decimal(15,2) NOT NULL,
  `total_service_price` decimal(15,2) DEFAULT 0.00,
  `total_price` decimal(15,2) NOT NULL,
  `status` varchar(50) DEFAULT 'pending',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `invoices`
--

INSERT INTO `invoices` (`id`, `user_id`, `booking_room_id`, `total_room_price`, `total_service_price`, `total_price`, `status`, `created_at`, `updated_at`) VALUES
(1, 17, 3, 13000000.00, 320000.00, 13320000.00, 'paid', '2026-04-12 07:58:59', '2026-04-12 10:22:13'),
(2, 9, 1, 1500000.00, 410000.00, 1910000.00, 'paid', '2026-04-12 08:53:58', '2026-04-12 09:01:16'),
(3, 10, 7, 11500000.00, 50000.00, 11550000.00, 'paid', '2026-04-12 10:59:22', '2026-04-12 11:00:53');

-- --------------------------------------------------------

--
-- Cấu trúc đóng vai cho view `monthly_paid_revenue`
-- (See below for the actual view)
--
CREATE TABLE `monthly_paid_revenue` (
`revenue_month` varchar(7)
,`paid_invoice_count` bigint(21)
,`total_paid_revenue` decimal(34,2)
);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `revenue_reports`
--

CREATE TABLE `revenue_reports` (
  `id` int(11) NOT NULL,
  `invoice_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `booking_room_id` int(11) NOT NULL,
  `report_date` date NOT NULL,
  `room_revenue` decimal(12,2) NOT NULL DEFAULT 0.00,
  `service_revenue` decimal(12,2) NOT NULL DEFAULT 0.00,
  `total_revenue` decimal(12,2) NOT NULL DEFAULT 0.00,
  `payment_status` enum('pending','paid','cancelled') NOT NULL DEFAULT 'pending',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `revenue_reports`
--

INSERT INTO `revenue_reports` (`id`, `invoice_id`, `user_id`, `booking_room_id`, `report_date`, `room_revenue`, `service_revenue`, `total_revenue`, `payment_status`, `created_at`, `updated_at`) VALUES
(1, 1, 17, 3, '2026-04-12', 13000000.00, 320000.00, 13320000.00, 'paid', '2026-04-12 10:34:43', '2026-04-12 10:34:43'),
(2, 2, 9, 1, '2026-04-12', 1500000.00, 410000.00, 1910000.00, 'paid', '2026-04-12 10:34:43', '2026-04-12 10:34:43'),
(4, 3, 10, 7, '2026-04-12', 11500000.00, 50000.00, 11550000.00, 'paid', '2026-04-12 11:00:53', '2026-04-12 11:00:53');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `reviews`
--

CREATE TABLE `reviews` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `booking_room_id` int(11) NOT NULL,
  `rating` int(11) NOT NULL CHECK (`rating` between 1 and 5),
  `comment` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `reviews`
--

INSERT INTO `reviews` (`id`, `user_id`, `booking_room_id`, `rating`, `comment`, `created_at`) VALUES
(1, 9, 1, 5, 'Phòng và dịch vụ chất lượng cao', '2026-04-12 09:25:35');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `rooms`
--

CREATE TABLE `rooms` (
  `id` int(11) NOT NULL,
  `room_number` varchar(10) NOT NULL,
  `room_type` varchar(50) DEFAULT NULL,
  `price` decimal(10,2) NOT NULL,
  `status` enum('available','booked','maintenance') DEFAULT 'available',
  `description` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Đang đổ dữ liệu cho bảng `rooms`
--

INSERT INTO `rooms` (`id`, `room_number`, `room_type`, `price`, `status`, `description`) VALUES
(1, '101', 'single', 200000.00, 'available', 'view bien'),
(2, '102', 'double', 300000.00, 'available', 'view bien'),
(3, '103', 'single', 200000.00, 'available', 'view city'),
(4, '104', 'single', 200000.00, 'available', 'view city'),
(5, '105', 'single', 200000.00, 'available', 'view bien'),
(6, '106', 'double', 300000.00, 'available', 'view city'),
(7, '201', 'triple', 500000.00, 'available', '3 giuong '),
(8, '202', 'triple', 500000.00, 'available', '3 giuong ');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `roomtype`
--

CREATE TABLE `roomtype` (
  `id` int(11) NOT NULL,
  `name` varchar(255) NOT NULL,
  `capacity` int(11) NOT NULL,
  `price_per_day` double NOT NULL,
  `description` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Đang đổ dữ liệu cho bảng `roomtype`
--

INSERT INTO `roomtype` (`id`, `name`, `capacity`, `price_per_day`, `description`) VALUES
(6, 'Phong 2 giuong', 4, 500000, 'Phong tieu chuan cho gia dinh'),
(7, 'Phong 3 giuong', 6, 600000, 'Phong tieu chuan cho nhom ban'),
(8, 'Phong cho cap doi', 2, 400000, 'Phong trang tri lang man'),
(9, 'phong 1 giuong', 1, 200000, 'Phong nho day du tien nghi cho 1 nguoi'),
(10, 'Phong 1 giuong', 2, 300000, 'Phong tieu chuan 2 nguoi');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `services`
--

CREATE TABLE `services` (
  `id` int(11) NOT NULL,
  `service_name` varchar(50) NOT NULL,
  `type` varchar(50) DEFAULT NULL,
  `price` double NOT NULL,
  `unit` varchar(20) DEFAULT NULL,
  `capacity` int(100) NOT NULL,
  `level` varchar(50) NOT NULL DEFAULT 'Standard'
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Đang đổ dữ liệu cho bảng `services`
--

INSERT INTO `services` (`id`, `service_name`, `type`, `price`, `unit`, `capacity`, `level`) VALUES
(1, 'Sua tam', 'Vat dung', 125000, 'VND', 114, 'Gold'),
(2, 'Tra xanh C2', 'Nuoc Giai Khat', 10000, 'VND', 79, 'Standard'),
(3, 'Coca', 'Nuoc giai khat', 10000, 'VND', 47, 'Standard'),
(4, 'Coca zero', 'Nuoc giai khat', 10000, 'VND', 16, 'Standard'),
(5, 'Hoa qua', 'Trai Cay', 123000, 'VND', 36, 'Standard'),
(6, 'Sua tam', 'Do dung', 120000, 'VND', 59, 'Standard'),
(7, 'Tra xanh', 'Nuoc giai khat', 12000, 'VND', 15, 'Standard'),
(8, 'Tra da', 'Nuoc giai khat', 5000, 'VND', 100, 'Standard');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `staff`
--

CREATE TABLE `staff` (
  `id` int(11) NOT NULL,
  `name` varchar(50) DEFAULT NULL,
  `year` int(11) DEFAULT NULL,
  `phone` varchar(15) DEFAULT NULL,
  `email` varchar(50) DEFAULT NULL,
  `position` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Đang đổ dữ liệu cho bảng `staff`
--

INSERT INTO `staff` (`id`, `name`, `year`, `phone`, `email`, `position`) VALUES
(2, 'Le Van Nhat', 2004, '038564712', 'nhatlv@gmail.com', 'Le Tan'),
(4, 'Toi', 2004, '0385458332', 'ricardomilos@gmail.com', 'rua nat'),
(5, 'Hung', 2004, '066173714', 'hung@gmail.com', 'lao c�ng'),
(6, 'Luu Tuan Anh', 2004, '0948493286', 'tuanluu2k4@gmail.com', 'Truong phong');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `type` enum('customer','admin') NOT NULL DEFAULT 'customer',
  `full_name` varchar(100) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Đang đổ dữ liệu cho bảng `users`
--

INSERT INTO `users` (`id`, `username`, `password`, `type`, `full_name`, `email`, `phone`, `created_at`) VALUES
(1, 'admin', 'admin123', 'admin', 'Quản trị viên', NULL, NULL, '2026-03-30 08:31:23'),
(2, 'customer1', 'pass123', 'customer', 'Nguyễn Văn A', NULL, NULL, '2026-03-30 08:31:23'),
(9, 'khach', 'khach', 'customer', 'Hoang Van Toi', 'toi@gmail.com', '0385458332', '2026-04-07 08:17:46'),
(10, 'damhung', 'damhung123', 'customer', 'Dam Phi Hung', 'Damphihung@gmail.com', '0334136560', '2026-04-09 17:00:12'),
(11, 'levannhat', 'levannhat123', 'customer', 'Le Van Nhat', 'nhatlevan@gmail.com', '0385457332', '2026-04-09 17:01:04'),
(12, 'dovandat', 'dovandat123', 'customer', 'Do Van Dat', 'dovandat@gmail.com', '0334186582', '2026-04-09 17:02:00'),
(13, 'ronaldo', 'ronaldo123', 'customer', 'Ronaldo', 'rodi7kem10@gmail.com', '0987654321', '2026-04-09 17:03:38'),
(14, 'messi', 'messi123', 'customer', 'Leoneo Messi', 'messi10kem7@gmail.com', '098734621', '2026-04-09 17:04:32'),
(15, 'khabanh', 'khabanh123', 'customer', 'Ngo Ba Kha', 'ngobakha@gmail.com', '0897654312', '2026-04-09 17:05:22'),
(16, 'buixuanhuan', 'buixuanhuan123', 'customer', 'Bui Xuan Huan', 'huanrose@gmail.com', '0789654134', '2026-04-09 17:06:23'),
(17, 'DoDat', 'dovandat', 'customer', 'Đỗ Văn Đạt', 'dodat2795@gmail.com', '0969821056', '2026-04-11 16:23:51');

-- --------------------------------------------------------

--
-- Cấu trúc cho view `daily_paid_revenue`
--
DROP TABLE IF EXISTS `daily_paid_revenue`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `daily_paid_revenue`  AS SELECT `revenue_reports`.`report_date` AS `report_date`, count(0) AS `paid_invoice_count`, sum(`revenue_reports`.`total_revenue`) AS `total_paid_revenue` FROM `revenue_reports` WHERE `revenue_reports`.`payment_status` = 'paid' GROUP BY `revenue_reports`.`report_date` ORDER BY `revenue_reports`.`report_date` DESC ;

-- --------------------------------------------------------

--
-- Cấu trúc cho view `monthly_paid_revenue`
--
DROP TABLE IF EXISTS `monthly_paid_revenue`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `monthly_paid_revenue`  AS SELECT date_format(`revenue_reports`.`report_date`,'%Y-%m') AS `revenue_month`, count(0) AS `paid_invoice_count`, sum(`revenue_reports`.`total_revenue`) AS `total_paid_revenue` FROM `revenue_reports` WHERE `revenue_reports`.`payment_status` = 'paid' GROUP BY date_format(`revenue_reports`.`report_date`,'%Y-%m') ORDER BY date_format(`revenue_reports`.`report_date`,'%Y-%m') ASC ;

--
-- Chỉ mục cho các bảng đã đổ
--

--
-- Chỉ mục cho bảng `booking_room`
--
ALTER TABLE `booking_room`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`),
  ADD KEY `roomtype_id` (`roomtype_id`);

--
-- Chỉ mục cho bảng `booking_service`
--
ALTER TABLE `booking_service`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`),
  ADD KEY `service_id` (`service_id`);

--
-- Chỉ mục cho bảng `customers`
--
ALTER TABLE `customers`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `user_id` (`user_id`);

--
-- Chỉ mục cho bảng `invoices`
--
ALTER TABLE `invoices`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_user_id` (`user_id`),
  ADD KEY `idx_booking_room_id` (`booking_room_id`),
  ADD KEY `idx_status` (`status`),
  ADD KEY `idx_created_at` (`created_at`);

--
-- Chỉ mục cho bảng `revenue_reports`
--
ALTER TABLE `revenue_reports`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_revenue_invoice` (`invoice_id`),
  ADD KEY `idx_revenue_report_date` (`report_date`),
  ADD KEY `idx_revenue_status` (`payment_status`),
  ADD KEY `idx_revenue_user` (`user_id`);

--
-- Chỉ mục cho bảng `reviews`
--
ALTER TABLE `reviews`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_user_id` (`user_id`),
  ADD KEY `idx_booking_room_id` (`booking_room_id`),
  ADD KEY `idx_created_at` (`created_at`);

--
-- Chỉ mục cho bảng `rooms`
--
ALTER TABLE `rooms`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `room_number` (`room_number`);

--
-- Chỉ mục cho bảng `roomtype`
--
ALTER TABLE `roomtype`
  ADD PRIMARY KEY (`id`);

--
-- Chỉ mục cho bảng `services`
--
ALTER TABLE `services`
  ADD PRIMARY KEY (`id`);

--
-- Chỉ mục cho bảng `staff`
--
ALTER TABLE `staff`
  ADD PRIMARY KEY (`id`);

--
-- Chỉ mục cho bảng `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT cho các bảng đã đổ
--

--
-- AUTO_INCREMENT cho bảng `booking_room`
--
ALTER TABLE `booking_room`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT cho bảng `booking_service`
--
ALTER TABLE `booking_service`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=20;

--
-- AUTO_INCREMENT cho bảng `customers`
--
ALTER TABLE `customers`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=16;

--
-- AUTO_INCREMENT cho bảng `invoices`
--
ALTER TABLE `invoices`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT cho bảng `revenue_reports`
--
ALTER TABLE `revenue_reports`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT cho bảng `reviews`
--
ALTER TABLE `reviews`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT cho bảng `rooms`
--
ALTER TABLE `rooms`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT cho bảng `roomtype`
--
ALTER TABLE `roomtype`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT cho bảng `services`
--
ALTER TABLE `services`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT cho bảng `staff`
--
ALTER TABLE `staff`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT cho bảng `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=18;

--
-- Các ràng buộc cho các bảng đã đổ
--

--
-- Các ràng buộc cho bảng `booking_room`
--
ALTER TABLE `booking_room`
  ADD CONSTRAINT `booking_room_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `booking_room_ibfk_2` FOREIGN KEY (`roomtype_id`) REFERENCES `roomtype` (`id`);

--
-- Các ràng buộc cho bảng `booking_service`
--
ALTER TABLE `booking_service`
  ADD CONSTRAINT `booking_service_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `booking_service_ibfk_2` FOREIGN KEY (`service_id`) REFERENCES `services` (`id`);

--
-- Các ràng buộc cho bảng `customers`
--
ALTER TABLE `customers`
  ADD CONSTRAINT `customers_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Các ràng buộc cho bảng `invoices`
--
ALTER TABLE `invoices`
  ADD CONSTRAINT `invoices_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `invoices_ibfk_2` FOREIGN KEY (`booking_room_id`) REFERENCES `booking_room` (`id`);

--
-- Các ràng buộc cho bảng `revenue_reports`
--
ALTER TABLE `revenue_reports`
  ADD CONSTRAINT `fk_revenue_invoice` FOREIGN KEY (`invoice_id`) REFERENCES `invoices` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_revenue_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Các ràng buộc cho bảng `reviews`
--
ALTER TABLE `reviews`
  ADD CONSTRAINT `reviews_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `reviews_ibfk_2` FOREIGN KEY (`booking_room_id`) REFERENCES `booking_room` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
