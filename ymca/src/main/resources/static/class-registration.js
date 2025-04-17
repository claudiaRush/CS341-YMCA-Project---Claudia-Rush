document.addEventListener("DOMContentLoaded", () => {
    const registrationForm = document.getElementById("registrationForm");
    const errorBanner = document.getElementById("error-banner");

    if (registrationForm) {
        registrationForm.addEventListener("submit", async function (event) {
            event.preventDefault(); // Stop form for now

            const classId = document.querySelector('input[name="id"]').value;

            try {
                const res = await fetch(`/user/check-conflict?id=${classId}`);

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
        console.log("Displaying banner with message:", message);
        if (bannerElement) {
            bannerElement.innerHTML = `<p>${message}</p>`;
            bannerElement.style.display = "block";
        }
    }

    //unregister logic
    const unregisterButton = document.getElementById("unregister-button");
    if (unregisterButton) {
        unregisterButton.addEventListener("click", () => {
            const classId = unregisterButton.getAttribute("data-class-id");

            const confirmUnregister = confirm("Are you sure you want to unregister from this class?");
            if (confirmUnregister && classId) {
                window.location.href = `/user/unregister?id=${classId}`;
            }
        });
    }

});
