package com.rental.dao;

import com.rental.db.DBConnection;
import com.rental.model.Rental;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RentalDAO {

    public int createRental(Rental r) throws SQLException {
        String sql = "INSERT INTO rental (customer_id, vehicle_id, start_date, end_date, status) " +
                     "VALUES (?, ?, ?, ?, 'ACTIVE')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getCustomerId());
            ps.setInt(2, r.getVehicleId());
            ps.setDate(3, Date.valueOf(r.getStartDate()));
            ps.setDate(4, Date.valueOf(r.getEndDate()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public boolean closeRental(int rentalId, LocalDate returnDate, double totalCost) throws SQLException {
        String sql = "UPDATE rental SET return_date = ?, total_cost = ?, status = 'RETURNED' " +
                     "WHERE rental_id = ? AND status = 'ACTIVE'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(returnDate));
            ps.setDouble(2, totalCost);
            ps.setInt(3, rentalId);
            return ps.executeUpdate() > 0;
        }
    }

    public Rental findById(int rentalId) throws SQLException {
        String sql = baseSelect() + " WHERE r.rental_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, rentalId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Rental> findAll() throws SQLException {
        return queryList(baseSelect() + " ORDER BY r.rental_id DESC");
    }

    public List<Rental> findActive() throws SQLException {
        return queryList(baseSelect() + " WHERE r.status = 'ACTIVE' ORDER BY r.rental_id DESC");
    }

    public List<Rental> findByCustomer(int customerId) throws SQLException {
        List<Rental> list = new ArrayList<>();
        String sql = baseSelect() + " WHERE r.customer_id = ? ORDER BY r.rental_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** True if the vehicle currently has an ACTIVE rental. */
    public boolean isVehicleRented(int vehicleId) throws SQLException {
        String sql = "SELECT 1 FROM rental WHERE vehicle_id = ? AND status = 'ACTIVE'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Rental findActiveForVehicle(int vehicleId) throws SQLException {
        String sql = baseSelect() + " WHERE r.vehicle_id = ? AND r.status = 'ACTIVE'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ---- helpers --------------------------------------------------------

    private String baseSelect() {
        return "SELECT r.rental_id, r.customer_id, r.vehicle_id, r.start_date, r.end_date, " +
               "       r.return_date, r.total_cost, r.status, " +
               "       c.name AS customer_name, " +
               "       v.model AS vehicle_model, v.reg_number AS vehicle_reg, v.price_per_day " +
               "FROM rental r " +
               "JOIN customer c ON r.customer_id = c.customer_id " +
               "JOIN vehicle  v ON r.vehicle_id  = v.vehicle_id";
    }

    private List<Rental> queryList(String sql) throws SQLException {
        List<Rental> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st   = con.createStatement();
             ResultSet rs   = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private Rental mapRow(ResultSet rs) throws SQLException {
        Rental r = new Rental();
        r.setRentalId(rs.getInt("rental_id"));
        r.setCustomerId(rs.getInt("customer_id"));
        r.setVehicleId(rs.getInt("vehicle_id"));
        Date sd = rs.getDate("start_date");  if (sd != null) r.setStartDate(sd.toLocalDate());
        Date ed = rs.getDate("end_date");    if (ed != null) r.setEndDate(ed.toLocalDate());
        Date rd = rs.getDate("return_date"); if (rd != null) r.setReturnDate(rd.toLocalDate());
        r.setTotalCost(rs.getDouble("total_cost"));
        r.setStatus(rs.getString("status"));
        r.setCustomerName(rs.getString("customer_name"));
        r.setVehicleModel(rs.getString("vehicle_model"));
        r.setVehicleRegNo(rs.getString("vehicle_reg"));
        r.setPricePerDay(rs.getDouble("price_per_day"));
        return r;
    }
}
