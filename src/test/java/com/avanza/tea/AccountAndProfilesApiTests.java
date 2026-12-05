package com.avanza.tea;

import com.avanza.tea.iam.application.commands.RegisterUserCommand;
import com.avanza.tea.iam.application.handlers.commands.RegisterUserCommandHandler;
import com.avanza.tea.profiles.application.commands.RegisterPersonCommand;
import com.avanza.tea.profiles.application.handlers.commands.RegisterPersonCommandHandler;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class AccountAndProfilesApiTests {
    @Autowired WebApplicationContext context;
    @Autowired RegisterPersonCommandHandler persons;
    @Autowired RegisterUserCommandHandler users;
    @Autowired EntityManager entityManager;
    @Autowired JdbcTemplate jdbc;
    private MockMvc mvc;
    private final String suffix = UUID.randomUUID().toString().substring(0, 8);

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void registersPatientAccountAndChangesItsPassword() throws Exception {
        String email = "cuenta-" + suffix + "@example.org";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"Ana","lastname":"Ruiz","documentType":"PASSPORT","identity":"CP%s",
                 "email":"%s","username":"ana-%s","password":"original123","role":"ADMIN"}
                """.formatted(suffix.toUpperCase(java.util.Locale.ROOT), email, suffix)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("PACIENTE"));
        MockHttpSession session = session(login(email, "original123"));
        mvc.perform(get("/api/auth/profile").session(session))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value(email));
        mvc.perform(get("/api/users/directory").session(session)).andExpect(status().isForbidden());
        mvc.perform(put("/api/auth/password").session(session).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"currentPassword":"incorrecta","newPassword":"actualizada123"}
                        """)).andExpect(status().isBadRequest());
        mvc.perform(put("/api/auth/password").session(session).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"currentPassword":"original123","newPassword":"actualizada123"}
                        """)).andExpect(status().isNoContent());
        login(email, "original123").andExpect(status().isUnauthorized());
        login(email, "actualizada123").andExpect(status().isOk());
    }

    @Test
    void logsInAndLoadsTheProfileWhenALegacyDniHasNoStoredType() throws Exception {
        String email = "legacy-" + suffix + "@example.org";
        String dni = Integer.toString(40000000 + (suffix.hashCode() & 0x00ffffff));
        Long idPerson = persons.handle(new RegisterPersonCommand("Ana", "Ruiz", "DNI", dni, email, null)).idPerson();
        users.handle(new RegisterUserCommand(idPerson, "legacy-" + suffix, "original123", "ADMIN"));
        entityManager.flush();
        jdbc.update("UPDATE persons SET document_type = '' WHERE idperson = ?", idPerson);
        entityManager.clear();

        MockHttpSession session = session(login(email, "original123"));
        mvc.perform(get("/api/auth/profile").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentType").value("DNI"))
                .andExpect(jsonPath("$.identity").value(dni));
        mvc.perform(get("/api/users/directory").session(session).param("search", email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].person.documentType").value("DNI"));
    }

    @Test
    void managesPatientsAndSpecialistsWithAnAdminSession() throws Exception {
        String email = "admin-" + suffix + "@example.org";
        Long admin = person("AD", "Admin", email);
        users.handle(new RegisterUserCommand(admin, "admin-" + suffix, "original123", "ADMIN"));
        MockHttpSession session = session(login(email, "original123"));
        Long patient = person("PT", "Santiago", "patient-" + suffix + "@example.org");
        Long specialist = person("SP", "Andrea", "specialist-" + suffix + "@example.org");

        mvc.perform(get("/api/patients")).andExpect(status().isUnauthorized());
        String number = Integer.toString(100000000 + (suffix.hashCode() & 0x0fffffff));
        String dni = Integer.toString(10000000 + (suffix.hashCode() & 0x00ffffff));
        Long representative = persons.handle(new RegisterPersonCommand("Rosa", suffix, "DNI", dni,
                "guardian-" + suffix + "@example.org", null)).idPerson();
        var guardianResponse = mvc.perform(post("/api/patients/guardians").session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"idPerson":%d,"relationship":"Madre"}
                        """.formatted(representative)))
                .andExpect(status().isCreated()).andReturn();
        long guardianId = readId(guardianResponse.getResponse().getContentAsString(), "$.idGuardian");
        var specialistResponse = mvc.perform(post("/api/specialists").session(session).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"idPerson":%d,"specialty":"SPEECH_THERAPY","collegiateNumber":"%s"}
                        """.formatted(specialist, number)))
                .andExpect(status().isCreated()).andReturn();
        long specialistId = readId(specialistResponse.getResponse().getContentAsString(), "$.idSpecialist");
        mvc.perform(get("/api/specialists").session(session).param("status", "ACTIVE"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[?(@.idSpecialist == " + specialistId + ")]").isNotEmpty());

        var patientResponse = mvc.perform(post("/api/patients").session(session).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"idPerson":%d,"birthDate":"2016-01-10","gender":"MALE","supportLevel":"LEVEL2",
                         "diagnosisDate":"2020-08-10","observations":"Apoyo visual","idSpecialist":%d,"idGuardian":%d}
                        """.formatted(patient, specialistId, guardianId)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.idSpecialist").value(specialistId))
                .andExpect(jsonPath("$.guardian.person.name").value("Rosa"))
                .andReturn();
        long patientId = readId(patientResponse.getResponse().getContentAsString(), "$.idPatient");
        verifyTherapyFlow(session, patientId, guardianId, specialistId);
        mvc.perform(patch("/api/patients/{id}/status", patientId).session(session).contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"SUSPENDED\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("SUSPENDED"));
        mvc.perform(get("/api/patients").session(session).param("search", suffix)
                        .param("supportLevel", "LEVEL2").param("status", "SUSPENDED"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].observations").value("Apoyo visual"));
        mvc.perform(get("/api/patients/{id}", Long.MAX_VALUE).session(session))
                .andExpect(status().isNotFound());
    }

    private void verifyTherapyFlow(MockHttpSession session, long patient, long guardian, long specialist) throws Exception {
        mvc.perform(get("/api/pictograms")).andExpect(status().isUnauthorized());
        var pictogram = create(session, "/api/pictograms", """
                {"name":"Saludo","category":"ACCION","imgUrl":"/saludo.png"}
                """).andReturn();
        long pictogramId = readId(pictogram.getResponse().getContentAsString(), "$.idPictograma");
        var activity = create(session, "/api/activities", """
                {"idPictograma":%d,"name":"Saludar","duration":"5 min","category":"SOCIALIZACION"}
                """.formatted(pictogramId)).andReturn();
        long activityId = readId(activity.getResponse().getContentAsString(), "$.idActividades");
        mvc.perform(delete("/api/pictograms/{id}", pictogramId).session(session)).andExpect(status().isConflict());

        var routine = create(session, "/api/routines", """
                {"idPatient":%d,"name":"Rutina matutina","startDate":"2020-01-01","startTime":"09:00",
                 "activeDays":["MONDAY"],"transitionNoticeMinutes":5}
                """.formatted(patient)).andExpect(jsonPath("$.idGuardian").value(guardian))
                .andExpect(jsonPath("$.idSpecialist").value(specialist)).andReturn();
        long routineId = readId(routine.getResponse().getContentAsString(), "$.idRoutine");
        String detailUrl = "/api/routines/" + routineId + "/activities";
        String detailBody = """
                {"idActivity":%d,"activityOrder":1,"startTime":"09:00"}
                """.formatted(activityId);
        var detail = create(session, detailUrl, detailBody).andReturn();
        long detailId = readId(detail.getResponse().getContentAsString(), "$.idActivityDetail");
        entityManager.flush();
        org.junit.jupiter.api.Assertions.assertEquals(activityId, jdbc.queryForObject(
                "SELECT idactivity FROM activity_details WHERE idactivitydetail = ?", Long.class, detailId));
        mvc.perform(post(detailUrl).session(session).contentType(MediaType.APPLICATION_JSON).content(detailBody))
                .andExpect(status().isConflict());

        var goal = create(session, "/api/goals", """
                {"idRoutine":%d,"title":"Saludo espontáneo","developmentArea":"SOCIAL","startDate":"2020-01-01",
                 "dueDate":"2020-02-01","successCriterion":"Saludar sin apoyo"}
                """.formatted(routineId)).andExpect(jsonPath("$.idPatient").value(patient))
                .andExpect(jsonPath("$.successCriterion").value("Saludar sin apoyo")).andReturn();
        long goalId = readId(goal.getResponse().getContentAsString(), "$.idGoal");
        mvc.perform(patch("/api/goals/{id}/status", goalId).session(session).contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"IN_PROGRESS\"}")).andExpect(status().isOk());

        String executionUrl = "/api/tracking/routines/" + routineId + "/activities/" + detailId + "/executions/2020-01-06";
        for (boolean completed : new boolean[] {false, true}) {
            mvc.perform(put(executionUrl).session(session).contentType(MediaType.APPLICATION_JSON)
                    .content("{\"completed\":" + completed + "}")).andExpect(status().isOk());
        }
        entityManager.flush();
        entityManager.clear();
        mvc.perform(get("/api/tracking/patients/{id}", patient).session(session)
                        .param("from", "2020-01-06").param("to", "2020-01-06"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.assignments[0].routine.idRoutine").value(routineId))
                .andExpect(jsonPath("$.assignments[0].routine.activeDays[0]").value("MONDAY"))
                .andExpect(jsonPath("$.executions.length()").value(1))
                .andExpect(jsonPath("$.completedActivities").value(1));
    }

    private ResultActions create(MockHttpSession session, String url, String body) throws Exception {
        return mvc.perform(post(url).session(session).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }

    private Long person(String prefix, String name, String email) {
        return persons.handle(new RegisterPersonCommand(name, suffix, "PASSPORT",
                (prefix + suffix).toUpperCase(java.util.Locale.ROOT), email, null)).idPerson();
    }

    private ResultActions login(String email, String password) throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"%s","password":"%s"}
                        """.formatted(email, password)));
    }

    private MockHttpSession session(ResultActions result) throws Exception {
        return (MockHttpSession) result.andExpect(status().isOk()).andReturn().getRequest().getSession(false);
    }

    private long readId(String json, String path) {
        Number value = com.jayway.jsonpath.JsonPath.read(json, path);
        return value.longValue();
    }
}
