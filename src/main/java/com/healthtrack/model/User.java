package com.healthtrack.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "Users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "UserID")
    private Integer userID;

    @NotNull
    @Size(max = 50)
    @Column(name = "Role", length = 50, nullable = false)
    private String role;

    @NotNull
    @Size(max = 100)
    @Column(name = "Nom", length = 100, nullable = false)
    private String nom;

    @NotNull
    @Size(max = 100)
    @Column(name = "Prenom", length = 100, nullable = false)
    private String prenom;

    @NotNull
    @Email
    @Size(max = 200)
    @Column(name = "Email", length = 200, nullable = false, unique = true)
    private String email;

    @Size(max = 20)
    @Column(name = "Num_Tel", length = 20)
    private String numTel;

    @NotNull
    @Size(max = 500)
    @Column(name = "MotDePasse", length = 500, nullable = false)
    private String motDePasse;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Medecin medecin;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Patient patient;

    // ─── Constructors ──────────────────────────────────────────────────────────
    public User() {}

    // ─── Getters / Setters ─────────────────────────────────────────────────────
    public Integer getUserID() { return userID; }
    public void setUserID(Integer userID) { this.userID = userID; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNumTel() { return numTel; }
    public void setNumTel(String numTel) { this.numTel = numTel; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public Medecin getMedecin() { return medecin; }
    public void setMedecin(Medecin medecin) { this.medecin = medecin; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
}
