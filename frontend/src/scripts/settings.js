import { api, formValues, showMessage } from "./api.js";

export function mountSettings(root, profile, updateProfile) {
    const profileForm = root.querySelector("#profileForm");
    const passwordForm = root.querySelector("#passwordForm");

    for (const field of ["name", "lastname", "email", "phone"]) {
        profileForm.elements[field].value = profile[field] ?? "";
    }

    function handle(form, save) {
        form.addEventListener("submit", async (event) => {
            event.preventDefault();
            const button = form.querySelector("button");
            const message = form.querySelector("[data-message]");
            button.disabled = true;
            showMessage(message);
            try {
                await save(formValues(form), message);
            } catch (error) {
                showMessage(message, error.message);
            } finally {
                button.disabled = false;
            }
        });
    }

    handle(profileForm, async (body, message) => {
        const saved = await api("/auth/profile", { method: "PUT", body });
        updateProfile(saved);
        showMessage(message, "Perfil actualizado.", "success");
    });

    handle(passwordForm, async ({ confirmPassword, ...body }) => {
        if (confirmPassword !== body.newPassword) {
            throw new Error("Las contraseñas nuevas no coinciden.");
        }
        await api("/auth/password", { method: "PUT", body });
        location.replace("./auth/login.html?passwordChanged");
    });
}
