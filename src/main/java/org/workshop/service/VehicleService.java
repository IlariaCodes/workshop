//Il service si occupa della logica applicativa, della validazione dei dati e della conversione delle entity in DTO
//	Ricerca, recupero e creazione
package org.workshop.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.workshop.persistence.entity.Vehicle;
import org.workshop.persistence.repository.VehicleRepository;
import org.workshop.service.model.VehicleDTO;
import org.workshop.service.model.VehicleRequestDTO;

import java.util.Locale;
import java.util.Optional;

@ApplicationScoped
public class VehicleService {

    private final VehicleRepository vehicleRepository; //il service ha bisogno del repository per interrogare il database

    // Dependency Injection attraverso il costruttore
    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    // Cerca un veicolo attraverso la targa
    @Transactional
    public Optional<VehicleDTO> getByLicensePlate(String licensePlate) { //dichiarazione del metodo e tra parentesi parametro ricevuto per effettuare la ricerca

        // Richiama il metodo che valida e normalizza la targa
        String normalized = normalizeLicensePlate(licensePlate);

        Optional<Vehicle> optionalVehicle =
                vehicleRepository.findByLicensePlate(normalized); //qui il service delega il repository il compito di interrogare il db

        if (optionalVehicle.isPresent()) {
            return Optional.of(toDTO(optionalVehicle.get()));
        }

        return Optional.empty();
    }

    // Valida e normalizza la targa
    // Metodo pubblico perché viene utilizzato anche in WorkshopVisitService
    public String normalizeLicensePlate(String licensePlate) {

        if (licensePlate == null || licensePlate.isBlank()) {
            throw new IllegalArgumentException(
                    "La targa è obbligatoria!"
            );
        }

        // Rimuove gli spazi iniziali e finali
        String trimmed = licensePlate.strip();

        // Controlla il formato della targa
        if (!trimmed.matches("[A-Za-z]{2}[0-9]{3}[A-Za-z]{2}")) {
            throw new IllegalArgumentException(
                    "La targa deve rispettare il formato AB123CD!"
            );
        }

        // Normalizza la targa in maiuscolo
        return trimmed.toUpperCase(Locale.ROOT);
    }

    // Converte l'entity Vehicle nel corrispondente DTO
    public VehicleDTO toDTO(Vehicle vehicle) {
        return new VehicleDTO(
                vehicle.getLicensePlate(),
                vehicle.getBrand(),
                vehicle.getModel()
        );
    }


// RECUPERO O CREAZIONE DEL VEICOLO
    @Transactional
    public Vehicle getOrCreateVehicle(VehicleRequestDTO request) { //dichiarazione del metodo e riceviamo un VehicleRequestDTO, contenente i dati inseriti dall'utente

        // Controlla che i dati del veicolo siano presenti
        if (request == null) {
            throw new IllegalArgumentException(
                    "I dati del veicolo sono obbligatori!"
            );
        }

        // Validazione e normalizzazione dei dati
        String licensePlate = normalizeLicensePlate(
                request.getLicensePlate());

        String brand = validateRequiredText(
                request.getBrand(), "La marca");

        String model = validateRequiredText(
                request.getModel(), "Il modello");

        // Verifica se il veicolo è già registrato
        Optional<Vehicle> optionalVehicle =
                vehicleRepository.findByLicensePlate(licensePlate); // Delega al repository la ricerca nel database

        if (optionalVehicle.isPresent()) {

            Vehicle vehicle = optionalVehicle.get();

            // Controlla che marca e modello corrispondano ai dati del veicolo già registrato
            if (!vehicle.getBrand().equalsIgnoreCase(brand) //confronta due stringhe ignorando maiuscole e minuscole
                    || !vehicle.getModel().equalsIgnoreCase(model)) {

                throw new IllegalArgumentException(
                        "Marca o modello non corrispondono "
                                + "al veicolo già registrato!"
                );
            }

            // Riutilizza il veicolo esistente
            return vehicle;
        }

        // Se il veicolo non esiste, crea una nuova entity (non viene però ancora salvato nel db)
        Vehicle vehicle = new Vehicle(
                licensePlate,
                brand,
                model
        );

        // Salva il nuovo veicolo nel database
        vehicleRepository.persist(vehicle);

        return vehicle;
    }

    // Controlla che un campo sia obbligatorio e rispetti la lunghezza massima consentita
    private String validateRequiredText(
            String value, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " è obbligatorio!"
            );
        }

        // Rimuove gli spazi iniziali e finali
        String trimmed = value.strip();

        if (trimmed.length() > 100) {
            throw new IllegalArgumentException(
                    fieldName + " non può superare 100 caratteri!"
            );
        }

        return trimmed;
    }
}