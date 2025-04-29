document.addEventListener("DOMContentLoaded", () => {
    const registrationForm = document.getElementById("registrationForm");
    const errorBanner = document.getElementById("error-banner");

    if (registrationForm) {
        registrationForm.addEventListener("submit", async function (event) {
            event.preventDefault(); // Stop form for now

            const urlParams = new URLSearchParams(window.location.search);
            const classId = urlParams.get('id');
            const participantId = document.querySelector('select[name="participantId"]').value;

            try {
                const res = await fetch(`/user/check-conflict?id=${classId}&participantId=${participantId}`);

                if (!res.ok) {
                    throw new Error("Server error while checking for conflict");
                }

                const data = await res.json();

                if (data.conflict) {
                    showBanner(errorBanner, data.message);
                    return;
                }

                const confirmRegistration = confirm("Are you sure you want to register for this class?");
                if (confirmRegistration) {
                    registrationForm.submit();
                }

            } catch (err) {
                console.error("Error checking for conflict:", err);
                alert("Something went wrong while checking for conflicts.");
            }
        });
    }

    function showBanner(bannerElement, message) {
        if (bannerElement) {
            bannerElement.innerHTML = `<p>${message}</p>`;
            bannerElement.style.display = "block";
        }
    }

    //unregister logic
    const unregisterButton = document.getElementById("unregister-button");
    const participantSelect = document.getElementById("participant-select");

    if (unregisterButton && participantSelect) {
        unregisterButton.addEventListener("click", () => {
            const classId = unregisterButton.getAttribute("data-class-id");
            const selectedValue = participantSelect.value;

            if (!classId || selectedValue === "none") {
                alert("Please select a participant to unregister.");
                return;
            }

            const confirmUnregister = confirm("Are you sure you want to unregister from this class?");
            if (confirmUnregister && classId) {
                let url = `/user/unregister?id=${classId}`;

                // Check if unregistering a dependent
                if (selectedValue !== "user") {
                url += `&dependentId=${selectedValue}`;
                }
                
                window.location.href = url; // Redirect to unregistration URL
            }
        });
    }

});
