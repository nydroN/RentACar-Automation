package models;

import java.time.LocalDate;

public class Rentals {

    private int id;
    private int vehicleId;
    private int customerId;
    private LocalDate pickupDate;
    private LocalDate returnDate;
    private double totalAmount;
    private String status;

    public Rentals() {
    }

    public Rentals(int vehicleId, int customerId, LocalDate pickupDate, LocalDate returnDate, double totalAmount, String status) {
        this.vehicleId = vehicleId;
        this.customerId = customerId;
        this.pickupDate = pickupDate;
        this.returnDate = returnDate;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public LocalDate getPickupDate() { return pickupDate; }
    public void setPickupDate(LocalDate pickupDate) { this.pickupDate = pickupDate; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}