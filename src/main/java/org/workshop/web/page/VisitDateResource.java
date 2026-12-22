package org.workshop.web.page;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import io.smallrye.common.annotation.Blocking;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.workshop.service.WorkshopVisitService;
import org.workshop.service.model.WorkshopVisitDTO;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Path("/visits/by-date")
@Produces(MediaType.TEXT_HTML)
public class VisitDateResource {

    private final Template visitsByDate;
    private final WorkshopVisitService workshopVisitService;

    // Dependency Injection attraverso il costruttore
    public VisitDateResource(
            @Location("visits-by-date.qute.html") Template visitsByDate,
            WorkshopVisitService workshopVisitService) {

        this.visitsByDate = visitsByDate;
        this.workshopVisitService = workshopVisitService;
    }

    // Mostra i veicoli presenti in officina nella data selezionata
    @GET
    @Blocking
    public TemplateInstance index(@QueryParam("date") String date) {

        List<WorkshopVisitDTO> visits = List.of();
        String errorMessage = null;

        try {

            // Controlla che la data sia stata inserita
            if (date == null || date.isBlank()) {
                throw new IllegalArgumentException("La data è obbligatoria!");
            }

            // Converte il parametro ricevuto in LocalDate
            LocalDate selectedDate = LocalDate.parse(date);

            // Recupera le permanenze attraverso il Service
            visits = workshopVisitService.getVisitsByDate(selectedDate);

        } catch (DateTimeParseException e) {

            errorMessage = "Il formato della data non è valido!";

        } catch (IllegalArgumentException e) {

            errorMessage = e.getMessage();
        }

        // Passa al template i risultati della ricerca
        return visitsByDate
                .data("selectedDate", date == null ? "" : date)
                .data("visits", visits)
                .data("errorMessage", errorMessage);
    }
}