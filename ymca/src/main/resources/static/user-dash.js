document.addEventListener("DOMContentLoaded", () => {

    const dataDiv = document.getElementById("cancelled-data");
    let cancelledProgramIds = [];

    if (dataDiv) {
        try {
            cancelledProgramIds = JSON.parse(dataDiv.dataset.ids);
        } catch (e) {
            console.error("Failed to parse cancelled program IDs:", e);
        }
    }

    console.log("Cancelled program IDs:", cancelledProgramIds);


    const dismissed = localStorage.getItem("bannerDismissed") === "true";
    const cancelledPrograms = document.getElementById("cancelled-banner");

    if (cancelledPrograms) {
        cancelledPrograms.style.display = "block"; // 🧪 FORCE SHOWING

        const currentCancelHash = JSON.stringify(cancelledProgramIds);
        const previousHash = localStorage.getItem("cancelledHash");

        if (!dismissed) {
            cancelledPrograms.style.display = "block";
        }        
    }

    const successParam = new URLSearchParams(window.location.search).get("success");
    if (successParam === "true") {
        // Fetch the updated available programs from the backend (use AJAX)
        fetch("/user-dashboard")
            .then(response => response.text())
            .then(html => {
                // Update the #display-programs element with the updated list
                const displayProgramsElement = document.getElementById("display-programs");
                const parser = new DOMParser();
                const doc = parser.parseFromString(html, "text/html");
                const updatedPrograms = doc.getElementById("display-programs");
                displayProgramsElement.innerHTML = updatedPrograms.innerHTML; // Update the program list
            })
            .catch(error => {
                console.error("Error updating programs list:", error);
            });
    }

    const registerButtons = document.querySelectorAll(".register-button");
        registerButtons.forEach(button => {
        button.addEventListener("click", function () {
            const classId = button.getAttribute("data-class-id");
            console.log("Redirecting with classId:", classId);
            window.location.href = `/user/register-class?id=${classId}`;  // Redirect to register-class with classId
        });
    });

    const dismissButton = document.getElementById("dismiss-banner");
    if (dismissButton) {
        dismissButton.addEventListener("click", function() {
            // Hide the banner
            cancelledPrograms.style.display = "none";
            // Save the dismissal in localStorage
            localStorage.setItem("bannerDismissed", "true");
        });
    }

});