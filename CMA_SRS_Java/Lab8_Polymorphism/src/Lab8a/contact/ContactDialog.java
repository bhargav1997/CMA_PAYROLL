package Lab8a.contact;

import Lab8a.dao.ContactDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.sql.SQLException;
import java.util.List;

public class ContactDialog extends JDialog {
    private JTable table;
    private DefaultTableModel model;

    // Top action panel reference (so we can add buttons when employee context exists)
    private JPanel top;

    // Optional employee context
    private Integer employeeId = null;
    private String employeeNameForUI = null;

    // Personal form fields
    private final JTextField pFirst    = new JTextField(12);
    private final JTextField pLast     = new JTextField(12);
    private final JTextField pPhone    = new JTextField(12);
    private final JTextField pEmail    = new JTextField(16);
    private final JTextField pBirthday = new JTextField(10); // yyyy-mm-dd
    private final JTextField pRelation = new JTextField(12);

    // Business form fields
    private final JTextField bFirst    = new JTextField(12);
    private final JTextField bLast     = new JTextField(12);
    private final JTextField bPhone    = new JTextField(12);
    private final JTextField bEmail    = new JTextField(16);
    private final JTextField bCompany  = new JTextField(14);
    private final JTextField bTitle    = new JTextField(12);
    private final JTextField bDept     = new JTextField(12);
    private final JTextField bWebsite  = new JTextField(16);

    /** Constructor without employee context (shows all contacts).
     * @param owner */
    public ContactDialog(Frame owner) {
        super(owner, "PROJ600 – Contact Category", true);
        setSize(900, 560);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8,8));

        // Table (first column = hidden ID for linking)
        model = new DefaultTableModel(
                new Object[]{"ID","Type","First","Last","Phone","Email","Details"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);
        // hide ID column visually
        table.removeColumn(table.getColumnModel().getColumn(0));

        // Top bar
        top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> loadTable());
        top.add(new JLabel("Contacts"));
        top.add(refresh);
        add(top, BorderLayout.NORTH);

        // Bottom tabs (add forms)
        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Add Personal", buildPersonalPanel());
        tabs.add("Add Business", buildBusinessPanel());
        add(tabs, BorderLayout.SOUTH);

        loadTable();
    }

    /** Constructor with employee context (filters & auto-links to this employee).
     * @param owner
     * @param employeeId
     * @param employeeName */
    public ContactDialog(Frame owner, Integer employeeId, String employeeName) {
        this(owner);
        this.employeeId = employeeId;
        this.employeeNameForUI = employeeName;
        if (employeeNameForUI != null) {
            setTitle("PROJ600 – Contacts for " + employeeNameForUI + " (Emp#" + employeeId + ")");
        }
        // Add “Link Selected” only when an employee is provided
        JButton linkBtn = new JButton("Link Selected to Employee");
        linkBtn.addActionListener(e -> linkSelected());
        top.add(linkBtn);
        top.revalidate();
        top.repaint();

        loadTable(); // reload filtered by employee
    }

    // ---------- UI builders ----------

    private JPanel buildPersonalPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4,4,4,4);
        g.gridx=0; g.gridy=0; p.add(new JLabel("First:"), g);
        g.gridx=1; p.add(pFirst, g);
        g.gridx=2; p.add(new JLabel("Last:"), g);
        g.gridx=3; p.add(pLast, g);

        g.gridx=0; g.gridy=1; p.add(new JLabel("Phone:"), g);
        g.gridx=1; p.add(pPhone, g);
        g.gridx=2; p.add(new JLabel("Email:"), g);
        g.gridx=3; p.add(pEmail, g);

        g.gridx=0; g.gridy=2; p.add(new JLabel("Birthday (yyyy-mm-dd):"), g);
        g.gridx=1; p.add(pBirthday, g);
        g.gridx=2; p.add(new JLabel("Relation:"), g);
        g.gridx=3; p.add(pRelation, g);

        JButton add = new JButton("Add Personal Contact");
        add.addActionListener(e -> addPersonal());
        g.gridx=0; g.gridy=3; g.gridwidth=4; p.add(add, g);
        return p;
    }

    private JPanel buildBusinessPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4,4,4,4);
        g.gridx=0; g.gridy=0; p.add(new JLabel("First:"), g);
        g.gridx=1; p.add(bFirst, g);
        g.gridx=2; p.add(new JLabel("Last:"), g);
        g.gridx=3; p.add(bLast, g);

        g.gridx=0; g.gridy=1; p.add(new JLabel("Phone:"), g);
        g.gridx=1; p.add(bPhone, g);
        g.gridx=2; p.add(new JLabel("Email:"), g);
        g.gridx=3; p.add(bEmail, g);

        g.gridx=0; g.gridy=2; p.add(new JLabel("Company:"), g);
        g.gridx=1; p.add(bCompany, g);
        g.gridx=2; p.add(new JLabel("Title:"), g);
        g.gridx=3; p.add(bTitle, g);

        g.gridx=0; g.gridy=3; p.add(new JLabel("Department:"), g);
        g.gridx=1; p.add(bDept, g);
        g.gridx=2; p.add(new JLabel("Website:"), g);
        g.gridx=3; p.add(bWebsite, g);

        JButton add = new JButton("Add Business Contact");
        add.addActionListener(e -> addBusiness());
        g.gridx=0; g.gridy=4; g.gridwidth=4; p.add(add, g);
        return p;
    }

    // ---------- Actions ----------

    private void loadTable() {
        model.setRowCount(0);
        try {
            ContactDAO dao = new ContactDAO();
            List<Contact> list = (employeeId == null) ? dao.findAll() : dao.findByEmployee(employeeId);
            for (Contact c : list) {
                String type = (c instanceof PersonalContact) ? "PERSONAL" : "BUSINESS";
                model.addRow(new Object[]{
                        c.getId(), type, c.getFirstName(), c.getLastName(), c.getPhone(), c.getEmail(), c.display()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading contacts: " + ex.getMessage(),
                    "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addPersonal() {
        try {
            String f = pFirst.getText().trim();
            String l = pLast.getText().trim();
            String ph = pPhone.getText().trim();
            String em = pEmail.getText().trim();
            String bd = pBirthday.getText().trim();
            String rel = pRelation.getText().trim();

            LocalDate bday = null;
            if (!bd.isEmpty()) bday = LocalDate.parse(bd);

            int id = new ContactDAO().insertPersonal(f, l, ph, em, bday, rel);

            // Auto-link if dialog has employee context
            if (employeeId != null) new ContactDAO().linkContactToEmployee(id, employeeId, "Linked via UI");

            JOptionPane.showMessageDialog(this, "Added Personal contact id=" + id);
            loadTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Add failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addBusiness() {
        try {
            String f = bFirst.getText().trim();
            String l = bLast.getText().trim();
            String ph = bPhone.getText().trim();
            String em = bEmail.getText().trim();
            String co = bCompany.getText().trim();
            String ti = bTitle.getText().trim();
            String dp = bDept.getText().trim();
            String ws = bWebsite.getText().trim();

            int id = new ContactDAO().insertBusiness(f, l, ph, em, co, ti, dp, ws);

            // Auto-link if dialog has employee context
            if (employeeId != null) new ContactDAO().linkContactToEmployee(id, employeeId, "Linked via UI");

            JOptionPane.showMessageDialog(this, "Added Business contact id=" + id);
            loadTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Add failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void linkSelected() {
        if (employeeId == null) return;
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a contact first.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int contactId = (Integer) model.getValueAt(modelRow, 0);
        try {
            new ContactDAO().linkContactToEmployee(contactId, employeeId, "Linked via UI");
            JOptionPane.showMessageDialog(this, "Linked!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Link failed: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
