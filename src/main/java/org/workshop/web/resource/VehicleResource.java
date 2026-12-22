//CERCA UN VEICOLO ATTRAVERSO LA TARGA
package org.workshop.web.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.workshop.service.VehicleService;
import org.workshop.service.model.ErrorDTO;
import org.workshop.service.model.VehicleDTO;

import java.util.Optional;

@Path("/api/vehicles")
@Produces(MediaType.APPLICATION_JSON) //Indica che la risposta sarà in formato JSON
public class VehicleResource {

    private final VehicleService vehicleService;

    // Dependency Injection attraverso il costruttore
    public VehicleResource(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    // Ricerca un veicolo attraverso la targa
    @GET
    @Path("/{licensePlate}") //Aggiunge un parametro dinamico all'URL
    public Response getByLicensePlate(
            @PathParam("licensePlate") String licensePlate) {

        try {

            // Delega al service la validazione e la ricerca
            Optional<VehicleDTO> optionalVehicle =
                    vehicleService.getByLicensePlate(licensePlate);

            // Se il veicolo non esiste, restituisce HTTP 404
            if (optionalVehicle.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorDTO("Veicolo non trovato!"))
                        .build();
            }

            // Se il veicolo esiste, restituisce HTTP 200
            return Response.ok(optionalVehicle.get()).build();

        } catch (IllegalArgumentException e) {

            // Se la targa non è valida, restituisce HTTP 400
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorDTO(e.getMessage()))
                    .build();
        }
    }
}