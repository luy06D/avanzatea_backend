package com.avanza.tea.profiles.application;

import com.avanza.tea.profiles.application.dto.PersonResponseDto;
import com.avanza.tea.profiles.domain.model.aggregates.Guardian;
import com.avanza.tea.profiles.domain.model.aggregates.Patients;
import com.avanza.tea.profiles.domain.model.aggregates.Person;
import com.avanza.tea.profiles.domain.model.enums.DocumentType;
import com.avanza.tea.profiles.domain.model.enums.Gender;
import com.avanza.tea.profiles.domain.model.enums.StatusPatient;
import com.avanza.tea.profiles.domain.model.enums.SupportLevel;
import com.avanza.tea.profiles.domain.model.valueobjets.BirthDate;
import com.avanza.tea.profiles.domain.model.valueobjets.RegistrationDate;
import com.avanza.tea.profiles.domain.repositories.GuardianRepository;
import com.avanza.tea.profiles.domain.repositories.PatientRepository;
import com.avanza.tea.profiles.domain.repositories.PersonRepository;
import com.avanza.tea.profiles.domain.repositories.SpecialistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class PatientService {
    private final PatientRepository patients;
    private final PersonRepository persons;
    private final GuardianRepository guardians;
    private final SpecialistRepository specialists;

    public PatientService(PatientRepository patients, PersonRepository persons, GuardianRepository guardians,
                          SpecialistRepository specialists) {
        this.patients = patients;
        this.persons = persons;
        this.guardians = guardians;
        this.specialists = specialists;
    }

    @Transactional
    public PatientView create(PatientRequest request) {
        if (request.idPerson() == null || !persons.existsById(request.idPerson())) {
            throw new IllegalArgumentException("La persona indicada no existe");
        }
        Patients patient = Patients.createNew(request.idPerson(), new BirthDate(request.birthDate()),
                request.gender(), request.supportLevel(), new RegistrationDate(LocalDate.now()),
                request.status() == null ? StatusPatient.ACTIVE : request.status());
        applyDetails(patient, request);
        return view(patients.savePatien(patient));
    }

    public List<PatientView> list(String search, SupportLevel supportLevel, StatusPatient status) {
        String term = search == null ? "" : search.strip().toLowerCase(Locale.ROOT);
        return patients.findAll().stream()
                .filter(patient -> supportLevel == null || patient.getSupportLevel() == supportLevel)
                .filter(patient -> status == null || patient.getStatus() == status)
                .map(this::view)
                .filter(patient -> term.isEmpty() || searchableText(patient).contains(term))
                .toList();
    }

    public Optional<PatientView> find(Long id) {
        return patients.findById(id).map(this::view);
    }

    @Transactional
    public Optional<PatientView> update(Long id, PatientRequest request) {
        return patients.findById(id).map(patient -> {
            if (request.idPerson() != null && !request.idPerson().equals(patient.getIdPerson())) {
                throw new IllegalArgumentException("La persona del paciente no se puede reasignar");
            }
            patient.updatePerson(new BirthDate(request.birthDate()), request.gender(), request.supportLevel(),
                    request.status() == null ? patient.getStatus() : request.status());
            applyDetails(patient, request);
            return view(patients.savePatien(patient));
        });
    }

    @Transactional
    public Optional<PatientView> changeStatus(Long id, StatusPatient status) {
        return patients.findById(id).map(patient -> {
            patient.changeStatus(status);
            return view(patients.savePatien(patient));
        });
    }

    public List<GuardianView> listGuardians() {
        return guardians.findAll().stream().map(this::guardianView).toList();
    }

    public Optional<GuardianView> findGuardian(Long id) {
        return guardians.findById(id).map(this::guardianView);
    }

    @Transactional
    public GuardianView createGuardian(GuardianRequest request) {
        var person = guardianPerson(request);
        return guardianView(guardians.saveGuardian(Guardian.createNew(person.getIdPerson(),
                request.relationship().strip(), person.getIdentity(), request.address())));
    }

    @Transactional
    public Optional<GuardianView> updateGuardian(Long id, GuardianRequest request) {
        return guardians.findById(id).map(guardian -> {
            var person = guardianPerson(request);
            if (!guardian.getIdPerson().equals(person.getIdPerson())) {
                throw new IllegalArgumentException("La persona del representante es fija.");
            }
            guardian.updateGuardian(person.getIdPerson(), request.relationship().strip(),
                    person.getIdentity(), request.address());
            return guardianView(guardians.saveGuardian(guardian));
        });
    }

    private Person guardianPerson(GuardianRequest request) {
        if (request.idPerson() == null || request.relationship() == null || request.relationship().isBlank()
                || request.relationship().length() > 30 || (request.address() != null && request.address().length() > 150)) {
            throw new IllegalArgumentException("La persona y un parentesco válido son obligatorios");
        }
        Person person = persons.findById(request.idPerson())
                .orElseThrow(() -> new IllegalArgumentException("La persona indicada no existe"));
        if (person.getIdentity().type() != DocumentType.DNI) {
            throw new IllegalArgumentException("El representante debe tener DNI");
        }
        return person;
    }

    private void applyDetails(Patients patient, PatientRequest request) {
        if (request.idGuardian() != null && guardians.findById(request.idGuardian()).isEmpty()) {
            throw new IllegalArgumentException("El representante indicado no existe");
        }
        if (request.idSpecialist() != null && specialists.findById(request.idSpecialist()).isEmpty()) {
            throw new IllegalArgumentException("El especialista indicado no existe");
        }
        patient.updateClinicalDetails(request.diagnosisDate(), request.observations(),
                request.idGuardian(), request.idSpecialist());
    }

    private PatientView view(Patients patient) {
        PersonResponseDto person = persons.findById(patient.getIdPerson()).map(PersonResponseDto::fromDomain).orElseThrow();
        GuardianView guardian = Optional.ofNullable(patient.getIdGuardian())
                .flatMap(guardians::findById)
                .map(this::guardianView)
                .orElse(null);
        return new PatientView(patient.getIdPatient(), person, patient.getBirthDate().value(), patient.getGender(),
                patient.getSupportLevel(), patient.getRegistrationDate().value(), patient.getStatus(),
                patient.getDiagnosisDate(), patient.getObservations(), guardian, patient.getIdSpecialist());
    }

    private GuardianView guardianView(Guardian guardian) {
        Person person = persons.findById(guardian.getIdPerson()).orElseThrow();
        return new GuardianView(guardian.getIdGuardian(), PersonResponseDto.fromDomain(person), guardian.getRelationship(), guardian.getAddress());
    }

    private String searchableText(PatientView patient) {
        String guardianName = patient.guardian() == null ? "" :
                patient.guardian().person().name() + " " + patient.guardian().person().lastname();
        return (patient.idPatient() + " " + patient.person().name() + " " + patient.person().lastname()
                + " " + guardianName).toLowerCase(Locale.ROOT);
    }

    public record PatientRequest(Long idPerson, LocalDate birthDate, Gender gender, SupportLevel supportLevel,
                                 StatusPatient status, LocalDate diagnosisDate, String observations,
                                 Long idGuardian, Long idSpecialist) {}

    public record PatientView(Long idPatient, PersonResponseDto person, LocalDate birthDate, Gender gender,
                              SupportLevel supportLevel, LocalDate registrationDate, StatusPatient status,
                              LocalDate diagnosisDate, String observations, GuardianView guardian, Long idSpecialist) {}

    public record GuardianRequest(Long idPerson, String relationship, String address) {}

    public record GuardianView(Long idGuardian, PersonResponseDto person, String relationship, String address) {}
}
