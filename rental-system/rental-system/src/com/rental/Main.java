package com.rental;

import com.rental.dao.CustomerDAO;
import com.rental.dao.RentalDAO;
import com.rental.dao.VehicleDAO;
import com.rental.model.Customer;
import com.rental.model.Rental;
import com.rental.model.Vehicle;
import com.rental.service.RentalService;
import com.rental.util.InputUtil;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Console driver for the Vehicle Rental System.
 *
 * --- Database Setup ---
 *   mysql -u root -p < database/schema.sql
 *   Then update credentials in com.rental.db.DBConnection if needed.
 *
 * --- Required JAR ---
 *   Download mysql-connector-j-8.x.x.jar and place it in lib/
 *
 * --- Compile (from rental-system folder) ---
 *   javac -cp "lib/*" -d out $(find src -name "*.java")
 *
 * --- Run ---
 *   Linux / macOS : java -cp "out:lib/*" com.rental.Main
 *   Windows       : java -cp "out;lib/*" com.rental.Main
 *
 * --- Eclipse ---
 *   1. New Java Project, point at rental-system/, source folder = src
 *   2. Build Path -> Add External JARs -> select the connector JAR from lib/
 *   3. Run com.rental.Main
 */
public class Main {

    private static final VehicleDAO    vehicleDAO  = new VehicleDAO();
    private static final CustomerDAO   customerDAO = new CustomerDAO();
    private static final RentalDAO     rentalDAO   = new RentalDAO();
    private static final RentalService rentalSrv   = new RentalService();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            int choice = InputUtil.readInt(sc, "Choose an option: ");
            try {
                switch (choice) {
                    case 1  -> addVehicle(sc);
                    case 2  -> updateVehicle(sc);
                    case 3  -> removeVehicle(sc);
                    case 4  -> viewAvailableVehicles();
                    case 5  -> rentVehicle(sc);
                    case 6  -> returnVehicle(sc);
                    case 7  -> calculateBillEstimate(sc);
                    case 8  -> searchVehicle(sc);
                    case 9  -> bookingHistory(sc);
                    case 10 -> customerManagement(sc);
                    case 11 -> viewAllVehicles();
                    case 12 -> viewActiveRentals();
                    case 0  -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException ex) {
                System.out.println("Database error: " + ex.getMessage());
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
        System.out.println("Goodbye!");
        sc.close();
    }

    private static void printMenu() {
        System.out.println("\n==================================================");
        System.out.println("           VEHICLE RENTAL SYSTEM");
        System.out.println("==================================================");
        System.out.println(" 1.  Add Vehicle");
        System.out.println(" 2.  Update Vehicle");
        System.out.println(" 3.  Remove Vehicle");
        System.out.println(" 4.  View Available Vehicles");
        System.out.println(" 5.  Rent Vehicle (Booking)");
        System.out.println(" 6.  Return Vehicle");
        System.out.println(" 7.  Calculate Rental Bill (estimate)");
        System.out.println(" 8.  Search Vehicle");
        System.out.println(" 9.  Booking History");
        System.out.println(" 10. Customer Management");
        System.out.println(" 11. View All Vehicles");
        System.out.println(" 12. View Active Rentals");
        System.out.println(" 0.  Exit");
        System.out.println("--------------------------------------------------");
    }

    // -- 1. Add vehicle ------------------------------------------------------
    private static void addVehicle(Scanner sc) throws SQLException {
        Vehicle v = new Vehicle();
        v.setModel(InputUtil.readString(sc, "Model: "));
        v.setType(InputUtil.readString(sc, "Type (CAR/SUV/BIKE/TRUCK): ").toUpperCase());
        v.setRegNumber(InputUtil.readString(sc, "Registration No: "));
        v.setPricePerDay(InputUtil.readDouble(sc, "Price per day: "));
        v.setStatus("AVAILABLE");
        int id = vehicleDAO.addVehicle(v);
        System.out.println("Vehicle added with ID: " + id);
    }

    // -- 2. Update vehicle ---------------------------------------------------
    private static void updateVehicle(Scanner sc) throws SQLException {
        int id = InputUtil.readInt(sc, "Vehicle ID to update: ");
        Vehicle v = vehicleDAO.findById(id);
        if (v == null) { System.out.println("Vehicle not found."); return; }
        System.out.println("Current: " + v);
        System.out.println("Press Enter to keep the existing value.");

        String model  = InputUtil.readString(sc, "Model [" + v.getModel() + "]: ");
        String type   = InputUtil.readString(sc, "Type [" + v.getType() + "]: ");
        String reg    = InputUtil.readString(sc, "Reg No [" + v.getRegNumber() + "]: ");
        String price  = InputUtil.readString(sc, "Price/day [" + v.getPricePerDay() + "]: ");
        String status = InputUtil.readString(sc, "Status (AVAILABLE/RENTED/MAINTENANCE) [" + v.getStatus() + "]: ");

        if (!model.isEmpty())  v.setModel(model);
        if (!type.isEmpty())   v.setType(type.toUpperCase());
        if (!reg.isEmpty())    v.setRegNumber(reg);
        if (!price.isEmpty())  v.setPricePerDay(Double.parseDouble(price));
        if (!status.isEmpty()) v.setStatus(status.toUpperCase());

        System.out.println(vehicleDAO.updateVehicle(v) ? "Updated." : "Update failed.");
    }

    // -- 3. Remove vehicle ---------------------------------------------------
    private static void removeVehicle(Scanner sc) throws SQLException {
        int id = InputUtil.readInt(sc, "Vehicle ID to remove: ");
        if (rentalDAO.isVehicleRented(id)) {
            System.out.println("Cannot remove: vehicle has an ACTIVE rental.");
            return;
        }
        System.out.println(vehicleDAO.deleteVehicle(id) ? "Removed." : "Vehicle not found.");
    }

    // -- 4. Available vehicles ----------------------------------------------
    private static void viewAvailableVehicles() throws SQLException {
        List<Vehicle> list = vehicleDAO.findAvailable();
        if (list.isEmpty()) { System.out.println("No vehicles available."); return; }
        list.forEach(System.out::println);
        System.out.println("Total available: " + list.size());
    }

    // -- 5. Rent vehicle -----------------------------------------------------
    private static void rentVehicle(Scanner sc) throws SQLException {
        int cid = InputUtil.readInt(sc, "Customer ID: ");
        int vid = InputUtil.readInt(sc, "Vehicle ID: ");
        LocalDate sd = InputUtil.readDate(sc, "Start Date");
        LocalDate ed = InputUtil.readDate(sc, "Planned End Date");
        if (sd == null) sd = LocalDate.now();
        if (ed == null) { System.out.println("End date is required."); return; }
        int rid = rentalSrv.rentVehicle(cid, vid, sd, ed);
        System.out.println("Booking created. Rental ID: " + rid);
    }

    // -- 6. Return vehicle ---------------------------------------------------
    private static void returnVehicle(Scanner sc) throws SQLException {
        int rid       = InputUtil.readInt(sc, "Rental ID: ");
        LocalDate dt  = InputUtil.readDate(sc, "Return Date");
        if (dt == null) dt = LocalDate.now();
        Rental r = rentalSrv.returnVehicle(rid, dt);
        System.out.println("Vehicle returned. Final bill: " + String.format("%.2f", r.getTotalCost()));
        System.out.println(r);
    }

    // -- 7. Estimate bill ----------------------------------------------------
    private static void calculateBillEstimate(Scanner sc) throws SQLException {
        int rid       = InputUtil.readInt(sc, "Rental ID: ");
        LocalDate dt  = InputUtil.readDate(sc, "Proposed Return Date");
        if (dt == null) dt = LocalDate.now();
        double bill   = rentalSrv.estimateBill(rid, dt);
        System.out.printf("Estimated bill if returned on %s : %.2f%n", dt, bill);
    }

    // -- 8. Search vehicle ---------------------------------------------------
    private static void searchVehicle(Scanner sc) throws SQLException {
        System.out.println("Leave any field blank to skip it.");
        String type   = InputUtil.readString(sc, "Type (CAR/SUV/BIKE/TRUCK): ").toUpperCase();
        String model  = InputUtil.readString(sc, "Model contains: ");
        String status = InputUtil.readString(sc, "Status (AVAILABLE/RENTED/MAINTENANCE): ").toUpperCase();
        List<Vehicle> list = vehicleDAO.search(type, model, status);
        if (list.isEmpty()) System.out.println("No matches.");
        else { list.forEach(System.out::println); System.out.println("Total: " + list.size()); }
    }

    // -- 9. Booking history --------------------------------------------------
    private static void bookingHistory(Scanner sc) throws SQLException {
        System.out.println("1. All rentals  2. By customer");
        int opt = InputUtil.readInt(sc, "Choose: ");
        List<Rental> list = (opt == 2)
                ? rentalDAO.findByCustomer(InputUtil.readInt(sc, "Customer ID: "))
                : rentalDAO.findAll();
        if (list.isEmpty()) System.out.println("No rentals found.");
        else { list.forEach(System.out::println); System.out.println("Total: " + list.size()); }
    }

    // -- 10. Customer management ---------------------------------------------
    private static void customerManagement(Scanner sc) throws SQLException {
        System.out.println("1. Add  2. Update  3. Delete  4. List All  5. Search by name");
        int opt = InputUtil.readInt(sc, "Choose: ");
        switch (opt) {
            case 1 -> {
                Customer c = new Customer();
                c.setName(InputUtil.readString(sc, "Name: "));
                c.setPhone(InputUtil.readString(sc, "Phone: "));
                c.setLicenseNo(InputUtil.readString(sc, "License No: "));
                c.setEmail(InputUtil.readString(sc, "Email: "));
                c.setAddress(InputUtil.readString(sc, "Address: "));
                int id = customerDAO.addCustomer(c);
                System.out.println("Customer added with ID: " + id);
            }
            case 2 -> {
                int cid = InputUtil.readInt(sc, "Customer ID: ");
                Customer c = customerDAO.findById(cid);
                if (c == null) { System.out.println("Not found."); return; }
                System.out.println("Current: " + c);
                System.out.println("Press Enter to keep existing value.");
                String name = InputUtil.readString(sc, "Name [" + c.getName() + "]: ");
                String ph   = InputUtil.readString(sc, "Phone [" + c.getPhone() + "]: ");
                String lic  = InputUtil.readString(sc, "License [" + c.getLicenseNo() + "]: ");
                String em   = InputUtil.readString(sc, "Email [" + c.getEmail() + "]: ");
                String addr = InputUtil.readString(sc, "Address [" + c.getAddress() + "]: ");
                if (!name.isEmpty()) c.setName(name);
                if (!ph.isEmpty())   c.setPhone(ph);
                if (!lic.isEmpty())  c.setLicenseNo(lic);
                if (!em.isEmpty())   c.setEmail(em);
                if (!addr.isEmpty()) c.setAddress(addr);
                System.out.println(customerDAO.updateCustomer(c) ? "Updated." : "Update failed.");
            }
            case 3 -> {
                int cid = InputUtil.readInt(sc, "Customer ID: ");
                System.out.println(customerDAO.deleteCustomer(cid) ? "Deleted." : "Not found.");
            }
            case 4 -> {
                List<Customer> list = customerDAO.findAll();
                if (list.isEmpty()) System.out.println("No customers.");
                else { list.forEach(System.out::println); System.out.println("Total: " + list.size()); }
            }
            case 5 -> {
                String q = InputUtil.readString(sc, "Name contains: ");
                List<Customer> list = customerDAO.searchByName(q);
                if (list.isEmpty()) System.out.println("No matches.");
                else list.forEach(System.out::println);
            }
            default -> System.out.println("Invalid option.");
        }
    }

    // -- 11. All vehicles ----------------------------------------------------
    private static void viewAllVehicles() throws SQLException {
        List<Vehicle> list = vehicleDAO.findAll();
        if (list.isEmpty()) System.out.println("No vehicles.");
        else { list.forEach(System.out::println); System.out.println("Total: " + list.size()); }
    }

    // -- 12. Active rentals --------------------------------------------------
    private static void viewActiveRentals() throws SQLException {
        List<Rental> list = rentalDAO.findActive();
        if (list.isEmpty()) System.out.println("No active rentals.");
        else { list.forEach(System.out::println); System.out.println("Total active: " + list.size()); }
    }
}
