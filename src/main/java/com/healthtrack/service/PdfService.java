package com.healthtrack.service;

import com.healthtrack.model.DossierPatient;
import com.healthtrack.model.Medecin;
import com.healthtrack.model.Patient;
import com.healthtrack.model.User;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.*;
import com.lowagie.text.pdf.draw.LineSeparator;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class PdfService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public byte[] generateDossierPatientPdf(DossierPatient dossier,
                                             Medecin medecin,
                                             Patient patient,
                                             User medecinUser,
                                             User patientUser) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 50, 50, 60, 60);
            PdfWriter.getInstance(document, out);
            document.open();

            // ─── Polices ──────────────────────────────────────────────────────
            Font titleFont   = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(0, 102, 204));
            Font headerFont  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(51, 51, 51));
            Font normalFont  = FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(51, 51, 51));
            Font labelFont   = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new Color(0, 102, 204));

            // ─── En-tête ──────────────────────────────────────────────────────
            Paragraph titre = new Paragraph("HealthTrack – Dossier Patient", titleFont);
            titre.setAlignment(Element.ALIGN_CENTER);
            titre.setSpacingAfter(5);
            document.add(titre);

            Paragraph sousTitre = new Paragraph(
                    "N° " + (dossier.getNumeroDossier() != null ? dossier.getNumeroDossier() : "N/A"), headerFont);
            sousTitre.setAlignment(Element.ALIGN_CENTER);
            sousTitre.setSpacingAfter(15);
            document.add(sousTitre);

            // ─── Infos Patient ────────────────────────────────────────────────
            addSectionTitle(document, "Informations Patient", headerFont);
            addRow(document, "Nom complet", dossier.getNomComplet(), labelFont, normalFont);
            addRow(document, "Âge", dossier.getAge() + " ans", labelFont, normalFont);
            addRow(document, "Sexe", dossier.getSexe(), labelFont, normalFont);
            addRow(document, "Email", patientUser.getEmail(), labelFont, normalFont);
            addRow(document, "Téléphone", patientUser.getNumTel() != null ? patientUser.getNumTel() : "N/A", labelFont, normalFont);
            addRow(document, "Date de consultation",
                    dossier.getDateConsultation().format(DATETIME_FORMAT), labelFont, normalFont);

            // ─── Infos Médecin ────────────────────────────────────────────────
            document.add(new Paragraph(" "));
            addSectionTitle(document, "Médecin traitant", headerFont);
            addRow(document, "Docteur", "Dr. " + medecinUser.getPrenom() + " " + medecinUser.getNom(), labelFont, normalFont);
            addRow(document, "Spécialité", medecin.getSpecialite(), labelFont, normalFont);
            addRow(document, "Email", medecinUser.getEmail(), labelFont, normalFont);

            // ─── Constantes vitales ───────────────────────────────────────────
            document.add(new Paragraph(" "));
            addSectionTitle(document, "Constantes vitales", headerFont);
            addRow(document, "Taille", dossier.getTaille() + " cm", labelFont, normalFont);
            addRow(document, "Poids", dossier.getPoids() + " kg", labelFont, normalFont);
            if (dossier.getImc() != null)
                addRow(document, "IMC", dossier.getImc().toString(), labelFont, normalFont);
            addRow(document, "Tension artérielle", dossier.getTensionArterielle(), labelFont, normalFont);
            addRow(document, "Fréquence cardiaque", dossier.getFrequenceCardiaque() + " bpm", labelFont, normalFont);
            addRow(document, "Température", dossier.getTemperature() + " °C", labelFont, normalFont);
            if (dossier.getHbA1c() != null)
                addRow(document, "HbA1c", dossier.getHbA1c() + " %", labelFont, normalFont);
            if (dossier.getCholesterol() != null)
                addRow(document, "Cholestérol", dossier.getCholesterol() + " mg/dL", labelFont, normalFont);

            // ─── Informations médicales ───────────────────────────────────────
            document.add(new Paragraph(" "));
            addSectionTitle(document, "Informations médicales", headerFont);
            addRow(document, "Allergies", dossier.getAllergies(), labelFont, normalFont);
            if (dossier.getDiagnostic() != null)
                addRow(document, "Diagnostic", dossier.getDiagnostic(), labelFont, normalFont);
            if (dossier.getTraitement() != null)
                addRow(document, "Traitement", dossier.getTraitement(), labelFont, normalFont);
            if (dossier.getNotes() != null)
                addRow(document, "Notes", dossier.getNotes(), labelFont, normalFont);

            // ─── Pied de page ─────────────────────────────────────────────────
            document.add(new Paragraph(" "));
            Font footerFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY);
            Paragraph footer = new Paragraph(
                    "Document généré le " + dossier.getDateAjout().format(DATETIME_FORMAT) + " – HealthTrack",
                    footerFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du PDF", e);
        }
    }

    private void addSectionTitle(Document doc, String title, Font font) throws DocumentException {
        Paragraph p = new Paragraph(title, font);
        p.setSpacingBefore(8);
        p.setSpacingAfter(4);
        doc.add(p);
        // Ligne séparatrice
        LineSeparator line = new LineSeparator();
        line.setLineColor(new Color(0, 102, 204));
        doc.add(new Chunk(line));
    }

    private void addRow(Document doc, String label, String value, Font lFont, Font vFont) throws DocumentException {
        Paragraph p = new Paragraph();
        p.add(new Chunk(label + ": ", lFont));
        p.add(new Chunk(value != null ? value : "N/A", vFont));
        p.setSpacingAfter(3);
        doc.add(p);
    }
}
