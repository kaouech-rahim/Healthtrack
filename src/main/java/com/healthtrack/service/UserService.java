package com.healthtrack.service;

import com.healthtrack.model.Medecin;
import com.healthtrack.model.Patient;
import com.healthtrack.model.User;
import com.healthtrack.repository.MedecinRepository;
import com.healthtrack.repository.PatientRepository;
import com.healthtrack.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    private final UserRepository    userRepository;
    private final PatientRepository patientRepository;
    private final MedecinRepository medecinRepository;
    private final PasswordEncoder   passwordEncoder;

    public UserService(UserRepository userRepository,
                       PatientRepository patientRepository,
                       MedecinRepository medecinRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository    = userRepository;
        this.patientRepository = patientRepository;
        this.medecinRepository = medecinRepository;
        this.passwordEncoder   = passwordEncoder;
    }

    // ─── Inscription atomique ──────────────────────────────────────────────────
    // Les deux opérations (User + Patient/Medecin) sont dans la même transaction :
    // si l'une échoue, tout est annulé sans rollback manuel.

    public User signupAsPatient(User user) {
        user.setMotDePasse(passwordEncoder.encode(user.getMotDePasse()));
        User saved = userRepository.save(user);
        Patient patient = new Patient();
        patient.setUserID(saved.getUserID());
        patientRepository.save(patient);
        return saved;
    }

    public User signupAsMedecin(User user, Medecin medecin) {
        user.setMotDePasse(passwordEncoder.encode(user.getMotDePasse()));
        User saved = userRepository.save(user);
        medecin.setUserID(saved.getUserID());
        medecinRepository.save(medecin);
        return saved;
    }

    // ─── Authentification ──────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public Optional<User> authenticate(String email, String password) {
        return userRepository.findByEmailWithRelations(email)
                .filter(u -> passwordEncoder.matches(password, u.getMotDePasse()));
    }

    // ─── Vérifications ────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public boolean userExists(String email) {
        return userRepository.existsByEmail(email);
    }

    @Transactional(readOnly = true)
    public boolean emailExistsForOther(String email, Integer userId) {
        return userRepository.existsByEmailAndUserIDNot(email, userId);
    }

    // ─── Lecture ──────────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public Optional<User> findByIdWithRelations(Integer id) {
        return userRepository.findByIdWithRelations(id);
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    // ─── Mise à jour ──────────────────────────────────────────────────────────
    public User save(User user) {
        return userRepository.save(user);
    }

    public User saveWithNewPassword(User user, String rawPassword) {
        user.setMotDePasse(passwordEncoder.encode(rawPassword));
        return userRepository.save(user);
    }

    public void delete(User user) {
        userRepository.delete(user);
    }
}
