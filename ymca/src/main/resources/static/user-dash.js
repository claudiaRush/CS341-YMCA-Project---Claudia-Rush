document.addEventListener("DOMContentLoaded", () => {
    fetch("/user/upcoming-programs")
        .then(response => {
            if (!response.ok) throw new Error("Failed to fetch programs");
            return response.json();
        })
        .then(programs => {
            const container = document.getElementById("display-programs");
            if (!container) {
                console.error("Display programs container not found.");
                return;
            }

            container.innerHTML = "";  // Clear any existing content

            if (programs.length === 0) {
                container.textContent = "No upcoming programs available.";
                return;
            }

            programs.forEach(program => {
                const div = document.createElement("div");
                div.className = "program-card";
                div.innerHTML = `
                    <h3>${program.className}</h3>
                    <p>${program.description}</p>
                    <p><strong>Date:</strong> ${program.classDate}</p>
                    <p><strong>Time:</strong> ${program.time}</p>
                    <button class="register-button" data-class-id="${program.classId}">Register</button>
                `;
                container.appendChild(div);
            });

            const registerButtons = document.querySelectorAll(".register-button");
            registerButtons.forEach(button => {
                button.addEventListener("click", function () {
                    const classId = button.getAttribute("data-class-id");
                    console.log("Redirecting with classId:", classId);
                    window.location.href = `/user/register-class?id=${classId}`;  // Redirect to register-class with classId
                });
            });
        })
        .catch(error => {
            console.error("Error loading programs:", error);
        });
});