package com.rental.dao;

import com.rental.db.DBConnection;
import com.rental.model.Vehicle;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {

    public int addVehicle(Vehicle v) throws SQLException {
        String sql = "INSERT INTO vehicle (model, type, reg_number, price_per_day, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getModel());
            ps.setString(2, v.getType());
            ps.setString(3, v.getRegNumber());
            ps.setDouble(4, v.getPricePerDay());
            ps.setString(5, v.getStatus() == null ? "AVAILABLE" : v.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public boolean updateVehicle(Vehicle v) throws SQLException {
        String sql = "UPDATE vehicle SET model=?, type=?, reg_number=?, price_per_day=?, status=? WHERE vehicle_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getModel());
            ps.setString(2, v.getType());
            ps.setString(3, v.getRegNumber());
            ps.setDouble(4, v.getPricePerDay());
            ps.setString(5, v.getStatus());
            ps.setInt(6, v.getVehicleId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int vehicleId, String status) throws SQLException {
        String sql = "UPDATE vehicle SET status = ? WHERE vehicle_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, vehicleId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteVehicle(int vehicleId) throws SQLException {
        String sql = "DELETE FROM vehicle WHERE vehicle_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            return ps.executeUpdate() > 0;
        }
    }

    public Vehicle findById(int vehicleId) throws SQLException {
        String sql = "SELECT * FROM vehicle WHERE vehicle_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Vehicle> findAll() throws SQLException {
        return query("SELECT * FROM vehicle ORDER BY vehicle_id");
    }

    public List<Vehicle> findAvailable() throws SQLException {
        return query("SELECT * FROM vehicle WHERE status = 'AVAILABLE' ORDER BY type, model");
    }

    public List<Vehicle> search(String type, String model, String status) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM vehicle WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (type   != null && !type.isEmpty())   { sql.append(" AND type = ?");        params.add(type); }
        if (model  != null && !model.isEmpty())  { sql.append(" AND model LIKE ?");    params.add("%" + model + "%"); }
        if (status != null && !status.isEmpty()) { sql.append(" AND status = ?");      params.add(status); }
        sql.append(" ORDER BY type, model");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                List<Vehicle> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        }
    }

    // ---- helpers --------------------------------------------------------

    private List<Vehicle> query(String sql) throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st   = con.createStatement();
             ResultSet rs   = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private Vehicle mapRow(ResultSet rs) throws SQLException {
        Vehicle v = new Vehicle();
        v.setVehicleId(rs.getInt("vehicle_id"));
        v.setModel(rs.getString("model"));
        v.setType(rs.getString("type"));
        v.setRegNumber(rs.getString("reg_number"));
        v.setPricePerDay(rs.getDouble("price_per_day"));
        v.setStatus(rs.getString("status"));
        return v;
    }
}
