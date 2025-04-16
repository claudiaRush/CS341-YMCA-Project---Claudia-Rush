document.addEventListener("DOMContentLoaded", () => {

    const dataDiv = document.getElementById("cancelled-data");
    let cancelledProgramIds = [];

    if (dataDiv) {
        try {
            cancelledProgramIds = JSON.parse(dataDiv.dataset.ids);
        } catch (e) {
            console.error("Failed to parse cancelled program IDs:", e);
        }
    }

    const dismissed = localStorage.getItem("bannerDismissed") === "true";
    const cancelledPrograms = document.getElementById("cancelled-banner");

    //shows up at every login (for now)
    if (cancelledPrograms) {
        cancelledPrograms.style.display = "block";
        const currentCancelHash = JSON.stringify(cancelledProgramIds);
        const previousHash = localStorage.getItem("cancelledHash");

        if (!dismissed) {
            cancelledPrograms.style.display = "block";
        }        
    }

    const dismissSuccess = document.getElementById("dismiss-success");
    const successBanner = document.getElementById("success-banner");

    if (dismissSuccess && successBanner) {
        dismissSuccess.addEventListener("click", () => {
            successBanner.style.display = "none";
        });
    }

    const registerButtons = document.querySelectorAll(".register-button");
        registerButtons.forEach(button => {
        button.addEventListener("click", function () {
            const classId = button.getAttribute("data-class-id");
            console.log("Redirecting with classId:", classId);
            window.location.href = `/user/register-class?id=${classId}`;  // Redirect to register-class with classId
        });
    });

    //banner will reappear on next login, for now
    const dismissButton = document.getElementById("dismiss-button");
    if (dismissButton) {
        dismissButton.addEventListener("click", function() {
            cancelledPrograms.style.display = "none";
            localStorage.setItem("bannerDismissed", "true");
        });
    }

});