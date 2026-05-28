package com.healthtrack.controller;

import com.healthtrack.helper.RendezVousStatusValidator;
import com.healthtrack.model.DossierPatient;
import com.healthtrack.model.RendezVous;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/medecins")
public class MedecinsController {

    private final RendezVousService     rendezVousService;
    private final DossierPatientService dossierPatientService;
    private final PdfService            pdfService;
    private final UserService           userService;

    public MedecinsController(RendezVousService rendezVousService,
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
        if (user.getMedecin() == null) return "redirect:/account/login";

        var classification = rendezVousService.classifyForMedecin(user.getMedecin().getMedecinID());

        model.addAttribute("user",               user);
        model.addAttribute("medecin",            user.getMedecin());
        model.addAttribute("rendezVousAVenir",   classification.aVenir());
        model.addAttribute("rendezVousPasses",   classification.passes());
        model.addAttribute("rendezVousTermines", classification.termines());
        model.addAttribute("rendezVousAnnules",  classification.annules());
        return "medecins/dashboard";
    }

    // ─── Mettre à jour le statut d'un rendez-vous ────────────────────────────

    @PostMapping("/update-statut")
    public String updateStatut(@RequestParam Integer rendezVousId,
                               @RequestParam String statut,
                               RedirectAttributes ra) {
        try {
            boolean ok = rendezVousService.updateStatut(rendezVousId, statut);
            if (ok) {
                ra.addFlashAttribute("success", "Statut mis à jour.");
                if (RendezVousStatusValidator.CONFIRME.equals(statut))
                    return "redirect:/medecins/creer-dossier?rendezVousId=" + rendezVousId;
            } else {
                ra.addFlashAttribute("error", "Rendez-vous introuvable.");
            }
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/medecins/dashboard";
    }

    // ─── Créer un dossier patient ─────────────────────────────────────────────

    @GetMapping("/creer-dossier")
    public String creerDossierForm(@RequestParam Integer rendezVousId,
                                   @AuthenticationPrincipal UserDetailsImpl userDetails,
                                   Model model) {
        User user = userService.findByIdWithRelations(userDetails.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        if (user.getMedecin() == null) return "redirect:/account/login";

        var rdvOpt = rendezVousService.getRendezVousById(rendezVousId);
        if (rdvOpt.isEmpty() || !rdvOpt.get().getMedecinID().equals(user.getMedecin().getMedecinID()))
            return "redirect:/medecins/dashboard";

        model.addAttribute("rendezVous",        rdvOpt.get());
        model.addAttribute("medecin",           user.getMedecin());
        model.addAttribute("nextNumeroDossier", dossierPatientService.generateNumeroDossier());
        return "medecins/creer-dossier";
    }

    @PostMapping("/creer-dossier")
    public String creerDossier(@RequestParam Integer rendezVousId,
                               @RequestParam String nomComplet,
                               @RequestParam(required = false) String numeroDossier,
                               @RequestParam int age,
                               @RequestParam String sexe,
                               @RequestParam String dateConsultation,
                               @RequestParam BigDecimal taille,
                               @RequestParam BigDecimal poids,
                               @RequestParam(required = false) BigDecimal imc,
                               @RequestParam String tensionArterielle,
                               @RequestParam int frequenceCardiaque,
                               @RequestParam BigDecimal temperature,
                               @RequestParam(required = false) BigDecimal hba1c,
                               @RequestParam(required = false) BigDecimal cholesterol,
                               @RequestParam String allergies,
                               @RequestParam(required = false) String diagnostic,
                               @RequestParam(required = false) String traitement,
                               @RequestParam(required = false) String notes,
                               @AuthenticationPrincipal UserDetailsImpl userDetails,
                               RedirectAttributes ra) {

        User user = userService.findByIdWithRelations(userDetails.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        if (user.getMedecin() == null) return "redirect:/account/login";

        var rdvOpt = rendezVousService.getRendezVousById(rendezVousId);
        if (rdvOpt.isEmpty() || !rdvOpt.get().getMedecinID().equals(user.getMedecin().getMedecinID())) {
            ra.addFlashAttribute("error", "Rendez-vous introuvable.");
            return "redirect:/medecins/dashboard";
        }

        RendezVous rdv = rdvOpt.get();

        if (numeroDossier == null || numeroDossier.isBlank())
            numeroDossier = dossierPatientService.generateNumeroDossier();

        DossierPatient dossier = new DossierPatient();
        dossier.setRendezVousID(rendezVousId);
        dossier.setMedecinID(user.getMedecin().getMedecinID());
        dossier.setPatientID(rdv.getPatientID());
        dossier.setNomComplet(nomComplet);
        dossier.setNumeroDossier(numeroDossier);
        dossier.setAge(age);
        dossier.setSexe(sexe);
        dossier.setDateConsultation(LocalDateTime.parse(
                dateConsultation.length() == 16 ? dateConsultation + ":00" : dateConsultation));
        dossier.setTaille(taille);
        dossier.setPoids(poids);
        dossier.setImc(imc);
        dossier.setTensionArterielle(tensionArterielle);
        dossier.setFrequenceCardiaque(frequenceCardiaque);
        dossier.setTemperature(temperature);
        dossier.setHbA1c(hba1c);
        dossier.setCholesterol(cholesterol);
        dossier.setAllergies(allergies);
        dossier.setDiagnostic(diagnostic);
        dossier.setTraitement(traitement);
        dossier.setNotes(notes);
        dossier.setDateAjout(LocalDateTime.now());

        dossierPatientService.save(dossier);

        rdv.setStatut(RendezVousStatusValidator.TERMINE);
        rendezVousService.save(rdv);

        ra.addFlashAttribute("success", "Dossier créé avec succès !");
        ra.addFlashAttribute("dossierId", dossier.getDossierID());
        return "redirect:/medecins/dashboard";
    }

    // ─── Télécharger le PDF d'un dossier ─────────────────────────────────────

    @GetMapping("/telecharger-pdf")
    public ResponseEntity<byte[]> telechargerPdf(@RequestParam Integer dossierId,
                                                  @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User user = userService.findByIdWithRelations(userDetails.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        if (user.getMedecin() == null)
            return ResponseEntity.status(403).build();

        var dossierOpt = dossierPatientService.getByIdAndMedecin(dossierId, user.getMedecin().getMedecinID());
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

    // ─── Dossiers patients (liste complète) ──────────────────────────────────

    @GetMapping("/dossiers")
    public String dossiers(@AuthenticationPrincipal UserDetailsImpl userDetails, Model model) {
        User user = userService.findByIdWithRelations(userDetails.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        if (user.getMedecin() == null) return "redirect:/account/login";

        model.addAttribute("dossiers",
                dossierPatientService.getByMedecinDto(user.getMedecin().getMedecinID()));
        return "medecins/dossiers";
    }

    private String sanitizeFileName(String name) {
        return name.replaceAll("[^\\w\\s-]", "").replace(" ", "_");
    }
}
