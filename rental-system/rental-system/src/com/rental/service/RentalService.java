package com.rental.service;

import com.rental.dao.CustomerDAO;
import com.rental.dao.RentalDAO;
import com.rental.dao.VehicleDAO;
import com.rental.model.Customer;
import com.rental.model.Rental;
import com.rental.model.Vehicle;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Business rules:
 *  - A vehicle must be AVAILABLE before booking. On rent it is marked RENTED.
 *  - On return the vehicle is marked AVAILABLE and the rental is closed.
 *  - Late returns add a 1.5x daily rate for each extra day beyond planned end_date.
 */
public class RentalService {

    private static final double LATE_FEE_MULTIPLIER = 1.5;

    private final VehicleDAO  vehicleDAO  = new VehicleDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final RentalDAO   rentalDAO   = new RentalDAO();

    /** Rent a vehicle. Returns the created rental id. */
    public int rentVehicle(int customerId, int vehicleId, LocalDate startDate, LocalDate endDate) throws SQLException {
        Customer c = customerDAO.findById(customerId);
        Vehicle  v = vehicleDAO.findById(vehicleId);
        if (c == null) throw new IllegalArgumentException("Customer not found: " + customerId);
        if (v == null) throw new IllegalArgumentException("Vehicle not found: "  + vehicleId);
        if (!"AVAILABLE".equals(v.getStatus()))
            throw new IllegalStateException("Vehicle is not available (current status: " + v.getStatus() + ")");
        if (endDate.isBefore(startDate))
            throw new IllegalArgumentException("End date must be on or after start date.");

        Rental r = new Rental(customerId, vehicleId, startDate, endDate);
        int id = rentalDAO.createRental(r);
        vehicleDAO.updateStatus(vehicleId, "RENTED");
        return id;
    }

    /** Return a vehicle. Calculates the bill and closes the rental. */
    public Rental returnVehicle(int rentalId, LocalDate actualReturnDate) throws SQLException {
        Rental r = rentalDAO.findById(rentalId);
        if (r == null) throw new IllegalArgumentException("Rental not found: " + rentalId);
        if (!"ACTIVE".equals(r.getStatus()))
            throw new IllegalStateException("Rental is already " + r.getStatus());

        double cost = calculateBill(r.getStartDate(), r.getEndDate(),
                                    actualReturnDate, r.getPricePerDay());
        rentalDAO.closeRental(rentalId, actualReturnDate, cost);
        vehicleDAO.updateStatus(r.getVehicleId(), "AVAILABLE");

        r.setReturnDate(actualReturnDate);
        r.setTotalCost(cost);
        r.setStatus("RETURNED");
        return r;
    }

    /**
     * Bill = (planned days * rate) + (late days * rate * 1.5)
     * If returned on/before end date, only planned days are charged.
     * Minimum 1 day is always charged.
     */
    public double calculateBill(LocalDate start, LocalDate plannedEnd,
                                LocalDate actualReturn, double rate) {
        long plannedDays = Math.max(1, ChronoUnit.DAYS.between(start, plannedEnd));
        long lateDays    = actualReturn.isAfter(plannedEnd)
                ? ChronoUnit.DAYS.between(plannedEnd, actualReturn)
                : 0;
        return (plannedDays * rate) + (lateDays * rate * LATE_FEE_MULTIPLIER);
    }

    /** Quote a bill without actually closing the rental. */
    public double estimateBill(int rentalId, LocalDate proposedReturn) throws SQLException {
        Rental r = rentalDAO.findById(rentalId);
        if (r == null) throw new IllegalArgumentException("Rental not found: " + rentalId);
        return calculateBill(r.getStartDate(), r.getEndDate(), proposedReturn, r.getPricePerDay());
    }
}
