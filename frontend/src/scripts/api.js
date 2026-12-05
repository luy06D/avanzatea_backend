export class ApiError extends Error {
    constructor(status, message) {
        super(message);
        this.status = status;
    }
}

export async function api(path, { method = "GET", body, signal } = {}) {
    const multipart = body instanceof FormData;
    let response;
    try {
        response = await fetch(`/api${path}`, {
            method, signal, credentials: "same-origin",
            headers: body === undefined || multipart ? undefined : { "Content-Type": "application/json" },
            body: multipart ? body : JSON.stringify(body),
        });
    } catch (error) {
        if (error.name === "AbortError") throw error;
        throw new ApiError(0, "No se pudo conectar con el servidor.");
    }

    if (response.status === 204) return;
    const isJson = response.headers.get("content-type")?.includes("application/json");
    if (response.ok && isJson) return response.json();

    const messages = {
        400: "Revisa los datos ingresados.",
        401: "La sesión expiró o las credenciales son incorrectas.",
        403: "Tu cuenta no tiene permiso para realizar esta acción.",
        404: "No se encontró el registro.",
        409: "El registro ya existe o hay un dato duplicado.",
    };
    const detail = response.headers.get("content-type")?.startsWith("text/plain") && response.status < 500
        ? await response.text() : "";
    throw new ApiError(response.status, detail || messages[response.status] || "El servidor no pudo completar la solicitud.");
}

export function showMessage(element, message = "", variant = "danger") {
    element.textContent = message;
    element.hidden = !message;
    element.className = `alert alert-${variant}`;
}

export function formValues(form) {
    return Object.fromEntries(new FormData(form));
}
