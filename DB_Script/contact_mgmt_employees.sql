
-- =====================================================
-- (1) CONTACT_MGMT: Employees & Addresses (with data)
-- =====================================================
CREATE DATABASE IF NOT EXISTS contact_mgmt
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;
USE contact_mgmt;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS employee;
DROP TABLE IF EXISTS address;
SET FOREIGN_KEY_CHECKS = 1;

-- Address table (normalized)
CREATE TABLE address (
  id INT AUTO_INCREMENT PRIMARY KEY,
  street VARCHAR(120) NOT NULL,
  city VARCHAR(100) NOT NULL,
  province VARCHAR(20) NOT NULL,
  postal_code VARCHAR(20) NOT NULL,
  UNIQUE KEY uq_address (street, city, province, postal_code)
) ENGINE=InnoDB;

-- Employee table (supports SALARY & HOURLY employees)
CREATE TABLE employee (
  id INT AUTO_INCREMENT PRIMARY KEY,
  legacy_emp_id INT UNIQUE NOT NULL,                 -- 101..105 from code
  type ENUM('SALARY','HOURLY') NOT NULL,
  job_title VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  first_name VARCHAR(100) NOT NULL,
  middle_init CHAR(1),
  phone VARCHAR(30),
  salary DECIMAL(10,2),                              -- used when type='SALARY'
  hourly_rate DECIMAL(6,2),                          -- used when type='HOURLY'
  hours_per_week DECIMAL(5,2),                       -- used when type='HOURLY'
  address_id INT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_emp_address FOREIGN KEY (address_id) REFERENCES address(id)
) ENGINE=InnoDB;

-- Seed addresses from hardcoded data
INSERT INTO address (street, city, province, postal_code) VALUES
('123 Some St.','Moose Jaw','SK','S6H-4R4'),
('321 Other St.','Moose Jaw','SK','S6H-1V1'),
('555 Spooky St.','Regina','SK','T6K-4R4'),
('123 East St.','Kingston','ON','K7M-4G6'),
('678 West St','Calgary','AB','Q3W-1S2');

-- Resolve address IDs
SET @a0 := (SELECT id FROM address WHERE street='123 Some St.' AND city='Moose Jaw' AND province='SK' AND postal_code='S6H-4R4' LIMIT 1);
SET @a1 := (SELECT id FROM address WHERE street='321 Other St.' AND city='Moose Jaw' AND province='SK' AND postal_code='S6H-1V1' LIMIT 1);
SET @a2 := (SELECT id FROM address WHERE street='555 Spooky St.' AND city='Regina' AND province='SK' AND postal_code='T6K-4R4' LIMIT 1);
SET @a3 := (SELECT id FROM address WHERE street='123 East St.' AND city='Kingston' AND province='ON' AND postal_code='K7M-4G6' LIMIT 1);
SET @a4 := (SELECT id FROM address WHERE street='678 West St' AND city='Calgary' AND province='AB' AND postal_code='Q3W-1S2' LIMIT 1);

-- Seed employees from hardcoded data
INSERT INTO employee (legacy_emp_id, type, job_title, last_name, first_name, middle_init, phone, salary, hourly_rate, hours_per_week, address_id)
VALUES 
(101, 'SALARY', 'Assistant Manager', 'Osborne', 'Gavin', 'T', '306.691.1212', 4000, NULL, NULL, @a0),
(102, 'HOURLY', 'Cook', 'Goodwin', 'Jane', 'S', '306.691.5567', NULL, 12.50, 30, @a1),
(103, 'HOURLY', 'Bar Tender', 'Jayesh', 'Sukhdeep', 'S', '306.694.2122', NULL, 10.00, 41, @a2),
(104, 'SALARY', 'Manager', 'Rina', 'Meera', 'K', '306.691.1213', 5000, NULL, NULL, @a3),
(105, 'HOURLY', 'Bouncer', 'Abhilash', 'Chandrakanta', 'C', '306.694.2139', NULL, 10.00, 40, @a4);

-- Helpful view (flatten employee + address)
CREATE OR REPLACE VIEW v_employees AS
SELECT e.id, e.legacy_emp_id, e.type, e.job_title,
       e.last_name, e.first_name, e.middle_init, e.phone,
       e.salary, e.hourly_rate, e.hours_per_week,
       a.street, a.city, a.province, a.postal_code, e.created_at
FROM employee e
JOIN address a ON a.id = e.address_id;

-- Smoke tests
-- SELECT * FROM v_employees ORDER BY legacy_emp_id;
