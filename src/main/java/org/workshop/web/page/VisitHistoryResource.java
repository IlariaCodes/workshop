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
import org.workshop.service.model.VisitHistoryDTO;
import org.workshop.service.model.VehicleHistoryDTO;
import org.workshop.service.model.OwnerDTO;

import java.util.List;

@Path("/visits/history")
@Produces(MediaType.TEXT_HTML)
public class VisitHistoryResource {

    private final Template visitHistory;
    private final WorkshopVisitService workshopVisitService;

    // Dependency Injection attraverso il costruttore
    public VisitHistoryResource(
            @Location("visit-history.qute.html") Template visitHistory,
            WorkshopVisitService workshopVisitService) {

        this.visitHistory = visitHistory;
        this.workshopVisitService = workshopVisitService;
    }

    // Mostra lo storico delle permanenze di un veicolo
    @GET
    @Blocking
    public TemplateInstance index(
            @QueryParam("licensePlate") String licensePlate) {

        List<VisitHistoryDTO> history = List.of();
        OwnerDTO latestOwner = null;

        String errorMessage = null;

        try {

            // Recupera lo storico e il proprietario dell'ultima permanenza
            VehicleHistoryDTO result = workshopVisitService
                    .getVehicleHistoryWithLatestOwner(licensePlate);

            history = result.getVisits();
            latestOwner = result.getLatestOwner();

        } catch (IllegalArgumentException e) {

            errorMessage = e.getMessage();
        }

        // Passa al template i risultati della ricerca
        return visitHistory
                .data("licensePlate", licensePlate == null ? "" : licensePlate)
                .data("history", history)
                .data("latestOwner", latestOwner)
                .data("errorMessage", errorMessage);
    }
}