package dao;

import models.FinesAndDamages;
import utils.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FineAndDamageDAO {

    // 1. Yeni Ceza/Hasar Ekleme (Create)
    public boolean addRecord(FinesAndDamages record) {
        String query = "INSERT INTO Fines_And_Damages (vehicle_id, customer_id, issue_date, amount, description, is_paid) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, record.getVehicleId());
            pstmt.setInt(2, record.getCustomerId());
            pstmt.setDate(3, Date.valueOf(record.getIssueDate()));
            pstmt.setDouble(4, record.getAmount());
            pstmt.setString(5, record.getDescription());
            pstmt.setBoolean(6, record.isPaid());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println("Ceza/Hasar kaydı eklenirken hata: " + e.getMessage());
            return false;
        }
    }

    // 2. Bir Müşteriye veya Araca Ait Tüm Kayıtları Getirme (Read)
    public List<FinesAndDamages> getAllRecords() {
        List<FinesAndDamages> recordList = new ArrayList<>();
        String query = "SELECT * FROM Fines_And_Damages";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                FinesAndDamages record = new FinesAndDamages();

                record.setRecordId(rs.getInt("record_id"));
                record.setVehicleId(rs.getInt("vehicle_id"));
                record.setCustomerId(rs.getInt("customer_id"));
                record.setIssueDate(rs.getDate("issue_date").toLocalDate());
                record.setAmount(rs.getDouble("amount"));
                record.setDescription(rs.getString("description"));
                record.setPaid(rs.getBoolean("is_paid"));

                recordList.add(record);
            }
        } catch (SQLException e) {
            System.out.println("Kayıtlar listelenirken hata: " + e.getMessage());
        }
        return recordList;
    }

    // 3. Cezanın Ödenme Durumunu Güncelleme (Update)
    public boolean payFine(int recordId) {
        String query = "UPDATE Fines_And_Damages SET is_paid = TRUE WHERE record_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, recordId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println("Ödeme durumu güncellenirken hata: " + e.getMessage());
            return false;
        }
    }
}