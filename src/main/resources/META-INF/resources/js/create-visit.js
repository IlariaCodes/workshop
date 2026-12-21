// Recupera il form di registrazione
const form = document.getElementById("create-visit-form");

// Recupera gli elementi per la gestione del salvataggio
const button = form.querySelector('button[type="submit"]');
const message = document.getElementById("form-message");

// Gestisce l'invio del form
form.addEventListener("submit", async event => {

    // Impedisce l'invio tradizionale del form
    event.preventDefault();

    // Recupera tutti i valori inseriti dall'utente
    const formData = new FormData(form);

    // Costruisce l'oggetto da inviare al backend
    const request = {

        vehicle: {
            licensePlate: formData.get("licensePlate"),
            brand: formData.get("brand"),
            model: formData.get("model")
        },

        owner: {
            firstName: formData.get("firstName"),
            lastName: formData.get("lastName"),
            fiscalCode: formData.get("fiscalCode"),
            phoneNumber: formData.get("phoneNumber"),
            address: formData.get("address")
        },

        reason: formData.get("reason")
    };

    // Pulisce eventuali messaggi precedenti
    message.textContent = "";

    // Impedisce invii multipli durante il salvataggio
    button.disabled = true;

    try {

        // Invia i dati all'API REST
        const response = await fetch("/api/visits", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(request)
        });

        // Controlla se il backend ha restituito un errore
        if (!response.ok) {

            const error = await response.json().catch(() => null);

            throw new Error(
                error?.message || "Errore durante la registrazione."
            );
        }

        // Se la registrazione ha successo, torna alla Home
        window.location.href = "/";

    } catch (error) {

        // Mostra il messaggio di errore senza perdere i dati del form
        message.textContent = error.message;

    } finally {

        // Riabilita il pulsante
        button.disabled = false;
    }
});


//RICERCA DEL VEICOLO
// Recupera gli elementi necessari alla ricerca del veicolo
const findVehicleButton = document.getElementById("find-vehicle");
const licensePlateInput = document.getElementById("licensePlate");
const vehicleSearchMessage = document.getElementById("vehicle-search-message");

// Gestisce la ricerca di un veicolo attraverso la targa
findVehicleButton.addEventListener("click", async () => {

    // Recupera e normalizza la targa inserita
    const licensePlate = licensePlateInput.value.trim().toUpperCase();

    vehicleSearchMessage.textContent = "";

    // Controlla che la targa sia stata inserita
    if (!licensePlate) {
        vehicleSearchMessage.textContent = "Inserisci una targa!";
        return;
    }

    findVehicleButton.disabled = true;

    try {

        // Interroga l'API REST per cercare il veicolo
        const response = await fetch(
            `/api/vehicles/${encodeURIComponent(licensePlate)}`
        );

        // Se il veicolo non esiste, consente la compilazione manuale
        if (response.status === 404) {

            vehicleSearchMessage.textContent =
                "Veicolo non registrato. Compila i dati manualmente.";

            return;
        }

        // Gestisce eventuali altri errori
        if (!response.ok) {

            const error = await response.json().catch(() => null);

            throw new Error(
                error?.message || "Errore durante la ricerca del veicolo."
            );
        }

        // Converte la risposta JSON in un oggetto JavaScript
        const vehicle = await response.json();

        // Evita di compilare i campi se nel frattempo è cambiata la targa
        if (licensePlateInput.value.trim().toUpperCase() !== licensePlate) {
            return;
        }

        // Compila automaticamente i campi del veicolo
        document.getElementById("brand").value = vehicle.brand;
        document.getElementById("model").value = vehicle.model;

        vehicleSearchMessage.textContent = "Veicolo già registrato.";

    } catch (error) {

        vehicleSearchMessage.textContent = error.message;

    } finally {

        findVehicleButton.disabled = false;
    }
});


//RICERCA PROPRIETARIO
// Recupera gli elementi necessari alla ricerca del proprietario
const findOwnerButton = document.getElementById("find-owner");
const fiscalCodeInput = document.getElementById("fiscalCode");
const ownerSearchMessage = document.getElementById("owner-search-message");

// Gestisce la ricerca del proprietario attraverso il codice fiscale
findOwnerButton.addEventListener("click", async () => {

    // Recupera e normalizza il codice fiscale inserito
    const fiscalCode = fiscalCodeInput.value.trim().toUpperCase();

    ownerSearchMessage.textContent = "";

    // Controlla che il codice fiscale sia stato inserito
    if (!fiscalCode) {

        ownerSearchMessage.textContent = "Inserisci il codice fiscale!";

        return;
    }

    // Disabilita il pulsante durante la ricerca
    findOwnerButton.disabled = true;

    try {

        // Interroga l'API REST per cercare il proprietario
        const response = await fetch(
            `/api/owners/${encodeURIComponent(fiscalCode)}`
        );

        // Se il proprietario non esiste, consente la compilazione manuale
        if (response.status === 404) {

            ownerSearchMessage.textContent =
                "Proprietario non registrato. Compila i dati manualmente.";

            return;
        }

        // Gestisce eventuali altri errori
        if (!response.ok) {

            const error = await response.json().catch(() => null);

            throw new Error(
                error?.message || "Errore durante la ricerca del proprietario."
            );
        }

        // Converte la risposta JSON in un oggetto JavaScript
        const owner = await response.json();

        // Controlla che il codice fiscale non sia cambiato durante la ricerca
        if (fiscalCodeInput.value.trim().toUpperCase() !== fiscalCode) {
            return;
        }

        // Compila automaticamente i dati del proprietario
        document.getElementById("firstName").value = owner.firstName;
        document.getElementById("lastName").value = owner.lastName;
        document.getElementById("phoneNumber").value = owner.phoneNumber;
        document.getElementById("address").value = owner.address;

        ownerSearchMessage.textContent = "Proprietario già registrato.";

    } catch (error) {

        // Mostra il messaggio di errore
        ownerSearchMessage.textContent = error.message;

    } finally {

        // Riabilita il pulsante al termine della ricerca
        findOwnerButton.disabled = false;
    }
});