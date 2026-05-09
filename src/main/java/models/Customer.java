package models;

public class Customer {

    private int customer_id;
    private String nationalId;
    private String fullName;
    private String phoneNumber;
    private String driverLicenseClass;
    private boolean isBlacklisted;

    public Customer() {
    }

    public Customer(String nationalId, String fullName, String phoneNumber,
                    String driverLicenseClass, boolean isBlacklisted) {
        this.nationalId = nationalId;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.driverLicenseClass = driverLicenseClass;
        this.isBlacklisted = isBlacklisted;
    }

    public int getCustomerId() { return customer_id; }
    public void setCustomerId(int customer_id) { this.customer_id = customer_id; }

    public String getNationalId() { return nationalId; }
    public void setNationalId(String nationalId) { this.nationalId = nationalId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getDriverLicenseClass() { return driverLicenseClass; }
    public void setDriverLicenseClass(String driverLicenseClass) { this.driverLicenseClass = driverLicenseClass; }

    public boolean isBlacklisted() { return isBlacklisted; }
    public void setBlacklisted(boolean blacklisted) { isBlacklisted = blacklisted; }

    @Override
    public String toString() {
        return getFullName() + " (" + getNationalId() + ")";
    }
}
