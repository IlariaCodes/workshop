package org.workshop.persistence.entity;

import jakarta.persistence.*;
import org.workshop.persistence.enums.VisitReason;
import org.workshop.persistence.enums.VisitStatus;

import java.time.Instant;

@Entity
@Table(name = "workshop_visit", schema = "public")
public class WorkshopVisit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Un veicolo può entrare in officina più volte nel corso del tempo
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    // Una macchina può cambiare proprietario nel corso degli anni
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private Owner owner;

    // Motivo dell'ingresso in officina
    @Enumerated(EnumType.STRING)
    @Column(name = "reason", nullable = false, length = 30)
    private VisitReason reason;

    // Stato attuale della permanenza
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private VisitStatus status;

    // Data e ora di ingresso
    @Column(name = "entry_date", nullable = false)
    private Instant entryDate;

    // Data e ora di inizio lavorazione
    @Column(name = "work_start_date")
    private Instant workStartDate;

    // Data e ora di fine lavorazione
    @Column(name = "work_end_date")
    private Instant workEndDate;

    // Data e ora di ritiro
    @Column(name = "collection_date")
    private Instant collectionDate;

    // Costruttore vuoto richiesto da JPA
    public WorkshopVisit() {
    }

    // Costruttore per registrare una nuova permanenza
    public WorkshopVisit(Vehicle vehicle, Owner owner,
                         VisitReason reason, VisitStatus status,
                         Instant entryDate) {
        this.vehicle = vehicle;
        this.owner = owner;
        this.reason = reason;
        this.status = status;
        this.entryDate = entryDate;
    }

    // Getter e Setter

    public Long getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public Owner getOwner() {
        return owner;
    }

    public void setOwner(Owner owner) {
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