package models;

public class Doctor {

    private String id;
    private String name;
    private String specialty;
    private String phone;
    private String email;
    private String schedule; // e.g., "Mon-Wed 9AM-5PM"

    public Doctor(String id, String name, String specialty,
                  String phone, String email, String schedule) {
        this.id = id;
        this.name = name;
        this.specialty = specialty;
        this.phone = phone;
        this.email = email;
        this.schedule = schedule;
    }

    // Getters
    public String getId()        { return id; }
    public String getName()      { return name; }
    public String getSpecialty() { return specialty; }
    public String getPhone()     { return phone; }
    public String getEmail()     { return email; }
    public String getSchedule()  { return schedule; }

    // Setters
    public void setName(String name)           { this.name = name; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public void setPhone(String phone)         { this.phone = phone; }
    public void setEmail(String email)         { this.email = email; }
    public void setSchedule(String schedule)   { this.schedule = schedule; }

    public String toFileString() {
        return id + "|" + name + "|" + specialty + "|" +
               phone + "|" + email + "|" + schedule;
    }

    public static Doctor fromFileString(String line) {
        String[] parts = line.split("\\|");
        return new Doctor(parts[0], parts[1], parts[2],
                          parts[3], parts[4], parts[5]);
    }

    @Override
    public String toString() {
        return "ID: " + id + " | Dr. " + name + " | " + specialty;
    }
}