package models;

import java.time.LocalDate;

public class FinesAndDamages {

    private int record_id;
    private int vehicleId;
    private int customerId;
    private LocalDate issueDate;
    private double amount;
    private String description;
    private boolean isPaid;

    public FinesAndDamages() {
    }

    public FinesAndDamages(int vehicleId, int customerId, LocalDate issueDate, double amount,
                           String description, boolean isPaid) {
        this.vehicleId = vehicleId;
        this.customerId = customerId;
        this.issueDate = issueDate;
        this.amount = amount;
        this.description = description;
        this.isPaid = isPaid;
    }

    public int getRecordId() { return record_id; }
    public void setRecordId(int record_id) { this.record_id = record_id; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isPaid() { return isPaid; }
    public void setPaid(boolean paid) { isPaid = paid; }
}