//	Ricerca, recupero, creazione e aggiornamento dei recapiti
package org.workshop.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.workshop.persistence.entity.Owner;
import org.workshop.persistence.repository.OwnerRepository;
import org.workshop.service.model.OwnerDTO;
import org.workshop.service.model.OwnerRequestDTO;

import java.util.Locale;
import java.util.Optional;

@ApplicationScoped
public class OwnerService {

    private final OwnerRepository ownerRepository;

    // Dependency Injection attraverso il costruttore
    public OwnerService(OwnerRepository ownerRepository) {  //il service ha bisogno del repository per interrogare il database
        this.ownerRepository = ownerRepository;
    }


    // RICERCA DEL PROPRIETARIO attraverso codice fiscale
    @Transactional
    public Optional<OwnerDTO> getByFiscalCode(String fiscalCode) { //dichiarazione del metodo e tra parentesi parametro ricevuto per effettuare la ricerca

        // Valida e normalizza il codice fiscale
        String normalized = normalizeFiscalCode(fiscalCode);

        // Delega al repository la ricerca nel database
        Optional<Owner> optionalOwner =
                ownerRepository.findByFiscalCode(normalized);

        if (optionalOwner.isPresent()) {
            return Optional.of(toDTO(optionalOwner.get()));
        }

        return Optional.empty();
    }


    // RECUPERO O CREAZIONE DEL PROPRIETARIO
    @Transactional
    public Owner getOrCreateOwner(OwnerRequestDTO request) { //dichiarazione del metodo e riceviamo un OwnerRequestDTO, contenente i dati inseriti dall'utente

        if (request == null) {
            throw new IllegalArgumentException(
                    "I dati del proprietario sono obbligatori!"
            );
        }

        // Validazione dei dati ricevuti
        String firstName = validateRequiredText(
                request.getFirstName(), "Il nome", 100);

        String lastName = validateRequiredText(
                request.getLastName(), "Il cognome", 100);

        String fiscalCode = normalizeFiscalCode(
                request.getFiscalCode());

        String phoneNumber = validateRequiredText(
                request.getPhoneNumber(), "Il numero di telefono", 25);

        String address = validateRequiredText(
                request.getAddress(), "L'indirizzo", 255);

        // Verifica se il proprietario è già registrato
        Optional<Owner> optionalOwner =
                ownerRepository.findByFiscalCode(fiscalCode); // Delega al repository la ricerca nel database

        if (optionalOwner.isPresent()) {

            Owner owner = optionalOwner.get();

            // Controlla la coerenza dei dati anagrafici
            if (!owner.getFirstName().equalsIgnoreCase(firstName)
                    || !owner.getLastName().equalsIgnoreCase(lastName)) {

                throw new IllegalArgumentException(
                        "Nome e cognome non corrispondono "
                                + "al proprietario già registrato!"
                );
            }

            // Aggiorna i recapiti del proprietario esistente
            owner.setPhoneNumber(phoneNumber);
            owner.setAddress(address);

            return owner;
        }

        // Se il proprietario non esiste, crea una nuova entity (ancora non è stato salvato nel db)
        Owner owner = new Owner(
                firstName,
                lastName,
                fiscalCode,
                phoneNumber,
                address
        );

        // Salva il nuovo proprietario nel database
        ownerRepository.persist(owner);

        return owner;
    }


    // VALIDAZIONE E NORMALIZZAZIONE
    // Valida e normalizza il codice fiscale
    private String normalizeFiscalCode(String fiscalCode) {

        if (fiscalCode == null || fiscalCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Il codice fiscale è obbligatorio!"
            );
        }

        // Rimuove gli spazi iniziali e finali
        String trimmed = fiscalCode.strip();

        // Controlla che contenga 16 caratteri alfanumerici
        if (!trimmed.matches("[A-Za-z0-9]{16}")) {
            throw new IllegalArgumentException(
                    "Il codice fiscale deve contenere 16 caratteri alfanumerici!"
            );
        }

        // Normalizza il codice fiscale in maiuscolo
        return trimmed.toUpperCase(Locale.ROOT);
    }

    // Controlla che un campo sia obbligatorio e rispetti la lunghezza massima consentita
    private String validateRequiredText(
            String value, String fieldName, int maxLength) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " è obbligatorio!"
            );
        }

        // Rimuove gli spazi iniziali e finali
        String trimmed = value.strip();

        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(
                    fieldName + " non può superare "
                            + maxLength + " caratteri!"
            );
        }

        return trimmed;
    }


    // MAPPING
    // Converte l'entity Owner nel corrispondente DTO
    public OwnerDTO toDTO(Owner owner) {

        return new OwnerDTO(
                owner.getFirstName(),
                owner.getLastName(),
                owner.getFiscalCode(),
                owner.getPhoneNumber(),
                owner.getAddress()
        );
    }
}