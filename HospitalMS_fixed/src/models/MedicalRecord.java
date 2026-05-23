package models;

public class MedicalRecord {

    private String id;
    private String patientId;
    private String doctorId;
    private String date;
    private String diagnosis;
    private String treatment;
    private String prescription;

    public MedicalRecord(String id, String patientId, String doctorId,
                         String date, String diagnosis,
                         String treatment, String prescription) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.diagnosis = diagnosis;
        this.treatment = treatment;
        this.prescription = prescription;
    }

    public String getId()           { return id; }
    public String getPatientId()    { return patientId; }
    public String getDoctorId()     { return doctorId; }
    public String getDate()         { return date; }
    public String getDiagnosis()    { return diagnosis; }
    public String getTreatment()    { return treatment; }
    public String getPrescription() { return prescription; }

    public String toFileString() {
        return id + "|" + patientId + "|" + doctorId + "|" + date +
               "|" + diagnosis + "|" + treatment + "|" + prescription;
    }

    public static MedicalRecord fromFileString(String line) {
        String[] parts = line.split("\\|");
        return new MedicalRecord(parts[0], parts[1], parts[2],
                                 parts[3], parts[4], parts[5], parts[6]);
    }
}