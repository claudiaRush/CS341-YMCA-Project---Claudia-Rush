document.addEventListener("DOMContentLoaded", () => {

    const cancelledPrograms = document.getElementById("cancelled-banner");

    if (cancelledPrograms) {
        const bannerDismissed = localStorage.getItem("bannerDismissed");

        // Check if the banner was dismissed in a previous session
        if (bannerDismissed === "true") {
            cancelledPrograms.style.display = "none"; // Hide banner if dismissed
        } else {
            cancelledPrograms.style.display = "block"; // Show banner if not dismissed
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
        const banner = document.getElementById("cancelled-banner");

        if (dismissButton && banner) {
            // Check if the banner was already dismissed in a previous session
            if (localStorage.getItem("bannerDismissed") === "true") {
                banner.style.display = "none";
            }

            dismissButton.addEventListener("click", function() {
                // Hide the banner
                banner.style.display = "none";
                // Save the dismissal in localStorage
                localStorage.setItem("bannerDismissed", "true");
            });
        }


    // fetch("/user/upcoming-programs")
    //     .then(response => {
    //         if (!response.ok) throw new Error("Failed to fetch programs");
    //         return response.json();
    //     })
    //     .then(programs => {
    //         const container = document.getElementById("display-programs");
    //         if (!container) {
    //             console.error("Display programs container not found.");
    //             return;
    //         }

    //         container.innerHTML = "";  // Clear any existing content

    //         if (programs.length === 0) {
    //             container.textContent = "No upcoming programs available.";
    //             return;
    //         }

    //         programs.forEach(program => {
    //             const div = document.createElement("div");
    //             div.className = "program-card";
    //             div.innerHTML = `
    //                 <h3>${program.className}</h3>
    //                 <p>${program.description}</p>
    //                 <p><strong>Date:</strong> ${program.classDate}</p>
    //                 <p><strong>Time:</strong> ${program.time}</p>
    //                 <button class="register-button" data-class-id="${program.classId}">Register</button>
    //             `;
    //             container.appendChild(div);
    //         });

    
        // })
        // catch(error => {
        //     console.error("Error loading programs:", error);
        // });

});