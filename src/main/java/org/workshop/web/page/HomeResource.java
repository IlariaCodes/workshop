package org.workshop.web.page;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import io.smallrye.common.annotation.Blocking;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.workshop.service.WorkshopVisitService;
import org.workshop.service.model.WorkshopVisitDTO;

import org.workshop.persistence.enums.VisitStatus;
import java.util.HashMap;
import java.util.Map;

import java.util.List;

@Path("/")
@Produces(MediaType.TEXT_HTML) //	Indica che restisce un  HTML al browser
public class HomeResource {

    private final Template home;
    private final WorkshopVisitService workshopVisitService;

    // Dependency Injection attraverso il costruttore
    public HomeResource(
            @Location("home.qute.html") Template home, //	Identifica il file HTML da utilizzare
            WorkshopVisitService workshopVisitService) {

        this.home = home;
        this.workshopVisitService = workshopVisitService;
    }

    // Visualizza la home page dell'officina
    @GET
    @Blocking
    public TemplateInstance index() {

        // Recupera tutte le permanenze ancora aperte
        List<WorkshopVisitDTO> visits =
                workshopVisitService.getCurrentVisits();

        // Associa a ogni ID di permanenza la lista degli stati consentiti
        Map<Long, List<VisitStatus>> availableStatuses = new HashMap<>();

        // Recupera gli stati selezionabili per ogni permanenza
        for (WorkshopVisitDTO visit : visits) {

            availableStatuses.put(
                    visit.getId(),
                    workshopVisitService.getAvailableStatuses(visit.getStatus())
            );
        }

        // Passa al template Qute tutti i dati necessari
        return home
                .data("visits", visits) //elenco delle permanenze aperte
                .data("visitCount", visits.size()) //numero di permannenze aperte
                .data("availableStatuses", availableStatuses); //stati selezionati per ciascuna permanenza
    }
}