package org.workshop.service.model;

public class VehicleDTO {

    private String licensePlate;
    private String brand;
    private String model;

    // Costruttore vuoto
    public VehicleDTO() {
    }

    // Costruttore completo
    public VehicleDTO(String licensePlate, String brand, String model) {
        this.licensePlate = licensePlate;
        this.brand = brand;
        this.model = model;
    }

    // Getter e Setter

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}