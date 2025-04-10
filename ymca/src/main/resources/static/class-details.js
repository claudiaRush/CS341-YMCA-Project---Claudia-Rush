document.addEventListener("DOMContentLoaded", function () {
    const programDetails = document.getElementById("program-details");
        const params = new URLSearchParams(window.location.search);
        const classId = params.get("id");

        const csrfToken = document.querySelector('meta[name="csrf-token"]').getAttribute('content');


        if (programDetails && classId) {
            fetch(`/programs/${classId}`)
                .then(response => response.json())
                .then(program => {

                    console.log("Class ID:", classId);

                    //for registration
                    const registerButton = document.getElementById("register");
                    if (registerButton) {
                        registerButton.addEventListener("click", function() {
                            console.log("Button clicked");
                            // Simulate the registration process
                            alert("Registering for class");
                        });
                    } else {
                        console.error("Register button not found!");
                    }
    
                    console.log("Class ID retrieved:", classId);

                    const programDetails = document.getElementById("program-details");
                    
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
                            fetch(`/programs/${classId}/cancel`, {
                                method: "PUT",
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

function registerForClass(classId) {
    console.log("Registering for class ID:", classId);

    fetch(`/user/register/${classId}`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "X-XSRF-TOKEN": document.querySelector('meta[name="csrf-token"]').getAttribute('content')
        }
    })
    .then(res => {
        if (res.ok) {
            document.getElementById("registration-message").innerText = "Successfully registered for the class!";
            // Optionally redirect the user to another page after successful registration
            setTimeout(() => {
                window.location.href = "/user-dashboard";  // Redirect to user dashboard or another page
            }, 1500);
        } else {
            alert("Failed to register for the class.");
        }
    })
    .catch(error => {
        console.error("Error registering for the class:", error);
        alert("Error occurred while registering for the class.");
    });
}