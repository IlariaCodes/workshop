package org.workshop.persistence.enums;

public enum VisitReason {

    SERVICE("Tagliando"),
    MAINTENANCE("Manutenzione"),
    REPAIR("Riparazione"),
    TYRES("Pneumatici"),
    DIAGNOSTICS("Diagnostica"),
    BODYWORK("Carrozzeria"),
    INSPECTION("Controllo"),
    OTHER("Altro");

    // Descrizione del motivo in italiano
    private final String label;

    VisitReason(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}