document.addEventListener("DOMContentLoaded", function () {
    const programDetails = document.getElementById("program-details");
        const params = new URLSearchParams(window.location.search);
        const classId = params.get("id");

        const csrfToken = document.querySelector('meta[name="csrf-token"]').getAttribute('content');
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