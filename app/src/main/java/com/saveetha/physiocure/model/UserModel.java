package com.saveetha.physiocure.model;

public class UserModel {
    private int id;
    private String full_name;
    private String mobile;
    private String email;

    // Optional fields, in case you use them later
    private String dob;
    private String gender;
    private String height;
    private String weight;
    private String address;
    private String blood_type;
    private String allergies;
    private String emergency_contact;

    // Getters and setters
    public int getId() { return id; }
    public String getFullName() { return full_name; }
    public String getMobile() { return mobile; }
    public String getEmail() { return email; }

    public String getDob() { return dob; }
    public String getGender() { return gender; }
    public String getHeight() { return height; }
    public String getWeight() { return weight; }
    public String getAddress() { return address; }
    public String getBlood_type() { return blood_type; }
    public String getAllergies() { return allergies; }
    public String getEmergency_contact() { return emergency_contact; }

    // Add setters if you plan to use them
}
