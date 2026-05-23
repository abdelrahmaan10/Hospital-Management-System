package models;

public class Appointment {

    private String id;
    private String patientId;
    private String doctorId;
    private String date;       // format: YYYY-MM-DD
    private String time;       // format: HH:MM
    private String status;     // Scheduled / Completed / Cancelled
    private String notes;

    public Appointment(String id, String patientId, String doctorId,
                       String date, String time,
                       String status, String notes) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.time = time;
        this.status = status;
        this.notes = notes;
    }

    public String getId()         { return id; }
    public String getPatientId()  { return patientId; }
    public String getDoctorId()   { return doctorId; }
    public String getDate()       { return date; }
    public String getTime()       { return time; }
    public String getStatus()     { return status; }
    public String getNotes()      { return notes; }

    public void setStatus(String status) { this.status = status; }
    public void setNotes(String notes)   { this.notes = notes; }

    public String toFileString() {
        return id + "|" + patientId + "|" + doctorId + "|" +
               date + "|" + time + "|" + status + "|" + notes;
    }

    public static Appointment fromFileString(String line) {
        String[] parts = line.split("\\|");
        return new Appointment(parts[0], parts[1], parts[2],
                               parts[3], parts[4], parts[5], parts[6]);
    }
}