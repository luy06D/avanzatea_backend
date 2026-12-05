let filaUsuarioEnEdicion = null;
let filaUsuarioAEliminar = null;

function inicialesDe(nombreCompleto) {
    return nombreCompleto
        .split(" ")
        .filter(Boolean)
        .slice(0, 2)
        .map(p => p[0].toUpperCase())
        .join("");
}

function claseBadgeRol(rol) {
    switch (rol) {
        case "Administrador": return "badge-rol-admin";
        case "Terapeuta": return "badge-rol-terapeuta";
        case "Recepcionista": return "badge-rol-recepcion";
        case "Supervisor": return "badge-rol-supervisor";
        default: return "badge-rol-terapeuta";
    }
}

function actualizarContadorUsuarios() {
    const tabla = document.getElementById("tablaUsuarios");
    const sinResultados = document.getElementById("sinResultadosUsuarios");
    const conteo = document.getElementById("conteoUsuarios");
    if (!tabla) return;

    const filas = tabla.querySelectorAll("tbody tr");
    const visibles = [...filas].filter(f => f.style.display !== "none");

    if (conteo) {
        conteo.textContent = `Mostrando ${visibles.length} de ${filas.length} usuarios`;
    }
    if (sinResultados) {
        sinResultados.classList.toggle("d-none", visibles.length > 0);
    }
}

function filtrarUsuarios() {
    const tabla = document.getElementById("tablaUsuarios");
    if (!tabla) return;

    const texto = (document.getElementById("buscarUsuario")?.value || "").toLowerCase().trim();
    const rol = document.getElementById("filtroRol")?.value || "";
    const estado = document.getElementById("filtroEstado")?.value || "";

    tabla.querySelectorAll("tbody tr").forEach(fila => {
        const nombre = (fila.dataset.nombre || "").toLowerCase();
        const correo = (fila.dataset.correo || "").toLowerCase();
        const filaRol = fila.dataset.rol || "";
        const filaEstado = fila.dataset.estado || "";

        const coincideTexto = !texto || nombre.includes(texto) || correo.includes(texto);
        const coincideRol = !rol || filaRol === rol;
        const coincideEstado = !estado || filaEstado === estado;

        fila.style.display = (coincideTexto && coincideRol && coincideEstado) ? "" : "none";
    });

    actualizarContadorUsuarios();
}

// ---- Registrar / Editar ----

function modoNuevoUsuario() {
    filaUsuarioEnEdicion = null;
    document.getElementById("tituloModalUsuario").innerHTML = '<i class="fa-solid fa-user-plus me-2"></i>Registrar usuario';
    document.getElementById("textoGuardarUsuario").textContent = "Guardar usuario";
    document.getElementById("formUsuario").reset();
    document.getElementById("usrRequiereCambio").checked = true;
}

function editarUsuario(btn) {
    const fila = btn.closest("tr");
    filaUsuarioEnEdicion = fila;

    const [nombres, ...resto] = (fila.dataset.nombre || "").split(" ");
    document.getElementById("usrNombres").value = nombres || "";
    document.getElementById("usrApellidos").value = resto.join(" ");
    document.getElementById("usrCorreo").value = fila.dataset.correo || "";
    document.getElementById("usrTelefono").value = fila.dataset.telefono || "";
    document.getElementById("usrRol").value = fila.dataset.rol || "Terapeuta";
    document.getElementById("usrEstado").value = fila.dataset.estado || "Activo";
    document.getElementById("usrPassword").value = "";
    document.getElementById("usrPasswordConfirm").value = "";

    document.getElementById("tituloModalUsuario").innerHTML = '<i class="fa-solid fa-pen me-2"></i>Editar usuario';
    document.getElementById("textoGuardarUsuario").textContent = "Guardar cambios";
}

function guardarUsuario() {
    const nombres = document.getElementById("usrNombres").value.trim();
    const apellidos = document.getElementById("usrApellidos").value.trim();
    const correo = document.getElementById("usrCorreo").value.trim();

    if (!nombres || !apellidos || !correo) {
        alert("Por favor completa al menos nombres, apellidos y correo electrónico.");
        return;
    }

    const password = document.getElementById("usrPassword").value;
    const passwordConfirm = document.getElementById("usrPasswordConfirm").value;
    if (password && password !== passwordConfirm) {
        alert("Las contraseñas no coinciden.");
        return;
    }

    const nombreCompleto = `${nombres} ${apellidos}`.trim();
    const telefono = document.getElementById("usrTelefono").value.trim();
    const rol = document.getElementById("usrRol").value;
    const estado = document.getElementById("usrEstado").value;

    let fila = filaUsuarioEnEdicion;
    const esNuevo = !fila;

    if (esNuevo) {
        fila = document.createElement("tr");
        fila.innerHTML = `
            <td>
                <div class="d-flex align-items-center gap-2">
                    <div class="avatar-circle"></div>
                    <div>
                        <div class="fw-semibold"></div>
                        <div class="text-muted small"></div>
                    </div>
                </div>
            </td>
            <td><span class="badge"></span></td>
            <td></td>
            <td>Recién creado</td>
            <td><span class="badge"></span></td>
            <td class="text-end">
                <button class="btn btn-sm btn-outline-secondary" data-bs-toggle="modal" data-bs-target="#modalVerUsuario" title="Ver" onclick="verUsuario(this)"><i class="fa-solid fa-eye"></i></button>
                <button class="btn btn-sm btn-outline-primary" data-bs-toggle="modal" data-bs-target="#modalUsuario" title="Editar" onclick="editarUsuario(this)"><i class="fa-solid fa-pen"></i></button>
                <button class="btn btn-sm btn-outline-danger" title="Eliminar" data-bs-toggle="modal" data-bs-target="#modalEliminarUsuario" onclick="prepararEliminarUsuario(this)"><i class="fa-solid fa-trash"></i></button>
            </td>
        `;
        document.querySelector("#tablaUsuarios tbody").prepend(fila);
    }

    fila.dataset.nombre = nombreCompleto;
    fila.dataset.correo = correo;
    fila.dataset.telefono = telefono;
    fila.dataset.rol = rol;
    fila.dataset.estado = estado;

    fila.querySelector(".avatar-circle").textContent = inicialesDe(nombreCompleto);
    fila.querySelector(".fw-semibold").textContent = nombreCompleto;
    fila.querySelector(".text-muted.small").textContent = correo;
    fila.children[1].querySelector("span").className = `badge ${claseBadgeRol(rol)}`;
    fila.children[1].querySelector("span").textContent = rol;
    fila.children[2].textContent = telefono || "—";
    fila.children[4].querySelector("span").className = `badge ${estado === "Activo" ? "bg-success" : "bg-secondary"}`;
    fila.children[4].querySelector("span").textContent = estado;

    filtrarUsuarios();

    const modalEl = document.getElementById("modalUsuario");
    bootstrap.Modal.getInstance(modalEl)?.hide();
    mostrarToastUsuarios(esNuevo ? "Usuario registrado correctamente." : "Usuario actualizado correctamente.");
}

// ---- Ver detalle ----

function verUsuario(btn) {
    const fila = btn.closest("tr");
    document.getElementById("verUsrAvatar").textContent = inicialesDe(fila.dataset.nombre || "");
    document.getElementById("verUsrNombre").textContent = fila.dataset.nombre || "";
    document.getElementById("verUsrCorreo").textContent = fila.dataset.correo || "";
    document.getElementById("verUsrRol").textContent = fila.dataset.rol || "";
    document.getElementById("verUsrEstado").textContent = fila.dataset.estado || "";
    document.getElementById("verUsrTelefono").textContent = fila.dataset.telefono || "—";
    document.getElementById("verUsrAcceso").textContent = fila.children[3]?.textContent || "—";
}

// ---- Eliminar ----

function prepararEliminarUsuario(btn) {
    filaUsuarioAEliminar = btn.closest("tr");
    document.getElementById("nombreUsuarioEliminar").textContent = filaUsuarioAEliminar.dataset.nombre || "este usuario";
}

function confirmarEliminarUsuario() {
    if (filaUsuarioAEliminar) {
        filaUsuarioAEliminar.remove();
        filaUsuarioAEliminar = null;
        filtrarUsuarios();
    }
    const modalEl = document.getElementById("modalEliminarUsuario");
    bootstrap.Modal.getInstance(modalEl)?.hide();
    mostrarToastUsuarios("Usuario eliminado.");
}

// ---- Toast simple (reutiliza estilo del toast de configuración si existe) ----

function mostrarToastUsuarios(mensaje) {
    let toast = document.getElementById("settingsToast");
    if (!toast) {
        // Fallback si no está el toast de configuración: alert simple.
        console.log(mensaje);
        return;
    }
    document.getElementById("settingsToastText").textContent = mensaje;
    toast.classList.add("show");
    clearTimeout(window.__usrToastTimeout);
    window.__usrToastTimeout = setTimeout(() => toast.classList.remove("show"), 2500);
}

// ---- Listeners (usa delegación porque la vista se carga dinámicamente) ----

document.addEventListener("input", function (e) {
    if (e.target && e.target.id === "buscarUsuario") {
        filtrarUsuarios();
    }
});

document.addEventListener("change", function (e) {
    if (e.target && (e.target.id === "filtroRol" || e.target.id === "filtroEstado")) {
        filtrarUsuarios();
    }
});

// Inicializa el contador cuando la vista de usuarios recién se inserta en el DOM
const observadorUsuarios = new MutationObserver(() => {
    if (document.getElementById("tablaUsuarios")) {
        actualizarContadorUsuarios();
    }
});
const contenedorPagina = document.getElementById("page-content");
if (contenedorPagina) {
    observadorUsuarios.observe(contenedorPagina, { childList: true });
}
