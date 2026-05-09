package dao;

import models.Customer;
import utils.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public boolean addCustomer(Customer customer) {
        String query = "INSERT INTO Customers (national_id, full_name, phone_number, driver_license_class, is_blacklisted) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, customer.getNationalId());
            pstmt.setString(2, customer.getFullName());
            pstmt.setString(3, customer.getPhoneNumber());
            pstmt.setString(4, customer.getDriverLicenseClass());
            pstmt.setBoolean(5, customer.isBlacklisted());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println("Müşteri eklenirken hata oluştu: " + e.getMessage());
            return false;
        }
    }

    public List<Customer> getAllCustomers() {
        List<Customer> customerList = new ArrayList<>();
        String query = "SELECT * FROM Customers";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Customer customer = new Customer();

                customer.setCustomerId(rs.getInt("customer_id"));
                customer.setNationalId(rs.getString("national_id"));
                customer.setFullName(rs.getString("full_name"));
                customer.setPhoneNumber(rs.getString("phone_number"));
                customer.setDriverLicenseClass(rs.getString("driver_license_class"));
                customer.setBlacklisted(rs.getBoolean("is_blacklisted"));

                customerList.add(customer);
            }
        } catch (SQLException e) {
            System.out.println("Müşteriler listelenirken hata oluştu: " + e.getMessage());
        }
        return customerList;
    }

    public boolean deleteCustomer(int customerId) {
        String query = "DELETE FROM Customers WHERE customer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, customerId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println("Müşteri silinirken hata oluştu: " + e.getMessage());
            return false;
        }
    }
}