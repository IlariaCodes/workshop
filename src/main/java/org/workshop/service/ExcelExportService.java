//Si occupa della gestione del documento:
//- Riceve i DTO.
//- Crea il documento Excel.
//- Inserisce righe e colonne.
//- Formatta le celle.

package org.workshop.service;

import jakarta.enterprise.context.ApplicationScoped;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.workshop.service.model.WorkshopVisitDTO;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFColor;

@ApplicationScoped
public class ExcelExportService {

    private final WorkshopVisitService workshopVisitService;

    // Dependency Injection attraverso il costruttore
    public ExcelExportService(WorkshopVisitService workshopVisitService) {
        this.workshopVisitService = workshopVisitService;
    }

    // Genera il file Excel delle permanenze ancora aperte
    public byte[] exportCurrentVisits() throws IOException {

        // Recupera i veicoli attualmente presenti in officina
        List<WorkshopVisitDTO> visits =
                workshopVisitService.getCurrentVisits();

        // Crea il documento Excel e lo salva in  memoria (no sul disco del server)
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            // Crea un foglio di lavoro
            Sheet sheet = workbook.createSheet("Veicoli presenti");

            // Definisce le intestazioni delle colonne
            String[] headers = {
                    "Targa",
                    "Marca",
                    "Modello",
                    "Nome",
                    "Cognome",
                    "Codice fiscale",
                    "Telefono",
                    "Indirizzo",
                    "Motivo ingresso",
                    "Stato",
                    "Data ingresso",
                    "Inizio lavorazione",
                    "Fine lavorazione",
                    "Data ritiro"
            };

            // Crea la prima riga del foglio
            // Definisce lo stile grafico delle intestazioni
            CellStyle headerStyle = workbook.createCellStyle();

// Imposta il colore blu petrolio della nostra palette
            headerStyle.setFillForegroundColor(
                    new XSSFColor(new byte[]{0x37, 0x53, 0x5C})
            );

            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

// Imposta il carattere bianco e in grassetto
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            headerStyle.setFont(headerFont);

// Crea la prima riga del foglio
            Row headerRow = sheet.createRow(0);
            headerRow.setHeightInPoints(24);

// Inserisce e personalizza le intestazioni
            for (int i = 0; i < headers.length; i++) {

                Cell cell = headerRow.createCell(i);

                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Definisce il formato delle celle contenenti le date
            CellStyle dateStyle = workbook.createCellStyle();

            dateStyle.setDataFormat(
                    workbook.createDataFormat()
                            .getFormat("dd/mm/yyyy hh:mm:ss")
            );

            // Le permanenze vengono inserite dalla seconda riga
            int rowIndex = 1;

            for (WorkshopVisitDTO visit : visits) {

                // Crea una nuova riga per ogni permanenza
                Row row = sheet.createRow(rowIndex++);

                // Dati del veicolo
                row.createCell(0).setCellValue(visit.getVehicle().getLicensePlate());
                row.createCell(1).setCellValue(visit.getVehicle().getBrand());
                row.createCell(2).setCellValue(visit.getVehicle().getModel());

                // Dati del proprietario
                row.createCell(3).setCellValue(visit.getOwner().getFirstName());
                row.createCell(4).setCellValue(visit.getOwner().getLastName());
                row.createCell(5).setCellValue(visit.getOwner().getFiscalCode());
                row.createCell(6).setCellValue(visit.getOwner().getPhoneNumber());
                row.createCell(7).setCellValue(visit.getOwner().getAddress());

                // Dati della permanenza
                row.createCell(8).setCellValue(visit.getReason().getLabel());
                row.createCell(9).setCellValue(visit.getStatus().getLabel());

                // Date della permanenza
                writeDateCell(row, 10, visit.getEntryDate(), dateStyle);
                writeDateCell(row, 11, visit.getWorkStartDate(), dateStyle);
                writeDateCell(row, 12, visit.getWorkEndDate(), dateStyle);
                writeDateCell(row, 13, visit.getCollectionDate(), dateStyle);
            }


            // Definisce la larghezza delle colonne
            int[] columnWidths = {
                    14, 18, 18, 18, 18, 20, 19,
                    35, 22, 20, 24, 24, 24, 24
            };

            for (int i = 0; i < columnWidths.length; i++) {
                sheet.setColumnWidth(i, columnWidths[i] * 256);
            }

// Mantiene visibile l'intestazione durante lo scorrimento
            sheet.createFreezePane(0, 1);

// Aggiunge i filtri alle colonne se sono presenti dei dati
            if (rowIndex > 1) {
                sheet.setAutoFilter(
                        new CellRangeAddress(
                                0,
                                rowIndex - 1,
                                0,
                                headers.length - 1
                        )
                );
            }

            // Scrive il documento Excel nello stream
            workbook.write(output);

            // Restituisce il contenuto del file come array di byte
            return output.toByteArray();
        }
    }

    // Inserisce una data in una cella Excel, se presente
    private void writeDateCell(
            Row row,
            int columnIndex,
            Instant date,
            CellStyle dateStyle) {

        Cell cell = row.createCell(columnIndex);

        if (date != null) {

            // Converte la data nel fuso orario italiano
            LocalDateTime localDateTime =
                    LocalDateTime.ofInstant(date, ZoneId.of("Europe/Rome"));

            cell.setCellValue(localDateTime);
            cell.setCellStyle(dateStyle);
        }
    }
}