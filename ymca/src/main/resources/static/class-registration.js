document.addEventListener("DOMContentLoaded", () => {
    const registrationForm = document.getElementById("registrationForm");
    if (registrationForm) {
        registrationForm.addEventListener("submit", function(event) {
            const confirmation = confirm("Are you sure you want to register for this class?");
            if (!confirmation) {
                event.preventDefault(); // Prevent form submission if user clicks "Cancel"
            }
        });
    } else {
        console.error("Registration form not found.");
    }
});
