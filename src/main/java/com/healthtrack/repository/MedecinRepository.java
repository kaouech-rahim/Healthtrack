package com.healthtrack.repository;

import com.healthtrack.model.Medecin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedecinRepository extends JpaRepository<Medecin, Integer> {

    boolean existsByCin(String cin);

    @Query("SELECT m FROM Medecin m JOIN FETCH m.user WHERE m.valide = false")
    List<Medecin> findMedecinsEnAttente();

    @Query("SELECT m FROM Medecin m JOIN FETCH m.user WHERE m.valide = true")
    List<Medecin> findMedecinsValides();

    @Query("SELECT m FROM Medecin m JOIN FETCH m.user WHERE m.medecinID = :id")
    Optional<Medecin> findByIdWithUser(Integer id);

    @Query("SELECT DISTINCT m.specialite FROM Medecin m WHERE m.valide = true ORDER BY m.specialite")
    List<String> findSpecialitesDistinctes();

    @Query("SELECT m FROM Medecin m JOIN FETCH m.user WHERE m.valide = true AND m.specialite = :specialite AND m.latitude IS NOT NULL AND m.longitude IS NOT NULL")
    List<Medecin> findBySpecialiteValide(@Param("specialite") String specialite);

    long countByValide(boolean valide);
}
