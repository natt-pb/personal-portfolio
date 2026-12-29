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

// Project category filtering

const filterButtons = document.querySelectorAll(".filter-btn");
const projectCards = document.querySelectorAll(".featured-projects .project-card");
const noProjectsMessage = document.getElementById("no-projects");

filterButtons.forEach(button => {

    button.addEventListener("click", () => {

        const selectedCategory = button.dataset.filter;

        // Update the active filter button
        filterButtons.forEach(btn => {
            btn.classList.remove("active");
            btn.setAttribute("aria-pressed", "false");
        });

        button.classList.add("active");
        button.setAttribute("aria-pressed", "true");

        let visibleCount = 0;

        // Filter the project cards
        projectCards.forEach(card => {

            const projectCategory = card.dataset.category;

            const matches =
                selectedCategory === "ALL" ||
                selectedCategory === projectCategory;

            card.hidden = !matches;

            if (matches) {
                visibleCount++;
            }
        });

        // Display message when no projects match
        if (noProjectsMessage) {
            noProjectsMessage.hidden = visibleCount !== 0;
        }

    });

});