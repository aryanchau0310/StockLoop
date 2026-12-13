
const AdminDashboard = {

    async init() {
        if (typeof StockLoop === "undefined") {
            console.error("StockLoop config.js is not loaded");
            return;
        }

        const user = StockLoop.getUser();

        if (!user || user.role !== "ADMIN") {
            alert("Administrator access required.");
            StockLoop.logout();
            return;
        }

        document.getElementById("adminName").textContent =
            user.name || "Administrator";

        this.bindNavigation();
        await this.loadAll();
    },

    async api(endpoint) {
        return StockLoop.request(endpoint);
    },

    async loadAll() {
        await Promise.allSettled([
            this.loadOverview(),
            this.loadUsers(),
            this.loadShops(),
            this.loadInventory(),
            this.loadTransfers()
        ]);
    },

    async loadOverview() {
        try {
            const data = await this.api("/api/admin/overview");

            this.setText("totalUsers", data.totalUsers);
            this.setText("totalSellers", data.totalSellers);
            this.setText("totalBuyers", data.totalBuyers);
            this.setText("totalShops", data.totalShops);
            this.setText("totalProducts", data.totalProducts);
            this.setText("totalTransfers", data.totalTransfers);

            this.setText("completedTransfers", data.completedTransfers);
            this.setText("pendingTransfers", data.pendingTransfers);

        } catch (error) {
            console.error("Overview loading failed:", error);
        }
    },

    async loadUsers() {
        try {
            const users = await this.api("/api/admin/users");
            const body = document.getElementById("adminUsersBody");

            if (!body) return;

            body.innerHTML = users.length
                ? users.map(user => `
                    <tr>
                        <td>#${user.id}</td>
                        <td>${this.safe(user.name)}</td>
                        <td>${this.safe(user.email)}</td>
                        <td>${this.safe(user.role)}</td>
                        <td>
                            <span class="status ${user.active ? "active" : "inactive"}">
                                ${user.active ? "Active" : "Inactive"}
                            </span>
                        </td>
                        <td>${this.formatDate(user.createdAt)}</td>
                    </tr>
                `).join("")
                : this.emptyRow(6, "No users found");

        } catch (error) {
            console.error("Users loading failed:", error);
            this.showError("adminUsersBody", 6);
        }
    },

    async loadShops() {
        try {
            const shops = await this.api("/api/admin/shops");
            const body = document.getElementById("adminShopsBody");

            if (!body) return;

            body.innerHTML = shops.length
                ? shops.map(shop => `
                    <tr>
                        <td>#${shop.id}</td>
                        <td>${this.safe(shop.shopName)}</td>
                        <td>${this.safe(shop.ownerName)}</td>
                        <td>${this.safe(shop.ownerEmail)}</td>
                        <td>${this.safe(shop.phone)}</td>
                        <td>${this.safe(shop.city || shop.address)}</td>
                    </tr>
                `).join("")
                : this.emptyRow(6, "No shops found");

        } catch (error) {
            console.error("Shops loading failed:", error);
            this.showError("adminShopsBody", 6);
        }
    },

    async loadInventory() {
        try {
            const inventory = await this.api("/api/admin/inventory");
            const body = document.getElementById("adminInventoryBody");

            if (!body) return;

            body.innerHTML = inventory.length
                ? inventory.map(item => `
                    <tr>
                        <td>#${item.id}</td>
                        <td>${this.safe(item.productName)}</td>
                        <td>${this.safe(item.brand)}</td>
                        <td>${this.safe(item.shopName)}</td>
                        <td>${item.quantity}</td>
                        <td>${item.availableQuantity}</td>
                        <td>${item.surplusQuantity}</td>
                        <td>₹${this.money(item.sellingPrice)}</td>
                        <td>${this.safe(item.conditionStatus)}</td>
                    </tr>
                `).join("")
                : this.emptyRow(9, "No inventory found");

        } catch (error) {
            console.error("Inventory loading failed:", error);
            this.showError("adminInventoryBody", 9);
        }
    },

    async loadTransfers() {
        try {
            const transfers = await this.api("/api/admin/transfers");
            const body = document.getElementById("adminTransfersBody");

            if (!body) return;

            body.innerHTML = transfers.length
                ? transfers.map(transfer => `
                    <tr>
                        <td>#${transfer.id}</td>
                        <td>${this.safe(transfer.sellerShopName)}</td>
                        <td>${this.safe(transfer.buyerShopName)}</td>
                        <td>${transfer.quantity}</td>
                        <td>₹${this.money(transfer.totalValue)}</td>
                        <td>
                            <span class="status ${transfer.status === "COMPLETED" ? "active" : "pending"}">
                                ${this.safe(transfer.status)}
                            </span>
                        </td>
                        <td>${this.formatDate(transfer.completedAt)}</td>
                    </tr>
                `).join("")
                : this.emptyRow(7, "No transfers found");

        } catch (error) {
            console.error("Transfers loading failed:", error);
            this.showError("adminTransfersBody", 7);
        }
    },

    bindNavigation() {
        document.querySelectorAll("[data-section]").forEach(button => {
            button.addEventListener("click", () => {
                const section = button.dataset.section;

                document.querySelectorAll(".admin-section").forEach(el => {
                    el.classList.add("hidden");
                });

                document.querySelectorAll("[data-section]").forEach(el => {
                    el.classList.remove("active");
                });

                const target = document.getElementById(section);

                if (target) {
                    target.classList.remove("hidden");
                }

                button.classList.add("active");
            });
        });
    },

    setText(id, value) {
        const element = document.getElementById(id);
        if (element) element.textContent = value ?? 0;
    },

    safe(value) {
        const div = document.createElement("div");
        div.textContent = value ?? "-";
        return div.innerHTML;
    },

    money(value) {
        return Number(value || 0).toFixed(2);
    },

    formatDate(value) {
        if (!value) return "-";

        return new Date(value).toLocaleDateString("en-IN");
    },

    emptyRow(columns, message) {
        return `<tr><td colspan="${columns}">${message}</td></tr>`;
    },

    showError(id, columns) {
        const body = document.getElementById(id);
        if (body) {
            body.innerHTML = this.emptyRow(columns, "Unable to load data");
        }
    }
};

document.addEventListener("DOMContentLoaded", () => {
    AdminDashboard.init();
});
