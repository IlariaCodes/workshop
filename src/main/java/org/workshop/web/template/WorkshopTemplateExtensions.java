//Per la formattazione d ei dati
package org.workshop.web.template;

import io.quarkus.qute.TemplateExtension;
import org.workshop.persistence.enums.VisitReason;
import org.workshop.persistence.enums.VisitStatus;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@TemplateExtension(namespace = "workshop")
public class WorkshopTemplateExtensions {

    // Formato utilizzato per visualizzare le date in orario italiano
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
                    .withZone(ZoneId.of("Europe/Rome"));

    // Converte un Instant in una data leggibile dall'utente
    public static String formatDate(Instant date) {

        if (date == null) {
            return "-";
        }

        return DATE_FORMATTER.format(date);
    }

    public static String statusLabel(VisitStatus status) {
        return status.getLabel();
    }

    public static String reasonLabel(VisitReason reason) {
        return reason.getLabel();
    }


}