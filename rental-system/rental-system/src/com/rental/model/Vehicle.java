package com.rental.model;

public class Vehicle {
    private int    vehicleId;
    private String model;
    private String type;
    private String regNumber;
    private double pricePerDay;
    private String status;     // AVAILABLE / RENTED / MAINTENANCE

    public Vehicle() { }

    public Vehicle(String model, String type, String regNumber, double pricePerDay, String status) {
        this.model       = model;
        this.type        = type;
        this.regNumber   = regNumber;
        this.pricePerDay = pricePerDay;
        this.status      = status;
    }

    public int    getVehicleId()   { return vehicleId; }
    public String getModel()       { return model; }
    public String getType()        { return type; }
    public String getRegNumber()   { return regNumber; }
    public double getPricePerDay() { return pricePerDay; }
    public String getStatus()      { return status; }

    public void setVehicleId(int vehicleId)        { this.vehicleId = vehicleId; }
    public void setModel(String model)             { this.model = model; }
    public void setType(String type)               { this.type = type; }
    public void setRegNumber(String regNumber)     { this.regNumber = regNumber; }
    public void setPricePerDay(double pricePerDay) { this.pricePerDay = pricePerDay; }
    public void setStatus(String status)           { this.status = status; }

    @Override
    public String toString() {
        return String.format("ID:%-3d | %-20s | %-6s | Reg:%-12s | Rate/day:%8.2f | %s",
                vehicleId, model, type, regNumber, pricePerDay, status);
    }
}
