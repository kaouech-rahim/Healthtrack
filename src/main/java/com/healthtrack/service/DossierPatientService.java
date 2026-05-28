package com.healthtrack.service;

import com.healthtrack.dto.DossierMedecinDto;
import com.healthtrack.model.DossierPatient;
import com.healthtrack.repository.DossierPatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class DossierPatientService {

    private final DossierPatientRepository dossierPatientRepository;

    public DossierPatientService(DossierPatientRepository dossierPatientRepository) {
        this.dossierPatientRepository = dossierPatientRepository;
    }

    // ─── Écriture ─────────────────────────────────────────────────────────────

    public DossierPatient save(DossierPatient dossier) {
        return dossierPatientRepository.save(dossier);
    }

    public void deleteAll(List<DossierPatient> dossiers) {
        dossierPatientRepository.deleteAll(dossiers);
    }

    // ─── Lecture médecin ──────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<DossierMedecinDto> getByMedecinDto(Integer medecinId) {
        return dossierPatientRepository.findDtoByMedecinID(medecinId);
    }

    @Transactional(readOnly = true)
    public Optional<DossierPatient> getByIdAndMedecin(Integer id, Integer medecinId) {
        return dossierPatientRepository.findByIdAndMedecinID(id, medecinId);
    }

    @Transactional(readOnly = true)
    public List<DossierPatient> getByMedecinRaw(Integer medecinId) {
        return dossierPatientRepository.findByMedecinID(medecinId);
    }

    // ─── Lecture patient ──────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<DossierPatient> getByPatient(Integer patientId) {
        return dossierPatientRepository.findByPatientIDOrderByDateConsultationDesc(patientId);
    }

    @Transactional(readOnly = true)
    public Optional<DossierPatient> getByIdAndPatient(Integer id, Integer patientId) {
        return dossierPatientRepository.findByIdAndPatientID(id, patientId);
    }

    @Transactional(readOnly = true)
    public List<DossierPatient> getByPatientRaw(Integer patientId) {
        return dossierPatientRepository.findByPatientID(patientId);
    }

    // ─── Logique métier : regroupement par médecin (page Rapports) ────────────

    @Transactional(readOnly = true)
    public Map<String, List<DossierPatient>> groupByMedecin(Integer patientId) {
        return getByPatient(patientId).stream()
                .collect(Collectors.groupingBy(
                        d -> d.getMedecin().getUser().getPrenom() + " "
                                + d.getMedecin().getUser().getNom()
                                + "||" + d.getMedecin().getSpecialite(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }

    // ─── Génération du numéro de dossier ──────────────────────────────────────

    @Transactional(readOnly = true)
    public String generateNumeroDossier() {
        List<DossierPatient> derniers = dossierPatientRepository.findLastDossierWithAPrefix();
        if (derniers.isEmpty()) return "A001";
        String last = derniers.get(0).getNumeroDossier();
        try {
            int num = Integer.parseInt(last.substring(1));
            return String.format("A%03d", num + 1);
        } catch (NumberFormatException e) {
            return "A001";
        }
    }
}
