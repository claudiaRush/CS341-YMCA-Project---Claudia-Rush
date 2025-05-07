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

    const cancelledPrograms = document.getElementById("cancelled-banner");

    
    if (cancelledPrograms) {
        const currentCancelHash = JSON.stringify(cancelledProgramIds);
        const previousHash = sessionStorage.getItem("cancelledHash");
    
        if (currentCancelHash !== previousHash) {
            sessionStorage.setItem("bannerDismissed", "false");
            sessionStorage.setItem("cancelledHash", currentCancelHash);
        }
    
        const dismissed = sessionStorage.getItem("bannerDismissed") === "true";
        if (!dismissed) {
            cancelledPrograms.style.display = "block";
        }
    }

    const registerButtons = document.querySelectorAll(".register-button");
        registerButtons.forEach(button => {
            button.addEventListener("click", function () {
                const sessionId = button.getAttribute("data-session-id");
                console.log("Redirecting with sessionId:", sessionId);
                window.location.href = `/user/register-class?id=${sessionId}`;
            });
    });


    const dismissSuccess = document.getElementById("dismiss-success-button");
    const successBanner = document.getElementById("success-message");
    
    if (dismissSuccess && successBanner) {
        dismissSuccess.addEventListener("click", function () {
            successBanner.style.display = "none";
        });
    }

    //dismiss the cancellation notice. it will reappear on next login (for now)
    const dismissButton = document.getElementById("dismiss-button");
    if (dismissButton) {
        dismissButton.addEventListener("click", function() {
            cancelledPrograms.style.display = "none";
            sessionStorage.setItem("bannerDismissed", "true");
        });
    }

});