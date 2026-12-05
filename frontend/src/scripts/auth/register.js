import { api, formValues, showMessage } from "../api.js";

const form = document.querySelector("#registerForm");
const message = document.querySelector("#authMessage");

document.querySelector("#rememberMe").addEventListener("change", (event) => {
    form.elements.password.type = event.target.checked ? "text" : "password";
});

form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const button = form.querySelector("[type=submit]");
    button.disabled = true;
    showMessage(message);
    const body = formValues(form);
    try {
        await api("/auth/register", { method: "POST", body });
        location.replace("./login.html?registered");
    } catch (error) {
        showMessage(message, error.message);
    } finally {
        button.disabled = false;
    }
});
