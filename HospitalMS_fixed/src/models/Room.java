package models;

public class Room {

    private String roomNumber;
    private String type;        // General / ICU / Private / Emergency
    private String status;      // Available / Occupied
    private String patientId;   // empty if not occupied
    private int    pricePerDay;

    public Room(String roomNumber, String type, String status,
                String patientId, int pricePerDay) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.status = status;
        this.patientId = patientId;
        this.pricePerDay = pricePerDay;
    }

    public String getRoomNumber()  { return roomNumber; }
    public String getType()        { return type; }
    public String getStatus()      { return status; }
    public String getPatientId()   { return patientId; }
    public int    getPricePerDay() { return pricePerDay; }

    public void setStatus(String status)      { this.status = status; }
    public void setPatientId(String pid)      { this.patientId = pid; }

    public String toFileString() {
        return roomNumber + "|" + type + "|" + status + "|" +
               patientId + "|" + pricePerDay;
    }

    public static Room fromFileString(String line) {
        String[] parts = line.split("\\|");
        return new Room(parts[0], parts[1], parts[2],
                        parts[3], Integer.parseInt(parts[4]));
    }
}