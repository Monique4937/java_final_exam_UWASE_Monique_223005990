-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 20, 2025 at 10:10 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `transport_assistant_system`
--

-- --------------------------------------------------------

--
-- Table structure for table `driver`
--

CREATE TABLE `driver` (
  `DriverID` int(11) NOT NULL,
  `Name` varchar(100) DEFAULT NULL,
  `Phone` varchar(20) DEFAULT NULL,
  `LicenseNumber` varchar(50) DEFAULT NULL,
  `CreatedAt` timestamp NOT NULL DEFAULT current_timestamp(),
  `username` varchar(100) DEFAULT NULL,
  `password` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `driver`
--

INSERT INTO `driver` (`DriverID`, `Name`, `Phone`, `LicenseNumber`, `CreatedAt`, `username`, `password`) VALUES
(1, 'John Mugabo', '0788001122', 'RWA-DR-001', '2025-11-21 17:04:46', 'johnmugabo', 'driver@1'),
(2, 'Alice Uwera', '0788123456', 'RWA-DR-002', '2025-11-21 17:04:46', 'aliceuwera', 'driver@2'),
(3, 'Peter Nkurunziza', '0788997766', 'RWA-DR-003', '2025-11-21 17:04:46', 'peternku', 'driver@3');

-- --------------------------------------------------------

--
-- Table structure for table `maintenance`
--

CREATE TABLE `maintenance` (
  `MaintenanceID` int(11) NOT NULL,
  `VehicleID` int(11) DEFAULT NULL,
  `Description` varchar(255) DEFAULT NULL,
  `Date` date DEFAULT NULL,
  `Status` varchar(50) DEFAULT NULL,
  `Remarks` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `maintenance`
--

INSERT INTO `maintenance` (`MaintenanceID`, `VehicleID`, `Description`, `Date`, `Status`, `Remarks`) VALUES
(1, 1, 'Engine service', '2024-10-01', 'Completed', 'Good condition'),
(2, 2, 'Brake repair', '2024-09-20', 'Pending', 'Awaiting parts'),
(3, 3, 'Oil change', '2024-11-05', 'Completed', 'No issues found');

-- --------------------------------------------------------

--
-- Table structure for table `route`
--

CREATE TABLE `route` (
  `RouteID` int(11) NOT NULL,
  `StartPoint` varchar(100) DEFAULT NULL,
  `EndPoint` varchar(100) DEFAULT NULL,
  `Distance` double DEFAULT NULL,
  `CreatedAt` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `route`
--

INSERT INTO `route` (`RouteID`, `StartPoint`, `EndPoint`, `Distance`, `CreatedAt`) VALUES
(1, 'Kigali', 'Musanze', 90.5, '2025-11-21 17:08:29'),
(2, 'Kigali', 'Kayonza', 73, '2025-11-21 17:08:29'),
(3, 'Huye', 'Rusizi', 125.6, '2025-11-21 17:08:29');

-- --------------------------------------------------------

--
-- Table structure for table `route_ticket`
--

CREATE TABLE `route_ticket` (
  `id` int(11) NOT NULL,
  `RouteID` int(11) DEFAULT NULL,
  `TicketID` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `route_ticket`
--

INSERT INTO `route_ticket` (`id`, `RouteID`, `TicketID`) VALUES
(1, 1, 1),
(2, 1, 2),
(3, 2, 3),
(4, 3, 4),
(5, 1, 1);

-- --------------------------------------------------------

--
-- Table structure for table `ticket`
--

CREATE TABLE `ticket` (
  `TicketID` int(11) NOT NULL,
  `RouteID` int(11) DEFAULT NULL,
  `Price` double DEFAULT NULL,
  `SeatNumber` varchar(10) DEFAULT NULL,
  `CreatedAt` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `ticket`
--

INSERT INTO `ticket` (`TicketID`, `RouteID`, `Price`, `SeatNumber`, `CreatedAt`) VALUES
(1, 1, 1500, 'A1', '2025-11-21 17:09:50'),
(2, 1, 1500, 'A2', '2025-11-21 17:09:50'),
(3, 2, 1200, 'B1', '2025-11-21 17:09:50'),
(4, 3, 3000, 'C2', '2025-11-22 08:10:12');

-- --------------------------------------------------------

--
-- Table structure for table `trip`
--

CREATE TABLE `trip` (
  `TripID` int(11) NOT NULL,
  `OrderNumber` varchar(50) DEFAULT NULL,
  `Date` date DEFAULT NULL,
  `Status` varchar(50) DEFAULT NULL,
  `TotalAmount` double DEFAULT NULL,
  `PaymentMethod` varchar(50) DEFAULT NULL,
  `Notes` text DEFAULT NULL,
  `RouteID` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `trip`
--

INSERT INTO `trip` (`TripID`, `OrderNumber`, `Date`, `Status`, `TotalAmount`, `PaymentMethod`, `Notes`, `RouteID`) VALUES
(1, 'ORD-001', '2024-11-01', 'Completed', 12000, 'Cash', 'No issues', 1),
(2, 'ORD-002', '2024-11-02', 'Pending', 8000, 'Mobile Money', 'Customer late', 2),
(3, 'ORD-003', '2024-11-03', 'Cancelled', 0, 'None', 'Vehicle issue', 1);

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(80) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('admin','dispatcher','driver') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `password`, `role`) VALUES
(1, 'admin', 'admin123', 'admin'),
(2, 'dispatcher', 'dispatch345', 'dispatcher'),
(3, 'johnmugabo', 'driver@1', 'driver'),
(4, 'aliceumutoni', 'driver@2', 'driver'),
(5, 'peternk', 'driver@3', 'driver');

-- --------------------------------------------------------

--
-- Table structure for table `vehicle`
--

CREATE TABLE `vehicle` (
  `VehicleID` int(11) NOT NULL,
  `Name` varchar(100) DEFAULT NULL,
  `Identifier` varchar(50) DEFAULT NULL,
  `Status` varchar(50) DEFAULT NULL,
  `Location` varchar(100) DEFAULT NULL,
  `Contact` varchar(20) DEFAULT NULL,
  `AssignedSince` date DEFAULT NULL,
  `DriverID` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `vehicle`
--

INSERT INTO `vehicle` (`VehicleID`, `Name`, `Identifier`, `Status`, `Location`, `Contact`, `AssignedSince`, `DriverID`) VALUES
(1, 'Toyota Hiace', 'RAB 445C', 'Active', 'Kigali', '0788112233', '2024-01-01', 1),
(2, 'Coaster Bus', 'RAC 789D', 'In Garage', 'Huye', '0788223344', '2024-03-15', 2),
(3, 'Suzuki Van', 'RAF 550E', 'Active', 'Kayonza', '0788334455', '2023-12-01', 3);

-- --------------------------------------------------------

--
-- Table structure for table `vehicle_trip`
--

CREATE TABLE `vehicle_trip` (
  `id` int(11) NOT NULL,
  `VehicleID` int(11) DEFAULT NULL,
  `TripID` int(11) DEFAULT NULL,
  `AssignedAt` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `vehicle_trip`
--

INSERT INTO `vehicle_trip` (`id`, `VehicleID`, `TripID`, `AssignedAt`) VALUES
(1, 1, 1, '2025-11-21 17:09:38'),
(2, 1, 2, '2025-11-21 17:09:38'),
(3, 2, 3, '2025-11-21 17:09:38');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `driver`
--
ALTER TABLE `driver`
  ADD PRIMARY KEY (`DriverID`);

--
-- Indexes for table `maintenance`
--
ALTER TABLE `maintenance`
  ADD PRIMARY KEY (`MaintenanceID`),
  ADD KEY `VehicleID` (`VehicleID`);

--
-- Indexes for table `route`
--
ALTER TABLE `route`
  ADD PRIMARY KEY (`RouteID`);

--
-- Indexes for table `route_ticket`
--
ALTER TABLE `route_ticket`
  ADD PRIMARY KEY (`id`),
  ADD KEY `RouteID` (`RouteID`),
  ADD KEY `TicketID` (`TicketID`);

--
-- Indexes for table `ticket`
--
ALTER TABLE `ticket`
  ADD PRIMARY KEY (`TicketID`),
  ADD KEY `RouteID` (`RouteID`);

--
-- Indexes for table `trip`
--
ALTER TABLE `trip`
  ADD PRIMARY KEY (`TripID`),
  ADD KEY `RouteID` (`RouteID`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- Indexes for table `vehicle`
--
ALTER TABLE `vehicle`
  ADD PRIMARY KEY (`VehicleID`),
  ADD KEY `vehicle_ibfk_1` (`DriverID`);

--
-- Indexes for table `vehicle_trip`
--
ALTER TABLE `vehicle_trip`
  ADD PRIMARY KEY (`id`),
  ADD KEY `VehicleID` (`VehicleID`),
  ADD KEY `TripID` (`TripID`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `driver`
--
ALTER TABLE `driver`
  MODIFY `DriverID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `maintenance`
--
ALTER TABLE `maintenance`
  MODIFY `MaintenanceID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `route`
--
ALTER TABLE `route`
  MODIFY `RouteID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `route_ticket`
--
ALTER TABLE `route_ticket`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `ticket`
--
ALTER TABLE `ticket`
  MODIFY `TicketID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `trip`
--
ALTER TABLE `trip`
  MODIFY `TripID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `vehicle`
--
ALTER TABLE `vehicle`
  MODIFY `VehicleID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `vehicle_trip`
--
ALTER TABLE `vehicle_trip`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `maintenance`
--
ALTER TABLE `maintenance`
  ADD CONSTRAINT `maintenance_ibfk_1` FOREIGN KEY (`VehicleID`) REFERENCES `vehicle` (`VehicleID`);

--
-- Constraints for table `route_ticket`
--
ALTER TABLE `route_ticket`
  ADD CONSTRAINT `route_ticket_ibfk_1` FOREIGN KEY (`RouteID`) REFERENCES `route` (`RouteID`),
  ADD CONSTRAINT `route_ticket_ibfk_2` FOREIGN KEY (`TicketID`) REFERENCES `ticket` (`TicketID`);

--
-- Constraints for table `ticket`
--
ALTER TABLE `ticket`
  ADD CONSTRAINT `ticket_ibfk_1` FOREIGN KEY (`RouteID`) REFERENCES `route` (`RouteID`);

--
-- Constraints for table `trip`
--
ALTER TABLE `trip`
  ADD CONSTRAINT `trip_ibfk_1` FOREIGN KEY (`RouteID`) REFERENCES `route` (`RouteID`);

--
-- Constraints for table `vehicle`
--
ALTER TABLE `vehicle`
  ADD CONSTRAINT `vehicle_ibfk_1` FOREIGN KEY (`DriverID`) REFERENCES `driver` (`DriverID`) ON DELETE SET NULL;

--
-- Constraints for table `vehicle_trip`
--
ALTER TABLE `vehicle_trip`
  ADD CONSTRAINT `vehicle_trip_ibfk_1` FOREIGN KEY (`VehicleID`) REFERENCES `vehicle` (`VehicleID`),
  ADD CONSTRAINT `vehicle_trip_ibfk_2` FOREIGN KEY (`TripID`) REFERENCES `trip` (`TripID`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
