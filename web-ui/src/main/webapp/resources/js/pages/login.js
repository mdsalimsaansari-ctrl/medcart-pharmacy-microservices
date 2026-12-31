(function () {
    "use strict";

    var ui = window.MC_UI;
    var auth = window.MC_AUTH;
    var urls = window.MC_URLS;

    document.addEventListener("DOMContentLoaded", function () {
        var form = document.getElementById("loginForm");
        var errEl = document.getElementById("loginErrorAlert");
        var submitBtn = document.getElementById("loginSubmitBtn");
        var emailInput = document.getElementById("loginEmail");
        var passInput = document.getElementById("loginPassword");

        document.querySelectorAll("[data-demo-email]").forEach(function (chip) {
            chip.addEventListener("click", function () {
                emailInput.value = chip.getAttribute("data-demo-email");
                passInput.value = chip.getAttribute("data-demo-pass");
                errEl.classList.add("hidden");
            });
        });

        form.addEventListener("submit", async function (e) {
            e.preventDefault();
            errEl.classList.add("hidden");
            var email = emailInput.value.trim();
            var password = passInput.value;
            if (!email || !password) {
                errEl.textContent = "Please enter both email and password.";
                errEl.classList.remove("hidden");
                return;
            }
            submitBtn.disabled = true;
            submitBtn.textContent = "Signing in...";
            try {
                var data = await auth.login(email, password);
                ui.toast("Welcome back, " + data.email + "!", "success");
                var next = ui.getQueryParam("next");
                if (next && next.charAt(0) === "/") {
                    window.location.href = urls.CONTEXT_PATH + next;
                } else if (String(data.role).toUpperCase().indexOf("ADMIN") !== -1) {
                    window.location.href = urls.PAGES.ADMIN;
                } else {
                    window.location.href = urls.PAGES.HOME;
                }
            } catch (err) {
                errEl.textContent = err.message || "Invalid email or password.";
                errEl.classList.remove("hidden");
            } finally {
                submitBtn.disabled = false;
                submitBtn.textContent = "Sign In";
            }
        });
    });
})();
