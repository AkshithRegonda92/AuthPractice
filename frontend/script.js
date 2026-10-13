
const API_URL = "http://localhost:8080";

// -------------------- REGISTER WITH EMAIL OTP --------------------

const registerForm = document.getElementById("registerForm");

if (registerForm) {
    const nameInput = document.getElementById("name");
    const emailInput = document.getElementById("email");
    const passwordInput = document.getElementById("password");

    const sendOtpButton = document.getElementById("sendOtpButton");
    const otpSection = document.getElementById("otpSection");
    const otpInput = document.getElementById("otp");
    const verifyOtpButton = document.getElementById("verifyOtpButton");
    const registerButton = document.getElementById("registerButton");

    const verificationStatus = document.getElementById("verificationStatus");
    const message = document.getElementById("message");

    let verifiedEmail = null;

    // Send OTP to the entered email
    sendOtpButton.addEventListener("click", async function () {
        const email = emailInput.value.trim();

        if (!emailInput.checkValidity()) {
            emailInput.reportValidity();
            return;
        }

        try {
            sendOtpButton.disabled = true;
            verificationStatus.textContent = "Sending OTP...";

            const response = await fetch(`${API_URL}/send-otp`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ email })
            });

            const result = await response.text();

            if (response.ok) {
                // A new OTP means the user must verify again.
                verifiedEmail = null;
                registerButton.disabled = true;

                otpInput.value = "";
                otpInput.disabled = false;
                verifyOtpButton.disabled = false;

                otpSection.hidden = false;

                verificationStatus.textContent =
                    "OTP sent successfully. Check your email.";

                message.textContent = "";
            } else {
                verificationStatus.textContent =
                    `Failed to send OTP (HTTP ${response.status}): ${result}`;
            }
        } catch (error) {
            verificationStatus.textContent =
                "Could not connect to the backend.";

            console.error("Send OTP error:", error);
        } finally {
            sendOtpButton.disabled = false;
        }
    });

    // Verify the OTP
    verifyOtpButton.addEventListener("click", async function () {
        const email = emailInput.value.trim();
        const otp = otpInput.value.trim();

        if (!emailInput.checkValidity()) {
            emailInput.reportValidity();
            return;
        }

        if (!/^\d{6}$/.test(otp)) {
            verificationStatus.textContent =
                "Please enter a valid six-digit OTP.";
            return;
        }

        try {
            verifyOtpButton.disabled = true;
            verificationStatus.textContent = "Verifying OTP...";

            const response = await fetch(`${API_URL}/verify-otp`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ email, otp })
            });

            const result = await response.text();

            if (response.ok) {
                verifiedEmail = email;

                // Lock the verified email against accidental changes.
                emailInput.readOnly = true;
                sendOtpButton.disabled = true;
                otpInput.disabled = true;

                registerButton.disabled = false;

                verificationStatus.textContent =
                    "Email verified successfully! You can now register.";

                message.textContent = "";
            } else {
                verificationStatus.textContent =
                    `Verification failed (HTTP ${response.status}): ${result}`;
                verifyOtpButton.disabled = false;
            }
        } catch (error) {
            verificationStatus.textContent =
                "Could not connect to the backend.";

            console.error("Verify OTP error:", error);
            verifyOtpButton.disabled = false;
        }
    });

    // Register only after email verification
    registerForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const name = nameInput.value.trim();
        const email = emailInput.value.trim();
        const password = passwordInput.value;

        if (!verifiedEmail || verifiedEmail !== email) {
            message.textContent =
                "Please verify your email before registering.";
            return;
        }

        try {
            registerButton.disabled = true;
            message.textContent = "Creating your account...";

            const response = await fetch(`${API_URL}/register`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                credentials: "include",
                body: JSON.stringify({ name, email, password })
            });

            const result = await response.text();

            if (response.ok) {
                message.textContent = result;

                registerForm.reset();

                verifiedEmail = null;

                otpSection.hidden = true;
                emailInput.readOnly = false;
                otpInput.disabled = false;
                sendOtpButton.disabled = false;
                verifyOtpButton.disabled = false;
                registerButton.disabled = true;

                verificationStatus.textContent = "";
            } else {
                message.textContent =
                    `Registration failed (HTTP ${response.status}): ${result}`;

                registerButton.disabled = false;
            }
        } catch (error) {
            message.textContent = "Could not connect to the backend.";

            console.error("Registration error:", error);
            registerButton.disabled = false;
        }
    });
}


// -------------------- LOGIN --------------------

const loginForm = document.getElementById("loginForm");

if (loginForm) {
    loginForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const email = document.getElementById("email").value;
        const password = document.getElementById("password").value;
        const message = document.getElementById("message");

        try {
            const response = await fetch(`${API_URL}/login`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                credentials: "include",
                body: JSON.stringify({ email, password })
            });

            const responseText = await response.text();

            console.log("Login HTTP status:", response.status);
            console.log("Login response:", responseText);

            if (response.ok) {
                let result;

                try {
                    result = JSON.parse(responseText);
                } catch {
                    message.textContent = "Login successful!";
                    return;
                }

                message.textContent =
                    `Welcome, ${result.name || "User"}!`;
            } else {
                message.textContent =
                    `Login failed (HTTP ${response.status}): ${responseText}`;
            }
        } catch (error) {
            message.textContent = "Could not connect to the backend.";
            console.error("Login error:", error);
        }
    });
}


// -------------------- LOAD PROFILE --------------------

const profileDetails = document.getElementById("profileDetails");

if (profileDetails) {
    async function loadProfile() {
        const message = document.getElementById("message");
        const logoutButton = document.getElementById("logoutButton");

        try {
            const response = await fetch(`${API_URL}/profile`, {
                method: "GET",
                credentials: "include"
            });

            if (response.ok) {
                const user = await response.json();

                message.textContent = "Profile loaded successfully!";

                // Display only safe fields.
                profileDetails.textContent =
                    `Name: ${user.name} | Email: ${user.email}`;
            } else if (response.status === 401) {
                message.textContent =
                    "You are not logged in. Please log in first.";

                profileDetails.textContent = "";

                const link = document.createElement("a");
                link.href = "login.html";
                link.textContent = "Go to Login";

                profileDetails.appendChild(link);

                if (logoutButton) {
                    logoutButton.hidden = true;
                }
            } else {
                message.textContent =
                    `Failed to load profile (HTTP ${response.status}).`;
            }
        } catch (error) {
            message.textContent = "Could not connect to the backend.";
            console.error("Profile error:", error);
        }
    }

    loadProfile();
}


// -------------------- LOGOUT --------------------

const logoutButton = document.getElementById("logoutButton");

if (logoutButton) {
    logoutButton.addEventListener("click", async function () {
        const message = document.getElementById("message");

        try {
            const response = await fetch(`${API_URL}/logout`, {
                method: "POST",
                credentials: "include"
            });

            if (response.ok) {
                message.textContent = "Logged out successfully.";
                window.location.href = "login.html";
            } else {
                message.textContent =
                    `Logout failed (HTTP ${response.status}).`;
            }
        } catch (error) {
            message.textContent = "Could not connect to the backend.";
            console.error("Logout error:", error);
        }
    });
}


// -------------------- ADMIN TEST --------------------

async function testAdmin() {
    try {
        const response = await fetch(`${API_URL}/admin`, {
            method: "GET",
            credentials: "include"
        });

        const message = await response.text();

        console.log("Admin status:", response.status);
        console.log("Admin response:", message);
    } catch (error) {
        console.error("Admin request failed:", error);
    }
}

testAdmin();
