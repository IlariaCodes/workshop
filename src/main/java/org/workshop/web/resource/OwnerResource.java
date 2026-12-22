//CERCA UN PROPRIETARIO ATTRAVERSO IL CF
package org.workshop.web.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.workshop.service.OwnerService;
import org.workshop.service.model.ErrorDTO;
import org.workshop.service.model.OwnerDTO;

import java.util.Optional;

//CERCA UN PROPRIETARIO ATTRAVERSO IL CF
@Path("/api/owners")  //Definisce il percorso principale della resource
@Produces(MediaType.APPLICATION_JSON) //Indica che la risposta sarà in formato JSON
public class OwnerResource {

    private final OwnerService ownerService;

    // Dependency Injection attraverso il costruttore
    public OwnerResource(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    // Ricerca un proprietario attraverso il codice fiscale
    @GET  //Indica che il metodo gestisce richieste HTTP GET
    @Path("/{fiscalCode}")
    public Response getByFiscalCode( //Aggiunge un parametro dinamico all'URL
            @PathParam("fiscalCode") String fiscalCode) { //Associa il valore presente nell'URL al parametro Java

        try {

            // Delega al service la validazione e la ricerca
            Optional<OwnerDTO> optionalOwner =
                    ownerService.getByFiscalCode(fiscalCode);

            // Se il proprietario non esiste, restituisce HTTP 404
            if (optionalOwner.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorDTO("Proprietario non trovato!"))
                        .build();
            }

            // Se il proprietario esiste, restituisce HTTP 200
            return Response.ok(optionalOwner.get()).build();

        } catch (IllegalArgumentException e) {

            // Se i dati in ingresso non sono validi, restituisce HTTP 400
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorDTO(e.getMessage()))
                    .build();
        }
    }
}