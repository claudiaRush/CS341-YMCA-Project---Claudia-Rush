document.addEventListener("DOMContentLoaded", function () {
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
                                    window.location.href = `class-details?id=${program.classId}`;
                });

                programListDiv.appendChild(programElement);

                });
            }
        })
        .catch(error => {
            console.error("Error fetching upcoming programs:", error);
        });
});