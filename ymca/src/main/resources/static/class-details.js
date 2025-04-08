document.addEventListener("DOMContentLoaded", function () {
    const programDetails = document.getElementById("program-details");
        const params = new URLSearchParams(window.location.search);
        const classId = params.get("id");

        console.log("classId:", classId);
        if (programDetails && classId) {
            fetch(`/programs/${classId}`)
                .then(response => response.json())
                .then(program => {
                    const programDetails = document.getElementById("program-details");
                    //programDetails.classList.add("program-item");
                    programDetails.innerHTML = `
                        <h3>${program.className}</h3>
                        <p>Description: ${program.description}</p>
                        <p>Category: ${program.classCategory}</p>
                        <p>Date: ${program.classDate}</p>
                        <p>Time: ${program.time}</p>
                        <p>Location: ${program.location}</p>
                        <p>Instructor: ${program.instructorId}</p>
                        <p>Prerequisite(s): ${program.prerequisites}</p>
                        <p>Max capacity: ${program.capacity}</p>
                        <p>Member Fee: $${program.memberFee}</p>
                        <p>Non-member Fee: $${program.nonMemberFee}</p>
                    `;
                })
                .catch(error => {
                    console.error("Error fetching program details:", error);
                });
        }
});