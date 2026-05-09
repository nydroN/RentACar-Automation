package dao;

import models.Rentals;
import utils.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RentalDAO {

    // 1. Yeni Kiralama Ekleme (Create)
    public boolean addRental(Rentals rentals) {
        String query = "INSERT INTO Rentals (vehicle_id, customer_id, pickup_date, return_date, total_amount, status) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, rentals.getVehicleId());
            pstmt.setInt(2, rentals.getCustomerId());

            // LocalDate'i SQL Date'e çeviriyoruz
            pstmt.setDate(3, Date.valueOf(rentals.getPickupDate()));
            pstmt.setDate(4, Date.valueOf(rentals.getReturnDate()));

            pstmt.setDouble(5, rentals.getTotalAmount());
            pstmt.setString(6, rentals.getStatus());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println("Kiralama eklenirken hata: " + e.getMessage());
            return false;
        }
    }

    // 2. İş Mantığı: Araç Belirtilen Tarihlerde Müsait mi?
    // Bu metod mülakatlarda mimariyi nasıl kurguladığını göstermek için altın değerindedir.
    public boolean isVehicleAvailable(int vehicleId, java.time.LocalDate requestedPickup, java.time.LocalDate requestedReturn) {
        // İki tarih arasında aktif bir kiralama var mı diye kontrol eden SQL sorgusu
        String query = "SELECT COUNT(*) FROM Rentals WHERE vehicle_id = ? AND status = 'Active' AND " +
                "(pickup_date <= ? AND return_date >= ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, vehicleId);
            // Kesişimi kontrol etmek için tarihleri yolluyoruz
            pstmt.setDate(2, Date.valueOf(requestedReturn));
            pstmt.setDate(3, Date.valueOf(requestedPickup));

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1);
                return count == 0; // Eğer 0 ise çakışma yoktur, araç müsaittir (true döner)
            }

        } catch (SQLException e) {
            System.out.println("Müsaitlik kontrolünde hata: " + e.getMessage());
        }
        return false;
    }

    // 3. Tüm Kiralamaları Listeleme (Read)
    public List<Rentals> getAllRentals() {
        List<Rentals> rentalList = new ArrayList<>();
        String query = "SELECT * FROM Rentals";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Rentals rentals = new Rentals();
                rentals.setId(rs.getInt("rental_id"));
                rentals.setVehicleId(rs.getInt("vehicle_id"));
                rentals.setCustomerId(rs.getInt("customer_id"));

                // SQL Date'i LocalDate'e geri çeviriyoruz
                rentals.setPickupDate(rs.getDate("pickup_date").toLocalDate());
                rentals.setReturnDate(rs.getDate("return_date").toLocalDate());

                rentals.setTotalAmount(rs.getDouble("total_amount"));
                rentals.setStatus(rs.getString("status"));

                rentalList.add(rentals);
            }
        } catch (SQLException e) {
            System.out.println("Kiralamalar listelenirken hata: " + e.getMessage());
        }
        return rentalList;
    }

    public boolean updateRentalStatus(int rentalId, String newStatus) {
        String query = "UPDATE Rentals SET status = ? WHERE rental_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, newStatus);
            pstmt.setInt(2, rentalId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Durum güncellenirken hata: " + e.getMessage());
            return false;
        }
    }
}