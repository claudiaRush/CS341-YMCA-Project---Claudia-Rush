// Function to get tomorrow's date in YYYY-MM-DD format
function getTomorrow() {
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    return tomorrow.toISOString().split("T")[0];
}

// Function to set the minimum date for start and end date inputs
function setMinDate(input) {
    input.setAttribute("min", getTomorrow());
}

document.addEventListener("DOMContentLoaded", function () {
    const currentPath = window.location.pathname;
    console.log("Current path:", currentPath);
    console.log("admin-dash.js loaded");

    const form = document.getElementById("programForm");
    console.log("Form:", form);

    const dismissButtons = document.querySelectorAll("#dismiss-success");
    dismissButtons.forEach(button => {
        button.addEventListener("click", function () {
            const messageBox = this.closest("#success-message");
            if (messageBox) {
                messageBox.style.display = "none";
            }
        });
    });

    // Set the minimum date for start date and end date inputs
    document.getElementById("start-date").setAttribute("min", getTomorrow());
    document.getElementById("end-date").setAttribute("min", getTomorrow());

    // Event listener to update the displayed selected dates when the form inputs change
    function updateSelectedDates() {
        const startDate = document.getElementById("start-date").value;
        const endDate = document.getElementById("end-date").value;
        const selectedDays = getSelectedDays();

        const selectedDatesList = document.getElementById("selected-dates-list");

        if (startDate && endDate && selectedDays.length > 0) {
            const generatedDates = generateDates(startDate, endDate, selectedDays);
            selectedDatesList.innerHTML = "";

            const existingDatesInputs = form.querySelectorAll("input[name='classDate']");
            existingDatesInputs.forEach(input => input.remove());

            generatedDates.forEach(date => {
                const listItem = document.createElement("li");
                listItem.textContent = date;
                selectedDatesList.appendChild(listItem);

                const hiddenInput = document.createElement("input");
                hiddenInput.type = "hidden";
                hiddenInput.name = "classDate";
                hiddenInput.value = date;
                form.appendChild(hiddenInput);
            });
        } else {
            selectedDatesList.innerHTML = "<li>Please select a date range and days of the week.</li>";
        }
    }

    // Function to get all the selected days from the checkboxes
    function getSelectedDays() {
        const daysOfWeekInputs = document.querySelectorAll("input[name='daysOfWeek']");
        const selectedDays = [];
        daysOfWeekInputs.forEach(input => {
            if (input.checked) {
                selectedDays.push(input.value);
            }
        });
        return selectedDays;
    }

    // Function to generate all the dates based on selected start and end date, and selected days of the week
    function generateDates(startDate, endDate, selectedDays) {
        const dates = [];
        const start = new Date(startDate);
        const end = new Date(endDate);
        const dayNames = ["Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"];

        start.setHours(0, 0, 0, 0);  // Set start date to midnight
        end.setHours(0, 0, 0, 0);


        // Loop through each date in the range and check if it matches a selected day
        for (let d = new Date(start); d <= end; d.setDate(d.getDate() + 1)) {
            const dayName = dayNames[d.getDay()];
            if (selectedDays.includes(dayName)) {
                dates.push(d.toISOString().split("T")[0]);
            }
        }

        return dates;
    }

    // Helper function to get the day name (e.g., "Monday", "Tuesday")
    function getDayName(date) {
        const dayNames = ["Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"];
        return dayNames[date.getDay()];
    }

    // Listen for changes in the start date, end date, and days of the week
    const startDateInput = document.getElementById("start-date");
    const endDateInput = document.getElementById("end-date");
    const daysOfWeekInputs = document.querySelectorAll("input[name='daysOfWeek']");

    startDateInput.addEventListener("change", updateSelectedDates);
    endDateInput.addEventListener("change", updateSelectedDates);
    daysOfWeekInputs.forEach(input => {
        input.addEventListener("change", updateSelectedDates);
    });

    // Event listener for form submission
    if (form) {
        form.addEventListener("submit", function (e) {
            e.preventDefault(); // Prevent default form submission
            console.log("Submit intercepted");

            const time = document.getElementById("startTime").value;
            const location = document.getElementById("location").value;
            const startDate = document.getElementById("start-date").value;
            const endDate = document.getElementById("end-date").value;
            const selectedDays = getSelectedDays();

            // Generate the dates
            const dates = generateDates(startDate, endDate, selectedDays);

            // Check for time conflicts using fetch
            const conflictChecks = dates.map(async date => {
                const res = await fetch(`/check-conflict?location=${encodeURIComponent(location)}&date=${encodeURIComponent(date)}&time=${encodeURIComponent(time)}`);
                return await res.json();
            });

            // Wait for all conflict checks to complete
            Promise.all(conflictChecks).then(results => {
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
    fetch('/upcoming-programs')
            .then(response => response.json())
            .then(programs => {
                console.log("Programs returned:", programs);
                const programListDiv = document.getElementById("program-list");

                if (programs.length === 0) {
                    programListDiv.innerHTML = "<p>No upcoming programs.</p>";
                } else {
                    programs.forEach(program => {
                        console.log(program);
                        const programElement = document.createElement("div");
                        programElement.classList.add("program-item");
                        programElement.innerHTML = `
                            <h3>${program.className}</h3>
                            <p>Date: ${program.classDate}</p>
                            <p>Time: ${program.time}</p>
                            <p>Location: ${program.location}</p>
                        `;

                        programElement.addEventListener('click', function() {
                            window.location.href = `class-details?id=${program.classId}`;
                        });

                        programListDiv.appendChild(programElement);

                    });

                }
            })
            .catch(error => {
                console.error("Error fetching upcoming programs:", error);
    });
});
