package com.healthtrack.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "Patients")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PatientID")
    private Integer patientID;

    @Column(name = "UserID", nullable = false)
    private Integer userID;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "UserID", insertable = false, updatable = false)
    private User user;

    @OneToMany(mappedBy = "patient")
    private List<RendezVous> rendezVous;

    // ─── Constructors ──────────────────────────────────────────────────────────
    public Patient() {}

    // ─── Getters / Setters ─────────────────────────────────────────────────────
    public Integer getPatientID() { return patientID; }
    public void setPatientID(Integer patientID) { this.patientID = patientID; }

    public Integer getUserID() { return userID; }
    public void setUserID(Integer userID) { this.userID = userID; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public List<RendezVous> getRendezVous() { return rendezVous; }
    public void setRendezVous(List<RendezVous> rendezVous) { this.rendezVous = rendezVous; }
}
