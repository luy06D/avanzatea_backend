package com.avanza.tea.profiles.application;

import com.avanza.tea.profiles.application.dto.PersonResponseDto;
import com.avanza.tea.profiles.domain.model.aggregates.Specialist;
import com.avanza.tea.profiles.domain.model.enums.SpecialistStatus;
import com.avanza.tea.profiles.domain.model.enums.SpecialistType;
import com.avanza.tea.profiles.domain.model.valueobjets.CollegiateNumber;
import com.avanza.tea.profiles.domain.repositories.PersonRepository;
import com.avanza.tea.profiles.domain.repositories.SpecialistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class SpecialistService {
    private final SpecialistRepository specialists;
    private final PersonRepository persons;

    public SpecialistService(SpecialistRepository specialists, PersonRepository persons) {
        this.specialists = specialists;
        this.persons = persons;
    }

    @Transactional
    public SpecialistView create(SpecialistRequest request) {
        if (request.idPerson() == null || !persons.existsById(request.idPerson())) {
            throw new IllegalArgumentException("La persona indicada no existe");
        }
        if (request.specialty() == null) {
            throw new IllegalArgumentException("La especialidad es obligatoria");
        }
        SpecialistStatus status = request.status() == null ? SpecialistStatus.ACTIVE : request.status();
        Specialist specialist = Specialist.createNew(request.idPerson(), request.specialty(),
                CollegiateNumber.forRegistration(request.collegiateNumber()), status);
        return view(specialists.saveSpecialist(specialist));
    }

    public List<SpecialistView> list(SpecialistType specialty, SpecialistStatus status) {
        List<Specialist> results = specialty == null ? specialists.findAll() : specialists.findBySpecialty(specialty);
        return results.stream().filter(item -> status == null || item.getStatus() == status).map(this::view).toList();
    }

    public Optional<SpecialistView> find(Long id) {
        return specialists.findById(id).map(this::view);
    }

    @Transactional
    public Optional<SpecialistView> update(Long id, SpecialistRequest request) {
        return specialists.findById(id).map(specialist -> {
            if (request.idPerson() != null && !request.idPerson().equals(specialist.getIdPerson())) {
                throw new IllegalArgumentException("La persona del especialista no se puede reasignar");
            }
            specialist.updatePerson(request.specialty(), CollegiateNumber.forRegistration(request.collegiateNumber()),
                    request.status() == null ? specialist.getStatus() : request.status());
            return view(specialists.saveSpecialist(specialist));
        });
    }

    @Transactional
    public Optional<SpecialistView> changeStatus(Long id, SpecialistStatus status) {
        return specialists.findById(id).map(specialist -> {
            specialist.updatePerson(specialist.getSpecialty(), specialist.getCollegiateNumber(), status);
            return view(specialists.saveSpecialist(specialist));
        });
    }

    private SpecialistView view(Specialist specialist) {
        PersonResponseDto person = persons.findById(specialist.getIdPerson()).map(PersonResponseDto::fromDomain).orElseThrow();
        return new SpecialistView(specialist.getIdSpecialist(), person, specialist.getSpecialty(),
                specialist.getCollegiateNumber().value(), specialist.getRegistrationDate().value(), specialist.getStatus());
    }

    public record SpecialistRequest(Long idPerson, SpecialistType specialty, String collegiateNumber, SpecialistStatus status) {}

    public record SpecialistView(Long idSpecialist, PersonResponseDto person, SpecialistType specialty,
                                 String collegiateNumber, LocalDate registrationDate, SpecialistStatus status) {}
}
