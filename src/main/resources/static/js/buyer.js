
/* =====================================================
   STOCKLOOP — BUYER DASHBOARD
===================================================== */

const BuyerDashboard = {
    demands: [],
    matches: [],
    offers: [],
    transfers: [],

    async init() {
        if (typeof StockLoop === "undefined") {
            console.error("StockLoop config.js is not loaded.");
            return;
        }

        console.log("Buyer Dashboard initialized", StockLoop.getUser());

        await Promise.allSettled([
            this.loadDemands(),
            this.loadMatches(),
            this.loadOffers(),
            this.loadTransfers()
        ]);

        this.updateStats();
    },

    async api(path, options = {}) {
        return StockLoop.request(path, options);
    },

    getArray(data) {
        if (Array.isArray(data)) return data;
        if (Array.isArray(data?.content)) return data.content;
        if (Array.isArray(data?.data)) return data.data;
        return [];
    },

    escape(value) {
        return String(value ?? "").replace(/[&<>"']/g, c => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#039;"
        })[c]);
    },

    money(value) {
        return "₹" + Number(value || 0).toLocaleString("en-IN");
    },

    setText(ids, value) {
        for (const id of ids) {
            const el = document.getElementById(id);
            if (el) {
                el.textContent = value;
                return;
            }
        }
    },

    setHTML(ids, html) {
        for (const id of ids) {
            const el = document.getElementById(id);
            if (el) {
                el.innerHTML = html;
                return;
            }
        }
    },

    async loadDemands() {
        try {
            const response = await this.api("/api/demand");
            this.demands = this.getArray(response);
            this.renderDemands();
            this.updateStats();
            console.log("Buyer demands:", this.demands);
        } catch (error) {
            console.error("Demand loading failed:", error);
        }
    },

    renderDemands() {
        const html = this.demands.map(d => `
            <tr>
                <td>${this.escape(d.product?.productName || d.productName || "Product")}</td>
                <td>${Number(d.requiredQuantity || 0)}</td>
                <td>${this.money(d.maxPrice)}</td>
                <td>${this.escape(d.status || "ACTIVE")}</td>
            </tr>
        `).join("");

        this.setHTML(
            ["demandTableBody", "demandBody", "buyerDemandBody"],
            html || `<tr><td colspan="4">No demands added yet.</td></tr>`
        );
    },

    async loadMatches() {
        try {
            const response = await this.api("/api/matches");
            this.matches = this.getArray(response);
            this.renderMatches();
            console.log("Buyer matches:", this.matches);
        } catch (error) {
            console.error("Match loading failed:", error);
        }
    },

    renderMatches() {
        const html = this.matches.map(m => `
            <article class="match-item">
                <h3>${this.escape(m.productName || m.inventory?.product?.productName || "Product")}</h3>
                <p>Seller: ${this.escape(m.sellerShop || m.sellerShopName || "Seller")}</p>
                <p>Available surplus: ${Number(m.availableSurplus || m.recommendedQuantity || 0)}</p>
                <p>Recommended quantity: ${Number(m.recommendedQuantity || 0)}</p>
                <p>Seller price: ${this.money(m.sellerPrice || m.unitPrice)}</p>
                <p>Match score: ${Number(m.matchScore || 0)}</p>
                <p>${this.escape(m.explanation || "")}</p>
                <button type="button"
                    onclick="createBuyerOffer(${Number(m.id)}, ${Number(m.recommendedQuantity || 0)}, ${Number(m.sellerPrice || 0)})">
                    Make Offer
                </button>
            </article>
        `).join("");

        this.setHTML(
            ["matchList", "buyerMatchList", "matchOpportunities"],
            html || "<p>No matches available. Add demand and generate matches.</p>"
        );
    },

    async generateMatches() {
        try {
            await this.api("/api/matches/generate", {
                method: "POST"
            });

            await this.loadMatches();
            alert("Matching completed successfully.");
        } catch (error) {
            alert("Could not generate matches: " + error.message);
        }
    },

    async loadOffers() {
        try {
            const response = await this.api("/api/offers/sent");
            this.offers = this.getArray(response);
            this.renderOffers();
            this.updateStats();
            console.log("Buyer offers:", this.offers);
        } catch (error) {
            console.error("Offer loading failed:", error);
        }
    },

    renderOffers() {
        const html = this.offers.map(o => `
            <tr>
                <td>#${this.escape(o.id)}</td>
                <td>${this.escape(o.sellerShop?.shopName || o.sellerShopName || "Seller")}</td>
                <td>${Number(o.quantity || 0)}</td>
                <td>${this.money(o.unitPrice)}</td>
                <td>${this.money(o.totalPrice)}</td>
                <td>${this.escape(o.status || "—")}</td>
            </tr>
        `).join("");

        this.setHTML(
            ["offersTableBody", "offerBody", "buyerOffersBody"],
            html || `<tr><td colspan="6">No offers sent yet.</td></tr>`
        );
    },

    async createOffer(matchId, quantity, unitPrice) {
        const enteredQuantity = prompt(
            "Enter quantity to offer:",
            quantity || 1
        );

        if (enteredQuantity === null) return;

        const enteredPrice = prompt(
            "Enter your offer price per unit:",
            unitPrice || ""
        );

        if (enteredPrice === null) return;

        const q = Number(enteredQuantity);
        const price = Number(enteredPrice);

        if (!Number.isInteger(q) || q <= 0 || !Number.isFinite(price) || price <= 0) {
            alert("Please enter a valid quantity and price.");
            return;
        }

        try {
            await this.api("/api/offers", {
                method: "POST",
                body: JSON.stringify({
                    matchId: Number(matchId),
                    quantity: q,
                    unitPrice: price
                })
            });

            alert("Offer sent successfully.");
            await this.loadOffers();
        } catch (error) {
            alert("Could not send offer: " + error.message);
        }
    },

    async loadTransfers() {
        try {
            const response = await this.api("/api/transfers");
            this.transfers = this.getArray(response);
            this.renderTransfers();
            this.updateStats();
            console.log("Buyer transfers:", this.transfers);
        } catch (error) {
            console.error("Transfer loading failed:", error);
        }
    },

    renderTransfers() {
        const html = this.transfers.map(t => `
            <tr>
                <td>#${this.escape(t.id)}</td>
                <td>${this.escape(t.sellerShop?.shopName || t.sellerShopName || "Seller")}</td>
                <td>${Number(t.quantity || 0)}</td>
                <td>${this.money(t.totalValue)}</td>
                <td>${this.escape(t.status || "—")}</td>
                <td>${t.buyerConfirmed ? "Confirmed" : "Awaiting confirmation"}</td>
            </tr>
        `).join("");

        this.setHTML(
            ["transfersTableBody", "transferBody", "buyerTransfersBody"],
            html || `<tr><td colspan="6">No transfers found.</td></tr>`
        );
    },

    async confirmTransfer(id) {
        if (!confirm("Confirm receipt of this transfer?")) return;

        try {
            await this.api(`/api/transfers/${id}/buyer-confirm`, {
                method: "POST"
            });

            alert("Transfer confirmation submitted.");
            await this.loadTransfers();
        } catch (error) {
            alert("Confirmation failed: " + error.message);
        }
    },

    updateStats() {
        this.setText(
            ["totalDemands", "statDemands"],
            this.demands.length
        );

        this.setText(
            ["totalMatches", "statMatches"],
            this.matches.length
        );

        this.setText(
            ["totalOffers", "statOffers"],
            this.offers.length
        );

        this.setText(
            ["totalTransfers", "statTransfers"],
            this.transfers.length
        );
    }
};

/* GLOBAL BUTTON FUNCTIONS */

function loadBuyerDashboard() {
    return BuyerDashboard.init();
}

function loadDemands() {
    return BuyerDashboard.loadDemands();
}

function loadMatches() {
    return BuyerDashboard.loadMatches();
}

function loadOffers() {
    return BuyerDashboard.loadOffers();
}

function loadTransfers() {
    return BuyerDashboard.loadTransfers();
}

function generateBuyerMatches() {
    return BuyerDashboard.generateMatches();
}

function createBuyerOffer(matchId, quantity, price) {
    return BuyerDashboard.createOffer(matchId, quantity, price);
}

function confirmBuyerTransfer(id) {
    return BuyerDashboard.confirmTransfer(id);
}

document.addEventListener("DOMContentLoaded", () => {
    BuyerDashboard.init();
});
