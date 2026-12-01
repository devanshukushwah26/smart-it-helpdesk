const feedback = document.querySelector("#ticket-feedback");

for (const form of document.querySelectorAll("form[data-ticket-action]")) {
    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        const button = form.querySelector("button[type=submit]");
        const fields = new FormData(form);
        const csrfToken = fields.get("_csrf");
        const creating = form.dataset.ticketAction === "create";
        const headers = { "X-XSRF-TOKEN": csrfToken };

        if (!csrfToken) {
            feedback.textContent = "Refresh this page before trying again.";
            return;
        }

        let body;
        if (creating) {
            headers["Content-Type"] = "application/json";
            fields.delete("_csrf");
            body = JSON.stringify(Object.fromEntries(fields));
        }

        button.disabled = true;
        feedback.textContent = "";

        try {
            // Use the same API handlers through their session-authenticated browser paths.
            const response = await fetch(form.action, { method: "POST", headers, body });
            if (response.redirected) {
                window.location.assign(response.url);
            } else if (response.status === (creating ? 201 : 204)) {
                window.location.reload();
            } else if (response.status === 403) {
                feedback.textContent = "Access denied. Refresh this page and try again.";
            } else if (creating && response.status === 400) {
                feedback.textContent = "Check your ticket details and try again.";
            } else if (!creating && (response.status === 404 || response.status === 409)) {
                feedback.textContent = "This ticket could not be reopened. Refresh to check its status.";
            } else {
                feedback.textContent = "The ticket request failed. Please try again.";
            }
        } catch (error) {
            feedback.textContent = "Could not reach the app. Check that it is running.";
        } finally {
            button.disabled = false;
        }
    });
}
