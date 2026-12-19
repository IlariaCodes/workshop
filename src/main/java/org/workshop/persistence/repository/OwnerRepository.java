package org.workshop.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.workshop.persistence.entity.Owner;

import java.util.Optional;

@ApplicationScoped
public class OwnerRepository implements PanacheRepository<Owner> { //indichiamo a Panache quale entità deve gestire il  repository

    // Cerca un proprietario attraverso il codice fiscale
    public Optional<Owner> findByFiscalCode(String fiscalCode) { //Optional perche la ricerca potrebbe non trovare nulla
        return find("fiscalCode", fiscalCode).firstResultOptional(); //fiscalCode è nome attributo java no il nome della colonna
    }
}