package models;

/**
 * User — represents a login account in the system.
 * Roles: ADMIN, DOCTOR, PATIENT
 * Format: username|password|role|linkedId
 *   linkedId = doctorId if role=DOCTOR, patientId if role=PATIENT, "" if ADMIN
 */
public class User {

    public enum Role { ADMIN, DOCTOR, PATIENT }

    private String username;
    private String password;   // plain text for simplicity
    private Role   role;
    private String linkedId;   // D001 / P001 / ""

    public User(String username, String password, Role role, String linkedId) {
        this.username = username;
        this.password = password;
        this.role     = role;
        this.linkedId = linkedId;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public Role   getRole()     { return role; }
    public String getLinkedId() { return linkedId; }

    public boolean checkPassword(String pw) { return password.equals(pw); }

    public String toFileString() {
        return username + "|" + password + "|" + role.name() + "|" + linkedId;
    }

    public static User fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        return new User(p[0], p[1], Role.valueOf(p[2]), p.length > 3 ? p[3] : "");
    }
}
