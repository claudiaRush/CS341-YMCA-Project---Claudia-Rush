document.addEventListener("DOMContentLoaded", function () {
    const programDetails = document.getElementById("program-details");
        const params = new URLSearchParams(window.location.search);
        const classId = params.get("id");

        const csrfToken = document.querySelector('meta[name="csrf-token"]').getAttribute('content');


        if (programDetails && classId) {
            fetch(`/programs/${classId}`)
                .then(response => response.json())
                .then(program => {
                    const programDetails = document.getElementById("program-details");

                    // const instructorName = program.teaches && program.teaches[0] && program.teaches[0].staff 
                    // ? `${program.teaches[0].staff.firstName} ${program.teaches[0].staff.lastName}` 
                    // : 'Unknown';
                    // console.log("Instructor Name:", instructorName);
                    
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

                    const cancelButton = document.getElementById("delete");
                    cancelButton.addEventListener('click', function(){
                        if (confirm("Are you sure you want to cancel this class?")) {
                            fetch(`/programs/${classId}`, {
                                method: "DELETE",
                                headers: {
                                    "Content-Type": "application/json",
                                    "X-XSRF-TOKEN": csrfToken
                                }
                            })
                            .then(response => {
                                if (response.ok) {
                                    document.getElementById("cancel-message").innerText = "Class cancelled successfully.";
                                    setTimeout(() => {
                                        window.location.href = "/admin-dashboard";
                                    }, 1500);
                                } else {
                                    alert("Failed to cancel the class.");
                                }
                            })
                            .catch(error => {
                                console.error("Error deleting class:", error);
                                alert("Error occurred while deleting the class.");
                            });
                        }
                    });
                })
                .catch(error => {
                    console.error("Error fetching program details:", error);
                });
        }
});