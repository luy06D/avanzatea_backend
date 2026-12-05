import sidebar from "../components/sidebar.html?raw";
import topbar from "../components/topbar.html?raw";
import footer from "../components/footer.html?raw";
import { fullName, roles } from "./admin-resources.js";

export function mountLayout(session, profile) {
    document.querySelector("#sidebar").innerHTML = sidebar;
    document.querySelector("#topbar").innerHTML = topbar;
    document.querySelector("#footer").innerHTML = footer;
    if (session.role !== "ADMIN") {
        for (const item of document.querySelectorAll("#sidebar [data-admin]")) item.remove();
    }
    updateTopbar(session, profile);
}

export function updateTopbar(session, profile) {
    const name = fullName(profile) || session.username;
    document.querySelector("#userName").textContent = name;
    document.querySelector("#userRole").textContent = roles[session.role] ?? session.role;
    document.querySelector("#userAvatar").textContent = name.charAt(0).toUpperCase();
}
