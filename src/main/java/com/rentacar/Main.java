package com.rentacar;

import dao.CustomerDAO;
import dao.VehicleDAO;
import models.Customer;
import models.Vehicle;

import java.util.List;

public class Main {
    public static void main(String[] args) {

        System.out.println("--- RENT A CAR SİSTEM TESTİ BAŞLIYOR ---");

        // 1. DAO Sınıflarımızı Çağırıyoruz
        CustomerDAO customerDAO = new CustomerDAO();
        VehicleDAO vehicleDAO = new VehicleDAO();

        // 2. Örnek Müşteri Oluşturma ve Ekleme
        // Parametreler: TC/Pasaport, Ad Soyad, Telefon, Ehliyet Sınıfı, Kara Liste (false)
        Customer testCustomer = new Customer("12345678901", "Ahmet Yılmaz", "05551234567", "B", false);

        boolean isCustomerAdded = customerDAO.addCustomer(testCustomer);
        if (isCustomerAdded) {
            System.out.println("✅ Müşteri başarıyla eklendi!");
        } else {
            System.out.println("❌ Müşteri eklenemedi! (TC kimlik no daha önce eklenmiş olabilir)");
        }

        // 3. Örnek Araç Oluşturma ve Ekleme
        // Vehicle sınıfını Abstract (Soyut) yaptığımız için sonuna {} koyarak anonim bir sınıf oluşturuyoruz.
        // İleride "Car extends Vehicle" gibi alt sınıflar yapınca buna gerek kalmayacak.
        // Parametreler: Plaka, Marka, Model, Yıl, Vites, Yakıt, Günlük Fiyat, Durum
        Vehicle testVehicle = new Vehicle("34ABC123", "Ford", "Focus", 2021, "Otomatik", "Dizel", 850.50, "Available") {};

        boolean isVehicleAdded = vehicleDAO.addVehicle(testVehicle);
        if (isVehicleAdded) {
            System.out.println("✅ Araç başarıyla eklendi!");
        } else {
            System.out.println("❌ Araç eklenemedi! (Plaka daha önce eklenmiş olabilir)");
        }

        System.out.println("\n--- VERİTABANINDAKİ KAYITLAR ---");

        // 4. Verileri Okuma (Read) Testi
        List<Customer> customers = customerDAO.getAllCustomers();
        System.out.println("Sistemdeki Müşteri Sayısı: " + customers.size());
        for (Customer c : customers) {
            System.out.println("- " + c.getFullName() + " (" + c.getNationalId() + ")");
        }

        List<Vehicle> vehicles = vehicleDAO.getAllVehicles();
        System.out.println("Sistemdeki Araç Sayısı: " + vehicles.size());
        for (Vehicle v : vehicles) {
            System.out.println("- " + v.getBrand() + " " + v.getModel() + " [" + v.getLicensePlate() + "]");
        }
    }
}
