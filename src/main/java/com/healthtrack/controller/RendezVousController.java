package com.healthtrack.controller;

import com.healthtrack.helper.RendezVousStatusValidator;
import com.healthtrack.model.RendezVous;
import com.healthtrack.model.User;
import com.healthtrack.security.UserDetailsImpl;
import com.healthtrack.service.MedecinService;
import com.healthtrack.service.RendezVousService;
import com.healthtrack.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/rendezvous")
public class RendezVousController {

    private final RendezVousService rendezVousService;
    private final MedecinService    medecinService;
    private final UserService       userService;

    public RendezVousController(RendezVousService rendezVousService,
                                MedecinService medecinService,
                                UserService userService) {
        this.rendezVousService = rendezVousService;
        this.medecinService    = medecinService;
        this.userService       = userService;
    }

    // ─── Formulaire de prise de rendez-vous ──────────────────────────────────

    @GetMapping("/creer")
    public String creerForm(@RequestParam(required = false) Integer medecinId, Model model) {
        model.addAttribute("medecins",           medecinService.getMedecinsValides());
        model.addAttribute("specialites",        medecinService.getSpecialitesDistinctes());
        model.addAttribute("medecinIdPreselect", medecinId);
        return "rendezvous/creer";
    }

    @PostMapping("/creer")
    public String creer(@RequestParam Integer medecinId,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateRendezVous,
                        @AuthenticationPrincipal UserDetailsImpl userDetails,
                        RedirectAttributes ra) {

        if (dateRendezVous.isBefore(LocalDateTime.now())) {
            ra.addFlashAttribute("error", "La date du rendez-vous ne peut pas être dans le passé.");
            return "redirect:/rendezvous/creer";
        }

        int hour = dateRendezVous.getHour();
        if (hour < 8 || hour >= 16) {
            ra.addFlashAttribute("error", "Les rendez-vous sont disponibles uniquement entre 08h00 et 16h00.");
            return "redirect:/rendezvous/creer";
        }

        User user = userService.findByIdWithRelations(userDetails.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        if (user.getPatient() == null) {
            ra.addFlashAttribute("error", "Vous devez être connecté en tant que patient.");
            return "redirect:/account/login";
        }

        var medecinOpt = medecinService.getMedecinById(medecinId);
        if (medecinOpt.isEmpty() || !medecinOpt.get().getValide()) {
            ra.addFlashAttribute("error", "Médecin invalide ou non validé.");
            return "redirect:/rendezvous/creer";
        }

        if (rendezVousService.hasConflict(medecinId, dateRendezVous)) {
            ra.addFlashAttribute("error", "Ce créneau est déjà réservé. Veuillez choisir une autre heure.");
            return "redirect:/rendezvous/creer";
        }

        RendezVous rdv = new RendezVous();
        rdv.setMedecinID(medecinId);
        rdv.setPatientID(user.getPatient().getPatientID());
        rdv.setDateRendezVous(dateRendezVous);
        rdv.setStatut(RendezVousStatusValidator.EN_ATTENTE);

        rendezVousService.createRendezVous(rdv);
        ra.addFlashAttribute("success", "Rendez-vous créé avec succès !");
        return "redirect:/patients/dashboard";
    }

    // ─── Liste des médecins (publique) ────────────────────────────────────────

    @GetMapping("/liste-medecins")
    public String listeMedecins(Model model) {
        model.addAttribute("medecins", medecinService.getMedecinsValides());
        return "rendezvous/liste-medecins";
    }

    // ─── Médecins par spécialité (API JSON) ──────────────────────────────────

    @GetMapping("/medecins-par-specialite")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> medecinsBySpecialite(@RequestParam String specialite) {
        List<Map<String, Object>> result = medecinService.getMedecinsBySpecialite(specialite)
                .stream()
                .map(m -> {
                    Map<String, Object> info = new LinkedHashMap<>();
                    info.put("id",         m.getMedecinID());
                    info.put("nom",        m.getUser().getNom());
                    info.put("prenom",     m.getUser().getPrenom());
                    info.put("specialite", m.getSpecialite());
                    info.put("lat",        m.getLatitude());
                    info.put("lng",        m.getLongitude());
                    return info;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    // ─── Créneaux disponibles (API JSON) ─────────────────────────────────────

    @GetMapping("/available-slots")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> availableSlots(@RequestParam Integer medecinId,
                                                               @RequestParam int year,
                                                               @RequestParam int month) {
        if (medecinId <= 0) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(rendezVousService.getAvailableSlots(medecinId, year, month));
    }
}
