function showMessage(elementId, message, type = "error") {
    const element = document.getElementById(elementId);
    if (!element) return;

    element.textContent = message;
    element.className = `form-message ${type}`;
}

function setButtonLoading(button, loading, normalText) {
    button.disabled = loading;
    button.textContent = loading ? "Please wait..." : normalText;
}

function togglePassword(inputId, button) {
    const input = document.getElementById(inputId);

    if (input.type === "password") {
        input.type = "text";
        button.textContent = "HIDE";
    } else {
        input.type = "password";
        button.textContent = "SHOW";
    }
}

async function handleLogin(event) {
    event.preventDefault();

    const button = document.getElementById("loginButton");
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;

    if (!email || !password) {
        showMessage("loginMessage", "Please enter your email and password.");
        return;
    }

    setButtonLoading(button, true, "Enter StockLoop →");

    try {
        const data = await StockLoop.request("/api/auth/login", {
            method: "POST",
            body: JSON.stringify({ email, password })
        });

        if (!data.token || !data.role) {
            throw new Error("Login response is missing the token or role.");
        }

        StockLoop.saveSession(data);
        StockLoop.redirectByRole(data.role);

    } catch (error) {
			showMessage(
		    "loginMessage",
		    error.message.includes("401") ||
		    error.message.toLowerCase().includes("credentials")
		        ? "Incorrect email or password. Please try again."
		        : error.message
		);
        setButtonLoading(button, false, "Enter StockLoop →");
    }
}

async function handleRegister(event) {
    event.preventDefault();

    const button = document.getElementById("registerButton");

    const name = document.getElementById("name").value.trim();
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;
    const phone = document.getElementById("phone").value.trim();
    const shopName = document.getElementById("shopName").value.trim();
    const address = document.getElementById("address").value.trim();
    const role = document.querySelector('input[name="role"]:checked')?.value;

    if (!name || !email || !password || !phone || !shopName || !address || !role) {
        showMessage("registerMessage", "Please complete all fields.");
        return;
    }

    if (password.length < 8) {
        showMessage("registerMessage", "Password must contain at least 8 characters.");
        return;
    }

    if (!/^[0-9]{10}$/.test(phone)) {
        showMessage("registerMessage", "Enter a valid 10-digit phone number.");
        return;
    }

    setButtonLoading(button, true, "Create my workspace →");

    try {
        await StockLoop.request("/api/auth/register", {
            method: "POST",
            body: JSON.stringify({
                name,
                email,
                password,
                phone,
                shopName,
                address,
                role
            })
        });

        showMessage(
            "registerMessage",
            "Account created! Taking you to login...",
            "success"
        );

        setTimeout(() => {
            window.location.href = "login.html";
        }, 1200);

    } catch (error) {
        showMessage("registerMessage", error.message);
        setButtonLoading(button, false, "Create my workspace →");
    }
}

document.addEventListener("DOMContentLoaded", () => {
    const loginForm = document.getElementById("loginForm");
    const registerForm = document.getElementById("registerForm");

    if (loginForm) {
        loginForm.addEventListener("submit", handleLogin);
    }

    if (registerForm) {
        registerForm.addEventListener("submit", handleRegister);
    }
});