import { api, formValues, showMessage } from "../api.js";

const form = document.querySelector("#loginForm");
const message = document.querySelector("#authMessage");

document.querySelector("#rememberMe").addEventListener("change", (event) => {
    form.elements.password.type = event.target.checked ? "text" : "password";
});

if (new URLSearchParams(location.search).has("registered")) {
    showMessage(message, "Cuenta registrada. Ya puedes iniciar sesión.", "success");
}
if (new URLSearchParams(location.search).has("passwordChanged")) {
    showMessage(message, "Contraseña actualizada. Inicia sesión con tu nueva contraseña.", "success");
}

form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const button = form.querySelector("[type=submit]");
    button.disabled = true;
    showMessage(message);
    try {
        await api("/auth/login", { method: "POST", body: formValues(form) });
        location.replace("../dashboard.html");
    } catch (error) {
        showMessage(message, error.status === 401 ? "Correo o contraseña incorrectos, o cuenta inactiva." : error.message);
    } finally {
        button.disabled = false;
    }
});
