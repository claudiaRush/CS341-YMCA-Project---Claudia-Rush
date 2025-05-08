/* CONTRIBUTORS: Claudia Rush */

// // Function to get tomorrow's date in YYYY-MM-DD format
// function getTomorrow() {
//     const tomorrow = new Date();
//     tomorrow.setDate(tomorrow.getDate() + 1);
//     return tomorrow.toISOString().split("T")[0];
// }

document.addEventListener("DOMContentLoaded", function () {
    const currentPath = window.location.pathname;

    const form = document.getElementById("programForm");

    const dismissButtons = document.querySelectorAll("#dismiss-success");
    dismissButtons.forEach(button => {
        button.addEventListener("click", function () {
            const messageBox = this.closest("#success-message");
            if (messageBox) {
                messageBox.style.display = "none";
            }
        });
    });

});
