package org.workshop.service.model;

// DTO utilizzato per restituire i messaggi di errore al client
public class ErrorDTO {

    private String message;

    // Costruttore vuoto
    public ErrorDTO() {
    }

    // Costruttore completo
    public ErrorDTO(String message) {
        this.message = message;
    }

    // Getter e Setter

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}