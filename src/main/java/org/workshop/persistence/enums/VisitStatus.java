package org.workshop.persistence.enums;

public enum VisitStatus {

    ARRIVED("Arrivato"),
    ACCEPTED("Accettato"),
    IN_PROGRESS("In lavorazione"),
    READY("Pronto"),
    COLLECTED("Ritirato");

    // Descrizione dello stato in italiano
    private final String label;

    VisitStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}