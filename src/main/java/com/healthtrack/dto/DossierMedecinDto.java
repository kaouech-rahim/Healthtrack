package com.healthtrack.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DossierMedecinDto {

    private final Integer dossierID;
    private final String numeroDossier;
    private final LocalDateTime dateConsultation;
    private final String patientPrenom;
    private final String patientNom;
    private final Integer age;
    private final String sexe;
    private final BigDecimal imc;
    private final String diagnostic;
    private final String traitement;

    public DossierMedecinDto(Integer dossierID, String numeroDossier, LocalDateTime dateConsultation,
                              String patientPrenom, String patientNom, Integer age, String sexe,
                              BigDecimal imc, String diagnostic, String traitement) {
        this.dossierID         = dossierID;
        this.numeroDossier     = numeroDossier;
        this.dateConsultation  = dateConsultation;
        this.patientPrenom     = patientPrenom;
        this.patientNom        = patientNom;
        this.age               = age;
        this.sexe              = sexe;
        this.imc               = imc;
        this.diagnostic        = diagnostic;
        this.traitement        = traitement;
    }

    public Integer getDossierID()              { return dossierID; }
    public String getNumeroDossier()           { return numeroDossier; }
    public LocalDateTime getDateConsultation() { return dateConsultation; }
    public String getPatientPrenom()           { return patientPrenom; }
    public String getPatientNom()              { return patientNom; }
    public Integer getAge()                    { return age; }
    public String getSexe()                    { return sexe; }
    public BigDecimal getImc()                 { return imc; }
    public String getDiagnostic()              { return diagnostic; }
    public String getTraitement()              { return traitement; }
}
