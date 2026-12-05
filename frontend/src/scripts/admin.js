import { api, formValues, showMessage } from "./api.js";
import { guardianFields, resources, routineDetailsResource } from "./admin-resources.js";
import { moduleTemplate, useOriginalHeader } from "./module-layout.js";
import "../styles/gestion.css";

const moduleStyles = {
    pacientes: "patients-page",
    especialistas: "patients-page",
    rutinas: "patients-page",
    actividades: "activity-page",
    pictogramas: "pictograms-page",
    metas: "metas-page",
    usuarios: "users-page",
    personas: "users-page",
};

const gridLayouts = {
    rutinas: { card: "routine-card", icon: "routine-icon", glyph: "fa-list-check" },
    actividades: { card: "activity-card", icon: "pictograma-box", glyph: "fa-puzzle-piece" },
    metas: { card: "goal-card", icon: "goal-icon", glyph: "fa-bullseye" },
    pictogramas: { card: "pictograma-card", icon: "emoji", glyph: "fa-image" },
};

function recordImage(url) {
    if (!url || !/^(?:https?:\/\/|\/(?!\/)|data:image\/(?:svg\+xml|png|jpeg|gif|webp)[;,])/i.test(url)) return;
    const image = document.createElement("img");
    image.src = url;
    image.alt = "";
    image.loading = "lazy";
    image.addEventListener("error", () => image.hidden = true, { once: true });
    return image;
}

function button(label, style = "outline-primary") {
    const element = document.createElement("button");
    element.type = "button";
    element.className = `btn btn-sm btn-${style}`;
    element.textContent = label;
    return element;
}

function control(field, { value = "", optional = false, fixed = false, lookups = {} } = {}) {
    const label = document.createElement("label");
    label.className = "form-label";
    label.textContent = field.label;
    const input = document.createElement(field.choices ? "select" : field.type === "textarea" ? "textarea" : "input");
    input.className = field.choices ? "form-select" : "form-control";
    input.name = field.name;
    if (field.choices) {
        const source = typeof field.choices === "function" ? field.choices(lookups) : field.choices;
        const choices = Array.isArray(source) ? source : Object.entries(source);
        if (!field.multiple) input.append(new Option(optional ? "Todos / sin seleccionar" : "Seleccionar", ""));
        for (const [key, text] of choices) input.append(new Option(text, key));
    } else if (field.type !== "textarea") {
        input.type = field.type ?? "text";
        if (field.accept) input.accept = field.accept;
    }
    for (const attribute of ["maxLength", "minLength", "pattern", "min", "max", "placeholder"]) {
        if (field[attribute] !== undefined) input[attribute] = field[attribute];
    }
    input.required = !optional;
    if (field.multiple) {
        input.multiple = true;
        for (const option of input.options) option.selected = (value || []).includes(option.value);
    } else input.value = value ?? "";
    input.disabled = fixed;
    label.append(input);
    return label;
}

function activityPictograms(pictograms, selected) {
    const picker = document.createElement("fieldset");
    picker.className = "col-12";
    picker.innerHTML = `<legend class="h6 text-primary">Pictograma</legend>
        <p class="text-muted small mb-2">Selecciona un pictograma de la biblioteca.</p>
        <div class="d-flex flex-wrap gap-2"></div>`;
    const options = picker.querySelector("div");
    for (const pictogram of pictograms) {
        const option = document.createElement("label");
        option.className = "activity-pictogram-option";
        const radio = document.createElement("input");
        radio.className = "visually-hidden";
        radio.type = "radio";
        radio.name = "idPictograma";
        radio.value = pictogram.idPictograma;
        radio.required = true;
        radio.checked = String(selected) === radio.value;
        const tile = document.createElement("span");
        tile.className = "pictograma-picker";
        const picture = recordImage(pictogram.imgUrl);
        if (picture) tile.append(picture);
        const name = document.createElement("span");
        name.textContent = pictogram.name;
        tile.append(name);
        option.append(radio, tile);
        options.append(option);
    }
    return picker;
}

const activityDuration = {
    short: (minutes) => minutes < 5,
    medium: (minutes) => minutes >= 5 && minutes <= 15,
    long: (minutes) => minutes > 15,
};

const searchText = (value) => String(value ?? "").normalize("NFD").replace(/\p{M}/gu, "").toLocaleLowerCase("es");

export async function mountAdmin(root, page, signal, resource = resources[page]) {
    const template = moduleTemplate(page);
    const grid = gridLayouts[page];
    root.innerHTML = `
        <div class="management-page ${moduleStyles[page] ?? ""}">
        <div class="welcome-section flex-wrap gap-3">
            <h1></h1>
            <div data-actions class="d-flex flex-wrap gap-2"></div>
        </div>
        <div data-message role="status" hidden></div>
        <div data-stats class="row g-3 mb-3" hidden></div>
        <form data-filters class="card card-body mb-3" aria-label="Filtros" hidden></form>
        <dialog data-editor class="management-dialog"></dialog>
        <div class="card table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead><tr></tr></thead><tbody></tbody>
            </table>
        </div>
        <div data-record-cards class="row g-3" hidden></div>
        </div>`;
    const originalAdd = useOriginalHeader(root, template);
    root.querySelector("h1").textContent = resource.title;
    const actions = root.querySelector("[data-actions]");
    const message = root.querySelector("[data-message]");
    const filters = root.querySelector("[data-filters]");
    const editor = root.querySelector("[data-editor]");
    const originalModal = template.querySelector(".modal");
    if (originalModal) editor.id = originalModal.id;
    const rows = root.querySelector("tbody");
    const footer = document.createElement("div");
    if (page === "personas") {
        const shell = root.querySelector(".table-responsive");
        const card = document.createElement("div");
        card.className = "card shadow-sm";
        shell.replaceWith(card);
        filters.className = "card-header bg-white";
        shell.classList.remove("card");
        footer.className = "card-footer bg-white text-muted";
        footer.setAttribute("role", "status");
        card.append(filters, shell, footer);
        editor.classList.add("people-dialog");
    }
    const recordCards = root.querySelector("[data-record-cards]");
    if (grid) {
        root.querySelector(".table-responsive").hidden = true;
        recordCards.hidden = false;
        if (page === "pictogramas") recordCards.classList.add("row-cols-2", "row-cols-sm-3", "row-cols-lg-4", "row-cols-xl-6");
    }
    const stats = root.querySelector("[data-stats]");
    const add = originalAdd ?? button(`Registrar ${resource.singular}`, "primary");
    add.type = "button";
    add.disabled = true;
    actions.append(add);
    let lookups = {};
    let listRequest = 0;

    for (const title of [...resource.columns, "Acciones"]) {
        const header = document.createElement("th");
        header.scope = "col";
        header.textContent = title;
        root.querySelector("thead tr").append(header);
    }

    function empty(text) {
        if (grid) {
            const message = document.createElement("p");
            message.className = "text-muted";
            message.textContent = text;
            recordCards.replaceChildren(message);
            return;
        }
        const row = rows.insertRow();
        const cell = row.insertCell();
        cell.colSpan = resource.columns.length + 1;
        cell.className = "text-center text-muted";
        cell.textContent = text;
    }

    function render(items) {
        if (page === "personas") {
            footer.textContent = items.length === 1 ? "1 persona en el listado" : `${items.length} personas en el listado`;
        }
        const originalStats = template.querySelectorAll(".card-stat");
        if (originalStats.length) {
            const tally = (status) => items.filter((item) => item.status === status).length;
            const metrics = [
                [`${resource.title} en el listado`, items.length],
                ...(page === "metas"
                    ? [["En progreso", tally("IN_PROGRESS")], ["Cumplidas", tally("ACHIEVED")], ["Pendientes", tally("PENDING")]]
                    : [["Activos", tally(page === "actividades" ? "ACTIVO" : "ACTIVE")],
                       ["Inactivos", tally(page === "actividades" ? "INACTIVO" : "INACTIVE")],
                       page === "actividades" ? ["Pictogramas utilizados", new Set(items.map(({ idPictograma }) => idPictograma).filter(Boolean)).size]
                           : ["pacientes", "especialistas"].includes(page) ? ["Suspendidos", tally("SUSPENDED")] : null]),
            ].filter(Boolean);
            stats.replaceChildren();
            for (const [index, [label, value]] of metrics.entries()) {
                const column = originalStats[index].parentElement.cloneNode(true);
                column.querySelector(".text-muted").textContent = label;
                column.querySelector(".fs-3").textContent = value;
                stats.append(column);
            }
            stats.hidden = false;
        }
        rows.replaceChildren();
        recordCards.replaceChildren();
        if (!items.length) empty("No hay registros para mostrar.");
        for (const entry of items) {
            const item = resource.record ? resource.record(entry) : entry;
            const rowActions = document.createElement("div");
            rowActions.className = "d-flex flex-wrap gap-2";
            const values = resource.cells(entry, lookups);
            if (page === "actividades") {
                const card = template.querySelector(".activity-card").cloneNode(true);
                card.removeAttribute("data-bs-toggle");
                card.removeAttribute("data-bs-target");
                const pictogram = lookups.pictograms.find(({ idPictograma }) => idPictograma === item.idPictograma);
                const icon = card.querySelector(".pictograma-box");
                icon.replaceChildren(recordImage(pictogram?.imgUrl) ?? "—");
                const heading = card.querySelector("h6");
                const open = button(item.name);
                open.className = "activity-card-title stretched-link";
                open.addEventListener("click", () => void openActivityDetail(item, values, pictogram));
                heading.replaceChildren(open);
                const description = card.querySelector("p");
                description.textContent = item.descripcion || "";
                description.hidden = !item.descripcion;
                card.querySelector(".badge-categoria").textContent = values[2];
                card.querySelector(".badge-categoria + span").textContent = item.duration;
                const state = document.createElement("span");
                state.className = `badge mt-2 ${item.status === "ACTIVO" ? "text-bg-success" : "text-bg-secondary"}`;
                state.textContent = values[4];
                heading.parentElement.append(state);
                const column = document.createElement("div");
                column.className = "col-md-6 col-xl-4";
                column.append(card);
                recordCards.append(column);
                continue;
            }
            if (grid) {
                const column = document.createElement("div");
                column.className = page === "pictogramas" ? "col" : "col-12 col-md-6 col-xl-4";
                column.innerHTML = `
                    <article class="card ${grid.card} h-100">
                        <div class="card-body d-flex flex-column">
                            <div class="d-flex align-items-center gap-3 mb-3">
                                <span class="${grid.icon} record-icon" aria-hidden="true"><i class="fa-solid ${grid.glyph}"></i></span>
                                <h2 class="h6 fw-bold mb-0"></h2>
                            </div>
                            <dl class="routine-facts mb-3"></dl>
                        </div>
                    </article>`;
                column.querySelector("h2").textContent = values[0];
                const facts = column.querySelector("dl");
                for (const [index, value] of values.slice(1).entries()) {
                    if (page === "pictogramas" && index === 1) continue;
                    if (!value) continue;
                    const term = document.createElement("dt");
                    const description = document.createElement("dd");
                    term.textContent = resource.columns[index + 1];
                    description.textContent = value;
                    facts.append(term, description);
                }
                const picture = page === "pictogramas" ? item.imgUrl
                    : lookups.pictograms?.find(({ idPictograma }) => idPictograma === item.idPictograma)?.imgUrl;
                const image = recordImage(picture);
                if (image) column.querySelector(".record-icon").replaceChildren(image);
                rowActions.classList.add("mt-auto");
                column.querySelector(".card-body").append(rowActions);
                recordCards.append(column);
            } else {
                const row = rows.insertRow();
                for (const [index, value] of values.entries()) {
                    const field = row.insertCell();
                    field.textContent = value || "—";
                    if (index === 0) {
                        field.classList.add("record-name");
                        if (["pacientes", "especialistas", "usuarios", "personas"].includes(page)) {
                            const avatar = document.createElement("span");
                            avatar.className = "avatar-circle d-inline-grid me-2 align-middle";
                            avatar.setAttribute("aria-hidden", "true");
                            avatar.textContent = String(value).split(/\s+/).slice(0, 2).map((part) => part[0]).join("");
                            field.prepend(avatar);
                        }
                    }
                    if (page === "especialistas" && resource.columns[index] === "Estado") {
                        const badge = document.createElement("span");
                        const colors = { ACTIVE: "success", INACTIVE: "secondary", SUSPENDED: "warning", TERMINATED: "dark" };
                        badge.className = `badge text-bg-${colors[item.status] ?? "secondary"}`;
                        badge.textContent = value;
                        field.replaceChildren(badge);
                    }
                }
                row.insertCell().append(rowActions);
            }
            const edit = button("Ver / editar");
            edit.addEventListener("click", () => openEditor(item));
            if (page === "personas") {
                const view = button("Ver", "outline-secondary");
                view.addEventListener("click", () => openPersonDetail(item, values));
                rowActions.classList.add("justify-content-end");
                rowActions.append(view);
                edit.textContent = "Editar";
            }
            rowActions.append(edit);
            if (page === "rutinas") {
                const details = button("Actividades");
                details.addEventListener("click", () => {
                    const back = button("Volver a rutinas");
                    back.classList.add("mb-3");
                    const content = document.createElement("div");
                    back.addEventListener("click", () => void mountAdmin(root, page, signal));
                    root.replaceChildren(back, content);
                    void mountAdmin(content, "routineDetails", signal, routineDetailsResource(item));
                });
                rowActions.append(details);
            }
            if (resource.removable) {
                const remove = button("Eliminar", "outline-danger");
                remove.addEventListener("click", async () => {
                    if (!window.confirm(`¿Eliminar ${item.name}?`)) return;
                    remove.disabled = true;
                    try {
                        await api(`${resource.url}/${item[resource.id]}`, { method: "DELETE", signal });
                        if (!signal.aborted) {
                            editor.close();
                            showMessage(message, "Registro eliminado.", "success");
                            await refresh();
                        }
                    } catch (error) {
                        if (!signal.aborted) showMessage(message, error.message);
                    } finally {
                        remove.disabled = false;
                    }
                });
                rowActions.append(remove);
            }
            if (resource.status) {
                const status = button("Cambiar estado");
                status.addEventListener("click", () => openStatus(item));
                rowActions.append(status);
            }
        }
    }

    function openPersonDetail(person, values) {
        editor.innerHTML = `<div class="modal-content">
            <div class="modal-header">
                <h2 class="modal-title h5" id="personDetailTitle">Detalle de la persona</h2>
                <button type="button" class="btn-close" aria-label="Cerrar"></button>
            </div>
            <div class="modal-body">
                <div class="d-flex align-items-center gap-3 mb-4">
                    <span class="avatar-circle avatar-circle-lg" aria-hidden="true"></span>
                    <h3 class="h6 mb-0"></h3>
                </div>
                <dl class="row g-3 mb-0"></dl>
            </div>
            <div class="modal-footer"></div>
        </div>`;
        editor.setAttribute("aria-labelledby", "personDetailTitle");
        editor.querySelector(".avatar-circle").textContent = [person.name, person.lastname]
            .filter(Boolean).map((part) => part[0]).join("");
        editor.querySelector("h3").textContent = values[0];
        const details = editor.querySelector("dl");
        for (const [index, value] of values.slice(1).entries()) {
            const column = document.createElement("div");
            column.className = "col-12 col-sm-6";
            const label = document.createElement("dt");
            label.className = "detail-label";
            label.textContent = resource.columns[index + 1];
            const content = document.createElement("dd");
            content.className = "detail-value mb-0 text-break";
            content.textContent = value || "—";
            column.append(label, content);
            details.append(column);
        }
        const close = button("Cerrar", "outline-secondary");
        close.addEventListener("click", () => editor.close());
        editor.querySelector(".btn-close").addEventListener("click", () => editor.close());
        const edit = button("Editar", "primary");
        edit.addEventListener("click", () => openEditor(person));
        editor.querySelector(".modal-footer").append(close, edit);
        editor.showModal();
    }

    async function openActivityDetail(item, values, pictogram) {
        const original = template.querySelector("#modalVerActividad .modal-content").cloneNode(true);
        const dialog = document.createElement("dialog");
        dialog.className = "management-dialog";
        dialog.id = "modalVerActividad";
        const title = original.querySelector(".modal-title");
        title.id = "activity-detail-title";
        dialog.setAttribute("aria-labelledby", title.id);
        const body = original.querySelector(".modal-body");
        body.querySelector(".pictograma-box").replaceChildren(recordImage(pictogram?.imgUrl) ?? "—");
        body.querySelector("h5").textContent = item.name;
        body.querySelector(".badge-categoria").textContent = values[2];
        body.querySelector(".badge-categoria + span").textContent = item.duration;
        body.querySelector("p").textContent = [item.descripcion,
            item.horarioSugerido && `Horario sugerido: ${item.horarioSugerido}`, values[4]].filter(Boolean).join(" · ");
        const list = body.querySelector(".list-group");
        const usage = document.createElement("li");
        usage.className = "list-group-item";
        usage.textContent = "Consultando rutinas…";
        list.replaceChildren(usage);
        for (const close of original.querySelectorAll("[data-bs-dismiss]")) {
            close.removeAttribute("data-bs-dismiss");
            close.addEventListener("click", () => dialog.close());
        }
        const edit = original.querySelector(".modal-footer .btn-primary");
        edit.removeAttribute("data-bs-toggle");
        edit.removeAttribute("data-bs-target");
        edit.disabled = !lookups.pictograms.length;
        edit.addEventListener("click", () => { dialog.close(); openEditor(item); });
        const status = button("Cambiar estado");
        status.addEventListener("click", () => { dialog.close(); openStatus(item); });
        edit.before(status);
        dialog.append(original);
        root.querySelector(".management-page").append(dialog);
        const controller = new AbortController();
        const detailSignal = AbortSignal.any([signal, controller.signal]);
        dialog.addEventListener("close", () => { controller.abort(); dialog.remove(); }, { once: true });
        dialog.showModal();
        try {
            const routines = await api("/routines", { signal: detailSignal });
            const matches = [];
            for (let start = 0; start < routines.length; start += 5) {
                const batch = routines.slice(start, start + 5);
                const details = await Promise.all(batch.map(({ idRoutine }) =>
                    api(`/routines/${idRoutine}/activities`, { signal: detailSignal })));
                for (const [index, steps] of details.entries()) {
                    for (const step of steps.filter(({ idActivity }) => idActivity === item.idActividades)) {
                        const entry = document.createElement("li");
                        entry.className = "list-group-item";
                        entry.textContent = [batch[index].name, step.startTime?.slice(0, 5)].filter(Boolean).join(" · ");
                        matches.push(entry);
                    }
                }
            }
            if (detailSignal.aborted) return;
            if (matches.length) list.replaceChildren(...matches);
            else usage.textContent = "Esta actividad todavía no está asignada a una rutina.";
        } catch {
            if (!detailSignal.aborted) usage.textContent = "No se pudieron consultar las rutinas.";
        }
    }

    async function refresh() {
        const request = ++listRequest;
        const { durationBand, personSearch, personDocument, ...values } = formValues(filters);
        const params = new URLSearchParams(Object.entries(values).filter(([, value]) => value));
        const query = params.size ? `?${params}` : "";
        stats.hidden = true;
        rows.replaceChildren();
        empty("Cargando…");
        try {
            const items = await api(`${resource.list ?? resource.url}${query}`, { signal });
            if (request === listRequest && !signal.aborted) {
                const matches = activityDuration[durationBand];
                const search = searchText(personSearch).trim();
                const filtered = page === "personas" ? items.filter((person) =>
                    (!personDocument || person.documentType === personDocument) &&
                    [`${person.name} ${person.lastname}`, person.identity, person.email].some((entry) => searchText(entry).includes(search))) : items;
                render(matches ? filtered.filter(({ duration }) => {
                    const minutes = /^(\d+(?:[.,]\d+)?)\s*(?:min(?:utos?)?\.?)?$/i.exec(duration?.trim());
                    return minutes && matches(Number(minutes[1].replace(",", ".")));
                }) : filtered);
            }
        } catch (error) {
            if (request !== listRequest || signal.aborted) return;
            rows.replaceChildren();
            empty("No se pudieron cargar los registros.");
            showMessage(message, error.message);
        }
    }

    function openForm(title, fields, values, save) {
        editor.innerHTML = `<div class="modal-content">
            <div class="modal-header"><h2 class="modal-title h5"></h2>
                <button type="button" class="btn-close" aria-label="Cerrar"></button>
            </div>
            <div class="modal-body"></div>
        </div>`;
        const heading = editor.querySelector("h2");
        heading.id = "managementEditorTitle";
        editor.setAttribute("aria-labelledby", heading.id);
        heading.textContent = title;
        const form = document.createElement("form");
        const formMessage = document.createElement("div");
        formMessage.hidden = true;
        formMessage.setAttribute("role", "status");
        const inputs = document.createElement("div");
        inputs.className = "row row-cols-1 row-cols-md-2 g-2 mb-3";
        for (const field of fields) {
            if (page === "actividades" && field.name === "idPictograma") continue;
            inputs.append(control(field, { value: values[field.name] ?? field.initial,
                optional: field.optional, fixed: field.fixed && values[field.name] != null }));
        }
        if (page === "actividades" && fields.some(({ name }) => name === "idPictograma")) {
            inputs.append(activityPictograms(lookups.pictograms, values.idPictograma));
        }
        const submit = button("Guardar", "primary");
        submit.type = "submit";
        const cancel = button("Cancelar", "secondary");
        cancel.classList.add("ms-2");
        const close = editor.querySelector(".btn-close");
        close.addEventListener("click", () => editor.close());
        cancel.addEventListener("click", () => editor.close());
        form.append(formMessage, inputs, submit, cancel);
        editor.querySelector(".modal-body").append(form);
        if (!editor.open) editor.showModal();
        heading.tabIndex = -1;
        heading.focus();
        form.addEventListener("submit", async (event) => {
            event.preventDefault();
            submit.disabled = true;
            cancel.disabled = true;
            showMessage(formMessage);
            try {
                const values = formValues(form);
                for (const select of form.querySelectorAll("select[multiple]")) {
                    values[select.name] = Array.from(select.selectedOptions, (option) => option.value);
                }
                await save(values);
                if (signal.aborted) return;
                if (editor.contains(form)) editor.close();
                showMessage(message, "Cambios guardados.", "success");
                await refresh();
            } catch (error) {
                if (!signal.aborted) showMessage(formMessage, error.message);
            } finally {
                submit.disabled = false;
                cancel.disabled = false;
            }
        });
    }

    function openEditor(item) {
        const id = item?.[resource.id];
        const values = item ? (resource.values?.(item) ?? item) : {};
        openForm(`${id ? "Editar" : "Registrar"} ${resource.singular}`, resource.fields(lookups, item), values, (draft) => {
            if (draft.idPerson === undefined && values.idPerson != null) draft.idPerson = values.idPerson;
            return api(id ? `${resource.url}/${id}` : resource.url,
                { method: id ? "PUT" : "POST", body: resource.body(draft), signal });
        });
    }

    function openStatus(item) {
        const choices = resource.allowedStatuses
            ? Object.fromEntries(resource.allowedStatuses[item.status].map((key) => [key, resource.status[key]]))
            : resource.status;
        openForm("Cambiar estado", [{ name: "status", label: "Estado", choices }],
            resource.allowedStatuses ? {} : item, (body) => api(`${resource.url}/${item[resource.id]}/status`, { method: "PATCH", body, signal }));
    }

    if (resource.filters) {
        filters.hidden = false;
        filters.classList.add("management-filters");

        const search = button("Filtrar", "primary");
        search.type = "submit";
        filters.append(search);
        let filterTimer;
        const applyFilters = () => {
            clearTimeout(filterTimer);
            showMessage(message);
            void refresh();
        };
        filters.addEventListener("submit", (event) => {
            event.preventDefault();
            applyFilters();
        });
        if (page === "rutinas") {
            filters.addEventListener("input", (event) => {
                if (event.target.name !== "search") return;
                clearTimeout(filterTimer);
                listRequest++;
                filterTimer = setTimeout(applyFilters, 250);
            }, { signal });
            filters.addEventListener("change", (event) => {
                if (event.target instanceof HTMLSelectElement) applyFilters();
            }, { signal });
            signal.addEventListener("abort", () => clearTimeout(filterTimer), { once: true });
        }
    }

    try {
        let pictogramsUnavailable = false;
        lookups = Object.fromEntries(await Promise.all(Object.entries(resource.lookups ?? {}).map(
            async ([name, url]) => {
                try {
                    return [name, await api(url, { signal })];
                } catch (error) {
                    if (page !== "actividades" || name !== "pictograms" || signal.aborted) throw error;
                    pictogramsUnavailable = true;
                    return [name, []];
                }
            })));
        if (signal.aborted) return;
        const filterFields = [...(resource.filters ?? [])];
        if (page === "actividades") {
            filterFields.push({ name: "durationBand", label: "Duración", choices: {
                short: "Menos de 5 min", medium: "De 5 a 15 min", long: "Más de 15 min",
            } });
        }
        for (const field of filterFields.reverse()) {
            filters.prepend(control(field, { optional: true, lookups }));
        }
        if (page === "pictogramas") {
            const category = filters.elements.category;
            const categories = document.createElement("div");
            categories.className = "d-flex gap-2 mb-3 overflow-auto pb-1";
            categories.setAttribute("role", "group");
            categories.setAttribute("aria-label", "Categorías de pictogramas");
            for (const option of category.options) {
                const pill = document.createElement("button");
                pill.type = "button";
                pill.className = "categoria-pill";
                pill.textContent = option.value ? option.text : "Todos";
                pill.classList.toggle("active", !option.value);
                pill.setAttribute("aria-pressed", String(!option.value));
                pill.addEventListener("click", () => {
                    category.value = option.value;
                    for (const entry of categories.querySelectorAll("button")) {
                        entry.classList.toggle("active", entry === pill);
                        entry.setAttribute("aria-pressed", String(entry === pill));
                    }
                    showMessage(message);
                    void refresh();
                });
                categories.append(pill);
            }
            category.closest("label").hidden = true;
            filters.after(categories);
        }
        if (lookups.people && !lookups.people.length) {
            showMessage(message, "Registra primero una persona desde el menú Personas.", "info");
        }
        add.disabled = Boolean(lookups.people && !lookups.people.length) || (page === "actividades" && !lookups.pictograms.length);
        if (page === "actividades" && !lookups.pictograms.length) {
            showMessage(message, pictogramsUnavailable
                ? "No se pudo cargar la biblioteca de pictogramas."
                : "Registra un pictograma en la biblioteca para crear una actividad.", "info");
        }
        add.addEventListener("click", () => openEditor());
        if (page === "pacientes") {
            const guardian = button("Registrar representante");
            guardian.disabled = !lookups.people.some((person) => person.documentType === "DNI");
            guardian.addEventListener("click", () => openForm("Registrar representante", guardianFields(lookups), {},
                async ({ idPerson, address, relationship }) => {
                    const saved = await api("/patients/guardians", {
                        method: "POST", body: { idPerson: Number(idPerson), relationship, address: address || null }, signal,
                    });
                    lookups.guardians.push(saved);
                }));
            actions.prepend(guardian);
        }
        await refresh();
    } catch (error) {
        if (!signal.aborted) showMessage(message, error.message);
    }
}
