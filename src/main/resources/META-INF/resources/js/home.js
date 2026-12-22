// Recupera il popup di conferma
const collectionDialog = document.getElementById("collection-dialog");

// Mostra il popup e attende la scelta dell'utente
function confirmCollection() {

    return new Promise(resolve => {

        // Imposta l'annullamento come scelta predefinita
        collectionDialog.returnValue = "cancel";

        // Recupera la scelta effettuata alla chiusura
        collectionDialog.addEventListener("close", () => {

            resolve(collectionDialog.returnValue === "confirm");

        }, { once: true });

        // Apre il popup modale
        collectionDialog.showModal();
    });
}

// Recupera tutti i menu di modifica dello stato
const statusDropdowns = document.querySelectorAll(".status-dropdown");

// Gestisce ogni menu separatamente
statusDropdowns.forEach(dropdown => {

    const visitId = dropdown.dataset.visitId;

    const trigger = dropdown.querySelector("summary");
    const options = dropdown.querySelectorAll(".status-option");

    const message = dropdown
        .closest(".status-control")
        .querySelector(".status-message");

    // Indica se è già in corso un aggiornamento
    let saving = false;

    // Impedisce di riaprire il menu durante il salvataggio
    trigger.addEventListener("click", event => {

        if (saving) {
            event.preventDefault();
        }
    });

    // Gestisce la selezione di un nuovo stato
    options.forEach(option => {

        option.addEventListener("click", async () => {

            if (saving) {
                return;
            }

            // Recupera il nuovo stato selezionato
            const newStatus = option.dataset.status;

            // Chiude il menu
            dropdown.open = false;

            // Pulisce eventuali messaggi precedenti
            message.textContent = "";

            // Richiede conferma per il ritiro del veicolo
            // Richiede conferma per il ritiro del veicolo
            if (newStatus === "COLLECTED") {

                const confirmed = await confirmCollection();

                if (!confirmed) {
                    trigger.focus();
                    return;
                }
            }

            // Impedisce aggiornamenti multipli
            saving = true;

            trigger.setAttribute("aria-disabled", "true");

            options.forEach(button => {
                button.disabled = true;
            });

            message.textContent = "Salvataggio in corso...";

            try {

                // Aggiorna automaticamente lo stato attraverso l'API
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

                // Gestisce eventuali errori restituiti dal backend
                if (!response.ok) {

                    const error = await response.json().catch(() => null);

                    throw new Error(
                        error?.message ||
                        "Errore durante l'aggiornamento dello stato."
                    );
                }

                // Mostra lo stato e le date aggiornati
                window.location.reload();

            } catch (error) {

                // In caso di errore mantiene lo stato precedente
                message.textContent = error.message;

                saving = false;

                trigger.removeAttribute("aria-disabled");

                options.forEach(button => {
                    button.disabled = false;
                });
            }
        });
    });

    // Chiude gli altri menu quando ne viene aperto uno
    dropdown.addEventListener("toggle", () => {

        if (dropdown.open) {

            statusDropdowns.forEach(otherDropdown => {

                if (otherDropdown !== dropdown) {
                    otherDropdown.open = false;
                }
            });
        }
    });
});


// Chiude i menu cliccando all'esterno
document.addEventListener("click", event => {

    statusDropdowns.forEach(dropdown => {

        if (!dropdown.contains(event.target)) {
            dropdown.open = false;
        }
    });
});