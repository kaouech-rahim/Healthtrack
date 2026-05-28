package com.healthtrack.controller;

import com.healthtrack.model.Medecin;
import com.healthtrack.model.User;
import com.healthtrack.security.UserDetailsImpl;
import com.healthtrack.service.DossierPatientService;
import com.healthtrack.service.MedecinService;
import com.healthtrack.service.PatientService;
import com.healthtrack.service.RendezVousService;
import com.healthtrack.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final MedecinService       medecinService;
    private final UserService          userService;
    private final PatientService       patientService;
    private final RendezVousService    rendezVousService;
    private final DossierPatientService dossierPatientService;

    public AdminController(MedecinService medecinService,
                           UserService userService,
                           PatientService patientService,
                           RendezVousService rendezVousService,
                           DossierPatientService dossierPatientService) {
        this.medecinService        = medecinService;
        this.userService           = userService;
        this.patientService        = patientService;
        this.rendezVousService     = rendezVousService;
        this.dossierPatientService = dossierPatientService;
    }

    // ─── Dashboard ────────────────────────────────────────────────────────────

    @GetMapping({"/", ""})
    public String index(Model model) {
        model.addAttribute("medecinsEnAttente", medecinService.getMedecinsEnAttente());
        model.addAttribute("medecinsValides",   medecinService.getMedecinsValides());
        model.addAttribute("totalRendezVous",   rendezVousService.count());
        model.addAttribute("totalPatients",     patientService.count());
        model.addAttribute("totalMedecins",     medecinService.countValides());
        return "admin/index";
    }

    // ─── Valider / désactiver un médecin ─────────────────────────────────────

    @PostMapping("/valider-medecin")
    public String validerMedecin(@RequestParam Integer medecinId,
                                 @RequestParam boolean valide,
                                 RedirectAttributes ra) {
        boolean ok = medecinService.updateMedecinValidation(medecinId, valide);
        if (ok) ra.addFlashAttribute("success", valide ? "Médecin validé." : "Médecin désactivé.");
        else    ra.addFlashAttribute("error", "Médecin introuvable.");
        return "redirect:/admin/";
    }

    // ─── Supprimer un médecin ─────────────────────────────────────────────────

    @PostMapping("/supprimer-medecin")
    public String supprimerMedecin(@RequestParam Integer medecinId,
                                   RedirectAttributes ra) {
        try {
            Medecin medecin = medecinService.getById(medecinId)
                    .orElseThrow(() -> new RuntimeException("Médecin introuvable"));

            dossierPatientService.deleteAll(dossierPatientService.getByMedecinRaw(medecinId));
            rendezVousService.deleteAllByMedecin(medecinId);

            User user = medecin.getUser();
            medecinService.delete(medecin);
            if (user != null) userService.delete(user);

            ra.addFlashAttribute("success", "Médecin supprimé avec succès.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erreur lors de la suppression : " + e.getMessage());
        }
        return "redirect:/admin/";
    }

    // ─── Liste des utilisateurs ───────────────────────────────────────────────

    @GetMapping("/liste-users")
    public String listeUsers(Model model) {
        List<User> users = userService.findAll().stream()
                .sorted((a, b) -> {
                    int roleComp = a.getRole().compareToIgnoreCase(b.getRole());
                    if (roleComp != 0) return roleComp;
                    int nomComp = a.getNom().compareToIgnoreCase(b.getNom());
                    if (nomComp != 0) return nomComp;
                    return a.getPrenom().compareToIgnoreCase(b.getPrenom());
                }).toList();
        model.addAttribute("users", users);
        return "admin/liste-users";
    }

    // ─── Supprimer un utilisateur ─────────────────────────────────────────────

    @PostMapping("/supprimer-user")
    public String supprimerUser(@RequestParam Integer userId,
                                @AuthenticationPrincipal UserDetailsImpl currentUser,
                                RedirectAttributes ra) {
        if (currentUser.getUserId().equals(userId)) {
            ra.addFlashAttribute("error", "Vous ne pouvez pas supprimer votre propre compte.");
            return "redirect:/admin/liste-users";
        }

        try {
            User user = userService.findByIdWithRelations(userId)
                    .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

            if (user.getMedecin() != null) {
                int mid = user.getMedecin().getMedecinID();
                dossierPatientService.deleteAll(dossierPatientService.getByMedecinRaw(mid));
                rendezVousService.deleteAllByMedecin(mid);
            }
            if (user.getPatient() != null) {
                int pid = user.getPatient().getPatientID();
                dossierPatientService.deleteAll(dossierPatientService.getByPatientRaw(pid));
                rendezVousService.deleteAllByPatient(pid);
            }
            userService.delete(user);

            ra.addFlashAttribute("success",
                    "Utilisateur " + user.getPrenom() + " " + user.getNom() + " supprimé avec succès.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erreur lors de la suppression : " + e.getMessage());
        }
        return "redirect:/admin/liste-users";
    }
}
