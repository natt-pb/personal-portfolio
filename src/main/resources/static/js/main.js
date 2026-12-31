const themeToggle = document.getElementById("theme-toggle");
const root = document.documentElement;
const highlightLight = document.getElementById("highlight-light");
const highlightDark = document.getElementById("highlight-dark");

function applyTheme(theme) {
    root.dataset.theme = theme;
    const isDark = theme === "dark";

    if (highlightLight && highlightDark) {
        highlightLight.disabled = isDark;
        highlightDark.disabled = !isDark;
    }

    themeToggle?.setAttribute(
        "aria-label",
        isDark
            ? "Switch to light mode"
            : "Switch to dark mode"
    );
}

applyTheme(root.dataset.theme ?? "dark");

themeToggle?.addEventListener("click", function () {

    const currentTheme = root.dataset.theme;

    const newTheme =
        currentTheme === "dark" ? "light" : "dark";

    applyTheme(newTheme);

    try {
        localStorage.setItem("theme", newTheme);
    } catch {
        // Keep the selection for this page even when storage is unavailable.
    }
});

// Project category filtering

const filterButtons = document.querySelectorAll(".filter-btn");
const projectCards = document.querySelectorAll(".projects-grid .project-card");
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

// Responsive mobile navigation

const menuToggle = document.getElementById("menu-toggle");
const navLinks = document.getElementById("nav-links");

if (menuToggle && navLinks) {

    function setMenuState(isOpen) {

        navLinks.classList.toggle("open", isOpen);

        menuToggle.classList.toggle("active", isOpen);

        menuToggle.setAttribute(
            "aria-expanded",
            String(isOpen)
        );

        menuToggle.setAttribute(
            "aria-label",
            isOpen
                ? "Close navigation menu"
                : "Open navigation menu"
        );
    }

    menuToggle.addEventListener("click", () => {

        const isOpen = navLinks.classList.contains("open");

        setMenuState(!isOpen);
    });

    // Close the menu after selecting a link

    navLinks.querySelectorAll("a").forEach(link => {

        link.addEventListener("click", () => {
            setMenuState(false);
        });
    });

    // Close when clicking outside the menu

    document.addEventListener("click", event => {

        if (!navLinks.contains(event.target) &&
            !menuToggle.contains(event.target)) {

            setMenuState(false);
        }
    });

    // Close when pressing Escape

    document.addEventListener("keydown", event => {

        if (event.key === "Escape" &&
            navLinks.classList.contains("open")) {

            setMenuState(false);
            menuToggle.focus();
        }
    });

    // Reset when switching to desktop

    window.matchMedia("(max-width: 900px)")
        .addEventListener("change", event => {

            if (!event.matches) {
                setMenuState(false);
            }
        });
}
