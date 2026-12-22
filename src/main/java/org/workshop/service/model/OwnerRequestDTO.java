//DTO per ricevere i dati inseriti riguardanti l'utente
package org.workshop.service.model;

public class OwnerRequestDTO {

    private String firstName;
    private String lastName;
    private String fiscalCode;
    private String phoneNumber;
    private String address;

    // Costruttore vuoto
    public OwnerRequestDTO() {
    }

    // Costruttore completo
    public OwnerRequestDTO(String firstName, String lastName,
                           String fiscalCode, String phoneNumber,
                           String address) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.fiscalCode = fiscalCode;
        this.phoneNumber = phoneNumber;
        this.address = address;
    }

    // Getter e Setter

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFiscalCode() {
        return fiscalCode;
    }

    public void setFiscalCode(String fiscalCode) {
        this.fiscalCode = fiscalCode;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}