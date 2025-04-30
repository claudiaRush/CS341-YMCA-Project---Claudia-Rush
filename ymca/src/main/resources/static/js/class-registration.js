document.addEventListener("DOMContentLoaded", () => {
    const registrationForm = document.getElementById("registrationForm");
    const errorBanner = document.getElementById("error-banner");

    if (registrationForm) {
        registrationForm.addEventListener("submit", async function (event) {
            event.preventDefault(); // Prevent form submission for now

            // Get URL parameters and form values
            const urlParams = new URLSearchParams(window.location.search);
            const classId = document.getElementById("classIdInput").value;
            console.log("class id " + classId);
            const selectElement = document.querySelector('select[name="participantId"]');
            const hiddenInput = document.querySelector('input[name="participantId"]');
            const participantId = selectElement ? selectElement.value : (hiddenInput ? hiddenInput.value : null);

            // Determine if participant is user or dependent
            const participantTypeInput = document.getElementById("participantType");
            const userId = parseInt(document.getElementById("registrationForm").getAttribute("data-user-id"));
            if (participantTypeInput && participantId !== null) {
                participantTypeInput.value = parseInt(participantId) === userId ? "user" : "dependent";
            }

            if (!participantId || !classId) {
                alert("Missing participant or class information.");
                return;
            }

            try {
                // Make fetch request to check for conflicts
                const res = await fetch(`/user/check-conflict?classId=${classId}&participantId=${participantId}&participantType=${participantTypeInput.value}`);

                if (!res.ok) {
                    throw new Error("Server error while checking for conflict");
                }

                const data = await res.json();

                if (data.conflict) {
                    showBanner(errorBanner, data.message);
                    return;
                }

                // Confirm registration
                const confirmRegistration = confirm("Are you sure you want to register for this class?");
                if (confirmRegistration) {
                    registrationForm.submit(); // Submit the form if no conflicts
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

    // Unregister logic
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

// Set participant type (user or dependent)
function setParticipantType() {
    const participantSelect = document.getElementById('participantId');
    const participantTypeInput = document.getElementById('participantType');

    // Set participantType based on selection
    const selectedOption = participantSelect.options[participantSelect.selectedIndex];
    if (selectedOption.value == user.userId) {
        participantTypeInput.value = 'user';  // Set to 'user' if selected participant is the user
    } else {
        participantTypeInput.value = 'dependent';  // Set to 'dependent' if a dependent is selected
    }
}
