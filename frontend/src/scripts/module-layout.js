const templates = import.meta.glob("../pages/views/*.html", {
    query: "?raw",
    import: "default",
    eager: true,
});

export function moduleTemplate(page) {
    const template = document.createElement("template");
    template.innerHTML = templates[`../pages/views/${page}.html`] ?? "";
    return template.content;
}

export function useOriginalHeader(root, template) {
    const original = template.querySelector(".welcome-section");
    if (!original) return;
    const header = root.querySelector(".welcome-section");
    const actions = header.querySelector("[data-actions]");
    const originalActions = original.querySelector("button");
    if (originalActions) {
        originalActions.removeAttribute("data-bs-toggle");
        originalActions.removeAttribute("data-bs-target");
        originalActions.removeAttribute("onclick");
    }
    if (actions) {
        if (originalActions) originalActions.replaceWith(actions);
        else original.append(actions);
    }
    original.classList.add("flex-wrap", "gap-3");
    header.replaceWith(original);
    return originalActions;
}
