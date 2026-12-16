document.addEventListener("DOMContentLoaded", function () {
    var layout = document.querySelector(".app-layout");
    var menuToggle = document.querySelector("[data-menu-toggle]");
    var sidebar = document.querySelector("#app-sidebar");

    function setMenuOpen(isOpen) {
        if (!layout || !menuToggle) {
            return;
        }
        layout.classList.toggle("is-menu-open", isOpen);
        menuToggle.setAttribute("aria-expanded", String(isOpen));
    }

    if (layout && menuToggle && sidebar) {
        menuToggle.addEventListener("click", function () {
            setMenuOpen(!layout.classList.contains("is-menu-open"));
        });

        document.querySelectorAll("[data-menu-close]").forEach(function (element) {
            element.addEventListener("click", function () {
                setMenuOpen(false);
            });
        });

        sidebar.querySelectorAll("a").forEach(function (link) {
            link.addEventListener("click", function () {
                setMenuOpen(false);
            });
        });

        document.addEventListener("keydown", function (event) {
            if (event.key === "Escape") {
                setMenuOpen(false);
            }
        });
    }

    document.querySelectorAll("[data-password-toggle]").forEach(function (toggle) {
        toggle.addEventListener("click", function () {
            var input = document.getElementById(toggle.getAttribute("aria-controls"));
            if (!input) {
                return;
            }
            var showPassword = input.type === "password";
            input.type = showPassword ? "text" : "password";
            toggle.setAttribute("aria-label", showPassword ? "Ocultar contraseña" : "Mostrar contraseña");
            toggle.setAttribute("aria-pressed", String(showPassword));
            toggle.innerHTML = showPassword
                ? '<svg class="icon" aria-hidden="true"><use href="' + toggle.dataset.iconEyeOff + '"></use></svg>'
                : '<svg class="icon" aria-hidden="true"><use href="' + toggle.dataset.iconEye + '"></use></svg>';
        });
    });
});
