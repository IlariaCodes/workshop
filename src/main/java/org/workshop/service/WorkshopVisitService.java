// Il service si occupa della logica applicativa, della validazione dei dati e della conversione delle entity in DTO
//Permanenze aperte, storico, ricerca per data, nuovo ingresso e cambio stato
//lavora con i dati dell'officina
package org.workshop.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.workshop.persistence.entity.WorkshopVisit;
import org.workshop.persistence.repository.WorkshopVisitRepository;
import org.workshop.service.model.WorkshopVisitDTO;
import org.workshop.service.model.VisitHistoryDTO;
import org.workshop.persistence.entity.Owner;
import org.workshop.persistence.entity.Vehicle;
import org.workshop.persistence.enums.VisitStatus;
import org.workshop.service.model.CreateVisitDTO;
import jakarta.persistence.LockModeType;
import org.workshop.service.model.UpdateStatusDTO;
import org.workshop.service.model.VehicleHistoryDTO;
import org.workshop.service.model.OwnerDTO;

import java.util.Optional;
import java.util.Arrays;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@ApplicationScoped
public class WorkshopVisitService {

    // Dipendenze necessarie al service
    private final WorkshopVisitRepository workshopVisitRepository;
    private final OwnerService ownerService;
    private final VehicleService vehicleService;

    // Dependency Injection attraverso il costruttore
    public WorkshopVisitService(
            WorkshopVisitRepository workshopVisitRepository,
            OwnerService ownerService,
            VehicleService vehicleService) {

        this.workshopVisitRepository = workshopVisitRepository;
        this.ownerService = ownerService;
        this.vehicleService = vehicleService;
    }


    // RICERCA DEI VEICOLI PRESENTI IN OFFICINA
    @Transactional
    public List<WorkshopVisitDTO> getCurrentVisits() { //dichiarazione del metodo che torna una lista

        List<WorkshopVisit> visits =
                workshopVisitRepository.findCurrentVisits(); // Delega al repository la ricerca nel database

        // Converte ogni entity in DTO e restituisce una lista (o lista vuota)
        return visits.stream()
                .map(this::toDTO)
                .toList();
    }


    // RICERCA DELLO STORICO PER TARGA
    @Transactional
    public List<VisitHistoryDTO> getHistoryByLicensePlate( //dichiarazione del metodo e tra parentesi parametro ricevuto per effettuare la ricerca
            String licensePlate) {

        // Riutilizza il metodo di validazione e normalizzazione della targa presente in VehicleService
        String normalized =
                vehicleService.normalizeLicensePlate(licensePlate);

        List<WorkshopVisit> visits =
                workshopVisitRepository.findHistoryByLicensePlate(normalized); // Delega al repository la ricerca dello storico

        // Converte le entity nel DTO dedicato allo storico
        return visits.stream()
                .map(this::toHistoryDTO)
                .toList();
    }


    // RICERCA DELLE PERMANENZE PER DATA
    @Transactional
    public List<WorkshopVisitDTO> getVisitsByDate(LocalDate date) { // Delega al repository la ricerca dello storico

        // Controlla che la data sia presente
        if (date == null) {
            throw new IllegalArgumentException(
                    "La data è obbligatoria!"
            );
        }

        // Definisce il fuso orario italiano
        ZoneId zone = ZoneId.of("Europe/Rome");

        // Impedisce la ricerca di date future
        if (date.isAfter(LocalDate.now(zone))) {
            throw new IllegalArgumentException(
                    "Non è possibile effettuare una ricerca per una data futura!"
            );
        }

        // Calcola l'inizio della giornata selezionata
        Instant startOfDay = date.atStartOfDay(zone).toInstant();

        // Calcola l'inizio della giornata successiva per considerare l'intera giornata selezionata
        Instant endOfDay = date.plusDays(1)
                .atStartOfDay(zone)
                .toInstant();

        // Recupera le permanenze nell'intervallo temporale
        List<WorkshopVisit> visits =
                workshopVisitRepository.findVisitsByDateRange( // Delega al repository la ricerca dello storico
                        startOfDay, endOfDay
                );

        // Converte le entity in DTO
        return visits.stream()
                .map(this::toDTO)
                .toList();
    }


// REGISTRAZIONE DI UN NUOVO INGRESSO
    @Transactional
    //EX: durante la registrazione posso creare un nuovo veicolo, nunovo proprietario, creazione della permanenza
    //se una di queste 3 fallisce voglio evitare di salvare soltanto una parte delle informazioni
    //transactional permette di annullare le modifiche se operazione fallisce

    public WorkshopVisitDTO createVisit(CreateVisitDTO request) { //dichiarazione del metodo e riceviamo un CreateVisitDTO, contenente i dati inseriti dall'utente

        // Controlla che la richiesta sia presente
        if (request == null) {
            throw new IllegalArgumentException(
                    "I dati della permanenza sono obbligatori!"
            );
        }

        // Controlla che siano presenti i dati del veicolo
        if (request.getVehicle() == null) {
            throw new IllegalArgumentException(
                    "I dati del veicolo sono obbligatori!"
            );
        }

        // Controlla che siano presenti i dati del proprietario
        if (request.getOwner() == null) {
            throw new IllegalArgumentException(
                    "I dati del proprietario sono obbligatori!"
            );
        }

        // Controlla che sia presente il motivo dell'ingresso
        if (request.getReason() == null) {
            throw new IllegalArgumentException(
                    "Il motivo dell'ingresso è obbligatorio!"
            );
        }

        // Recupera il veicolo esistente oppure ne crea uno nuovo
        Vehicle vehicle =
                vehicleService.getOrCreateVehicle(request.getVehicle());

        // Impedisce un nuovo ingresso se il veicolo ha già una permanenza aperta
        if (workshopVisitRepository.existsOpenVisit(vehicle.getId())) { //delega al repository che interroga il db
            throw new IllegalStateException(
                    "Il veicolo è già presente in officina!"
            );
        }

        // Recupera il proprietario esistente oppure ne crea uno nuovo
        Owner owner =
                ownerService.getOrCreateOwner(request.getOwner());

        // Crea una nuova permanenza con stato iniziale ARRIVED e data di ingresso corrispondente all'istante attuale (non ancora salvato nel db)
        WorkshopVisit visit = new WorkshopVisit(
                vehicle,
                owner,
                request.getReason(),
                VisitStatus.ARRIVED,
                Instant.now()
        );

        // Salva la nuova permanenza e sincronizza i dati con il database
        workshopVisitRepository.persistAndFlush(visit);

        // Converte l'entity in DTO e restituisce il risultato
        return toDTO(visit);
    }

    // MODIFICA DELLO STATO DI LAVORAZIONE
    @Transactional
    public Optional<WorkshopVisitDTO> updateStatus( //dichiarazione del metodo e tra parentesi i parametri
            Long id, UpdateStatusDTO request) {

        // Controlla che l'identificativo sia valido
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "L'identificativo della permanenza non è valido!"
            );
        }

        // Controlla che sia presente il nuovo stato
        if (request == null || request.getStatus() == null) {
            throw new IllegalArgumentException(
                    "Il nuovo stato è obbligatorio!"
            );
        }

        // Cerca la permanenza e la blocca durante la modifica
        Optional<WorkshopVisit> optionalVisit =
                workshopVisitRepository.findByIdOptional(
                        id, LockModeType.PESSIMISTIC_WRITE //tutela in caso di modifiche temporanee
                );

        // Se la permanenza non esiste, restituisce un Optional vuoto
        if (optionalVisit.isEmpty()) {
            return Optional.empty();
        }

        WorkshopVisit visit = optionalVisit.get();

        // Recupera lo stato attuale e quello richiesto
        VisitStatus currentStatus = visit.getStatus();
        VisitStatus newStatus = request.getStatus();

        // Impedisce di modificare una permanenza già conclusa
        if (currentStatus == VisitStatus.COLLECTED) {
            throw new IllegalStateException(
                    "Non è possibile modificare una permanenza conclusa!"
            );
        }

        // Se lo stato non cambia, restituisce i dati senza modificarli
        if (currentStatus == newStatus) {
            return Optional.of(toDTO(visit));
        }

        // Controlla che la transizione sia consentita
        if (!isTransitionAllowed(currentStatus, newStatus)) {
            throw new IllegalStateException(
                    "Transizione di stato non consentita!"
            );
        }

        // Aggiorna le date associate alla transizione
        updateDates(visit, currentStatus, newStatus);

        // Imposta il nuovo stato
        visit.setStatus(newStatus);

        // Converte l'entity aggiornata in DTO
        return Optional.of(toDTO(visit));
    }

    // Verifica se è consentito passare dallo stato attuale al nuovo stato richiesto
    private boolean isTransitionAllowed(
            VisitStatus currentStatus, VisitStatus newStatus) {

        return switch (currentStatus) {

            case ARRIVED ->
                    newStatus == VisitStatus.ACCEPTED;

            case ACCEPTED ->
                    newStatus == VisitStatus.ARRIVED
                            || newStatus == VisitStatus.IN_PROGRESS;

            case IN_PROGRESS ->
                    newStatus == VisitStatus.ACCEPTED
                            || newStatus == VisitStatus.READY;

            case READY ->
                    newStatus == VisitStatus.IN_PROGRESS
                            || newStatus == VisitStatus.COLLECTED;

            case COLLECTED -> false;
        };


    }

    // Restituisce gli stati selezionabili a partire dallo stato attuale
    public List<VisitStatus> getAvailableStatuses(VisitStatus currentStatus) {

        // Una permanenza conclusa non può più essere modificata
        if (currentStatus == VisitStatus.COLLECTED) {
            return List.of();
        }

        // Recupera tutti gli stati e mantiene soltanto lo stato attuale e quelli verso cui è consentita la transizione
        return Arrays.stream(VisitStatus.values()) //restituisce un array con tutti gli stati che hanno superato i filtri
                .filter(status ->
                        status == currentStatus
                                || isTransitionAllowed(currentStatus, status))
                .toList();
    }

    // Aggiorna le date in base alla transizione di stato
    private void updateDates(
            WorkshopVisit visit,
            VisitStatus currentStatus,
            VisitStatus newStatus) {

        // Recupera l'istante attuale
        Instant now = Instant.now();

        switch (newStatus) {

            case ARRIVED, ACCEPTED -> {
                // La lavorazione non è iniziata
                visit.setWorkStartDate(null);
                visit.setWorkEndDate(null);
            }

            case IN_PROGRESS -> {
                // Imposta l'inizio solo se la lavorazione viene avviata dallo stato ACCEPTED
                if (currentStatus == VisitStatus.ACCEPTED) {
                    visit.setWorkStartDate(now);
                }
                // Se il veicolo torna in lavorazione dallo stato READY, mantiene l'inizio originale e azzera la fine
                visit.setWorkEndDate(null);
            }

            case READY -> {
                // Registra la fine della lavorazione
                visit.setWorkEndDate(now);
            }

            case COLLECTED -> {
                // Registra la data di ritiro
                visit.setCollectionDate(now);
            }
        }


    }



    // METODI DI MAPPING

    // Converte l'entity WorkshopVisit nel DTO completo
    private WorkshopVisitDTO toDTO(WorkshopVisit visit) {

        return new WorkshopVisitDTO(
                visit.getId(),

                // Riutilizza il mapping di VehicleService
                vehicleService.toDTO(visit.getVehicle()),

                // Riutilizza il mapping di OwnerService
                ownerService.toDTO(visit.getOwner()),

                visit.getReason(),
                visit.getStatus(),
                visit.getEntryDate(),
                visit.getWorkStartDate(),
                visit.getWorkEndDate(),
                visit.getCollectionDate()
        );
    }

    // Converte l'entity WorkshopVisit nel DTO dedicato allo storico
    private VisitHistoryDTO toHistoryDTO(WorkshopVisit visit) {

        return new VisitHistoryDTO(
                vehicleService.toDTO(visit.getVehicle()),
                visit.getReason(),
                visit.getEntryDate(),
                visit.getWorkStartDate(),
                visit.getWorkEndDate(),
                visit.getCollectionDate()
        );
    }

    // Recupera lo storico insieme al proprietario dell'ultima permanenza
    @Transactional
    public VehicleHistoryDTO getVehicleHistoryWithLatestOwner(String licensePlate) {

        // Valida e normalizza la targa
        String normalized = vehicleService.normalizeLicensePlate(licensePlate);

        // Recupera le permanenze ordinate dalla più recente
        List<WorkshopVisit> visits =
                workshopVisitRepository.findHistoryByLicensePlate(normalized);

        // Se non ci sono permanenze, restituisce uno storico vuoto
        if (visits.isEmpty()) {
            return new VehicleHistoryDTO(List.of(), null);
        }

        // Recupera il proprietario della permanenza più recente
        OwnerDTO latestOwner = ownerService.toDTO(
                visits.get(0).getOwner()
        );

        // Converte tutte le permanenze nei rispettivi DTO
        List<VisitHistoryDTO> history = visits.stream()
                .map(this::toHistoryDTO)
                .toList();

        return new VehicleHistoryDTO(history, latestOwner);
    }
}