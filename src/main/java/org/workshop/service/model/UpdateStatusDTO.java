// DTO per quando l'utente vorrà modificare lo stato di una permanenza in officina.
package org.workshop.service.model;

import org.workshop.persistence.enums.VisitStatus;

public class UpdateStatusDTO {

    private VisitStatus status;

    // Costruttore vuoto
    public UpdateStatusDTO() {
    }

    // Costruttore completo
    public UpdateStatusDTO(VisitStatus status) {
        this.status = status;
    }

    // Getter e Setter

    public VisitStatus getStatus() {
        return status;
    }

    public void setStatus(VisitStatus status) {
        this.status = status;
    }
}
