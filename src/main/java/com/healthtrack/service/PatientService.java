package com.healthtrack.service;

import com.healthtrack.model.Patient;
import com.healthtrack.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public Patient createPatient(Integer userId) {
        Patient patient = new Patient();
        patient.setUserID(userId);
        return patientRepository.save(patient);
    }

    public void delete(Patient patient) {
        patientRepository.delete(patient);
    }

    @Transactional(readOnly = true)
    public long count() {
        return patientRepository.count();
    }
}
