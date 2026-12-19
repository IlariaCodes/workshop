package org.workshop.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.workshop.persistence.entity.WorkshopVisit;

import java.time.Instant;
import java.util.Map;

import java.util.List;

@ApplicationScoped
public class WorkshopVisitRepository implements PanacheRepository<WorkshopVisit> {  //indichiamo a Panache quale entità deve gestire il  repository

    // Recupera tutte le permanenze ancora aperte
    public List<WorkshopVisit> findCurrentVisits() {
        return list("""
                SELECT wv
                FROM WorkshopVisit wv
                JOIN FETCH wv.vehicle 
                JOIN FETCH wv.owner
                WHERE wv.collectionDate IS NULL
                ORDER BY wv.entryDate DESC
                """);
        //Join Fetch permette di chiedere a Hibernate di caricare anche più entità associate nella stessa query
    }

    // Recupera tutte le permanenze associate a una targa
    public List<WorkshopVisit> findHistoryByLicensePlate(String licensePlate) {
        return list("""
            SELECT wv
            FROM WorkshopVisit wv
            JOIN FETCH wv.vehicle v
            WHERE v.licensePlate = :licensePlate
            ORDER BY wv.entryDate DESC
            """,
                Map.of("licensePlate", licensePlate));
    }

    // Recupera le permanenze in un intervallo temporale
    public List<WorkshopVisit> findVisitsByDateRange(
            Instant startOfDay, Instant endOfDay) {

        return list("""
            SELECT wv
            FROM WorkshopVisit wv
            JOIN FETCH wv.vehicle
            JOIN FETCH wv.owner
            WHERE wv.entryDate < :endOfDay 
            AND (
                wv.collectionDate > :startOfDay
                OR wv.collectionDate IS NULL
            )
            ORDER BY wv.entryDate DESC
            """,
                Map.of(
                        "startOfDay", startOfDay,
                        "endOfDay", endOfDay
                ));
    }

    // Verifica se il veicolo ha già una permanenza aperta
    public boolean existsOpenVisit(Long vehicleId) {
        return count( //count è un metodo fornito da Panache che conta le entità corrispondenti alle condizioni specificate
                "vehicle.id = :vehicleId AND collectionDate IS NULL",
                Map.of("vehicleId", vehicleId)
        ) > 0;
        // 0 false, 1 true
    }
}