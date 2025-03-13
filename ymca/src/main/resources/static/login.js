document.getElementById("loginForm").addEventListener("submit", function(event) {
    event.preventDefault();  // Prevents the default form submission
    loginUser();  // Call the function to handle login
});

function loginUser() {
    // Get the values from the input fields
    var username = document.getElementById("username").value;
    var password = document.getElementById("password").value;
    
    // Prepare the login data
    var loginData = {
        username: username,
        password: password
    };

    // Send the data to the server
    fetch("/login", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"  // Tells the server the data format
        },
        body: JSON.stringify(loginData)  // Convert login data to JSON string
    })
    .then(response => response.json())  // Ensure the response is parsed as JSON
    .then(data => {
        if (data === "Invalid credentials") {
            alert("Invalid credentials, please try again.");
        } else {
            // Redirect based on the role
            switch (data.role) {
                case "Admin":
                    window.location.href = "/admin-dashboard";  // Admin dashboard URL
                    break;
                case "Instructor":
                    window.location.href = "/instructor-dashboard";  // Instructor dashboard URL
                    break;
                case "Front Desk":
                    window.location.href = "/front-desk-dashboard";  // Front Desk dashboard URL
                    break;
                default:
                    alert("Unknown role.");
                    break;
            }
        }
    })
    .catch(error => {
        // Handle any errors that occur during the fetch
        console.error("Error during login:", error);
        alert("An error occurred. Please try again.");
    });
}
