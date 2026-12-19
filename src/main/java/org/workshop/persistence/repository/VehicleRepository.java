package org.workshop.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.workshop.persistence.entity.Vehicle;

import java.util.Optional;

@ApplicationScoped
public class VehicleRepository implements PanacheRepository<Vehicle> { //indichiamo a Panache quale entità deve gestire il  repository

    // Cerca un veicolo attraverso la targa
    public Optional<Vehicle> findByLicensePlate(String licensePlate) { //Optional perche la ricerca potrebbe non trovare nulla
        return find("licensePlate", licensePlate).firstResultOptional();
    }
}