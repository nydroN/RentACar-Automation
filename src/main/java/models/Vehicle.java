package models;

public class Vehicle {
    private int vehicle_id;
    private String licensePlate;
    private String brand;
    private String model;
    private int manufactureYear;
    private String transmissionType;
    private String fuelType;
    private double dailyPrice;
    private String status;

    public Vehicle() {

    }

    public Vehicle(String licensePlate, String brand, String model, int manifactureYear, String transmissionType
            , String fuelType, double dailyPrice, String status) {

        this.licensePlate = licensePlate;
        this.brand = brand;
        this.model = model;
        this.manufactureYear = manifactureYear;
        this.transmissionType = transmissionType;
        this.fuelType = fuelType;
        this.dailyPrice = dailyPrice;
        this.status = status;
    }

    public int getVehicleId() { return vehicle_id; }
    public void setVehicleId(int vehicle_id) { this.vehicle_id = vehicle_id; }

    public String getLicensePlate() { return licensePlate; }
    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public int getManufactureYear() { return manufactureYear; }
    public void setManufactureYear(int manufactureYear) { this.manufactureYear = manufactureYear; }

    public String getTransmissionType() { return transmissionType; }
    public void setTransmissionType(String transmissionType) { this.transmissionType = transmissionType; }

    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }

    public double getDailyPrice() { return dailyPrice; }
    public void setDailyPrice(double dailyPrice) { this.dailyPrice = dailyPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return getLicensePlate() + " - " + getBrand() + " " + getModel();
    }
}
