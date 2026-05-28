package com.healthtrack.controller;

import com.healthtrack.model.Medecin;
import com.healthtrack.model.User;
import com.healthtrack.security.JwtUtil;
import com.healthtrack.security.UserDetailsImpl;
import com.healthtrack.service.FileStorageService;
import com.healthtrack.service.MedecinService;
import com.healthtrack.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/account")
public class AccountController {

    private final UserService        userService;
    private final MedecinService     medecinService;
    private final FileStorageService fileStorageService;
    private final JwtUtil            jwtUtil;

    public AccountController(UserService userService,
                             MedecinService medecinService,
                             FileStorageService fileStorageService,
                             JwtUtil jwtUtil) {
        this.userService        = userService;
        this.medecinService     = medecinService;
        this.fileStorageService = fileStorageService;
        this.jwtUtil            = jwtUtil;
    }

    // ─── Login ────────────────────────────────────────────────────────────────

    @GetMapping("/login")
    public String loginForm() {
        return "account/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpServletResponse response,
                        Model model) {

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            model.addAttribute("error", "Veuillez remplir tous les champs.");
            return "account/login";
        }

        var userOpt = userService.authenticate(email, password);
        if (userOpt.isEmpty()) {
            model.addAttribute("error", "Email ou mot de passe incorrect.");
            return "account/login";
        }

        User user = userOpt.get();
        String token = jwtUtil.generateToken(user.getEmail(), user.getUserID(), user.getRole());

        ResponseCookie jwtCookie = ResponseCookie.from("jwt_token", token)
                .httpOnly(true)
                .path("/")
                .maxAge(1800)
                .sameSite("Strict")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, jwtCookie.toString());

        String role = user.getRole();
        if ("Admin".equalsIgnoreCase(role))   return "redirect:/admin/";
        if ("Medecin".equalsIgnoreCase(role)) return "redirect:/medecins/dashboard";
        if ("Patient".equalsIgnoreCase(role)) return "redirect:/patients/dashboard";
        return "redirect:/";
    }

    // ─── Logout ───────────────────────────────────────────────────────────────

    @PostMapping("/logout")
    public String logout(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from("jwt_token", "")
                .httpOnly(true)
                .path("/")
                .maxAge(0)
                .sameSite("Strict")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return "redirect:/account/login";
    }

    // ─── Inscription ──────────────────────────────────────────────────────────

    @GetMapping("/signup")
    public String signupForm() {
        return "account/signup";
    }

    @PostMapping("/signup")
    public String signup(@RequestParam String role,
                         @RequestParam String nom,
                         @RequestParam String prenom,
                         @RequestParam String email,
                         @RequestParam(required = false) String numTel,
                         @RequestParam String motDePasse,
                         @RequestParam(required = false) String specialite,
                         @RequestParam(required = false) String cin,
                         @RequestParam(required = false) MultipartFile attestation,
                         @RequestParam(required = false) String latitude,
                         @RequestParam(required = false) String longitude,
                         Model model,
                         RedirectAttributes redirectAttributes) throws IOException {

        // Validation du rôle
        if (!"Medecin".equals(role) && !"Patient".equals(role)) {
            model.addAttribute("error", "Rôle invalide. Rôles autorisés : Medecin, Patient.");
            return "account/signup";
        }

        if (nom.isBlank() || prenom.isBlank() || email.isBlank() || motDePasse.isBlank()) {
            model.addAttribute("error", "Veuillez remplir tous les champs obligatoires.");
            return "account/signup";
        }

        if (userService.userExists(email)) {
            model.addAttribute("error", "Cet email est déjà utilisé.");
            return "account/signup";
        }

        // Construction de l'utilisateur (pas encore persisté)
        User user = new User();
        user.setRole(role);
        user.setNom(nom.trim());
        user.setPrenom(prenom.trim());
        user.setEmail(email.trim());
        user.setNumTel(numTel != null && !numTel.isBlank() ? numTel.trim() : null);
        user.setMotDePasse(motDePasse);

        if ("Medecin".equals(role)) {
            if (specialite == null || specialite.isBlank() || cin == null || cin.isBlank()) {
                model.addAttribute("error", "La spécialité et le CIN sont obligatoires pour un médecin.");
                return "account/signup";
            }
            if (medecinService.cinExists(cin)) {
                model.addAttribute("error", "Ce numéro de CIN est déjà utilisé.");
                return "account/signup";
            }

            // Sauvegarde du fichier (avant transaction DB pour éviter une écriture disque inutile)
            String attestationPath = null;
            if (attestation != null && !attestation.isEmpty()) {
                attestationPath = fileStorageService.saveAttestation(attestation);
                if (attestationPath == null) {
                    model.addAttribute("error", "Type de fichier non autorisé ou fichier trop volumineux (max 5 MB).");
                    return "account/signup";
                }
            }

            Medecin medecin = new Medecin();
            medecin.setSpecialite(specialite.trim());
            medecin.setCin(cin.trim());
            medecin.setAttestation(attestationPath);
            medecin.setValide(false);
            medecin.setLatitude(parseDouble(latitude));
            medecin.setLongitude(parseDouble(longitude));

            // Création atomique User + Medecin dans une seule transaction
            userService.signupAsMedecin(user, medecin);

        } else {
            // Création atomique User + Patient dans une seule transaction
            userService.signupAsPatient(user);
        }

        redirectAttributes.addFlashAttribute("success", "Inscription réussie ! Vous pouvez maintenant vous connecter.");
        return "redirect:/account/login";
    }

    // ─── Profil ───────────────────────────────────────────────────────────────

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetailsImpl userDetails, Model model) {
        var user = userService.findByIdWithRelations(userDetails.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        model.addAttribute("user", user);
        return "account/profile";
    }

    @PostMapping("/update-profile")
    public String updateProfile(@RequestParam String nom,
                                @RequestParam String prenom,
                                @RequestParam String email,
                                @RequestParam(required = false) String numTel,
                                @RequestParam(required = false) String motDePasse,
                                @RequestParam(required = false) String latitude,
                                @RequestParam(required = false) String longitude,
                                @AuthenticationPrincipal UserDetailsImpl userDetails,
                                RedirectAttributes redirectAttributes) {

        var userOpt = userService.findByIdWithRelations(userDetails.getUserId());
        if (userOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Utilisateur introuvable.");
            return "redirect:/account/profile";
        }

        User user = userOpt.get();

        if (nom.isBlank() || prenom.isBlank() || email.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Le nom, prénom et email sont obligatoires.");
            return "redirect:/account/profile";
        }

        if (!email.trim().equalsIgnoreCase(user.getEmail())
                && userService.emailExistsForOther(email.trim(), user.getUserID())) {
            redirectAttributes.addFlashAttribute("error", "Cet email est déjà utilisé par un autre utilisateur.");
            return "redirect:/account/profile";
        }

        user.setNom(nom.trim());
        user.setPrenom(prenom.trim());
        user.setEmail(email.trim());
        user.setNumTel(numTel != null && !numTel.isBlank() ? numTel.trim() : null);

        if ("Medecin".equals(user.getRole()) && user.getMedecin() != null) {
            Double lat = parseDouble(latitude);
            Double lng = parseDouble(longitude);
            if (lat != null && lng != null) {
                user.getMedecin().setLatitude(lat);
                user.getMedecin().setLongitude(lng);
            }
        }

        if (motDePasse != null && !motDePasse.isBlank()) {
            userService.saveWithNewPassword(user, motDePasse);
        } else {
            userService.save(user);
        }

        redirectAttributes.addFlashAttribute("success", "Profil mis à jour avec succès.");
        return "redirect:/account/profile";
    }

    // ─── Utilitaire ───────────────────────────────────────────────────────────

    private Double parseDouble(String value) {
        if (value == null || value.isBlank()) return null;
        try { return Double.parseDouble(value); }
        catch (NumberFormatException e) { return null; }
    }
}
