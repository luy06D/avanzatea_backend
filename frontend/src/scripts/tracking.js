import { api, showMessage } from "./api.js";
import { patientLabel } from "./admin-resources.js";
import { moduleTemplate, useOriginalHeader } from "./module-layout.js";
import "../styles/gestion.css";

export async function mountTracking(root, signal) {
    root.innerHTML = `
        <div class="tracking-page management-page">
            <header class="welcome-section">
                <div>
                    <h1>Seguimiento</h1>
                    <p>Consulta el avance en rutinas, actividades y metas de cada paciente.</p>
                </div>
            </header>
            <div data-message role="status" hidden></div>
            <div class="card card-body mb-3">
                <label class="form-label tracking-patient">Buscar paciente
                    <input class="form-control" type="search" data-search placeholder="Nombre o apellido">
                </label>
            </div>
            <div class="card"><div class="table-responsive">
                <table class="table table-hover align-middle">
                    <thead><tr><th scope="col">Paciente</th><th scope="col">Rutinas</th>
                        <th scope="col">Actividades</th><th scope="col">Metas</th>
                        <th scope="col">Último seguimiento</th><th scope="col">Acción</th></tr></thead>
                    <tbody></tbody>
                </table>
            </div></div>
            <dialog id="modalSeguimientoPaciente" class="management-dialog" aria-labelledby="tracking-title">
                <div class="modal-content">
                    <div class="modal-header"><h2 class="modal-title h5" id="tracking-title"></h2>
                        <button type="button" class="btn-close" aria-label="Cerrar"></button></div>
                    <div class="modal-body"><div data-detail-message role="status" hidden></div>
                        <section data-summary aria-label="Avance del paciente"></section></div>
                </div>
            </dialog>
        </div>
    `;
    useOriginalHeader(root, moduleTemplate("seguimiento"));
    const message = root.querySelector("[data-message]");
    const detailMessage = root.querySelector("[data-detail-message]");
    const search = root.querySelector("[data-search]");
    const rows = root.querySelector("tbody");
    const dialog = root.querySelector("dialog");
    const summary = root.querySelector("[data-summary]");
    let request = 0;
    let selectedPatient;
    const records = new Map();
    dialog.querySelector(".btn-close").addEventListener("click", () => dialog.close());

    try {
        const [patients, activities] = await Promise.all([api("/patients", { signal }), api("/activities", { signal })]);
        if (signal.aborted) return;
        const activityNames = new Map(activities.map((activity) => [activity.idActividades, activity.name]));
        const loadTracking = (id) => api(`/tracking/patients/${id}`, { signal });

        function renderRows() {
            const query = search.value.trim().toLocaleLowerCase("es");
            rows.replaceChildren();
            for (const patient of patients) {
                const name = patientLabel(patient);
                if (!name.toLocaleLowerCase("es").includes(query)) continue;
                const row = rows.insertRow();
                const avatar = document.createElement("span");
                avatar.className = "avatar-circle d-inline-grid me-2 align-middle";
                avatar.setAttribute("aria-hidden", "true");
                avatar.textContent = name.split(/\s+/).slice(0, 2).map((part) => part[0]).join("");
                row.insertCell().append(avatar, name);
                const data = records.get(patient.idPatient);
                const lastDate = data?.executions.reduce((latest, entry) =>
                    entry.executionDate > latest ? entry.executionDate : latest, "");
                for (const text of [
                    data?.assignments.length,
                    data && `${data.completedActivities} de ${data.executions.length}`,
                    data && `${data.achievedGoals} de ${data.goals.length}`,
                    lastDate,
                ]) row.insertCell().textContent = text ?? "—";
                const open = document.createElement("button");
                open.type = "button";
                open.className = "btn btn-sm btn-outline-primary";
                open.textContent = "Ver seguimiento";
                open.addEventListener("click", () => {
                    selectedPatient = patient.idPatient;
                    dialog.querySelector("h2").textContent = name;
                    dialog.showModal();
                    void refresh(patient.idPatient);
                });
                row.insertCell().append(open);
            }
            if (!rows.rows.length) {
                const cell = rows.insertRow().insertCell();
                cell.colSpan = 6;
                cell.className = "text-center text-muted";
                cell.textContent = "No hay pacientes para mostrar.";
            }
        }

        async function refresh(patient) {
            const token = ++request;
            summary.textContent = "Cargando seguimiento…";
            showMessage(detailMessage);
            try {
                const data = await loadTracking(patient);
                if (signal.aborted || token !== request) return;
                records.set(patient, data);
                renderRows();
                summary.replaceChildren();
                const counts = document.createElement("p");
                counts.className = "text-muted small mb-2";
                counts.textContent = `Del ${data.from} al ${data.to}`;
                const metrics = document.createElement("div");
                metrics.className = "row g-3 mb-3";
                for (const [label, value, color] of [
                    ["Actividades completadas", `${data.completedActivities} de ${data.executions.length}`, "green"],
                    ["Metas cumplidas", `${data.achievedGoals} de ${data.goals.length}`, "blue"],
                ]) {
                    const column = document.createElement("div");
                    column.className = "col-12 col-sm-6";
                    column.innerHTML = `<div class="card card-stat h-100 ${color}"><div class="card-body">
                        <div class="text-muted"></div><div class="fs-3 fw-bold"></div>
                    </div></div>`;
                    column.querySelector(".text-muted").textContent = label;
                    column.querySelector(".fs-3").textContent = value;
                    metrics.append(column);
                }
                summary.append(counts, metrics);

                const tabs = document.createElement("div");
                tabs.className = "nav nav-tabs mb-3";
                const panels = document.createElement("div");
                panels.className = "tab-content";
                const sections = ["Rutinas", "Actividades", "Metas"].map((label, index) => {
                    const tab = document.createElement("button");
                    tab.type = "button";
                    tab.className = `nav-link${index === 0 ? " active" : ""}`;
                    tab.dataset.bsToggle = "tab";
                    tab.dataset.bsTarget = `#tracking-panel-${index}`;
                    tab.textContent = label;
                    const section = document.createElement("div");
                    section.id = `tracking-panel-${index}`;
                    section.className = `tab-pane${index === 0 ? " show active" : ""}`;
                    tabs.append(tab);
                    panels.append(section);
                    return section;
                });
                summary.append(tabs, panels);

                const routines = document.createElement("ul");
                routines.className = "list-group";
                for (const { routine, details } of data.assignments) {
                    const item = document.createElement("li");
                    item.className = "list-group-item d-flex justify-content-between gap-2";
                    const name = document.createElement("strong");
                    name.textContent = routine.name;
                    const detailCount = document.createElement("span");
                    detailCount.textContent = `${details.length} actividades`;
                    item.append(name, detailCount);
                    routines.append(item);
                }
                if (data.assignments.length) sections[0].append(routines);
                else sections[0].textContent = "No hay rutinas asignadas.";

                const history = new Map();
                for (const execution of data.executions) {
                    const entries = history.get(execution.idActivityDetail) ?? [];
                    entries.push(execution);
                    history.set(execution.idActivityDetail, entries);
                }

                for (const { routine, details } of data.assignments) {
                    const panel = document.createElement("section");
                    panel.className = "card card-body mb-3";
                    const heading = document.createElement("h2");
                    heading.className = "h5";
                    heading.textContent = routine.name;
                    panel.append(heading);
                    for (const detail of details) {
                        const activity = activityNames.get(detail.idActivity);
                        const prior = history.get(detail.idActivityDetail) ?? [];
                        const line = document.createElement("div");
                        line.className = "border-bottom py-2";
                        const name = document.createElement("p");
                        name.className = "mb-1";
                        name.textContent = `${detail.activityOrder}. ${activity ?? "Actividad"} · ${prior.filter((item) => item.completed).length} de ${prior.length} registradas`;
                        line.append(name);
                        if (routine.status === "ACTIVE" && detail.status === "ACTIVE" && routine.startDate <= data.to) {
                            line.append(executionForm(routine, detail, data, prior, async (date, completed) => {
                                await api(`/tracking/routines/${routine.idRoutine}/activities/${detail.idActivityDetail}/executions/${date}`,
                                    { method: "PUT", body: { completed }, signal });
                                if (!signal.aborted && dialog.open && selectedPatient === patient) await refresh(patient);
                            }, (error) => {
                                if (!signal.aborted && token === request) showMessage(detailMessage, error.message);
                            }));
                        }
                        if (prior.length) {
                            const list = document.createElement("small");
                            list.className = "d-block";
                            list.textContent = prior.map((item) =>
                                `${item.executionDate}: ${item.completed ? "Completada" : "No completada"}`).join(" · ");
                            line.append(list);
                        }
                        panel.append(line);
                    }
                    sections[1].append(panel);
                }
                if (!data.assignments.length) sections[1].textContent = "No hay actividades asignadas.";

                if (data.goals.length) {
                    const panel = document.createElement("section");
                    panel.className = "card card-body";
                    const title = document.createElement("h2");
                    title.className = "h5";
                    title.textContent = "Metas";
                    const list = document.createElement("ul");
                    const labels = { PENDING: "Pendiente", IN_PROGRESS: "En progreso", ACHIEVED: "Cumplida", INACTIVE: "Inactiva" };
                    for (const goal of data.goals) {
                        const item = document.createElement("li");
                        item.textContent = `${goal.title} · ${labels[goal.status]} · Vence el ${goal.dueDate}`;
                        list.append(item);
                    }
                    list.className = "mb-0";
                    panel.append(title, list);
                    sections[2].append(panel);
                } else sections[2].textContent = "No hay metas registradas.";
            } catch (error) {
                if (!signal.aborted && token === request) {
                    summary.replaceChildren();
                    showMessage(detailMessage, error.message);
                }
            }
        }

        search.addEventListener("input", renderRows);
        renderRows();
        for (let index = 0; index < patients.length && !signal.aborted; index += 5) {
            const batch = patients.slice(index, index + 5);
            const results = await Promise.allSettled(batch.map(({ idPatient }) => loadTracking(idPatient)));
            if (signal.aborted) return;
            for (const [offset, result] of results.entries()) {
                const id = batch[offset].idPatient;
                if (result.status === "fulfilled" && !records.has(id)) records.set(id, result.value);
            }
            renderRows();
        }
    } catch (error) {
        if (!signal.aborted) showMessage(message, error.message);
    }
}

function executionForm(routine, detail, data, prior, save, onError) {
    const form = document.createElement("form");
    form.className = "d-flex align-items-end flex-wrap gap-2 mb-2";
    form.innerHTML = `
        <label>Fecha <input class="form-control form-control-sm" type="date" required></label>
        <label>Resultado
            <select class="form-select form-select-sm" required>
                <option value="">Seleccionar</option>
                <option value="yes">Completada</option>
                <option value="no">No completada</option>
            </select>
        </label>
        <button class="btn btn-sm btn-outline-primary" type="submit">Guardar ejecución</button>
    `;
    const date = form.querySelector("input");
    const status = form.querySelector("select");
    const button = form.querySelector("button");
    date.min = routine.startDate > data.from ? routine.startDate : data.from;
    date.max = data.to;
    date.value = data.to;
    const load = () => {
        const previous = prior.find((item) => item.executionDate === date.value);
        status.value = previous ? (previous.completed ? "yes" : "no") : "";
    };
    date.addEventListener("change", load);
    load();
    form.setAttribute("aria-label", `Registrar ejecución de la actividad ${detail.activityOrder}`);
    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        button.disabled = true;
        try {
            await save(date.value, status.value === "yes");
        } catch (error) {
            onError(error);
        } finally {
            button.disabled = false;
        }
    });
    return form;
}
