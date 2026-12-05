import "bootstrap/js/dist/tab";
import { api, showMessage } from "./api.js";
import { mountAdmin } from "./admin.js";
import { resources } from "./admin-resources.js";
import { mountLayout, updateTopbar } from "./layout.js";
import { mountSettings } from "./settings.js";
import { mountTracking } from "./tracking.js";

const pageContent = document.querySelector("#page-content");
const dashboardMessage = document.querySelector("#dashboardMessage");
const views = import.meta.glob([
    "../pages/views/{inicio,configuracion}.html",
], { query: "?raw", import: "default" });
let session;
let profile;
let viewController;

function setSidebar(open) {
    document.querySelector(".sidebar").classList.toggle("show", open);
    document.querySelector("#sidebarOverlay").classList.toggle("show", open);
    document.querySelector("#openSidebar").setAttribute("aria-expanded", String(open));
}

async function loadPage(page) {
    viewController?.abort();
    viewController = new AbortController();
    const { signal } = viewController;
    showMessage(dashboardMessage);
    pageContent.replaceChildren();
    if (Object.hasOwn(resources, page)) {
        if (session.role === "ADMIN") await mountAdmin(pageContent, page, signal);
        return;
    }

    if (page === "seguimiento") {
        if (session.role === "ADMIN") await mountTracking(pageContent, signal);
        return;
    }

    const load = views[`../pages/views/${page}.html`];
    if (!load) {
        showMessage(dashboardMessage, "Esta sección todavía no está disponible.", "info");
        return;
    }

    try {
        const html = await load();
        if (signal.aborted) return;
        pageContent.innerHTML = html;
        if (page === "inicio") {
            const [patients, routines] = await Promise.all([
                api("/patients", { signal }), api("/routines?status=ACTIVE", { signal }),
            ]);
            if (signal.aborted) return;
            pageContent.querySelector("[data-patient-count]").textContent = patients.length;
            pageContent.querySelector("[data-routine-count]").textContent = routines.length;
        }
        if (page === "configuracion") {
            mountSettings(pageContent, profile, (saved) => {
                profile = saved;
                updateTopbar(session, profile);
            });
        }
    } catch (error) {
        if (!signal.aborted) showMessage(dashboardMessage, "No se pudo cargar la sección.");
    }
}

try {
    session = await api("/auth/session");
    profile = await api("/auth/profile");
    mountLayout(session, profile);

    document.addEventListener("click", async (event) => {
        const target = event.target;
        if (target.closest("#openSidebar")) setSidebar(true);
        if (target.closest("#closeSidebar, #sidebarOverlay")) setSidebar(false);
        const menu = target.closest(".menu-item");
        if (menu) {
            event.preventDefault();
            for (const item of document.querySelectorAll(".menu-item")) {
                item.classList.toggle("active", item === menu);
            }
            setSidebar(false);
            void loadPage(menu.dataset.section);
        }
        const logout = target.closest("#btnCerrarSesion");
        if (logout) {
            logout.disabled = true;
            try {
                await api("/auth/session", { method: "DELETE" });
                location.replace("./auth/login.html");
            } catch (error) {
                showMessage(dashboardMessage, error.message);
                logout.disabled = false;
            }
        }
    });

    await loadPage(session.role === "ADMIN" ? "inicio" : "configuracion");
    if (session.role !== "ADMIN") {
        document.querySelector("#inicio").classList.remove("active");
        document.querySelector("#configuracion").classList.add("active");
    }
} catch (error) {
    if (error.status === 401) location.replace("./auth/login.html");
    else {
        pageContent.replaceChildren();
        showMessage(dashboardMessage, error.message);
    }
}
