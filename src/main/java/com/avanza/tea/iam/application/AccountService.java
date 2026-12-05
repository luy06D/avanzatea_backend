package com.avanza.tea.iam.application;

import com.avanza.tea.iam.application.commands.RegisterUserCommand;
import com.avanza.tea.iam.application.dto.UserResponseDto;
import com.avanza.tea.iam.application.handlers.commands.RegisterUserCommandHandler;
import com.avanza.tea.iam.domain.model.aggregates.User;
import com.avanza.tea.iam.domain.model.enums.RolUser;
import com.avanza.tea.iam.domain.model.enums.StateUser;
import com.avanza.tea.iam.domain.repositories.UserRepository;
import com.avanza.tea.profiles.application.commands.RegisterPersonCommand;
import com.avanza.tea.profiles.application.dto.PersonResponseDto;
import com.avanza.tea.profiles.application.handlers.commands.RegisterPersonCommandHandler;
import com.avanza.tea.profiles.domain.model.aggregates.Person;
import com.avanza.tea.profiles.domain.model.valueobjets.Email;
import com.avanza.tea.profiles.domain.model.valueobjets.Phone;
import com.avanza.tea.profiles.domain.repositories.PersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AccountService {
    private final UserRepository users;
    private final PersonRepository persons;
    private final RegisterPersonCommandHandler registerPerson;
    private final RegisterUserCommandHandler registerUser;

    public AccountService(UserRepository users, PersonRepository persons, RegisterPersonCommandHandler registerPerson,
                          RegisterUserCommandHandler registerUser) {
        this.users = users;
        this.persons = persons;
        this.registerPerson = registerPerson;
        this.registerUser = registerUser;
    }

    @Transactional
    public UserResponseDto register(SignupRequest request) {
        PersonResponseDto person = registerPerson.handle(new RegisterPersonCommand(request.name(), request.lastname(),
                request.documentType(), request.identity(), request.email(), request.phone()));
        return registerUser.handle(new RegisterUserCommand(person.idPerson(), request.username(),
                request.password(), RolUser.PACIENTE.name()));
    }

    public Optional<UserResponseDto> activeAccount(Long id) {
        return users.findById(id).filter(user -> user.getStatus() == StateUser.ACTIVE).map(UserResponseDto::fromDomain);
    }

    public Optional<PersonResponseDto> profile(Long personId) {
        return persons.findById(personId).map(PersonResponseDto::fromDomain);
    }

    @Transactional
    public Optional<PersonResponseDto> updateProfile(Long personId, ProfileRequest request) {
        if (request.name() == null || request.name().isBlank() || request.lastname() == null || request.lastname().isBlank()) {
            throw new IllegalArgumentException("El nombre y el apellido son obligatorios");
        }
        return persons.findById(personId).map(person -> {
            person.updatePerson(request.name(), request.lastname(), person.getIdentity(), new Email(request.email()),
                    request.phone() == null || request.phone().isBlank() ? null : new Phone(request.phone()));
            return PersonResponseDto.fromDomain(persons.savePerson(person));
        });
    }

    @Transactional
    public boolean changePassword(Long userId, PasswordRequest request) {
        Optional<User> account = users.findById(userId).filter(user -> user.getStatus() == StateUser.ACTIVE);
        if (account.isEmpty() || !UserPasswords.matches(request.currentPassword(), account.get().getPassword().password())) {
            return false;
        }
        account.get().changePassword(UserPasswords.encode(request.newPassword()));
        users.saveUser(account.get());
        return true;
    }

    public List<DirectoryEntry> directory(String search, RolUser role, StateUser status) {
        Map<Long, Person> people = persons.findAll().stream()
                .collect(Collectors.toMap(Person::getIdPerson, Function.identity()));
        String term = search == null ? "" : search.strip().toLowerCase(Locale.ROOT);
        return users.findAll().stream()
                .filter(user -> role == null || user.getRole() == role)
                .filter(user -> status == null || user.getStatus() == status)
                .map(user -> new DirectoryEntry(UserResponseDto.fromDomain(user),
                        PersonResponseDto.fromDomain(people.get(user.getIdPerson()))))
                .filter(entry -> term.isEmpty() || (entry.person().name() + " " + entry.person().lastname()
                        + " " + entry.person().email() + " " + entry.user().username())
                        .toLowerCase(Locale.ROOT).contains(term))
                .toList();
    }

    @Transactional
    public Optional<UserResponseDto> changeStatus(Long userId, StateUser status) {
        if (status == null) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }
        return users.findById(userId).map(user -> {
            if (user.getStatus() == status) {
                return UserResponseDto.fromDomain(user);
            }
            if (status == StateUser.ACTIVE) {
                user.activeUser();
            } else {
                user.inactiveUser();
            }
            return UserResponseDto.fromDomain(users.saveUser(user));
        });
    }

    public record SignupRequest(String name, String lastname, String documentType, String identity,
                                String email, String phone, String username, String password) {}
    public record ProfileRequest(String name, String lastname, String email, String phone) {}
    public record PasswordRequest(String currentPassword, String newPassword) {}
    public record DirectoryEntry(UserResponseDto user, PersonResponseDto person) {}
}
