package com.avanza.tea.profiles.domain.model.aggregates;

import com.avanza.tea.profiles.domain.model.enums.Gender;
import com.avanza.tea.profiles.domain.model.enums.StatusPatient;
import com.avanza.tea.profiles.domain.model.enums.SupportLevel;
import com.avanza.tea.profiles.domain.model.valueobjets.BirthDate;
import com.avanza.tea.profiles.domain.model.valueobjets.RegistrationDate;
import java.time.LocalDate;

public class Patients {
    private Long idPatient;
    private Long idPerson;
    private BirthDate birthDate;
    private Gender gender;
    private SupportLevel supportLevel;
    private RegistrationDate registrationDate;
    private StatusPatient status;
    private LocalDate diagnosisDate;
    private String observations;
    private Long idGuardian;
    private Long idSpecialist;

    public void changeStatus(StatusPatient status) {
        if (status == null) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }
        this.status = status;
    }

    public void updateClinicalDetails(LocalDate diagnosisDate, String observations, Long idGuardian, Long idSpecialist) {
        if (diagnosisDate != null && (diagnosisDate.isBefore(birthDate.value()) || diagnosisDate.isAfter(LocalDate.now()))) {
            throw new IllegalArgumentException("La fecha de diagnóstico debe estar entre el nacimiento y hoy");
        }
        if (observations != null && observations.length() > 2000) {
            throw new IllegalArgumentException("Las observaciones no pueden superar 2000 caracteres");
        }
        this.diagnosisDate = diagnosisDate;
        this.observations = observations;
        this.idGuardian = idGuardian;
        this.idSpecialist = idSpecialist;
    }

    public LocalDate getDiagnosisDate() { return diagnosisDate; }
    public String getObservations() { return observations; }
    public Long getIdGuardian() { return idGuardian; }
    public Long getIdSpecialist() { return idSpecialist; }

    public Patients(Long idPatient, Long idPerson, BirthDate birthDate, Gender gender, SupportLevel supportLevel, RegistrationDate registrationDate, StatusPatient status) {
        this.idPatient = idPatient;
        this.idPerson = idPerson;
        this.birthDate = birthDate;
        this.gender = gender;
        this.supportLevel = supportLevel;
        this.registrationDate = registrationDate;
        this.status = status;
    }

    // Create Patient
    public static Patients createNew( Long idPerson, BirthDate birthDate, Gender gender, SupportLevel supportLevel, RegistrationDate registrationDate, StatusPatient status){
        if(idPerson == null || gender == null || supportLevel == null || birthDate == null){
            throw new IllegalArgumentException("Complete los campos obligatorios");
        }
        return new Patients(null, idPerson, birthDate, gender, supportLevel, registrationDate, status);
    }

    //Update Patient
    public void updatePerson(BirthDate birthDate, Gender gender, SupportLevel supportLevel, StatusPatient status ){
        if( birthDate == null || gender == null || supportLevel == null ){
            throw new IllegalArgumentException("Complete los campos obligatorios");
        }

        this.birthDate = birthDate;
        this.gender = gender;
        this.supportLevel = supportLevel;
        this.status = status;
    }

    // Dar de alta un paciente
    public void discharge(){
        if(this.status == StatusPatient.DISCHARGED){
            throw new IllegalArgumentException("El paciente se encuentra dado de alta");
        }

        this.status = StatusPatient.DISCHARGED;
    }

    //Suspender un paciente
    public void suspend(){
        if(this.status == StatusPatient.SUSPENDED){
            throw new IllegalArgumentException("El paciente ya esta inactivo");
        }

        this.status = StatusPatient.SUSPENDED;
    }

    // Activar paciente nuevamente
    public void reactive(){
        if(this.status == StatusPatient.ACTIVE){
            throw new IllegalArgumentException("Paciente activado correctamente");
        }

        this.status = StatusPatient.ACTIVE;
    }

    public Long getIdPatient() {
        return idPatient;
    }

    public Long getIdPerson() {
        return idPerson;
    }

    public BirthDate getBirthDate() {
        return birthDate;
    }

    public Gender getGender() {
        return gender;
    }

    public SupportLevel getSupportLevel() {
        return supportLevel;
    }

    public RegistrationDate getRegistrationDate() {
        return registrationDate;
    }

    public StatusPatient getStatus() {
        return status;
    }
}
