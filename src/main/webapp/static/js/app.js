document.querySelectorAll("[data-autohide]").forEach((element) => {
    window.setTimeout(() => {
        element.style.opacity = "0";
        element.style.transform = "translateY(-4px)";
        element.style.transition = "opacity 0.25s ease, transform 0.25s ease";
        window.setTimeout(() => element.remove(), 250);
    }, 3500);
});
