// Recupera gli elementi HTML del calendario
const dateInput = document.getElementById("search-date");
const calendarField = document.querySelector(".calendar-field");
const calendarToggle = document.getElementById("calendar-toggle");
const calendarPopup = document.getElementById("calendar-popup");
const calendarMonth = document.getElementById("calendar-month");
const calendarDays = document.getElementById("calendar-days");
const previousMonth = document.getElementById("previous-month");
const nextMonth = document.getElementById("next-month");

// Recupera la data corrente senza considerare l'orario
const today = new Date();
today.setHours(0, 0, 0, 0);

// Imposta inizialmente il primo giorno del mese corrente
let displayedMonth = new Date(
    today.getFullYear(),
    today.getMonth(),
    1
);

// Converte una data nel formato YYYY-MM-DD
function formatDateForInput(date) {

    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");

    return `${year}-${month}-${day}`;
}

// Impedisce l'inserimento di date future attraverso l'input
dateInput.max = formatDateForInput(today);


// Genera il contenuto del calendario
function renderCalendar() {

    const year = displayedMonth.getFullYear();
    const month = displayedMonth.getMonth();

    // Mostra il mese e l'anno in italiano
    calendarMonth.textContent = displayedMonth.toLocaleDateString(
        "it-IT",
        {
            month: "long",
            year: "numeric"
        }
    );

    // Elimina i giorni del mese visualizzato precedentemente
    calendarDays.replaceChildren();

    // Calcola il primo giorno del mese
    const firstDay = new Date(year, month, 1);

    // Imposta il lunedì come primo giorno della settimana
    const firstWeekday = (firstDay.getDay() + 6) % 7;

    // Calcola il numero di giorni del mese
    const daysInMonth = new Date(year, month + 1, 0).getDate();

    // Aggiunge gli spazi vuoti prima del primo giorno
    for (let i = 0; i < firstWeekday; i++) {

        const emptyCell = document.createElement("span");
        emptyCell.setAttribute("aria-hidden", "true");
        calendarDays.appendChild(emptyCell);
    }

    // Genera un pulsante per ogni giorno del mese
    for (let day = 1; day <= daysInMonth; day++) {

        const date = new Date(year, month, day);
        const formattedDate = formatDateForInput(date);

        const button = document.createElement("button");

        button.type = "button";
        button.textContent = day;

        button.setAttribute(
            "aria-label",
            date.toLocaleDateString("it-IT", {
                dateStyle: "full"
            })
        );

        // Disabilita le date future
        button.disabled = date > today;

        // Evidenzia il giorno corrente
        if (formattedDate === formatDateForInput(today)) {
            button.classList.add("today");
            button.setAttribute("aria-current", "date");
        }

        // Evidenzia la data selezionata
        if (formattedDate === dateInput.value) {
            button.classList.add("selected");
        }

        // Inserisce la data selezionata nel campo HTML
        button.addEventListener("click", () => {

            dateInput.value = formattedDate;

            closeCalendar();

            calendarToggle.focus();
        });

        calendarDays.appendChild(button);
    }

    // Impedisce di navigare verso mesi futuri
    nextMonth.disabled = new Date(year, month + 1, 1) > today;
}


// Apre il calendario
function openCalendar() {

    // Se è già presente una data valida, mostra il relativo mese
    if (dateInput.value && dateInput.validity.valid) {

        const selectedDate = new Date(dateInput.value + "T00:00:00");

        displayedMonth = new Date(
            selectedDate.getFullYear(),
            selectedDate.getMonth(),
            1
        );
    }

    renderCalendar();

    calendarPopup.hidden = false;
    calendarToggle.setAttribute("aria-expanded", "true");
    calendarToggle.setAttribute("aria-label", "Chiudi calendario");
}


// Chiude il calendario
function closeCalendar() {

    calendarPopup.hidden = true;
    calendarToggle.setAttribute("aria-expanded", "false");
    calendarToggle.setAttribute("aria-label", "Apri calendario");
}


// Gestisce l'apertura e la chiusura
calendarToggle.addEventListener("click", () => {

    if (calendarPopup.hidden) {
        openCalendar();
    } else {
        closeCalendar();
    }
});


// Passa al mese precedente
previousMonth.addEventListener("click", () => {

    displayedMonth = new Date(
        displayedMonth.getFullYear(),
        displayedMonth.getMonth() - 1,
        1
    );

    renderCalendar();
});


// Passa al mese successivo
nextMonth.addEventListener("click", () => {

    displayedMonth = new Date(
        displayedMonth.getFullYear(),
        displayedMonth.getMonth() + 1,
        1
    );

    renderCalendar();
});


// Aggiorna il calendario quando la data viene digitata manualmente
dateInput.addEventListener("change", () => {

    if (!calendarPopup.hidden) {
        openCalendar();
    }
});


// Chiude il calendario cliccando all'esterno
document.addEventListener("click", event => {

    if (!calendarField.contains(event.target)) {
        closeCalendar();
    }
});


// Permette di chiudere il calendario premendo Escape
document.addEventListener("keydown", event => {

    if (event.key === "Escape" && !calendarPopup.hidden) {

        closeCalendar();
        calendarToggle.focus();
    }
});


// Abilita il calendario personalizzato
calendarToggle.disabled = false;
calendarField.classList.add("is-ready");