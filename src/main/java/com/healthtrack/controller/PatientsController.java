package com.healthtrack.controller;

import com.healthtrack.helper.RendezVousStatusValidator;
import com.healthtrack.model.DossierPatient;
import com.healthtrack.model.User;
import com.healthtrack.security.UserDetailsImpl;
import com.healthtrack.service.DossierPatientService;
import com.healthtrack.service.PdfService;
import com.healthtrack.service.RendezVousService;
import com.healthtrack.service.UserService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/patients")
public class PatientsController {

    private final RendezVousService     rendezVousService;
    private final DossierPatientService dossierPatientService;
    private final PdfService            pdfService;
    private final UserService           userService;

    public PatientsController(RendezVousService rendezVousService,
                              DossierPatientService dossierPatientService,
                              PdfService pdfService,
                              UserService userService) {
        this.rendezVousService     = rendezVousService;
        this.dossierPatientService = dossierPatientService;
        this.pdfService            = pdfService;
        this.userService           = userService;
    }

    // ─── Dashboard ────────────────────────────────────────────────────────────

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetailsImpl userDetails, Model model) {
        User user = userService.findByIdWithRelations(userDetails.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        if (user.getPatient() == null) return "redirect:/account/login";

        var classified = rendezVousService.classifyForPatient(user.getPatient().getPatientID());

        model.addAttribute("user",                user);
        model.addAttribute("patient",             user.getPatient());
        model.addAttribute("rendezVousPlanifies", classified.get("planifies"));
        model.addAttribute("rendezVousPasses",    classified.get("passes"));
        return "patients/dashboard";
    }

    // ─── Annuler un rendez-vous ───────────────────────────────────────────────

    @PostMapping("/annuler-rendezvous")
    public String annulerRendezVous(@RequestParam Integer rendezVousId,
                                    @AuthenticationPrincipal UserDetailsImpl userDetails,
                                    RedirectAttributes ra) {
        User user = userService.findByIdWithRelations(userDetails.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        if (user.getPatient() == null) return "redirect:/account/login";

        var rdvOpt = rendezVousService.getRendezVousById(rendezVousId);
        if (rdvOpt.isEmpty()) {
            ra.addFlashAttribute("error", "Rendez-vous introuvable.");
            return "redirect:/patients/dashboard";
        }

        if (!rdvOpt.get().getPatientID().equals(user.getPatient().getPatientID())) {
            ra.addFlashAttribute("error", "Vous n'êtes pas autorisé à annuler ce rendez-vous.");
            return "redirect:/patients/dashboard";
        }

        boolean ok = rendezVousService.updateStatut(rendezVousId, RendezVousStatusValidator.ANNULE);
        if (ok) ra.addFlashAttribute("success", "Rendez-vous annulé avec succès.");
        else    ra.addFlashAttribute("error", "Erreur lors de l'annulation.");
        return "redirect:/patients/dashboard";
    }

    // ─── Rapports (dossiers du patient) ──────────────────────────────────────

    @GetMapping("/rapports")
    public String rapports(@AuthenticationPrincipal UserDetailsImpl userDetails, Model model) {
        User user = userService.findByIdWithRelations(userDetails.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        if (user.getPatient() == null) return "redirect:/account/login";

        int patientId = user.getPatient().getPatientID();
        List<DossierPatient> dossiers        = dossierPatientService.getByPatient(patientId);
        Map<String, List<DossierPatient>> parMedecin = dossierPatientService.groupByMedecin(patientId);

        model.addAttribute("dossiers",   dossiers);
        model.addAttribute("parMedecin", parMedecin);
        model.addAttribute("patient",    user.getPatient());
        model.addAttribute("user",       user);
        return "patients/rapports";
    }

    // ─── Télécharger un rapport PDF ───────────────────────────────────────────

    @GetMapping("/telecharger-rapport")
    public ResponseEntity<byte[]> telechargerRapport(@RequestParam Integer dossierId,
                                                      @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User user = userService.findByIdWithRelations(userDetails.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        if (user.getPatient() == null)
            return ResponseEntity.status(403).build();

        var dossierOpt = dossierPatientService.getByIdAndPatient(dossierId, user.getPatient().getPatientID());
        if (dossierOpt.isEmpty()) return ResponseEntity.notFound().build();

        DossierPatient dossier = dossierOpt.get();
        byte[] pdf = pdfService.generateDossierPatientPdf(
                dossier, dossier.getMedecin(), dossier.getPatient(),
                dossier.getMedecin().getUser(), dossier.getPatient().getUser());

        String nom = sanitizeFileName(
                dossier.getPatient().getUser().getPrenom() + "_" + dossier.getPatient().getUser().getNom());
        String fileName = nom + "_" + dossier.getDateConsultation().toLocalDate() + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    private String sanitizeFileName(String name) {
        return name.replaceAll("[^\\w\\s-]", "").replace(" ", "_");
    }
}
