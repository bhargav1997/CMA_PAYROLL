package Lab8a.dao;

import Lab8a.*;
import Lab8a.db.DB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public List<Employee> findAll() throws SQLException {
        String sql = "SELECT e.legacy_emp_id, e.type, e.job_title, e.last_name, e.first_name, e.middle_init, e.phone, " +
                     "e.salary, e.hourly_rate, e.hours_per_week, a.street, a.city, a.province, a.postal_code " +
                     "FROM employee e JOIN address a ON a.id = e.address_id ORDER BY e.legacy_emp_id";
        List<Employee> list = new ArrayList<>();
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String type = rs.getString("type");
                int empNo = rs.getInt("legacy_emp_id");
                String job = rs.getString("job_title");
                String last = rs.getString("last_name");
                String first = rs.getString("first_name");
                char mid = rs.getString("middle_init") != null && !rs.getString("middle_init").isEmpty()
                         ? rs.getString("middle_init").charAt(0) : ' ';
                String phone = rs.getString("phone");
                Address addr = new Address(
                        rs.getString("street"),
                        rs.getString("city"),
                        rs.getString("province"),
                        rs.getString("postal_code")
                );
                if ("SALARY".equalsIgnoreCase(type)) {
                    float salary = rs.getBigDecimal("salary") != null ? rs.getBigDecimal("salary").floatValue() : 0f;
                    list.add(new SalaryEmployee(salary, empNo, job, last, first, mid, phone, addr));
                } else {
                    float rate = rs.getBigDecimal("hourly_rate") != null ? rs.getBigDecimal("hourly_rate").floatValue() : 0f;
                    float hours = rs.getBigDecimal("hours_per_week") != null ? rs.getBigDecimal("hours_per_week").floatValue() : 0f;
                    list.add(new HourlyEmployee(rate, hours, empNo, job, last, first, mid, phone, addr));
                }
            }
        }
        return list;
    }

    public Employee findById(int legacyEmpId) throws SQLException {
        String sql = "SELECT e.legacy_emp_id, e.type, e.job_title, e.last_name, e.first_name, e.middle_init, e.phone, " +
                     "e.salary, e.hourly_rate, e.hours_per_week, a.street, a.city, a.province, a.postal_code " +
                     "FROM employee e JOIN address a ON a.id = e.address_id WHERE e.legacy_emp_id=?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, legacyEmpId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String type = rs.getString("type");
                    int empNo = rs.getInt("legacy_emp_id");
                    String job = rs.getString("job_title");
                    String last = rs.getString("last_name");
                    String first = rs.getString("first_name");
                    char mid = rs.getString("middle_init") != null && !rs.getString("middle_init").isEmpty()
                             ? rs.getString("middle_init").charAt(0) : ' ';
                    String phone = rs.getString("phone");
                    Address addr = new Address(
                            rs.getString("street"),
                            rs.getString("city"),
                            rs.getString("province"),
                            rs.getString("postal_code")
                    );
                    if ("SALARY".equalsIgnoreCase(type)) {
                        float salary = rs.getBigDecimal("salary") != null ? rs.getBigDecimal("salary").floatValue() : 0f;
                        return new SalaryEmployee(salary, empNo, job, last, first, mid, phone, addr);
                    } else {
                        float rate = rs.getBigDecimal("hourly_rate") != null ? rs.getBigDecimal("hourly_rate").floatValue() : 0f;
                        float hours = rs.getBigDecimal("hours_per_week") != null ? rs.getBigDecimal("hours_per_week").floatValue() : 0f;
                        return new HourlyEmployee(rate, hours, empNo, job, last, first, mid, phone, addr);
                    }
                }
            }
        }
        return null;
    }

    private int ensureAddress(Connection con, Address a) throws SQLException {
        String sql = "INSERT INTO address (street, city, province, postal_code) VALUES (?,?,?,?) " +
                     "ON DUPLICATE KEY UPDATE id=LAST_INSERT_ID(id)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getStreet());
            ps.setString(2, a.getCity());
            ps.setString(3, a.getProvince());
            ps.setString(4, a.getPostalCode());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        // fallback
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT id FROM address WHERE street=? AND city=? AND province=? AND postal_code=?")) {
            ps.setString(1, a.getStreet());
            ps.setString(2, a.getCity());
            ps.setString(3, a.getProvince());
            ps.setString(4, a.getPostalCode());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("Unable to resolve address id");
    }

    public int upsert(Employee e) throws SQLException {
        try (Connection con = DB.getConnection()) {
            int addrId = ensureAddress(con, e.getAddress());
            // Check if exists
            boolean exists;
            try (PreparedStatement chk = con.prepareStatement("SELECT 1 FROM employee WHERE legacy_emp_id=?")) {
                chk.setInt(1, e.getEmployeeNo());
                try (ResultSet rs = chk.executeQuery()) {
                    exists = rs.next();
                }
            }
            if (exists) {
                String sql = "UPDATE employee SET `type`=?, job_title=?, last_name=?, first_name=?, middle_init=?, phone=?, " +
                             "salary=?, hourly_rate=?, hours_per_week=?, address_id=? WHERE legacy_emp_id=?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    if (e instanceof SalaryEmployee) {
                        ps.setString(1, "SALARY");
                        ps.setBigDecimal(7, new java.math.BigDecimal(((SalaryEmployee)e).getEarnings()));
                        ps.setNull(8, java.sql.Types.DECIMAL);
                        ps.setNull(9, java.sql.Types.DECIMAL);
                    } else {
                        HourlyEmployee h = (HourlyEmployee)e;
                        ps.setString(1, "HOURLY");
                        ps.setNull(7, java.sql.Types.DECIMAL);
                        ps.setBigDecimal(8, new java.math.BigDecimal(h.getHourlyRate()));
                        ps.setBigDecimal(9, new java.math.BigDecimal(h.getHoursWorked()));
                    }
                    ps.setString(2, e.getJobDescription());
                    ps.setString(3, e.getLastName());
                    ps.setString(4, e.getFirstName());
                    ps.setString(5, String.valueOf(e.getMiddleInit()));
                    ps.setString(6, e.getPhoneNumber());
                    ps.setInt(10, addrId);
                    ps.setInt(11, e.getEmployeeNo());
                    return ps.executeUpdate();
                }
            } else {
                String sql = "INSERT INTO employee (legacy_emp_id, `type`, job_title, last_name, first_name, middle_init, phone, " +
                             "salary, hourly_rate, hours_per_week, address_id) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, e.getEmployeeNo());
                    if (e instanceof SalaryEmployee) {
                        ps.setString(2, "SALARY");
                        ps.setString(3, e.getJobDescription());
                        ps.setString(4, e.getLastName());
                        ps.setString(5, e.getFirstName());
                        ps.setString(6, String.valueOf(e.getMiddleInit()));
                        ps.setString(7, e.getPhoneNumber());
                        ps.setBigDecimal(8, new java.math.BigDecimal(((SalaryEmployee)e).getEarnings()));
                        ps.setNull(9, java.sql.Types.DECIMAL);
                        ps.setNull(10, java.sql.Types.DECIMAL);
                        ps.setInt(11, addrId);
                    } else {
                        HourlyEmployee h = (HourlyEmployee)e;
                        ps.setString(2, "HOURLY");
                        ps.setString(3, e.getJobDescription());
                        ps.setString(4, e.getLastName());
                        ps.setString(5, e.getFirstName());
                        ps.setString(6, String.valueOf(e.getMiddleInit()));
                        ps.setString(7, e.getPhoneNumber());
                        ps.setNull(8, java.sql.Types.DECIMAL);
                        ps.setBigDecimal(9, new java.math.BigDecimal(h.getHourlyRate()));
                        ps.setBigDecimal(10, new java.math.BigDecimal(h.getHoursWorked()));
                        ps.setInt(11, addrId);
                    }
                    return ps.executeUpdate();
                }
            }
        }
    }
}
