const API_BASE = "";

const StockLoop = {
    getToken() {
        return localStorage.getItem("stockloop_token");
    },

    getUser() {
        try {
            return JSON.parse(localStorage.getItem("stockloop_user") || "null");
        } catch {
            return null;
        }
    },

    saveSession(data) {
        localStorage.setItem("stockloop_token", data.token);

        const user = {
            userId: data.userId,
            name: data.name,
            email: data.email,
            role: data.role,
            shopId: data.shopId,
            shopName: data.shopName
        };

        localStorage.setItem("stockloop_user", JSON.stringify(user));
    },

    async request(path, options = {}) {
        const headers = {
            "Content-Type": "application/json",
            ...(options.headers || {})
        };

        const token = this.getToken();

        if (token) {
            headers.Authorization = `Bearer ${token}`;
        }

        const response = await fetch(`${API_BASE}${path}`, {
            ...options,
            headers
        });

        const text = await response.text();
        let data = {};

        if (text) {
            try {
                data = JSON.parse(text);
            } catch {
                data = { message: text };
            }
        }

        if (!response.ok) {
            if (response.status === 401) {
                this.clearSession();
            }

            throw new Error(
                data.message ||
                data.error ||
                `Request failed (${response.status})`
            );
        }

        return data;
    },

    clearSession() {
        localStorage.removeItem("stockloop_token");
        localStorage.removeItem("stockloop_user");
    },

    redirectByRole(role) {
        const routes = {
            SELLER: "seller.html",
            BUYER: "buyer.html",
            ADMIN: "admin.html"
        };

        window.location.href = routes[role] || "login.html";
    },

    requireRole(...allowedRoles) {
        const user = this.getUser();

        if (!this.getToken() || !user) {
            window.location.replace("login.html");
            return null;
        }

        if (!allowedRoles.includes(user.role)) {
            this.redirectByRole(user.role);
            return null;
        }

        return user;
    },

    logout() {
        this.clearSession();
        window.location.replace("login.html");
    }
	
};
window.StockLoop = StockLoop;