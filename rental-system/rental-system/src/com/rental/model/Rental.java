package com.rental.model;

import java.time.LocalDate;

public class Rental {
    private int       rentalId;
    private int       customerId;
    private int       vehicleId;
    private LocalDate startDate;
    private LocalDate endDate;       // planned end date
    private LocalDate returnDate;    // actual return (null while active)
    private double    totalCost;
    private String    status;        // ACTIVE / RETURNED / CANCELLED

    // Joined fields for display
    private String    customerName;
    private String    vehicleModel;
    private String    vehicleRegNo;
    private double    pricePerDay;

    public Rental() { }

    public Rental(int customerId, int vehicleId, LocalDate startDate, LocalDate endDate) {
        this.customerId = customerId;
        this.vehicleId  = vehicleId;
        this.startDate  = startDate;
        this.endDate    = endDate;
        this.status     = "ACTIVE";
    }

    public int       getRentalId()     { return rentalId; }
    public int       getCustomerId()   { return customerId; }
    public int       getVehicleId()    { return vehicleId; }
    public LocalDate getStartDate()    { return startDate; }
    public LocalDate getEndDate()      { return endDate; }
    public LocalDate getReturnDate()   { return returnDate; }
    public double    getTotalCost()    { return totalCost; }
    public String    getStatus()       { return status; }
    public String    getCustomerName() { return customerName; }
    public String    getVehicleModel() { return vehicleModel; }
    public String    getVehicleRegNo() { return vehicleRegNo; }
    public double    getPricePerDay()  { return pricePerDay; }

    public void setRentalId(int rentalId)             { this.rentalId = rentalId; }
    public void setCustomerId(int customerId)         { this.customerId = customerId; }
    public void setVehicleId(int vehicleId)           { this.vehicleId = vehicleId; }
    public void setStartDate(LocalDate startDate)     { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate)         { this.endDate = endDate; }
    public void setReturnDate(LocalDate returnDate)   { this.returnDate = returnDate; }
    public void setTotalCost(double totalCost)        { this.totalCost = totalCost; }
    public void setStatus(String status)              { this.status = status; }
    public void setCustomerName(String customerName)  { this.customerName = customerName; }
    public void setVehicleModel(String vehicleModel)  { this.vehicleModel = vehicleModel; }
    public void setVehicleRegNo(String vehicleRegNo)  { this.vehicleRegNo = vehicleRegNo; }
    public void setPricePerDay(double pricePerDay)    { this.pricePerDay = pricePerDay; }

    @Override
    public String toString() {
        return String.format("RID:%-4d | %-18s | %-18s (%s) | %s -> %s | Returned:%-10s | Cost:%8.2f | %s",
                rentalId,
                customerName == null ? "-" : customerName,
                vehicleModel == null ? "-" : vehicleModel,
                vehicleRegNo == null ? "-" : vehicleRegNo,
                startDate, endDate,
                returnDate == null ? "-" : returnDate.toString(),
                totalCost, status);
    }
}
