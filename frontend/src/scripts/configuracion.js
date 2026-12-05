function guardarConfiguracion(seccion) {
    mostrarToastConfiguracion(`${seccion}: cambios guardados correctamente.`);
}

function mostrarToastConfiguracion(mensaje) {
    const toast = document.getElementById("settingsToast");
    if (!toast) return;
    document.getElementById("settingsToastText").textContent = mensaje;
    toast.classList.add("show");
    clearTimeout(window.__settingsToastTimeout);
    window.__settingsToastTimeout = setTimeout(() => toast.classList.remove("show"), 2500);
}

// Resalta el ítem de navegación activo al cambiar de pestaña (Bootstrap pills)
document.addEventListener("shown.bs.tab", function (e) {
    if (!e.target.classList.contains("settings-nav-item")) return;
    document.querySelectorAll(".settings-nav-item").forEach(item => item.classList.remove("active"));
    e.target.classList.add("active");
});

// Bootstrap maneja el data-bs-toggle="pill" automáticamente, pero como la vista
// se inyecta de forma dinámica (fetch + innerHTML) no hace falta reinicializar nada:
// los atributos data-bs-* siguen funcionando porque Bootstrap delega los eventos
// a nivel de documento.
