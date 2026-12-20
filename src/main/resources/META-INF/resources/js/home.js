// Recupera tutti i form utilizzati per modificare lo stato
const statusForms = document.querySelectorAll(".status-form");

// Associa un evento a ogni form
statusForms.forEach(form => {

    form.addEventListener("submit", async event => {

        // Impedisce il comportamento predefinito del form
        event.preventDefault();

        // Recupera le informazioni della permanenza
        const visitId = form.dataset.visitId;
        const currentStatus = form.dataset.currentStatus;

        // Recupera gli elementi HTML del form
        const select = form.querySelector("select");
        const button = form.querySelector("button");
        const message = form.querySelector(".status-message");

        // Recupera il nuovo stato selezionato dall'utente
        const newStatus = select.value;

        // Pulisce eventuali messaggi precedenti
        message.textContent = "";

        // Richiede conferma prima di registrare il ritiro
        if (newStatus === "COLLECTED") {

            const confirmed = window.confirm(
                "Confermi il ritiro del veicolo?"
            );

            if (!confirmed) {
                select.value = currentStatus;
                return;
            }
        }

        // Disabilita i controlli durante la richiesta
        button.disabled = true;
        select.disabled = true;

        try {

            // Invia la richiesta PATCH al backend
            const response = await fetch(
                `/api/visits/${visitId}/status`,
                {
                    method: "PATCH",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        status: newStatus
                    })
                }
            );

            // Controlla se il backend ha restituito un errore
            if (!response.ok) {

                const error = await response.json().catch(() => null);

                throw new Error(
                    error?.message || "Errore durante l'aggiornamento dello stato."
                );
            }

            // Ricarica la pagina per visualizzare i dati aggiornati
            window.location.reload();

        } catch (error) {

            // Mostra il messaggio di errore
            message.textContent = error.message;

            // Ripristina lo stato precedente nel menu
            select.value = currentStatus;

        } finally {

            // Riabilita i controlli al termine della richiesta
            button.disabled = false;
            select.disabled = false;
        }
    });
});