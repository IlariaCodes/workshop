//DTO per la ricerca dello storico per targa.
package org.workshop.service.model;

import org.workshop.persistence.enums.VisitReason;

import java.time.Instant;

public class VisitHistoryDTO {

    private VehicleDTO vehicle;
    private VisitReason reason;
    private Instant entryDate;
    private Instant workStartDate;
    private Instant workEndDate;
    private Instant collectionDate;

    // Costruttore vuoto
    public VisitHistoryDTO() {
    }

    // Costruttore completo
    public VisitHistoryDTO(VehicleDTO vehicle, VisitReason reason,
                           Instant entryDate, Instant workStartDate,
                           Instant workEndDate, Instant collectionDate) {
        this.vehicle = vehicle;
        this.reason = reason;
        this.entryDate = entryDate;
        this.workStartDate = workStartDate;
        this.workEndDate = workEndDate;
        this.collectionDate = collectionDate;
    }

    // Getter e Setter

    public VehicleDTO getVehicle() {
        return vehicle;
    }

    public void setVehicle(VehicleDTO vehicle) {
        this.vehicle = vehicle;
    }

    public VisitReason getReason() {
        return reason;
    }

    public void setReason(VisitReason reason) {
        this.reason = reason;
    }

    public Instant getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(Instant entryDate) {
        this.entryDate = entryDate;
    }

    public Instant getWorkStartDate() {
        return workStartDate;
    }

    public void setWorkStartDate(Instant workStartDate) {
        this.workStartDate = workStartDate;
    }

    public Instant getWorkEndDate() {
        return workEndDate;
    }

    public void setWorkEndDate(Instant workEndDate) {
        this.workEndDate = workEndDate;
    }

    public Instant getCollectionDate() {
        return collectionDate;
    }

    public void setCollectionDate(Instant collectionDate) {
        this.collectionDate = collectionDate;
    }
}