// Function to get tomorrow's date in YYYY-MM-DD format
function getTomorrow() {
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    return tomorrow.toISOString().split("T")[0];
}

document.addEventListener("DOMContentLoaded", function () {
    const currentPath = window.location.pathname;
    console.log("Current path:", currentPath);
    console.log("admin-dash.js loaded");

    const form = document.getElementById("programForm");
    console.log("Form:", form);

    const dismissButtons = document.querySelectorAll("#dismiss-success");
    dismissButtons.forEach(button => {
        button.addEventListener("click", function () {
            const messageBox = this.closest("#success-message");
            if (messageBox) {
                messageBox.style.display = "none";
            }
        });
    });

    fetch('/upcoming-programs')
            .then(response => response.json())
            .then(programs => {
                console.log("Programs returned:", programs);
                const programListDiv = document.getElementById("program-list");

                if (programs.length === 0) {
                    programListDiv.innerHTML = "<p>No upcoming programs.</p>";
                } else {
                    programs.forEach(program => {
                        console.log(program);
                        const programElement = document.createElement("div");
                        programElement.classList.add("program-item");
                        programElement.innerHTML = `
                            <h3>${program.className}</h3>
                            <p>Date: ${program.classDate}</p>
                            <p>Time: ${program.time}</p>
                            <p>Location: ${program.location}</p>
                        `;

                        programElement.addEventListener('click', function() {
                            window.location.href = `/programs/${program.classId}`;
                        });

                        programListDiv.appendChild(programElement);

                    });

                }
            })
            .catch(error => {
                console.error("Error fetching upcoming programs:", error);
    });
});
