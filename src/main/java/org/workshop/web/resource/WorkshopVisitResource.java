//Recupero dei veicoli presenti in officina
// RICERCA DELLO STORICO PER TARGA
// RICERCA DELLE PERMANENZE PER DATA
// REGISTRAZIONE DI UN NUOVO INGRESSO
// MODIFICA DELLO STATO DI LAVORAZIONE
package org.workshop.web.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.workshop.service.WorkshopVisitService;
import org.workshop.service.model.WorkshopVisitDTO;
import jakarta.ws.rs.QueryParam;
import org.workshop.service.model.ErrorDTO;
import org.workshop.service.model.VisitHistoryDTO;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Consumes;
import org.workshop.service.model.CreateVisitDTO;
import org.hibernate.exception.ConstraintViolationException;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.PathParam;
import org.workshop.service.model.UpdateStatusDTO;

import java.util.Optional;

import java.util.List;

@Path("/api/visits")
@Produces(MediaType.APPLICATION_JSON) //@Produces	Formato dei dati restituiti al client
public class WorkshopVisitResource {

    private final WorkshopVisitService workshopVisitService;

    // Dependency Injection attraverso il costruttore
    public WorkshopVisitResource(
            WorkshopVisitService workshopVisitService) {

        this.workshopVisitService = workshopVisitService;
    }


    // RICERCA DEI VEICOLI PRESENTI IN OFFICINA
    @GET
    @Path("/current") //aggiunge un parametro all'URL
    public Response getCurrentVisits() {

        // Delega al service il recupero dei dati
        List<WorkshopVisitDTO> visits =
                workshopVisitService.getCurrentVisits();

        // Restituisce HTTP 200 con la lista delle permanenze
        return Response.ok(visits).build();
    }



// RICERCA DELLO STORICO PER TARGA
    @GET
    @Path("/history")
    public Response getHistoryByLicensePlate(
            @QueryParam("licensePlate") String licensePlate) { // @QueryParam Filtra o ricercare risorse

        try {

            // Delega al service la validazione della targa e il recupero dello storico
            List<VisitHistoryDTO> visits =
                    workshopVisitService.getHistoryByLicensePlate(licensePlate);

            // Restituisce HTTP 200 con lo storico del veicolo
            return Response.ok(visits).build();

        } catch (IllegalArgumentException e) {

            // Se la targa non è valida, restituisce HTTP 400
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorDTO(e.getMessage()))
                    .build();
        }
    }


// RICERCA DELLE PERMANENZE PER DATA
    @GET
    public Response getVisitsByDate(
            @QueryParam("date") String date) {

        try {

            // Converte il parametro stringa  ricevuto in LocalDate
            LocalDate selectedDate = null;

            if (date != null && !date.isBlank()) {
                selectedDate = LocalDate.parse(date);
            }

            // Delega al service la validazione della data e la ricerca delle permanenze
            List<WorkshopVisitDTO> visits =
                    workshopVisitService.getVisitsByDate(selectedDate);

            // Restituisce HTTP 200 con le permanenze trovate
            return Response.ok(visits).build();

        } catch (DateTimeParseException e) {

            // Gestisce le date con formato errato o inesistenti
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorDTO(
                            "La data deve essere valida e nel formato YYYY-MM-DD!"
                    ))
                    .build();

        } catch (IllegalArgumentException e) {

            // Gestisce gli errori di validazione rilevati dal service
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorDTO(e.getMessage()))
                    .build();
        }
    }


// REGISTRAZIONE DI UN NUOVO INGRESSO
    @POST
    @Consumes(MediaType.APPLICATION_JSON) //@Consumes	Formato dei dati ricevuti dal client
    public Response createVisit(CreateVisitDTO request) {

        try {

            // Delega al service la registrazione della permanenza
            WorkshopVisitDTO visit =
                    workshopVisitService.createVisit(request);

            // Restituisce HTTP 201 con i dati della nuova permanenza
            return Response.status(Response.Status.CREATED)
                    .entity(visit)
                    .build();

        } catch (IllegalArgumentException e) {

            // Dati in ingresso non validi: HTTP 400
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorDTO(e.getMessage()))
                    .build();

        } catch (IllegalStateException e) {

            // Veicolo già presente in officina: HTTP 409
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ErrorDTO(e.getMessage()))
                    .build();

        } catch (ConstraintViolationException e) {

            // Gestisce la violazione dell'indice univoco anche in caso di richieste contemporanee
            if ("uq_vehicle_open_visit".equals(e.getConstraintName())) {

                return Response.status(Response.Status.CONFLICT)
                        .entity(new ErrorDTO(
                                "Il veicolo è già presente in officina!"
                        ))
                        .build();
            }

            // Non nasconde eventuali altre violazioni del database
            throw e;
        }
    }


// MODIFICA DELLO STATO DI LAVORAZIONE
    @PATCH
    @Path("/{id}/status")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateStatus(
            @PathParam("id") String id,
            UpdateStatusDTO request) {

        try {

            // Converte l'identificativo ricevuto nell'URL in Long
            Long visitId = Long.valueOf(id);

            // Delega al service la modifica dello stato
            Optional<WorkshopVisitDTO> optionalVisit =
                    workshopVisitService.updateStatus(visitId, request);

            // Se la permanenza non esiste, restituisce HTTP 404
            if (optionalVisit.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorDTO("Permanenza non trovata!"))
                        .build();
            }

            // Restituisce HTTP 200 con la permanenza aggiornata
            return Response.ok(optionalVisit.get()).build();

        } catch (NumberFormatException e) {

            // Identificativo non numerico: HTTP 400
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorDTO(
                            "L'identificativo della permanenza non è valido!"
                    ))
                    .build();

        } catch (IllegalArgumentException e) {

            // Dati in ingresso non validi: HTTP 400
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorDTO(e.getMessage()))
                    .build();

        } catch (IllegalStateException e) {

            // Transizione di stato non consentita: HTTP 409
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ErrorDTO(e.getMessage()))
                    .build();
        }
    }
}
