USE contact_mgmt;

CREATE TABLE IF NOT EXISTS employee_contact (
  legacy_emp_id  INT NOT NULL,
  contact_id     INT NOT NULL,
  relation_label VARCHAR(50) NULL,
  PRIMARY KEY (legacy_emp_id, contact_id),
  CONSTRAINT fk_ec_emp     FOREIGN KEY (legacy_emp_id) REFERENCES employee(legacy_emp_id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_ec_contact FOREIGN KEY (contact_id)    REFERENCES contact(contact_id)     ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE OR REPLACE VIEW v_employee_contacts AS
SELECT e.legacy_emp_id,
       e.first_name AS emp_first_name,
       e.last_name  AS emp_last_name,
       c.contact_id,
       c.contact_type,
       c.first_name AS contact_first_name,
       c.last_name  AS contact_last_name,
       c.phone,
       c.email,
       pc.birthday,
       pc.relation,
       bc.company_name,
       bc.job_title,
       bc.department,
       bc.website,
       ec.relation_label
FROM employee_contact ec
JOIN employee e           ON e.legacy_emp_id = ec.legacy_emp_id
JOIN contact c            ON c.contact_id    = ec.contact_id
LEFT JOIN personal_contact  pc ON pc.contact_id = c.contact_id
LEFT JOIN business_contact  bc ON bc.contact_id = c.contact_id;

CREATE OR REPLACE VIEW v_contact_employees AS
SELECT c.contact_id, c.first_name AS contact_first_name, c.last_name AS contact_last_name,
       e.legacy_emp_id, e.first_name AS emp_first_name, e.last_name AS emp_last_name,
       ec.relation_label
FROM employee_contact ec
JOIN contact c  ON c.contact_id    = ec.contact_id
JOIN employee e ON e.legacy_emp_id = ec.legacy_emp_id;
