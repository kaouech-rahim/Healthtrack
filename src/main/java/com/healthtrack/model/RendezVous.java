package com.healthtrack.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "RendezVous")
public class RendezVous {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RendezVousID")
    private Integer rendezVousID;

    @NotNull
    @Column(name = "DateRendezVous", nullable = false)
    private LocalDateTime dateRendezVous;

    @Column(name = "MedecinID", nullable = false)
    private Integer medecinID;

    @Column(name = "PatientID", nullable = false)
    private Integer patientID;

    @NotNull
    @Size(max = 50)
    @Column(name = "Statut", length = 50, nullable = false)
    private String statut = "En attente";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MedecinID", insertable = false, updatable = false)
    private Medecin medecin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PatientID", insertable = false, updatable = false)
    private Patient patient;

    // ─── Constructors ──────────────────────────────────────────────────────────
    public RendezVous() {}

    // ─── Getters / Setters ─────────────────────────────────────────────────────
    public Integer getRendezVousID() { return rendezVousID; }
    public void setRendezVousID(Integer rendezVousID) { this.rendezVousID = rendezVousID; }

    public LocalDateTime getDateRendezVous() { return dateRendezVous; }
    public void setDateRendezVous(LocalDateTime dateRendezVous) { this.dateRendezVous = dateRendezVous; }

    public Integer getMedecinID() { return medecinID; }
    public void setMedecinID(Integer medecinID) { this.medecinID = medecinID; }

    public Integer getPatientID() { return patientID; }
    public void setPatientID(Integer patientID) { this.patientID = patientID; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public Medecin getMedecin() { return medecin; }
    public void setMedecin(Medecin medecin) { this.medecin = medecin; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
}