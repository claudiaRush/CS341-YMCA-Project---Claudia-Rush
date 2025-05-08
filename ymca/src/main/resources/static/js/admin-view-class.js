/* CONTRIBUTORS: Claudia Rush */

document.addEventListener("DOMContentLoaded", function () {
    const csrfToken = document.querySelector('meta[name="csrf-token"]').getAttribute('content');

    const sessionId = document.body.getAttribute('data-session-id');

    // cancel class form submission
    const cancelButton = document.getElementById("delete");
    cancelButton.addEventListener('click', function(){
        if (confirm("Are you sure you want to cancel this class?")) {
            fetch(`/programs/${sessionId}/cancel`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json",
                "X-XSRF-TOKEN": csrfToken
            }
            })
            .then(response => {
                if (response.ok) {
                    window.location.href = "/admin-dashboard?success=Class session cancelled successfully.";
                } else {
                    alert("Failed to cancel the class session.");
                }
            })
            .catch(error => {
                alert("Error occurred while deleting the class session.");
            });
        }
    });
});