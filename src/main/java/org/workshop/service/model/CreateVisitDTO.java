// DTO che rappresenta la richiesta completa di registrazione di un nuovo ingresso in officina.
package org.workshop.service.model;

import org.workshop.persistence.enums.VisitReason;

public class CreateVisitDTO {

    private VehicleRequestDTO vehicle;
    private OwnerRequestDTO owner;
    private VisitReason reason;

    // Costruttore vuoto
    public CreateVisitDTO() {
    }

    // Costruttore completo
    public CreateVisitDTO(VehicleRequestDTO vehicle,
                          OwnerRequestDTO owner,
                          VisitReason reason) {
        this.vehicle = vehicle;
        this.owner = owner;
        this.reason = reason;
    }

    // Getter e Setter

    public VehicleRequestDTO getVehicle() {
        return vehicle;
    }

    public void setVehicle(VehicleRequestDTO vehicle) {
        this.vehicle = vehicle;
    }

    public OwnerRequestDTO getOwner() {
        return owner;
    }

    public void setOwner(OwnerRequestDTO owner) {
        this.owner = owner;
    }

    public VisitReason getReason() {
        return reason;
    }

    public void setReason(VisitReason reason) {
        this.reason = reason;
    }
}
