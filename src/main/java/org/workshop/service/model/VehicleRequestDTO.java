//DTO che serve per inviare i dati del veicolo durante la registrazione di un nuovo ingresso
package org.workshop.service.model;

public class VehicleRequestDTO {

    private String licensePlate;
    private String brand;
    private String model;

    // Costruttore vuoto
    public VehicleRequestDTO() {
    }

    // Costruttore completo
    public VehicleRequestDTO(String licensePlate,
                             String brand,
                             String model) {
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