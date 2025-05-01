document.addEventListener("DOMContentLoaded", () => {
    const registrationForm = document.getElementById("registrationForm");
    const errorBanner = document.getElementById("error-banner");

    if (registrationForm) {
        registrationForm.addEventListener("submit", async function (event) {
            event.preventDefault(); //Check for conflicts before submitting form

            const participantTypeInput = document.getElementById("participantType");
            console.log("Participant type on form submit: " + participantTypeInput.value);

            
            const classId = document.getElementById("classId").value;
            const selectElement = document.querySelector('select[name="participantId"]');
            const hiddenInput = document.querySelector('input[name="participantId"]');
            const participantId = selectElement ? selectElement.value : (hiddenInput ? hiddenInput.value : null);

            // Determine if participant is user or dependent
            const userId = parseInt(document.getElementById("registrationForm").getAttribute("data-user-id"));

            if (participantTypeInput && participantId !== null) {
                // If no dependents, participantId will be the userId, so set type to "user"
                // If participantId is not equal to userId, set type to "dependent"
                console.log("userId " + userId);
                if (parseInt(participantId) === userId) { //Because participantId is a string
                    console.log("participantId and userId equal");
                    participantTypeInput.value = "user";
                } else {
                    participantTypeInput.value = "dependent";
                }
                console.log("participant type: " + participantTypeInput.value);
                console.log("Participant ID: ", participantId);
            }

            if (!participantId || !classId) {
                alert("Missing participant or class information.");
                return;
            }

            try {
                // Make fetch request to check for conflicts
                const res = await fetch(`/user/check-conflict?classId=${classId}&participantId=
                    ${participantId}&participantType=${participantTypeInput.value}`);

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

    if (unregisterButton) {
        unregisterButton.addEventListener("click", () => {
            const classId = unregisterButton.getAttribute("data-class-id");
            const participantId = unregisterButton.getAttribute("data-participant-id");
            const participantType = unregisterButton.getAttribute("data-participant-type");
    
            if (!classId || !participantId) {
                alert("Missing participant or class information.");
                return;
            }

            const confirmUnregister = confirm("Are you sure you want to unregister from this class?");
            if (confirmUnregister && classId) {
                let url = `/user/unregister?id=${classId}`;

                // Check if unregistering a dependent
                if (participantType === "dependent") {
                    url += `&dependentId=${participantId}`;
                }
                window.location.href = url; // Redirect to unregistration URL
            }
        });
    }

});

function setParticipantType() {
    const participantSelect = document.getElementById('participantId');
    const participantTypeInput = document.getElementById('participantType');
    const userId = parseInt(document.getElementById("registrationForm").getAttribute("data-user-id"));

    if (participantSelect && participantTypeInput) {
        const selectedOption = participantSelect.options[participantSelect.selectedIndex];
        const selectedParticipantId = selectedOption.value;

        console.log("Selected participant ID: " + selectedParticipantId); // Debugging line

        // If no dependents, participantId will be the userId
        if (selectedParticipantId === userId.toString()) {
            participantTypeInput.value = 'user';  // Set to 'user' if selected participant is the user
        } else {
            participantTypeInput.value = 'dependent';  // Set to 'dependent' if a dependent is selected
        }

        console.log("Updated participantType: " + participantTypeInput.value); // Debugging line
    }
}