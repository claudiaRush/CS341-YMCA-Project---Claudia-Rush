document.addEventListener("DOMContentLoaded", function () {
    const csrfToken = document.querySelector('meta[name="csrf-token"]').getAttribute('content');

    console.log("Search params:", window.location.search);

    const sessionId = document.body.getAttribute('data-session-id');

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
                console.error("Error deleting class session:", error);
                alert("Error occurred while deleting the class session.");
            });
        }
        });
});