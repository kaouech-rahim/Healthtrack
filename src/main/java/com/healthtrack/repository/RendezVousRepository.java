package com.healthtrack.repository;

import com.healthtrack.model.RendezVous;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RendezVousRepository extends JpaRepository<RendezVous, Integer> {

    @Query("""
        SELECT r FROM RendezVous r
        JOIN FETCH r.medecin m JOIN FETCH m.user
        JOIN FETCH r.patient p JOIN FETCH p.user
        WHERE r.medecinID = :medecinId
        ORDER BY r.dateRendezVous ASC
        """)
    List<RendezVous> findByMedecinIDWithRelations(@Param("medecinId") Integer medecinId);

    @Query("""
        SELECT r FROM RendezVous r
        JOIN FETCH r.medecin m JOIN FETCH m.user
        JOIN FETCH r.patient p JOIN FETCH p.user
        WHERE r.patientID = :patientId
        ORDER BY r.dateRendezVous ASC
        """)
    List<RendezVous> findByPatientIDWithRelations(@Param("patientId") Integer patientId);

    @Query("""
        SELECT r FROM RendezVous r
        JOIN FETCH r.medecin m JOIN FETCH m.user
        JOIN FETCH r.patient p JOIN FETCH p.user
        WHERE r.rendezVousID = :id
        """)
    Optional<RendezVous> findByIdWithRelations(@Param("id") Integer id);

    // Vérification d'un conflit de créneau : même médecin, même heure (fenêtre 1h), non annulé
    @Query("""
        SELECT COUNT(r) FROM RendezVous r
        WHERE r.medecinID = :medecinId
          AND r.dateRendezVous >= :start
          AND r.dateRendezVous < :end
          AND r.statut <> 'Annulé'
        """)
    Long countConflict(@Param("medecinId") Integer medecinId,
                       @Param("start") LocalDateTime start,
                       @Param("end") LocalDateTime end);

    @Query("""
        SELECT r FROM RendezVous r
        WHERE r.medecinID = :medecinId
          AND r.statut <> 'Annulé'
          AND r.dateRendezVous >= :from
          AND r.dateRendezVous < :to
        """)
    List<RendezVous> findByMedecinAndMonthRange(@Param("medecinId") Integer medecinId,
                                                @Param("from") LocalDateTime from,
                                                @Param("to") LocalDateTime to);
}
