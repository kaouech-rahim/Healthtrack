package com.healthtrack.service;

import com.healthtrack.model.Medecin;
import com.healthtrack.repository.MedecinRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MedecinService {

    private final MedecinRepository medecinRepository;

    public MedecinService(MedecinRepository medecinRepository) {
        this.medecinRepository = medecinRepository;
    }

    public Medecin createMedecin(Medecin medecin) {
        return medecinRepository.save(medecin);
    }

    @Transactional(readOnly = true)
    public List<Medecin> getMedecinsEnAttente() {
        return medecinRepository.findMedecinsEnAttente();
    }

    @Transactional(readOnly = true)
    public List<Medecin> getMedecinsValides() {
        return medecinRepository.findMedecinsValides();
    }

    @Transactional(readOnly = true)
    public Optional<Medecin> getMedecinById(Integer id) {
        return medecinRepository.findByIdWithUser(id);
    }

    @Transactional(readOnly = true)
    public Optional<Medecin> getById(Integer id) {
        return medecinRepository.findById(id);
    }

    public boolean updateMedecinValidation(Integer medecinId, boolean valide) {
        return medecinRepository.findById(medecinId).map(m -> {
            m.setValide(valide);
            medecinRepository.save(m);
            return true;
        }).orElse(false);
    }

    @Transactional(readOnly = true)
    public boolean cinExists(String cin) {
        return medecinRepository.existsByCin(cin);
    }

    @Transactional(readOnly = true)
    public List<String> getSpecialitesDistinctes() {
        return medecinRepository.findSpecialitesDistinctes();
    }

    @Transactional(readOnly = true)
    public List<Medecin> getMedecinsBySpecialite(String specialite) {
        return medecinRepository.findBySpecialiteValide(specialite);
    }

    public void delete(Medecin medecin) {
        medecinRepository.delete(medecin);
    }

    @Transactional(readOnly = true)
    public long countValides() {
        return medecinRepository.countByValide(true);
    }
}
