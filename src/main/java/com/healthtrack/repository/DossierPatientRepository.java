package com.healthtrack.repository;

import com.healthtrack.dto.DossierMedecinDto;
import com.healthtrack.model.DossierPatient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DossierPatientRepository extends JpaRepository<DossierPatient, Integer> {

    @Query("""
        SELECT d FROM DossierPatient d
        JOIN FETCH d.medecin m JOIN FETCH m.user
        WHERE d.patientID = :patientId
        ORDER BY d.dateConsultation DESC
        """)
    List<DossierPatient> findByPatientIDOrderByDateConsultationDesc(@Param("patientId") Integer patientId);

    @Query("""
        SELECT d FROM DossierPatient d
        JOIN FETCH d.patient p JOIN FETCH p.user
        JOIN FETCH d.medecin m JOIN FETCH m.user
        JOIN FETCH d.rendezVous
        WHERE d.dossierID = :id AND d.medecinID = :medecinId
        """)
    Optional<DossierPatient> findByIdAndMedecinID(@Param("id") Integer id,
                                                   @Param("medecinId") Integer medecinId);

    @Query("""
        SELECT d FROM DossierPatient d
        JOIN FETCH d.patient p JOIN FETCH p.user
        JOIN FETCH d.medecin m JOIN FETCH m.user
        JOIN FETCH d.rendezVous
        WHERE d.dossierID = :id AND d.patientID = :patientId
        """)
    Optional<DossierPatient> findByIdAndPatientID(@Param("id") Integer id,
                                                   @Param("patientId") Integer patientId);

    List<DossierPatient> findByMedecinID(Integer medecinId);

    List<DossierPatient> findByPatientID(Integer patientId);

    @Query("""
        SELECT new com.healthtrack.dto.DossierMedecinDto(
            d.dossierID, d.numeroDossier, d.dateConsultation,
            pu.prenom, pu.nom, d.age, d.sexe, d.imc, d.diagnostic, d.traitement
        )
        FROM DossierPatient d
        JOIN d.patient p JOIN p.user pu
        WHERE d.medecinID = :medecinId
        ORDER BY d.dateConsultation DESC
        """)
    List<DossierMedecinDto> findDtoByMedecinID(@Param("medecinId") Integer medecinId);

    // Pour générer le numéro de dossier auto (A001, A002…)
    @Query("SELECT d FROM DossierPatient d WHERE d.numeroDossier LIKE 'A%' ORDER BY d.numeroDossier DESC")
    List<DossierPatient> findLastDossierWithAPrefix();
}
