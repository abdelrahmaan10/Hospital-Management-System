package models;

/**
 * Prescription — medicine prescribed by a doctor to a patient.
 * Format: id|patientId|doctorId|date|medicine|dosage|duration|instructions
 */
public class Prescription {

    private String id;
    private String patientId;
    private String doctorId;
    private String date;
    private String medicine;
    private String dosage;
    private String duration;
    private String instructions;

    public Prescription(String id, String patientId, String doctorId,
                        String date, String medicine, String dosage,
                        String duration, String instructions) {
        this.id           = id;
        this.patientId    = patientId;
        this.doctorId     = doctorId;
        this.date         = date;
        this.medicine     = medicine;
        this.dosage       = dosage;
        this.duration     = duration;
        this.instructions = instructions;
    }

    public String getId()           { return id; }
    public String getPatientId()    { return patientId; }
    public String getDoctorId()     { return doctorId; }
    public String getDate()         { return date; }
    public String getMedicine()     { return medicine; }
    public String getDosage()       { return dosage; }
    public String getDuration()     { return duration; }
    public String getInstructions() { return instructions; }

    public String toFileString() {
        return id + "|" + patientId + "|" + doctorId + "|" + date + "|"
             + medicine + "|" + dosage + "|" + duration + "|" + instructions;
    }

    public static Prescription fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        return new Prescription(p[0], p[1], p[2], p[3], p[4], p[5], p[6],
                                p.length > 7 ? p[7] : "");
    }
}
