package dao;

import models.Vehicle;
import utils.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {


    public boolean addVehicle(Vehicle vehicle) {
        String query = "INSERT INTO Vehicles (license_plate, brand, model, manufacture_year, transmission_type, fuel_type, daily_price, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, vehicle.getLicensePlate());
            pstmt.setString(2, vehicle.getBrand());
            pstmt.setString(3, vehicle.getModel());
            pstmt.setInt(4, vehicle.getManufactureYear());
            pstmt.setString(5, vehicle.getTransmissionType());
            pstmt.setString(6, vehicle.getFuelType());
            pstmt.setDouble(7, vehicle.getDailyPrice());
            pstmt.setString(8, vehicle.getStatus());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println("Araç eklenirken hata oluştu: " + e.getMessage());
            return false;
        }
    }

    public List<Vehicle> getAllVehicles() {
        List<Vehicle> vehicleList = new ArrayList<>();
        String query = "SELECT * FROM Vehicles";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Vehicle vehicle = new Vehicle() {};

                vehicle.setVehicleId(rs.getByte("vehicle_id"));
                vehicle.setLicensePlate(rs.getString("license_plate"));
                vehicle.setBrand(rs.getString("brand"));
                vehicle.setModel(rs.getString("model"));
                vehicle.setManufactureYear(rs.getInt("manufacture_year"));
                vehicle.setTransmissionType(rs.getString("transmission_type"));
                vehicle.setFuelType(rs.getString("fuel_type"));
                vehicle.setDailyPrice(rs.getDouble("daily_price"));
                vehicle.setStatus(rs.getString("status"));

                vehicleList.add(vehicle);
            }
        } catch (SQLException e) {
            System.out.println("Araçlar listelenirken hata oluştu: " + e.getMessage());
        }
        return vehicleList;
    }

    public boolean updateVehicleStatus(int vehicleId, String newStatus) {
        String query = "UPDATE Vehicles SET status = ? WHERE vehicle_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, newStatus);
            pstmt.setInt(2, vehicleId);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println("Araç durumu güncellenirken hata oluştu: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteVehicle(int vehicleId) {
        String query = "DELETE FROM Vehicles WHERE vehicle_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, vehicleId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println("Araç silinirken hata oluştu: " + e.getMessage());
            return false;
        }
    }
}