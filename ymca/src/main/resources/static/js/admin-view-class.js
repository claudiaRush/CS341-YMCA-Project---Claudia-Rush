document.addEventListener("DOMContentLoaded", function () {
    const csrfToken = document.querySelector('meta[name="csrf-token"]').getAttribute('content');

    console.log("Search params:", window.location.search);

    const classId = document.body.getAttribute('data-class-id');
    console.log("Class ID from body:", classId);    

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
                    window.location.href = "/admin-dashboard?success=Class cancelled successfully.";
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
});