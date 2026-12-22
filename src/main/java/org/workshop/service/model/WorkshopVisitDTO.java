//DTO  per visualizzare le permanenze ancora aperte in officina.

package org.workshop.service.model;

import org.workshop.persistence.enums.VisitReason;
import org.workshop.persistence.enums.VisitStatus;

import java.time.Instant;

public class WorkshopVisitDTO {

    private Long id;
    private VehicleDTO vehicle;
    private OwnerDTO owner;
    private VisitReason reason;
    private VisitStatus status;
    private Instant entryDate;
    private Instant workStartDate;
    private Instant workEndDate;
    private Instant collectionDate;

    // Costruttore vuoto
    public WorkshopVisitDTO() {
    }

    // Costruttore completo
    public WorkshopVisitDTO(Long id, VehicleDTO vehicle,
                            OwnerDTO owner, VisitReason reason,
                            VisitStatus status, Instant entryDate,
                            Instant workStartDate, Instant workEndDate,
                            Instant collectionDate) {
        this.id = id;
        this.vehicle = vehicle;
        this.owner = owner;
        this.reason = reason;
        this.status = status;
        this.entryDate = entryDate;
        this.workStartDate = workStartDate;
        this.workEndDate = workEndDate;
        this.collectionDate = collectionDate;
    }

    // Getter e Setter

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public VehicleDTO getVehicle() {
        return vehicle;
    }

    public void setVehicle(VehicleDTO vehicle) {
        this.vehicle = vehicle;
    }

    public OwnerDTO getOwner() {
        return owner;
    }

    public void setOwner(OwnerDTO owner) {
        this.owner = owner;
    }

    public VisitReason getReason() {
        return reason;
    }

    public void setReason(VisitReason reason) {
        this.reason = reason;
    }

    public VisitStatus getStatus() {
        return status;
    }

    public void setStatus(VisitStatus status) {
        this.status = status;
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