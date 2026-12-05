package com.avanza.tea.profiles.infraestructure.persistence.jpa.mapper;

import com.avanza.tea.profiles.domain.model.aggregates.Patients;
import com.avanza.tea.profiles.domain.model.enums.Gender;
import com.avanza.tea.profiles.domain.model.enums.StatusPatient;
import com.avanza.tea.profiles.domain.model.enums.SupportLevel;
import com.avanza.tea.profiles.domain.model.valueobjets.BirthDate;
import com.avanza.tea.profiles.domain.model.valueobjets.RegistrationDate;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.PatientEntity;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.PersonEntity;

import org.springframework.stereotype.Component;

@Component
public class PatientMapper {

    public PatientEntity toEntity(Patients patients){
        PatientEntity patientEntity = new PatientEntity();

        patientEntity.setIdpatient(patients.getIdPatient());

        PersonEntity personEntity = new PersonEntity();
        personEntity.setIdperson(patients.getIdPerson());
        patientEntity.setPerson(personEntity);

        patientEntity.setBirthDate(patients.getBirthDate().value());
        patientEntity.setGender(patients.getGender().name());
        patientEntity.setSupportLevel(patients.getSupportLevel().name());
        patientEntity.setRegistrationDate(patients.getRegistrationDate().value());
        patientEntity.setStatus(patients.getStatus().name());

        patientEntity.setDiagnosisDate(patients.getDiagnosisDate());
        patientEntity.setObservations(patients.getObservations());
        return patientEntity;
    }

    public Patients toDomain(PatientEntity patientEntity){

        Long idPerson = (patientEntity.getPerson() != null)
                ? patientEntity.getPerson().getIdperson()
                : null;

        Patients patient = new Patients(
                patientEntity.getIdpatient(),
                idPerson,
                new BirthDate(patientEntity.getBirthDate()),
                Gender.valueOf(patientEntity.getGender()),
                SupportLevel.valueOf(patientEntity.getSupportLevel()),
                new RegistrationDate(patientEntity.getRegistrationDate()),
                StatusPatient.valueOf(patientEntity.getStatus())
        );
        patient.updateClinicalDetails(patientEntity.getDiagnosisDate(), patientEntity.getObservations(),
                patientEntity.getGuardian() == null ? null : patientEntity.getGuardian().getIdguardian(),
                patientEntity.getSpecialist() == null ? null : patientEntity.getSpecialist().getIdspecialist());
        return patient;
    }
}
