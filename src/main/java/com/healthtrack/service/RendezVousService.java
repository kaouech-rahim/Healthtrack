package com.healthtrack.service;

import com.healthtrack.dto.RendezVousClassificationDto;
import com.healthtrack.helper.RendezVousStatusValidator;
import com.healthtrack.model.RendezVous;
import com.healthtrack.repository.RendezVousRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class RendezVousService {

    private final RendezVousRepository rendezVousRepository;

    public RendezVousService(RendezVousRepository rendezVousRepository) {
        this.rendezVousRepository = rendezVousRepository;
    }

    // ─── Création / Mise à jour ───────────────────────────────────────────────

    public RendezVous createRendezVous(RendezVous rendezVous) {
        return rendezVousRepository.save(rendezVous);
    }

    public RendezVous save(RendezVous rendezVous) {
        return rendezVousRepository.save(rendezVous);
    }

    public boolean updateStatut(Integer rendezVousId, String statut) {
        if (!RendezVousStatusValidator.isValidStatus(statut)) {
            throw new IllegalArgumentException("Statut invalide : " + statut);
        }
        return rendezVousRepository.findById(rendezVousId).map(rv -> {
            rv.setStatut(statut);
            rendezVousRepository.save(rv);
            return true;
        }).orElse(false);
    }

    // ─── Lecture simple ───────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<RendezVous> getRendezVousByMedecin(Integer medecinId) {
        return rendezVousRepository.findByMedecinIDWithRelations(medecinId);
    }

    @Transactional(readOnly = true)
    public List<RendezVous> getRendezVousByPatient(Integer patientId) {
        return rendezVousRepository.findByPatientIDWithRelations(patientId);
    }

    @Transactional(readOnly = true)
    public Optional<RendezVous> getRendezVousById(Integer id) {
        return rendezVousRepository.findByIdWithRelations(id);
    }

    @Transactional(readOnly = true)
    public long count() {
        return rendezVousRepository.count();
    }

    @Transactional(readOnly = true)
    public boolean hasConflict(Integer medecinId, LocalDateTime dateRendezVous) {
        LocalDateTime start = dateRendezVous.withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end   = start.plusHours(1);
        return rendezVousRepository.countConflict(medecinId, start, end) > 0;
    }

    // ─── Logique métier : classification dashboard médecin ────────────────────

    @Transactional(readOnly = true)
    public RendezVousClassificationDto classifyForMedecin(Integer medecinId) {
        var now  = LocalDateTime.now();
        var tous = rendezVousRepository.findByMedecinIDWithRelations(medecinId);

        List<RendezVous> aVenir = tous.stream()
                .filter(r -> r.getDateRendezVous().isAfter(now)
                        && !RendezVousStatusValidator.ANNULE.equals(r.getStatut())
                        && !RendezVousStatusValidator.TERMINE.equals(r.getStatut()))
                .toList();
        List<RendezVous> passes = tous.stream()
                .filter(r -> r.getDateRendezVous().isBefore(now)
                        || RendezVousStatusValidator.ANNULE.equals(r.getStatut()))
                .toList();
        List<RendezVous> termines = tous.stream()
                .filter(r -> RendezVousStatusValidator.TERMINE.equals(r.getStatut()))
                .toList();
        List<RendezVous> annules = tous.stream()
                .filter(r -> RendezVousStatusValidator.ANNULE.equals(r.getStatut()))
                .toList();

        return new RendezVousClassificationDto(aVenir, passes, termines, annules);
    }

    // ─── Logique métier : classification dashboard patient ────────────────────

    @Transactional(readOnly = true)
    public Map<String, List<RendezVous>> classifyForPatient(Integer patientId) {
        var now  = LocalDateTime.now();
        var tous = rendezVousRepository.findByPatientIDWithRelations(patientId);

        List<RendezVous> planifies = tous.stream()
                .filter(r -> r.getDateRendezVous().isAfter(now)
                        && !RendezVousStatusValidator.ANNULE.equals(r.getStatut()))
                .sorted(Comparator.comparing(RendezVous::getDateRendezVous))
                .toList();
        List<RendezVous> passes = tous.stream()
                .filter(r -> r.getDateRendezVous().isBefore(now)
                        || RendezVousStatusValidator.ANNULE.equals(r.getStatut()))
                .sorted(Comparator.comparing(RendezVous::getDateRendezVous).reversed())
                .toList();

        Map<String, List<RendezVous>> result = new LinkedHashMap<>();
        result.put("planifies", planifies);
        result.put("passes",    passes);
        return result;
    }

    // ─── Logique métier : créneaux disponibles ────────────────────────────────

    @Transactional(readOnly = true)
    public Map<String, Object> getAvailableSlots(Integer medecinId, int year, int month) {
        LocalDateTime from = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime to   = from.plusMonths(1);
        var rdvs = rendezVousRepository.findByMedecinAndMonthRange(medecinId, from, to);

        Map<String, Set<Integer>> occupied = new HashMap<>();
        for (RendezVous r : rdvs) {
            String key = r.getDateRendezVous().toLocalDate().toString();
            occupied.computeIfAbsent(key, k -> new HashSet<>())
                    .add(r.getDateRendezVous().getHour());
        }

        int daysInMonth = java.time.YearMonth.of(year, month).lengthOfMonth();
        Map<String, Object> calendar = new LinkedHashMap<>();
        var today = LocalDateTime.now().toLocalDate();

        for (int day = 1; day <= daysInMonth; day++) {
            var date = java.time.LocalDate.of(year, month, day);
            if (date.isBefore(today)) continue;

            String key = date.toString();
            Set<Integer> occ = occupied.getOrDefault(key, Set.of());

            List<Integer> available = new ArrayList<>();
            for (int h = 8; h < 16; h++) {
                if (!occ.contains(h)) available.add(h);
            }

            Map<String, Object> slot = new LinkedHashMap<>();
            slot.put("date",          key);
            slot.put("day",           day);
            slot.put("dayOfWeek",     date.getDayOfWeek().toString());
            slot.put("available",     available);
            slot.put("reserved",      new ArrayList<>(occ));
            slot.put("isFullyBooked", available.isEmpty());
            slot.put("isPast",        date.isBefore(today));
            calendar.put(key, slot);
        }
        return calendar;
    }

    // ─── Suppression en cascade (utilisé par AdminController) ────────────────

    public void deleteAllByMedecin(Integer medecinId) {
        rendezVousRepository.deleteAll(
                rendezVousRepository.findByMedecinIDWithRelations(medecinId));
    }

    public void deleteAllByPatient(Integer patientId) {
        rendezVousRepository.deleteAll(
                rendezVousRepository.findByPatientIDWithRelations(patientId));
    }
}
