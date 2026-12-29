const themeToggle = document.getElementById("theme-toggle");
const root = document.documentElement;

const savedTheme = localStorage.getItem("theme");

function applyTheme(theme) {
    root.setAttribute("data-theme", theme);

    themeToggle.textContent =
        theme === "dark" ? "☀" : "☾";

    themeToggle.setAttribute(
        "aria-label",
        theme === "dark"
            ? "Switch to light mode"
            : "Switch to dark mode"
    );
}

applyTheme(savedTheme === "light" ? "light" : "dark");

themeToggle.addEventListener("click", function () {

    const currentTheme = root.getAttribute("data-theme");

    const newTheme =
        currentTheme === "dark" ? "light" : "dark";

    applyTheme(newTheme);

    localStorage.setItem("theme", newTheme);
});