/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Lab8a.contact;

import java.time.LocalDate;

public class PersonalContact extends Contact {
    private LocalDate birthday;
    private String relation;

    public PersonalContact(int id, String firstName, String lastName, String phone, String email,
                           LocalDate birthday, String relation) {
        super(id, firstName, lastName, phone, email);
        this.birthday = birthday;
        this.relation = relation;
    }

    public LocalDate getBirthday() { return birthday; }
    public String getRelation() { return relation; }

    @Override
    public String display() {
        String b = (birthday != null) ? birthday.toString() : "N/A";
        String r = (relation != null && !relation.isEmpty()) ? relation : "N/A";
        return String.format("PERSONAL: %s %s | %s | %s | Birthday=%s | Relation=%s",
                firstName, lastName, phone, email, b, r);
    }
}