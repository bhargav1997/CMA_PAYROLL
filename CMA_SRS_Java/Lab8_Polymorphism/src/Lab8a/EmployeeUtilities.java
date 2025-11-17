package Lab8a;

import Lab8a.dao.EmployeeDAO;
import java.sql.SQLException;
import java.util.List;

public class EmployeeUtilities {

    private Employee[] employees;
    private int current = 0;

    public EmployeeUtilities() { }

    public void getData() {
        // Load from DB instead of hardcoded arrays
        try {
            List<Employee> list = new EmployeeDAO().findAll();
            if (list == null || list.isEmpty()) {
                // Fallback: keep existing behavior (if needed) or leave empty
                employees = new Employee[0];
            } else {
                employees = list.toArray(new Employee[0]);
            }
            current = 0;
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to load employees from DB: " + ex.getMessage(), ex);
        }
    }

    public Employee getNext() {
        if (employees == null || employees.length == 0) return null;
        current++;
        if (current >= employees.length) current = 0;
        return employees[current];
    }

    public Employee getPrevious() {
        if (employees == null || employees.length == 0) return null;
        current--;
        if (current < 0) current = employees.length - 1;
        return employees[current];
    }

    public Employee getCurrent() {
        if (employees == null || employees.length == 0) return null;
        return employees[current];
    }

    public Employee getEmployeeById(int id) {
        try {
            Employee e = new EmployeeDAO().findById(id);
            if (e != null) {
                // update current pointer to this employee if exists in array
                if (employees != null) {
                    for (int i=0; i<employees.length; i++) {
                        if (employees[i].getEmployeeNo() == id) {
                            current = i;
                            break;
                        }
                    }
                }
            }
            return e;
        } catch (SQLException ex) {
            throw new RuntimeException("DB error in getEmployeeById: " + ex.getMessage(), ex);
        }
    }

    public void updateEmployee(Employee e) {
        try {
            new EmployeeDAO().upsert(e);
            // also refresh in-memory list so UI navigation reflects change
            getData();
            // Set current pointer to this employee
            if (employees != null) {
                for (int i=0; i<employees.length; i++) {
                    if (employees[i].getEmployeeNo() == e.getEmployeeNo()) {
                        current = i; break;
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("DB error in updateEmployee: " + ex.getMessage(), ex);
        }
    }
}
