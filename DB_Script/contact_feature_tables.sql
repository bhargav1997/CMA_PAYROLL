USE contact_mgmt;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS personal_contact;
DROP TABLE IF EXISTS business_contact;
DROP TABLE IF EXISTS contact;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE contact (
  contact_id INT AUTO_INCREMENT PRIMARY KEY,
  contact_type ENUM('PERSONAL','BUSINESS') NOT NULL,
  first_name VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  phone VARCHAR(30),
  email VARCHAR(150),
  address_id INT NULL,
  notes TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uq_contact_email (email)
) ENGINE=InnoDB;

CREATE TABLE personal_contact (
  contact_id INT PRIMARY KEY,
  birthday DATE NULL,
  relation VARCHAR(100) NULL,
  CONSTRAINT fk_pc_contact FOREIGN KEY (contact_id) REFERENCES contact(contact_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE business_contact (
  contact_id INT PRIMARY KEY,
  company_name VARCHAR(150),
  job_title VARCHAR(150),
  department VARCHAR(150),
  website VARCHAR(200),
  CONSTRAINT fk_bc_contact FOREIGN KEY (contact_id) REFERENCES contact(contact_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE OR REPLACE VIEW v_contacts AS
SELECT c.contact_id, c.contact_type, c.first_name, c.last_name, c.phone, c.email,
       pc.birthday, pc.relation,
       bc.company_name, bc.job_title, bc.department, bc.website,
       c.created_at, c.updated_at
FROM contact c
LEFT JOIN personal_contact pc ON pc.contact_id = c.contact_id
LEFT JOIN business_contact bc ON bc.contact_id = c.contact_id;
