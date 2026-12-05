export const roles = {
    ADMIN: "Administrador", TERAPEUTA: "Terapeuta", APODERADO: "Apoderado",
    PACIENTE: "Paciente", RECEPCIONISTA: "Recepcionista", SUPERVISOR: "Supervisor",
};

const accountStatus = { ACTIVE: "Activo", INACTIVE: "Inactivo" };
const patientStatus = { ...accountStatus, IN_EVALUATION: "En evaluación", SUSPENDED: "Suspendido", DISCHARGED: "Dado de alta" };
const specialistStatus = { ...accountStatus, SUSPENDED: "Suspendido", TERMINATED: "Retirado" };
const specialties = {
    CLINICAL_PSYCHOLOGY: "Psicología clínica", OCCUPATIONAL_THERAPY: "Terapia ocupacional",
    SPEECH_THERAPY: "Terapia de lenguaje", PHYSICAL_THERAPY: "Terapia física",
    NEUROPSYCHOLOGY: "Neuropsicología", SPECIAL_EDUCATION: "Educación especial",
};
const support = { LEVEL1: "Nivel 1", LEVEL2: "Nivel 2", LEVEL3: "Nivel 3" };
const genders = { MALE: "Masculino", FEMALE: "Femenino", OTHER: "Otro" };
const documents = { DNI: "DNI", CE: "Carné de extranjería", PASSPORT: "Pasaporte" };

export function fullName(person) {
    return [person?.name, person?.lastname].filter(Boolean).join(" ");
}

const personLabel = (person) => `${fullName(person)} · ${person.identity}`;
const field = (name, label, options = {}) => ({ name, label, ...options });
const select = (name, label, choices, options = {}) => field(name, label, { choices, ...options });
const personField = (people, fixed = false) => select("idPerson", "Persona", people.map((person) =>
    [person.idPerson, personLabel(person)]), { fixed });
const statusFilter = (choices) => select("status", "Estado", choices);

export const resources = {
    personas: {
        title: "Personas", singular: "persona", url: "/persons", id: "idPerson",
        columns: ["Nombre", "Documento", "Correo", "Teléfono"],
        filters: [field("personSearch", "Buscar persona", { type: "search", placeholder: "Nombre, documento o correo" }),
            select("personDocument", "Tipo de documento", documents)],
        fields: () => [
            field("name", "Nombres"), field("lastname", "Apellidos"),
            select("documentType", "Tipo de documento", documents, { initial: "DNI" }),
            field("identity", "Número de documento", { maxLength: 12 }),
            field("email", "Correo electrónico", { type: "email" }),
            field("phone", "Teléfono", { type: "tel", optional: true, pattern: "9[0-9]{8}", maxLength: 9 }),
        ],
        cells: (person) => [fullName(person), `${documents[person.documentType] ?? ""} ${person.identity}`, person.email, person.phone],
        body: ({ phone, ...values }) => ({ ...values, phone: phone || null }),
    },
    usuarios: {
        title: "Usuarios", singular: "usuario", url: "/users", list: "/users/directory", id: "idUser",
        columns: ["Nombre", "Usuario", "Correo", "Teléfono", "Rol", "Estado"],
        filters: [field("search", "Nombre o correo"), select("role", "Rol", roles), statusFilter(accountStatus)],
        lookups: { people: "/persons" },
        fields: ({ people }, editing) => [
            personField(people), field("username", "Nombre de usuario", { maxLength: 30 }),
            select("role", "Rol", roles),
            ...(editing ? [] : [field("password", "Contraseña", { type: "password", minLength: 8 })]),
        ],
        record: (entry) => entry.user,
        cells: ({ user, person }) => [
            fullName(person), user.username, person.email, person.phone, roles[user.role] ?? user.role,
            accountStatus[user.status] ?? user.status,
        ],
        body: ({ idPerson, ...values }) => ({ ...values, idperson: Number(idPerson) }),
        status: accountStatus,
    },
    pacientes: {
        title: "Pacientes", singular: "paciente", url: "/patients", id: "idPatient",
        columns: ["Paciente", "Nivel de apoyo", "Representante", "Terapeuta asignado", "Estado"],
        filters: [field("search", "Nombre, código o representante"), select("supportLevel", "Nivel de apoyo", support), statusFilter(patientStatus)],
        lookups: { people: "/persons", specialists: "/specialists", guardians: "/patients/guardians" },
        fields: ({ people, specialists, guardians }, editing) => [
            personField(people, true), field("birthDate", "Fecha de nacimiento", { type: "date" }),
            select("gender", "Género", genders), select("supportLevel", "Nivel de apoyo", support),
            field("diagnosisDate", "Fecha de diagnóstico", { type: "date", optional: true }),
            select("idSpecialist", "Terapeuta asignado", specialists
                .filter((item) => item.status === "ACTIVE" || item.idSpecialist === editing?.idSpecialist)
                .map((item) => [item.idSpecialist, fullName(item.person)]), { optional: true }),
            select("idGuardian", "Representante", guardians.map((item) =>
                [item.idGuardian, `${fullName(item.person)} · ${item.relationship}`]), { optional: true }),
            select("status", "Estado", patientStatus, { initial: "ACTIVE" }),
            field("observations", "Observaciones", { type: "textarea", optional: true, maxLength: 2000 }),
        ],
        cells: (patient, { specialists }) => [
            patientLabel(patient), support[patient.supportLevel] ?? patient.supportLevel,
            fullName(patient.guardian?.person),
            fullName(specialists.find((item) => item.idSpecialist === patient.idSpecialist)?.person),
            patientStatus[patient.status] ?? patient.status,
        ],
        values: (item) => ({ ...item, idPerson: item.person.idPerson, idGuardian: item.guardian?.idGuardian }),
        body: ({ idPerson, idGuardian, idSpecialist, diagnosisDate, observations, ...values }) => ({
            ...values, idPerson: Number(idPerson), idGuardian: idGuardian ? Number(idGuardian) : null,
            idSpecialist: idSpecialist ? Number(idSpecialist) : null, diagnosisDate: diagnosisDate || null,
            observations: observations || null,
        }),
        status: patientStatus,
    },
    especialistas: {
        title: "Especialistas", singular: "especialista", url: "/specialists", id: "idSpecialist",
        columns: ["Especialista", "Especialidad", "Colegiatura", "Fecha de registro", "Estado"],
        filters: [select("specialty", "Especialidad", specialties), statusFilter(specialistStatus)],
        lookups: { people: "/persons" },
        fields: ({ people }) => [
            personField(people, true), select("specialty", "Especialidad", specialties),
            field("collegiateNumber", "Número de colegiatura", { pattern: "[0-9]{3,10}", maxLength: 10 }),
            select("status", "Estado", specialistStatus, { initial: "ACTIVE" }),
        ],
        cells: (item) => [fullName(item.person), specialties[item.specialty] ?? item.specialty,
            item.collegiateNumber, item.registrationDate, specialistStatus[item.status] ?? item.status],
        values: (item) => ({ ...item, idPerson: item.person.idPerson }),
        body: ({ idPerson, ...values }) => ({ ...values, idPerson: Number(idPerson) }),
        status: specialistStatus,
    },
};

export function guardianFields({ people }) {
    return [personField(people.filter((person) => person.documentType === "DNI")),
        field("relationship", "Parentesco", { maxLength: 30 }),
        field("address", "Dirección", { optional: true, maxLength: 150 })];
}

const weekdays = {
    MONDAY: "Lunes", TUESDAY: "Martes", WEDNESDAY: "Miércoles", THURSDAY: "Jueves",
    FRIDAY: "Viernes", SATURDAY: "Sábado", SUNDAY: "Domingo",
};

const active = { ACTIVE: "Activo", INACTIVE: "Inactivo" };
const activityStatus = { ACTIVO: "Activa", INACTIVO: "Inactiva" };
const goalStatus = { PENDING: "Pendiente", IN_PROGRESS: "En progreso", ACHIEVED: "Cumplida", INACTIVE: "Inactiva" };
const activityCategories = {
    JUEGO: "Juego", RUTINA_DIARIA: "Rutina diaria", EXPRESION_EMOCIONAL: "Expresión emocional",
    APRENDIZAJE: "Aprendizaje", SOCIALIZACION: "Socialización",
};
const pictogramCategories = {
    ACCION: "Acción", EMOCION: "Emoción", OBJETO: "Objeto", RUTINA: "Rutina", LUGAR: "Lugar", ALIMENTO: "Alimento",
};
const developmentAreas = {
    COMMUNICATION: "Comunicación", SOCIAL: "Social", MOTOR: "Motora",
    COGNITIVE: "Cognitiva", AUTONOMY: "Autonomía", EMOTIONAL: "Emocional",
};
const findLabel = (items, key, id, label) => {
    const item = items.find((entry) => entry[key] === id);
    return item ? label(item) : "";
};
export const patientLabel = (patient) => fullName(patient.person);
const patientChoices = (patients) => patients.map((patient) => [patient.idPatient, patientLabel(patient)]);
const patientFilter = select("idPatient", "Paciente", ({ patients }) => patientChoices(patients));

Object.assign(resources, {
    pictogramas: {
        title: "Pictogramas", singular: "pictograma", url: "/pictograms", id: "idPictograma",
        columns: ["Nombre", "Categoría", "Imagen"],
        filters: [field("search", "Buscar pictograma"), select("category", "Categoría", pictogramCategories)],
        fields: () => [
            field("name", "Nombre", { maxLength: 40 }), select("category", "Categoría", pictogramCategories),
            field("image", "Archivo PNG (hasta 1 MB)", { type: "file", accept: ".png,image/png", optional: true }),
            field("imgUrl", "URL o ruta de la imagen", { maxLength: 255, optional: true }),
        ],
        cells: (item) => [item.name, pictogramCategories[item.category], item.imgUrl],
        body: ({ image, ...draft }) => {
            if (!image?.name) return draft;
            if (image.size > 1024 * 1024) throw new Error("El archivo PNG debe pesar como máximo 1 MB.");
            const body = new FormData();
            body.append("name", draft.name);
            body.append("category", draft.category);
            body.append("image", image);
            return body;
        },
        removable: true,
    },
    actividades: {
        title: "Actividades", singular: "actividad", url: "/activities", id: "idActividades",
        columns: ["Nombre", "Duración estimada", "Categoría", "Pictograma", "Estado"],
        filters: [field("search", "Buscar actividad"), select("category", "Categoría", activityCategories), statusFilter(activityStatus)],
        lookups: { pictograms: "/pictograms" },
        fields: ({ pictograms }) => [
            field("name", "Nombre", { maxLength: 100 }),
            field("duration", "Duración estimada", { maxLength: 255, placeholder: "Ej. 5 min" }),
            select("category", "Categoría", activityCategories),
            select("idPictograma", "Pictograma", pictograms.map((item) => [item.idPictograma, item.name])),
            field("horarioSugerido", "Horario sugerido", { optional: true, maxLength: 255 }),
            field("descripcion", "Descripción", { type: "textarea", optional: true, maxLength: 255 }),
        ],
        cells: (item, { pictograms }) => [item.name, item.duration, activityCategories[item.category],
            findLabel(pictograms, "idPictograma", item.idPictograma, (pictogram) => pictogram.name),
            activityStatus[item.status]],
        body: ({ idPictograma, ...draft }) => ({ ...draft, idPictograma: Number(idPictograma) }),
        status: activityStatus,
    },
    rutinas: {
        title: "Rutinas", singular: "rutina", url: "/routines", id: "idRoutine",
        lookups: { patients: "/patients", specialists: "/specialists", guardians: "/patients/guardians" },
        columns: ["Nombre", "Paciente", "Especialista", "Representante", "Fecha de inicio", "Horario", "Estado"],
        filters: [field("search", "Buscar rutina"), patientFilter, statusFilter(active)],
        fields: ({ patients }, editing) => [
            select("idPatient", "Paciente", patientChoices(patients.filter((patient) =>
                (patient.idSpecialist && patient.guardian) || patient.idPatient === editing?.idPatient)),
            { fixed: Boolean(editing) }),
            field("name", "Nombre", { maxLength: 100 }), field("startDate", "Fecha de inicio", { type: "date" }),
            field("startTime", "Hora de inicio", { type: "time", optional: true }),
            select("activeDays", "Días activos", weekdays, { multiple: true, optional: true, initial: Object.keys(weekdays) }),
            field("transitionNoticeMinutes", "Aviso de transición en minutos", { type: "number", min: 0, max: 1440, optional: true }),
            field("description", "Descripción", { type: "textarea", optional: true, maxLength: 255 }),
        ],
        cells: (item, { patients, specialists, guardians }) => [
            item.name, findLabel(patients, "idPatient", item.idPatient, patientLabel),
            findLabel(specialists, "idSpecialist", item.idSpecialist, (entry) => fullName(entry.person)),
            findLabel(guardians, "idGuardian", item.idGuardian, (entry) => fullName(entry.person)),
            item.startDate, item.startTime?.slice(0, 5), active[item.status],
        ],
        values: (item) => ({ ...item, startTime: item.startTime?.slice(0, 5) ?? "" }),
        body: ({ idPatient, startTime, transitionNoticeMinutes, ...draft }) => ({
            ...draft, idPatient: idPatient ? Number(idPatient) : null, startTime: startTime || null,
            transitionNoticeMinutes: transitionNoticeMinutes ? Number(transitionNoticeMinutes) : null,
        }),
        status: active,
    },
    metas: {
        title: "Metas terapéuticas", singular: "meta", url: "/goals", id: "idGoal",
        lookups: { patients: "/patients", routines: "/routines" },
        columns: ["Título", "Paciente", "Rutina", "Área de desarrollo", "Fecha límite", "Estado"],
        filters: [field("search", "Buscar meta"), patientFilter, statusFilter(goalStatus)],
        fields: ({ patients, routines }) => [
            select("idRoutine", "Rutina y paciente", routines.map((routine) => [routine.idRoutine,
                `${routine.name} · ${findLabel(patients, "idPatient", routine.idPatient, patientLabel)}`])),
            select("developmentArea", "Área de desarrollo", developmentAreas),
            field("title", "Título", { maxLength: 100 }),
            field("description", "Descripción", { type: "textarea", optional: true, maxLength: 500 }),
            field("successCriterion", "Criterio de éxito", { type: "textarea", optional: true, maxLength: 500 }),
            field("startDate", "Fecha de inicio", { type: "date" }), field("dueDate", "Fecha límite", { type: "date" }),
        ],
        cells: (item, { patients, routines }) => [item.title, findLabel(patients, "idPatient", item.idPatient, patientLabel),
            findLabel(routines, "idRoutine", item.idRoutine, (routine) => routine.name),
            developmentAreas[item.developmentArea], item.dueDate, goalStatus[item.status]],
        body: ({ idRoutine, ...draft }) => ({ ...draft, idRoutine: Number(idRoutine) }),
        status: goalStatus,
        allowedStatuses: {
            PENDING: ["IN_PROGRESS", "INACTIVE"], IN_PROGRESS: ["ACHIEVED", "INACTIVE"],
            ACHIEVED: ["INACTIVE"], INACTIVE: ["PENDING"],
        },
    },
});

export function routineDetailsResource(routine) {
    return {
        title: `Actividades de ${routine.name}`, singular: "detalle de actividad",
        url: `/routines/${routine.idRoutine}/activities`, id: "idActivityDetail",
        lookups: { activities: "/activities" }, columns: ["Orden", "Actividad", "Hora de inicio", "Estado"],
        fields: ({ activities }, editing) => [
            select("idActivity", "Actividad", activities.filter((item) =>
                item.status === "ACTIVO" || item.idActividades === editing?.idActivity)
                .map((item) => [item.idActividades, item.name])),
            field("activityOrder", "Orden", { type: "number", min: 1, max: 2147483647 }),
            field("startTime", "Hora de inicio", { type: "time" }),
        ],
        values: (item) => ({ ...item, startTime: item.startTime.slice(0, 5) }),
        cells: (item, { activities }) => [item.activityOrder,
            findLabel(activities, "idActividades", item.idActivity, (activity) => activity.name),
            item.startTime.slice(0, 5), active[item.status]],
        body: ({ idActivity, activityOrder, ...draft }) =>
            ({ ...draft, idActivity: Number(idActivity), activityOrder: Number(activityOrder) }),
        status: active,
    };
}

