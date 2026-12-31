(function () {
    "use strict";

    var ui = window.MC_UI;
    var auth = window.MC_AUTH;
    var urls = window.MC_URLS;

    document.addEventListener("DOMContentLoaded", function () {
        var form = document.getElementById("registerForm");
        var errEl = document.getElementById("registerErrorAlert");
        var submitBtn = document.getElementById("registerSubmitBtn");

        form.addEventListener("submit", async function (e) {
            e.preventDefault();
            errEl.classList.add("hidden");
            var name = document.getElementById("regName").value.trim();
            var email = document.getElementById("regEmail").value.trim();
            var password = document.getElementById("regPassword").value;
            var confirmPass = document.getElementById("regConfirmPassword").value;

            if (password !== confirmPass) {
                errEl.textContent = "Passwords do not match.";
                errEl.classList.remove("hidden");
                return;
            }
            submitBtn.disabled = true;
            submitBtn.textContent = "Creating account...";
            try {
                await auth.register(name, email, password);
                ui.toast("Account created! Welcome to MedCart Pharmacy.", "success");
                window.location.href = urls.PAGES.HOME;
            } catch (err) {
                errEl.textContent = err.message || "Registration failed.";
                errEl.classList.remove("hidden");
            } finally {
                submitBtn.disabled = false;
                submitBtn.textContent = "Create Account";
            }
        });
    });
})();
