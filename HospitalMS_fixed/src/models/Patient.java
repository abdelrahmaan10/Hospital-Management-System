package models;

// This class represents a single Patient record
public class Patient {

    // Fields — each patient has these properties
    private String id;
    private String name;
    private int age;
    private String gender;
    private String phone;
    private String bloodType;
    private String address;

    // Constructor — used to create a new Patient object
    public Patient(String id, String name, int age,
                   String gender, String phone,
                   String bloodType, String address) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
        this.bloodType = bloodType;
        this.address = address;
    }

    // Getters — let other classes read the values
    public String getId()        { return id; }
    public String getName()      { return name; }
    public int    getAge()       { return age; }
    public String getGender()    { return gender; }
    public String getPhone()     { return phone; }
    public String getBloodType() { return bloodType; }
    public String getAddress()   { return address; }

    // Setters — let other classes update the values
    public void setName(String name)         { this.name = name; }
    public void setAge(int age)              { this.age = age; }
    public void setGender(String gender)     { this.gender = gender; }
    public void setPhone(String phone)       { this.phone = phone; }
    public void setBloodType(String bt)      { this.bloodType = bt; }
    public void setAddress(String address)   { this.address = address; }

    // toFileString — converts this object into one line for the .txt file
    // Format: id|name|age|gender|phone|bloodType|address
    public String toFileString() {
        return id + "|" + name + "|" + age + "|" +
               gender + "|" + phone + "|" + bloodType + "|" + address;
    }

    // fromFileString — static method that reads one line and creates a Patient
    public static Patient fromFileString(String line) {
        String[] parts = line.split("\\|");  // split by pipe character
        return new Patient(
            parts[0],           // id
            parts[1],           // name
            Integer.parseInt(parts[2]), // age (convert text → number)
            parts[3],           // gender
            parts[4],           // phone
            parts[5],           // bloodType
            parts[6]            // address
        );
    }

    // toString — used to display patient info nicely
    @Override
    public String toString() {
        return "ID: " + id + " | Name: " + name +
               " | Age: " + age + " | Gender: " + gender;
    }
}