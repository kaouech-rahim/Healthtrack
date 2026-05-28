package com.healthtrack.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.List;

@Entity
@Table(name = "Medecins")
public class Medecin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MedecinID")
    private Integer medecinID;

    @Column(name = "UserID", nullable = false)
    private Integer userID;

    @NotNull
    @Size(max = 100)
    @Column(name = "Specialite", length = 100, nullable = false)
    private String specialite;

    @NotNull
    @Size(max = 20)
    @Column(name = "CIN", length = 20, nullable = false, unique = true)
    private String cin;

    @Size(max = 500)
    @Column(name = "Attestation", length = 500)
    private String attestation;

    @Column(name = "Valide", nullable = false)
    private Boolean valide = false;

    @Column(name = "Latitude")
    private Double latitude;

    @Column(name = "Longitude")
    private Double longitude;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "UserID", insertable = false, updatable = false)
    private User user;

    @OneToMany(mappedBy = "medecin")
    private List<RendezVous> rendezVous;

    // ─── Constructors ──────────────────────────────────────────────────────────
    public Medecin() {}

    // ─── Getters / Setters ─────────────────────────────────────────────────────
    public Integer getMedecinID() { return medecinID; }
    public void setMedecinID(Integer medecinID) { this.medecinID = medecinID; }

    public Integer getUserID() { return userID; }
    public void setUserID(Integer userID) { this.userID = userID; }

    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }

    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }

    public String getAttestation() { return attestation; }
    public void setAttestation(String attestation) { this.attestation = attestation; }

    public Boolean getValide() { return valide; }
    public void setValide(Boolean valide) { this.valide = valide; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public List<RendezVous> getRendezVous() { return rendezVous; }
    public void setRendezVous(List<RendezVous> rendezVous) { this.rendezVous = rendezVous; }
}
