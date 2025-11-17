package Lab8a.dao;

import Lab8a.contact.*;
import Lab8a.db.DB;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ContactDAO {

    public List<Contact> findAll() throws SQLException {
        String sql = "SELECT c.contact_id, c.contact_type, c.first_name, c.last_name, c.phone, c.email, " +
                "pc.birthday, pc.relation, bc.company_name, bc.job_title, bc.department, bc.website " +
                "FROM contact c " +
                "LEFT JOIN personal_contact pc ON pc.contact_id = c.contact_id " +
                "LEFT JOIN business_contact bc ON bc.contact_id = c.contact_id " +
                "ORDER BY c.last_name, c.first_name";
        List<Contact> list = new ArrayList<>();
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("contact_id");
                String type = rs.getString("contact_type");
                String first = rs.getString("first_name");
                String last  = rs.getString("last_name");
                String phone = rs.getString("phone");
                String email = rs.getString("email");

                if ("PERSONAL".equalsIgnoreCase(type)) {
                    Date b = rs.getDate("birthday");
                    LocalDate bday = (b != null) ? b.toLocalDate() : null;
                    String relation = rs.getString("relation");
                    list.add(new PersonalContact(id, first, last, phone, email, bday, relation));
                } else {
                    String company = rs.getString("company_name");
                    String title   = rs.getString("job_title");
                    String dept    = rs.getString("department");
                    String website = rs.getString("website");
                    list.add(new BusinessContact(id, first, last, phone, email, company, title, dept, website));
                }
            }
        }
        return list;
    }

    public List<Contact> findByEmployee(int legacyEmpId) throws SQLException {
        String sql =
            "SELECT c.contact_id, c.contact_type, c.first_name, c.last_name, c.phone, c.email, " +
            "       pc.birthday, pc.relation, bc.company_name, bc.job_title, bc.department, bc.website " +
            "FROM employee_contact ec " +
            "JOIN contact c ON c.contact_id = ec.contact_id " +
            "LEFT JOIN personal_contact pc ON pc.contact_id = c.contact_id " +
            "LEFT JOIN business_contact bc ON bc.contact_id = c.contact_id " +
            "WHERE ec.legacy_emp_id = ? " +
            "ORDER BY c.last_name, c.first_name";
        List<Contact> list = new ArrayList<>();
        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, legacyEmpId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("contact_id");
                    String type = rs.getString("contact_type");
                    String first = rs.getString("first_name");
                    String last  = rs.getString("last_name");
                    String phone = rs.getString("phone");
                    String email = rs.getString("email");
                    if ("PERSONAL".equalsIgnoreCase(type)) {
                        Date b = rs.getDate("birthday");
                        LocalDate bday = (b != null) ? b.toLocalDate() : null;
                        String relation = rs.getString("relation");
                        list.add(new PersonalContact(id, first, last, phone, email, bday, relation));
                    } else {
                        String company = rs.getString("company_name");
                        String title   = rs.getString("job_title");
                        String dept    = rs.getString("department");
                        String web     = rs.getString("website");
                        list.add(new BusinessContact(id, first, last, phone, email, company, title, dept, web));
                    }
                }
            }
        }
        return list;
    }

    public void linkContactToEmployee(int contactId, int legacyEmpId, String label) throws SQLException {
        String sql = "INSERT INTO employee_contact (legacy_emp_id, contact_id, relation_label) " +
                     "VALUES (?,?,?) ON DUPLICATE KEY UPDATE relation_label = VALUES(relation_label)";
        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, legacyEmpId);
            ps.setInt(2, contactId);
            ps.setString(3, label);
            ps.executeUpdate();
        }
    }

    public int insertPersonal(String first, String last, String phone, String email, LocalDate birthday, String relation) throws SQLException {
        String sqlC = "INSERT INTO contact (contact_type, first_name, last_name, phone, email) VALUES ('PERSONAL', ?, ?, ?, ?)";
        String sqlP = "INSERT INTO personal_contact (contact_id, birthday, relation) VALUES (?, ?, ?)";
        try (Connection con = DB.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps1 = con.prepareStatement(sqlC, Statement.RETURN_GENERATED_KEYS)) {
                ps1.setString(1, first);
                ps1.setString(2, last);
                ps1.setString(3, phone);
                ps1.setString(4, email);
                ps1.executeUpdate();
                int id;
                try (ResultSet keys = ps1.getGeneratedKeys()) { keys.next(); id = keys.getInt(1); }
                try (PreparedStatement ps2 = con.prepareStatement(sqlP)) {
                    ps2.setInt(1, id);
                    if (birthday != null) ps2.setDate(2, Date.valueOf(birthday)); else ps2.setNull(2, Types.DATE);
                    ps2.setString(3, relation);
                    ps2.executeUpdate();
                }
                con.commit();
                return id;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public int insertBusiness(String first, String last, String phone, String email,
                              String company, String title, String department, String website) throws SQLException {
        String sqlC = "INSERT INTO contact (contact_type, first_name, last_name, phone, email) VALUES ('BUSINESS', ?, ?, ?, ?)";
        String sqlB = "INSERT INTO business_contact (contact_id, company_name, job_title, department, website) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DB.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps1 = con.prepareStatement(sqlC, Statement.RETURN_GENERATED_KEYS)) {
                ps1.setString(1, first);
                ps1.setString(2, last);
                ps1.setString(3, phone);
                ps1.setString(4, email);
                ps1.executeUpdate();
                int id;
                try (ResultSet keys = ps1.getGeneratedKeys()) { keys.next(); id = keys.getInt(1); }
                try (PreparedStatement ps2 = con.prepareStatement(sqlB)) {
                    ps2.setInt(1, id);
                    ps2.setString(2, company);
                    ps2.setString(3, title);
                    ps2.setString(4, department);
                    ps2.setString(5, website);
                    ps2.executeUpdate();
                }
                con.commit();
                return id;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }
}
