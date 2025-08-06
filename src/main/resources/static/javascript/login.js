
const loginForm = document.getElementById("login-form");
const errorMessage = document.getElementById("error-message");



async function login() {

    const country = document.getElementById("country").value;
    const password = document.getElementById("password").value;


    if (!country || !password) {
        errorMessage.textContent = "Please enter both country and password.";
        return;
    }

    try {
        const response = await fetch(`http://localhost:8080/api/login?country=${encodeURIComponent(country)}&password=${encodeURIComponent(password)}`);
        const success = await response.json();
        if (success === true) {
            localStorage.setItem("loggedInCountry", country);
            window.location.href = "/index.html"; // Redirect to the main page
        } else {
            errorMessage.textContent = "Invalid country or password.";
        }
    } catch (err) {
        console.error("Login error:", err);
        errorMessage.textContent = "Something went wrong. Try again later.";
    }
}

window.login = login;
