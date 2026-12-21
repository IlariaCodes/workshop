package org.workshop.web.page;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.workshop.persistence.enums.VisitReason;

@Path("/visits/new")
@Produces(MediaType.TEXT_HTML)
public class CreateVisitResource {

    private final Template createVisit;

    // Dependency Injection attraverso il costruttore
    public CreateVisitResource(
            @Location("create-visit.qute.html") Template createVisit) {
        this.createVisit = createVisit;
    }

    // Mostra la pagina per registrare un nuovo ingresso
    @GET
    public TemplateInstance index() {

        // Passa al template tutti i motivi di ingresso consentiti
        return createVisit.data("reasons", VisitReason.values());
    }
}