/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Lab8a.contact;

/**
 *
 * @author Admin
 */
public class BusinessContact extends Contact {
    private String companyName;
    private String jobTitle;
    private String department;
    private String website;

    public BusinessContact(int id, String firstName, String lastName, String phone, String email,
                           String companyName, String jobTitle, String department, String website) {
        super(id, firstName, lastName, phone, email);
        this.companyName = companyName;
        this.jobTitle = jobTitle;
        this.department = department;
        this.website = website;
    }

    public String getCompanyName() { return companyName; }
    public String getJobTitle() { return jobTitle; }
    public String getDepartment() { return department; }
    public String getWebsite() { return website; }

    @Override
    public String display() {
        String c = companyName != null ? companyName : "";
        String j = jobTitle != null ? jobTitle : "";
        String d = department != null ? department : "";
        String w = website != null ? website : "";
        return String.format("BUSINESS: %s %s | %s | %s | %s, %s (%s) %s",
                firstName, lastName, phone, email, j, c, d, w);
    }
}
