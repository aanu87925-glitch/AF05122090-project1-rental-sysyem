package com.rental.model;

public class Customer {
    private int    customerId;
    private String name;
    private String phone;
    private String licenseNo;
    private String email;
    private String address;

    public Customer() { }

    public Customer(String name, String phone, String licenseNo, String email, String address) {
        this.name      = name;
        this.phone     = phone;
        this.licenseNo = licenseNo;
        this.email     = email;
        this.address   = address;
    }

    public int    getCustomerId() { return customerId; }
    public String getName()       { return name; }
    public String getPhone()      { return phone; }
    public String getLicenseNo()  { return licenseNo; }
    public String getEmail()      { return email; }
    public String getAddress()    { return address; }

    public void setCustomerId(int customerId)  { this.customerId = customerId; }
    public void setName(String name)           { this.name = name; }
    public void setPhone(String phone)         { this.phone = phone; }
    public void setLicenseNo(String licenseNo) { this.licenseNo = licenseNo; }
    public void setEmail(String email)         { this.email = email; }
    public void setAddress(String address)     { this.address = address; }

    @Override
    public String toString() {
        return String.format("ID:%-3d | %-20s | %-12s | License:%-15s | %s",
                customerId, name, phone, licenseNo, email == null ? "-" : email);
    }
}
