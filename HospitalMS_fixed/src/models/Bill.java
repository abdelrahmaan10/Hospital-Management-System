package models;

public class Bill {

    private String id;
    private String patientId;
    private String date;
    private double totalAmount;
    private double paidAmount;
    private String status;     // Paid / Partial / Unpaid

    public Bill(String id, String patientId, String date,
                double totalAmount, double paidAmount, String status) {
        this.id = id;
        this.patientId = patientId;
        this.date = date;
        this.totalAmount = totalAmount;
        this.paidAmount = paidAmount;
        this.status = status;
    }

    public String getId()          { return id; }
    public String getPatientId()   { return patientId; }
    public String getDate()        { return date; }
    public double getTotalAmount() { return totalAmount; }
    public double getPaidAmount()  { return paidAmount; }
    public String getStatus()      { return status; }
    public double getBalance()     { return totalAmount - paidAmount; }

    public void setPaidAmount(double amount) {
        this.paidAmount = amount;
        if (paidAmount >= totalAmount) status = "Paid";
        else if (paidAmount > 0)       status = "Partial";
        else                            status = "Unpaid";
    }

    public String toFileString() {
        return id + "|" + patientId + "|" + date + "|" +
               totalAmount + "|" + paidAmount + "|" + status;
    }

    public static Bill fromFileString(String line) {
        String[] parts = line.split("\\|");
        return new Bill(parts[0], parts[1], parts[2],
                        Double.parseDouble(parts[3]),
                        Double.parseDouble(parts[4]), parts[5]);
    }
}