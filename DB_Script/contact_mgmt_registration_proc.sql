USE contact_mgmt;

DELIMITER $$

DROP PROCEDURE IF EXISTS register_employee $$
CREATE PROCEDURE register_employee(
  IN p_legacy_emp_id INT,
  IN p_type VARCHAR(10),              -- 'SALARY' or 'HOURLY'
  IN p_job_title VARCHAR(100),
  IN p_last_name VARCHAR(100),
  IN p_first_name VARCHAR(100),
  IN p_middle_init CHAR(1),
  IN p_phone VARCHAR(30),
  IN p_salary DECIMAL(10,2),
  IN p_hourly_rate DECIMAL(6,2),
  IN p_hours_per_week DECIMAL(5,2),
  IN p_street VARCHAR(120),
  IN p_city VARCHAR(100),
  IN p_province VARCHAR(20),
  IN p_postal_code VARCHAR(20)
)
BEGIN
  DECLARE v_addr_id INT;

  -- ensure address exists (unique key on street,city,province,postal_code)
  INSERT INTO address (street, city, province, postal_code)
  VALUES (p_street, p_city, p_province, p_postal_code)
  ON DUPLICATE KEY UPDATE id = LAST_INSERT_ID(id);

  SET v_addr_id = LAST_INSERT_ID();

  INSERT INTO employee (
      legacy_emp_id, `type`, job_title, last_name, first_name, middle_init, phone,
      salary, hourly_rate, hours_per_week, address_id
  )
  VALUES (
      p_legacy_emp_id, p_type, p_job_title, p_last_name, p_first_name, p_middle_init, p_phone,
      p_salary, p_hourly_rate, p_hours_per_week, v_addr_id
  );
END $$
DELIMITER ;
