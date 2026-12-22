package org.workshop.web.resource;

import io.smallrye.common.annotation.Blocking;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;
import org.workshop.service.ExcelExportService;
import org.workshop.service.model.ErrorDTO;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;

@Path("/api/visits/export")
public class ExcelExportResource {

    private static final Logger LOG =
            Logger.getLogger(ExcelExportResource.class);

    private static final String EXCEL_MEDIA_TYPE = //indichiamo che il contenuto della risposta è .xlsx
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private final ExcelExportService excelExportService;

    // Dependency Injection attraverso il costruttore
    public ExcelExportResource(ExcelExportService excelExportService) {
        this.excelExportService = excelExportService;
    }

    // Scarica il file Excel dei veicoli presenti in officina
    @GET
    @Blocking
    @Produces(EXCEL_MEDIA_TYPE)
    public Response exportCurrentVisits() {

        try {

            // Genera il documento Excel attraverso il Service
            byte[] file = excelExportService.exportCurrentVisits();

            // Recupera la data corrente italiana
            LocalDate today = LocalDate.now(ZoneId.of("Europe/Rome"));

            // Costruisce il nome del file
            String fileName = "workshop_veicoli_presenti_"
                    + today + ".xlsx";

            // Restituisce il documento come file da scaricare
            return Response.ok(file, EXCEL_MEDIA_TYPE)
                    .header(
                            "Content-Disposition",
                            "attachment; filename=\"" + fileName + "\""
                    )
                    .header("Cache-Control", "no-store")
                    .build();

        } catch (IOException e) {

            // Registra l'errore nel log dell'applicazione
            LOG.error("Errore durante l'esportazione Excel", e);

            // Restituisce un messaggio di errore al client
            return Response
                    .status(Response.Status.INTERNAL_SERVER_ERROR)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(new ErrorDTO("Impossibile generare il file Excel."))
                    .build();
        }
    }
}