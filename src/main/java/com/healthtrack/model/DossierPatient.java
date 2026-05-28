package com.healthtrack.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "DossiersPatients")
public class DossierPatient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DossierID")
    private Integer dossierID;

    @Column(name = "RendezVousID", nullable = false)
    private Integer rendezVousID;

    @Column(name = "MedecinID", nullable = false)
    private Integer medecinID;

    @Column(name = "PatientID", nullable = false)
    private Integer patientID;

    @NotNull
    @Size(max = 200)
    @Column(name = "NomComplet", length = 200, nullable = false)
    private String nomComplet;

    @Size(max = 50)
    @Column(name = "NumeroDossier", length = 50)
    private String numeroDossier;

    @NotNull
    @Column(name = "Age", nullable = false)
    private Integer age;

    @NotNull
    @Size(max = 20)
    @Column(name = "Sexe", length = 20, nullable = false)
    private String sexe;

    @NotNull
    @Column(name = "DateConsultation", nullable = false)
    private LocalDateTime dateConsultation;

    @NotNull
    @Column(name = "Taille", nullable = false, precision = 5, scale = 2)
    private BigDecimal taille;

    @NotNull
    @Column(name = "Poids", nullable = false, precision = 5, scale = 2)
    private BigDecimal poids;

    @Column(name = "IMC", precision = 5, scale = 2)
    private BigDecimal imc;

    @NotNull
    @Size(max = 50)
    @Column(name = "TensionArterielle", length = 50, nullable = false)
    private String tensionArterielle;

    @NotNull
    @Column(name = "FrequenceCardiaque", nullable = false)
    private Integer frequenceCardiaque;

    @NotNull
    @Column(name = "Temperature", nullable = false, precision = 4, scale = 1)
    private BigDecimal temperature;

    @Column(name = "HbA1c", precision = 5, scale = 2)
    private BigDecimal hbA1c;

    @Column(name = "Cholesterol", precision = 6, scale = 2)
    private BigDecimal cholesterol;

    @NotNull
    @Size(max = 1000)
    @Column(name = "Allergies", length = 1000, nullable = false)
    private String allergies;

    @Size(max = 2000)
    @Column(name = "Diagnostic", length = 2000)
    private String diagnostic;

    @Size(max = 2000)
    @Column(name = "Traitement", length = 2000)
    private String traitement;

    @Size(max = 2000)
    @Column(name = "Notes", length = 2000)
    private String notes;

    @Column(name = "DateAjout")
    private LocalDateTime dateAjout = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RendezVousID", insertable = false, updatable = false)
    private RendezVous rendezVous;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MedecinID", insertable = false, updatable = false)
    private Medecin medecin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PatientID", insertable = false, updatable = false)
    private Patient patient;

    // ─── Constructors ──────────────────────────────────────────────────────────
    public DossierPatient() {}

    // ─── Getters / Setters ─────────────────────────────────────────────────────
    public Integer getDossierID() { return dossierID; }
    public void setDossierID(Integer dossierID) { this.dossierID = dossierID; }

    public Integer getRendezVousID() { return rendezVousID; }
    public void setRendezVousID(Integer rendezVousID) { this.rendezVousID = rendezVousID; }

    public Integer getMedecinID() { return medecinID; }
    public void setMedecinID(Integer medecinID) { this.medecinID = medecinID; }

    public Integer getPatientID() { return patientID; }
    public void setPatientID(Integer patientID) { this.patientID = patientID; }

    public String getNomComplet() { return nomComplet; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }

    public String getNumeroDossier() { return numeroDossier; }
    public void setNumeroDossier(String numeroDossier) { this.numeroDossier = numeroDossier; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getSexe() { return sexe; }
    public void setSexe(String sexe) { this.sexe = sexe; }

    public LocalDateTime getDateConsultation() { return dateConsultation; }
    public void setDateConsultation(LocalDateTime dateConsultation) { this.dateConsultation = dateConsultation; }

    public BigDecimal getTaille() { return taille; }
    public void setTaille(BigDecimal taille) { this.taille = taille; }

    public BigDecimal getPoids() { return poids; }
    public void setPoids(BigDecimal poids) { this.poids = poids; }

    public BigDecimal getImc() { return imc; }
    public void setImc(BigDecimal imc) { this.imc = imc; }

    public String getTensionArterielle() { return tensionArterielle; }
    public void setTensionArterielle(String tensionArterielle) { this.tensionArterielle = tensionArterielle; }

    public Integer getFrequenceCardiaque() { return frequenceCardiaque; }
    public void setFrequenceCardiaque(Integer frequenceCardiaque) { this.frequenceCardiaque = frequenceCardiaque; }

    public BigDecimal getTemperature() { return temperature; }
    public void setTemperature(BigDecimal temperature) { this.temperature = temperature; }

    public BigDecimal getHbA1c() { return hbA1c; }
    public void setHbA1c(BigDecimal hbA1c) { this.hbA1c = hbA1c; }

    public BigDecimal getCholesterol() { return cholesterol; }
    public void setCholesterol(BigDecimal cholesterol) { this.cholesterol = cholesterol; }

    public String getAllergies() { return allergies; }
    public void setAllergies(String allergies) { this.allergies = allergies; }

    public String getDiagnostic() { return diagnostic; }
    public void setDiagnostic(String diagnostic) { this.diagnostic = diagnostic; }

    public String getTraitement() { return traitement; }
    public void setTraitement(String traitement) { this.traitement = traitement; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getDateAjout() { return dateAjout; }
    public void setDateAjout(LocalDateTime dateAjout) { this.dateAjout = dateAjout; }

    public RendezVous getRendezVous() { return rendezVous; }
    public void setRendezVous(RendezVous rendezVous) { this.rendezVous = rendezVous; }

    public Medecin getMedecin() { return medecin; }
    public void setMedecin(Medecin medecin) { this.medecin = medecin; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
}
