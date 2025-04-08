// Get tomorrow's date in YYYY-MM-DD format
function getTomorrow() {
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    return tomorrow.toISOString().split("T")[0];
}

// Function to set the minimum date for each date picker input
function setMinDate(input) {
    input.setAttribute("min", getTomorrow());
}

document.addEventListener("DOMContentLoaded", function () {
    console.log("admin-dash.js loaded");

    const form = document.getElementById("programForm");
    console.log("Form:", form);

    document.querySelectorAll(".date-picker").forEach(setMinDate);

    // Add another date input field dynamically
    document.getElementById("add-date").addEventListener("click", function () {
        const container = document.getElementById("date-container");
        const newInput = document.createElement("input");
        newInput.type = "date";
        newInput.name = "classDate";
        newInput.classList.add("date-picker");
        newInput.required = true;

        setMinDate(newInput);
        container.appendChild(newInput);

        // Update the selected dates display
        updateSelectedDates();
    });

    if (form) {
        form.addEventListener("submit", function (e) {
            e.preventDefault(); // Prevent default form submission
            console.log("Submit intercepted");

            const time = document.getElementById("startTime").value;
            const location = document.getElementById("location").value;
            const dates = Array.from(document.querySelectorAll(".date-picker")).map(input => input.value);

            // Check for time conflicts using fetch
            const conflictChecks = dates.map(async date => {
                const res = await fetch(`/check-conflict?location=${encodeURIComponent(location)}&date=${encodeURIComponent(date)}&time=${encodeURIComponent(time)}`);
                console.log("Date:", date);
                console.log("Time:", time);
                console.log("Location:", location);
                return await res.json();
            });

            // Wait for all conflict checks to complete
            Promise.all(conflictChecks).then(results => {
                console.log("Conflict check results:", results);

                const hasConflict = results.includes(true);
                const errorDiv = document.getElementById("conflictError");

                if (hasConflict) {
                    errorDiv.innerText = "A class already exists at the selected date, time, and location. Please choose a different schedule.";
                    errorDiv.style.display = "block";
                } else {
                    errorDiv.style.display = "none";
                    form.submit(); // Explicitly submit the form if no conflicts
                }
            });
        });
    }
});
