
/* =========================================================
   STOCKLOOP — SELLER DASHBOARD
   Uses the existing config.js and StockLoop.request()
========================================================= */

const SellerDashboard = {
    inventory: [],
    inventoryIntelligence: [],
    pricingIntelligence: [],
    demandIntelligence: [],
    matchIntelligence: [],
    matches: [],
    offers: [],
    transfers: [],

	async init() {

	    const user = StockLoop.requireRole("SELLER");

	    if (!user) return;

	    console.log("StockLoop Seller initialized:", user);

	    this.setText(["sidebarName"], user.name || "Seller");
	    this.setText(["sidebarShop"], user.shopName || "Your shop");

	    this.setText(["sidebarAvatar"], (user.name || "S").charAt(0).toUpperCase());
	    this.setText(["topAvatar"], (user.name || "S").charAt(0).toUpperCase());

	    await Promise.allSettled([
	        this.loadInventory(),
	        this.loadInventoryIntelligence(),
	        this.loadPricingIntelligence(),
	        this.loadDemandIntelligence(),
	        this.loadMatchIntelligence(),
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
        if (data && Array.isArray(data.content)) return data.content;
        if (data && Array.isArray(data.data)) return data.data;
        return [];
    },

    money(value) {
        return "₹" + Number(value || 0).toLocaleString("en-IN", {
            maximumFractionDigits: 2
        });
    },

    number(value) {
        return Number(value || 0).toLocaleString("en-IN");
    },

    escape(value) {
        return String(value ?? "").replace(/[&<>"']/g, char => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#039;"
        })[char]);
    },

    setText(ids, value) {
        for (const id of ids) {
            const element = document.getElementById(id);
            if (element) {
                element.textContent = value;
                return;
            }
        }
    },

    setHTML(ids, html) {
        for (const id of ids) {
            const element = document.getElementById(id);
            if (element) {
                element.innerHTML = html;
                return;
            }
        }
    },

    showError(message) {
        console.error("StockLoop:", message);

        const element = document.getElementById("dashboardMessage");
        if (element) {
            element.textContent = message;
            element.style.display = "block";
        }
    },

    async loadInventory() {
        try {
            const response = await this.api("/api/inventory");
            this.inventory = this.getArray(response);
            this.renderInventory();
            this.updateStats();
            return this.inventory;
        } catch (error) {
            this.showError("Unable to load inventory: " + error.message);
            throw error;
        }
    },


	renderInventory() {

	    const rows = this.inventory.map(item => {

	        const product =
	            item.product?.productName || item.productName || "Product";

	        const available = item.availableQuantity ??
	            (Number(item.quantity || 0) - Number(item.reservedQuantity || 0));

	        const status = item.conditionStatus || "UNKNOWN";

	        return `
	            <tr>

	                <td class="product-name">
	                    ${this.escape(product)}
	                </td>

	                <td>${this.number(item.quantity)}</td>

	                <td>${this.number(available)}</td>

	                <td>${this.money(item.sellingPrice)}</td>

	                <td>
	                    <span class="status-chip ${
	                        status === "GOOD" ? "status-good" : "status-risk"
	                    }">${this.escape(status)}</span>
	                </td>

	            </tr>

	            <tr class="inventory-ai-row">
	                <td colspan="5">
	                    <div class="inventory-ai-actions">

	                        <button
	                            class="btn-ai"
	                            onclick="SellerDashboard.analyzeInventory(${Number(item.id)})">
	                            ✦ AI Risk Analysis
	                        </button>

	                        <button
	                            class="btn-ai"
	                            onclick="SellerDashboard.analyzePricing(${Number(item.id)})">
	                            ✦ AI Pricing Advice
	                        </button>

	                    </div>
	                </td>
	            </tr>
	        `;

	    }).join("");

	    this.setHTML(["inventoryTableBody"], rows || `
	        <tr>
	            <td colspan="5" class="empty-state">
	                No inventory found. Add your first product.
	            </td>
	        </tr>
	    `);

	    this.setText(["inventoryCount"], this.number(this.inventory.length));

	},




	async addInventory(formData) {
	    const saveButton = document.getElementById("saveInventoryBtn");

	    try {
	        const quantity = Number(formData.quantity);
	        const surplusQuantity = Number(formData.surplusQuantity);

	        if (surplusQuantity > quantity) {
	            throw new Error("Surplus quantity cannot exceed total quantity.");
	        }

	        if (saveButton) {
	            saveButton.disabled = true;
	            saveButton.textContent = "Creating product...";
	        }

	        // STEP 1: Create product
	        const product = await this.api("/api/products", {
	            method: "POST",
	            body: JSON.stringify({
	                productName: formData.productName,
	                brand: formData.brand || null,
	                category: formData.category,
	                unit: formData.unit,
	                barcode: formData.barcode || null
	            })
	        });

	        if (!product || !product.id) {
	            throw new Error("Product created, but product ID was not returned.");
	        }

	        console.log("Product created:", product);

	        // STEP 2: Create inventory
	        if (saveButton) {
	            saveButton.textContent = "Saving inventory...";
	        }

	        const inventoryPayload = {
	            productId: Number(product.id),
	            quantity: quantity,
	            surplusQuantity: surplusQuantity,
	            purchasePrice: Number(formData.purchasePrice),
	            sellingPrice: Number(formData.sellingPrice),
	            expiryDate: formData.expiryDate || null,
	            conditionStatus: formData.conditionStatus
	        };

	        console.log("Inventory request:", inventoryPayload);

	        const inventory = await this.api("/api/inventory", {
	            method: "POST",
	            body: JSON.stringify(inventoryPayload)
	        });

	        console.log("Inventory saved:", inventory);

	        alert("Product and inventory added successfully!");

	        document.getElementById("inventoryForm").reset();
	        this.closeInventoryModal();

	        await Promise.allSettled([
	            this.loadInventory(),
	            this.loadInventoryIntelligence(),
	            this.loadPricingIntelligence(),
	            this.loadDemandIntelligence()
	        ]);

	        this.updateStats();

	        return inventory;

	    } catch (error) {
	        console.error("Product/Inventory error:", error);

	        alert("Inventory saving failed: " + error.message);

	        throw error;

	    } finally {
	        if (saveButton) {
	            saveButton.disabled = false;
	            saveButton.textContent = "Create Product & Add Inventory";
	        }
	    }
	},



	async loadInventoryIntelligence() {

	    try {

	        const response = await this.api("/api/intelligence/inventory");

	        this.inventoryIntelligence = this.getArray(response);

	        this.renderInventoryIntelligence();
	        this.updateStats();

	        return this.inventoryIntelligence;

	    } catch (error) {

	        this.showError("Inventory analysis failed: " + error.message);

	    }
	},

	renderInventoryIntelligence() {
	    const highRisk = this.inventoryIntelligence.filter(item =>
	        ["HIGH", "CRITICAL"].includes(
	            String(item.riskLevel || item.riskStatus || "").toUpperCase()
	        )
	    ).length;

	    const total = this.inventoryIntelligence.length;

	    this.setText(
	        ["riskInsight"],
	        total
	            ? `${total} inventory items analysed. ${highRisk} require high-priority attention.`
	            : "No inventory risk insights available."
	    );
	},

	async loadPricingIntelligence() {

	    try {

	        const response = await this.api("/api/intelligence/pricing");

	        this.pricingIntelligence = this.getArray(response);

	        this.renderPricingIntelligence();

	        return this.pricingIntelligence;

	    } catch (error) {

	        this.showError("Pricing analysis failed: " + error.message);

	    }
	},
	renderPricingIntelligence() {
	    if (!this.pricingIntelligence.length) {
	        this.setText(["pricingInsight"], "No pricing recommendations available.");
	        return;
	    }

	    const item = this.pricingIntelligence[0];

	    this.setText(
	        ["pricingInsight"],
	        `${item.productName || "Product"} · Suggested price: ${
	            this.money(item.suggestedPrice)
	        } · Strategy: ${item.strategy || item.pricingStrategy || "Review"}`
	    );
	},

	async loadDemandIntelligence() {

	    try {

	        const response = await this.api("/api/intelligence/demand");

	        this.demandIntelligence = this.getArray(response);

	        this.renderDemandIntelligence();

	        return this.demandIntelligence;

	    } catch (error) {

	        this.showError("Demand analysis failed: " + error.message);

	    }
	},

	renderDemandIntelligence() {
	    if (!this.demandIntelligence.length) {
	        this.setText(["demandInsight"], "No demand insights available.");
	        return;
	    }

	    const totalDemand = this.demandIntelligence.reduce(
	        (sum, item) => sum + Number(item.totalDemandQuantity || 0), 0
	    );

	    const totalSurplus = this.demandIntelligence.reduce(
	        (sum, item) => sum + Number(item.availableSurplusQuantity || 0), 0
	    );

	    this.setText(
	        ["demandInsight"],
	        `Network demand: ${this.number(totalDemand)} units · Available surplus: ${
	            this.number(totalSurplus)
	        } units.`
	    );
	},

    async loadMatchIntelligence() {
        try {
            const response = await this.api("/api/intelligence/matches");
            this.matchIntelligence = this.getArray(response);
            this.renderMatchIntelligence();
            return this.matchIntelligence;
        } catch (error) {
            console.error("Match intelligence:", error);
        }
    },

	renderMatchIntelligence() {
	    const html = this.matchIntelligence.map(item => {
	        const product =
	            item.productName ||
	            item.inventory?.product?.productName ||
	            "Product";

	        const buyer =
	            item.buyerShopName ||
	            item.buyerShop?.shopName ||
	            item.demand?.shop?.shopName ||
	            item.buyerShop ||
	            "Buyer shop";

	        const quantity =
	            item.recommendedQuantity ??
	            item.match?.recommendedQuantity ??
	            0;

	        const score =
	            item.intelligenceScore ??
	            item.matchScore ??
	            item.score ??
	            0;

	        const priority = item.priority || item.demandPriority || "NORMAL";

	        const explanation =
	            item.explanation ||
	            item.recommendation ||
	            item.reason ||
	            "Potential local stock rescue opportunity.";

	        return `
	            <article class="match-item">
	                <div class="match-details">
	                    <strong>${this.escape(product)}</strong>
	                    <small>
	                        Buyer: ${this.escape(buyer)}
	                        &nbsp;·&nbsp;
	                        Recommended: ${this.number(quantity)} units
	                    </small>
	                    <small>
	                        Priority: ${this.escape(priority)}
	                    </small>
	                    <small>${this.escape(explanation)}</small>
	                </div>

	                <div class="match-score">
	                    ${this.number(score)}
	                    <small> SCORE</small>
	                </div>
	            </article>
	        `;
	    }).join("");

	    this.setHTML(
	        ["matchList"],
	        html || `<div class="empty-state">
	            No match opportunities available yet.
	        </div>`
	    );
	},

    async loadMatches() {
        try {
            const response = await this.api("/api/matches");
            this.matches = this.getArray(response);
            this.renderMatches();
            return this.matches;
        } catch (error) {
            console.error("Matches:", error);
        }
    },

	renderMatches() {

	    const html = this.matches.map(item => `
	        <article class="match-item">

	            <div class="match-details">

	                <strong>${this.escape(item.productName || "Product")}</strong>

	                <small>
	                    Seller: ${this.escape(item.sellerShop || "Your shop")}
	                    · Buyer: ${this.escape(item.buyerShop || "Buyer")}
	                </small>

	                <small>
	                    Available surplus: ${this.number(item.availableSurplus)} units
	                    · Recommended: ${this.number(item.recommendedQuantity)} units
	                </small>

	                <small>
	                    Buyer maximum: ${this.money(item.buyerMaxPrice)}
	                    · Seller price: ${this.money(item.sellerPrice)}
	                </small>

	                <small>${this.escape(item.explanation || "Potential stock rescue opportunity.")}</small>

	            </div>

	            <div class="match-score">
	                ${this.number(item.matchScore)}
	                <small>SCORE</small>
	            </div>

	        </article>
	    `).join("");

	    this.setHTML(
	        ["matchList", "sellerMatchList", "matchOpportunities"],
	        html || `<div class="empty-state">
	            No match opportunities available yet.
	        </div>`
	    );
	},

	async loadOffers() {
	    try {
	        const response = await this.api("/api/offers/received");

	        this.offers = this.getArray(response);

	        console.log("Seller received offers:", this.offers);

	        this.renderOffers();
	        this.updateStats();

	        return this.offers;
	    } catch (error) {
	        console.error("Offers:", error);
	        this.setHTML(
	            ["offersTableBody", "offerBody"],
	            `<tr><td colspan="6">Unable to load offers.</td></tr>`
	        );
	    }
	},



	renderOffers() {
	    const html = this.offers.map(item => {
	        const pending = String(item.status || "").toUpperCase() === "PENDING";

	        return `
	            <tr>
	                <td>#${this.escape(item.id)}</td>
	                <td>${this.escape(
	                    item.buyerShop?.shopName || item.buyerShopName || "Buyer"
	                )}</td>
	                <td>${this.number(item.quantity)}</td>
	                <td>${this.money(item.unitPrice)}</td>
	                <td>${this.money(item.totalPrice)}</td>
	                <td>
	                    <span class="status-chip ${
	                        pending ? "status-risk" : "status-good"
	                    }">${this.escape(item.status || "—")}</span>
	                </td>
	                <td>
	                    ${pending ? `
	                        <div class="offer-actions">
	                            <button onclick="SellerDashboard.acceptOffer(${Number(item.id)})">Accept</button>
	                            <button onclick="SellerDashboard.rejectOffer(${Number(item.id)})">Reject</button>
	                            <button onclick="SellerDashboard.counterOffer(${Number(item.id)})">Counter</button>
	                        </div>
	                    ` : "—"}
	                </td>
	            </tr>
	        `;
	    }).join("");

	    this.setHTML(
	        ["offersTableBody"],
	        html || `<tr><td colspan="7">No incoming offers yet.</td></tr>`
	    );
	},

	async acceptOffer(id) {
	    try {
	        await this.api(`/api/offers/${id}/accept`, {
	            method: "POST"
	        });
	        alert("Offer accepted.");
	        await this.loadOffers();
	    } catch (error) {
	        this.showError("Accept failed: " + error.message);
	    }
	},

	async rejectOffer(id) {
	    if (!confirm("Reject this buyer offer?")) return;

	    try {
	        await this.api(`/api/offers/${id}/reject`, {
	            method: "POST"
	        });
	        alert("Offer rejected.");
	        await this.loadOffers();
	    } catch (error) {
	        this.showError("Reject failed: " + error.message);
	    }
	},

	async counterOffer(id) {
	    const quantity = Number(prompt("Enter counter quantity:"));
	    if (!Number.isFinite(quantity) || quantity <= 0) return;

	    const unitPrice = Number(prompt("Enter counter price per unit:"));
	    if (!Number.isFinite(unitPrice) || unitPrice <= 0) return;

	    try {
	        await this.api(`/api/offers/${id}/counter`, {
	            method: "POST",
	            body: JSON.stringify({ quantity, unitPrice })
	        });
	        alert("Counter offer sent.");
	        await this.loadOffers();
	    } catch (error) {
	        this.showError("Counter offer failed: " + error.message);
	    }
	},


    async loadTransfers() {
        try {
            const response = await this.api("/api/transfers");
            this.transfers = this.getArray(response);
            this.renderTransfers();
            this.updateStats();
            return this.transfers;
        } catch (error) {
            console.error("Transfers:", error);
        }
    },

	renderTransfers() {

	    const html = this.transfers.map(item => {

	        const confirmed = item.sellerConfirmed === true;

	        const pending = item.status === "AWAITING_CONFIRMATION";

	        return `
	            <tr>

	                <td>#${this.escape(item.id)}</td>

	                <td>${this.escape(
	                    item.buyerShop?.shopName ||
	                    item.buyerShopName ||
	                    "Buyer"
	                )}</td>

	                <td>${this.number(item.quantity)}</td>

	                <td>${this.money(item.totalValue)}</td>

	                <td>${this.escape(item.status || "—")}</td>

	                <td>
	                    ${
	                        confirmed
	                        ? "Confirmed"
	                        : pending
	                            ? `<button class="btn-ai"
	                                onclick="confirmSellerTransfer(${Number(item.id)})">
	                                Confirm transfer
	                               </button>`
	                            : "Not required"
	                    }
	                </td>

	            </tr>
	        `;

	    }).join("");

	    this.setHTML(
	        ["transfersTableBody", "transferBody"],
	        html || `<tr><td colspan="6">No transfers found.</td></tr>`
	    );
	},
	updateStats() {

	    const totalUnits = this.inventory.reduce(
	        (sum, item) => sum + Number(item.quantity || 0), 0
	    );

	    const surplusUnits = this.inventory.reduce(
	        (sum, item) => sum + Number(item.surplusQuantity || 0), 0
	    );

		const stockValue = this.inventory.reduce(
		    (sum, item) =>
		        sum + Number(item.quantity || 0) * Number(item.sellingPrice || 0),
		    0
		);

	    const healthyCount = this.inventory.filter(
	        item => item.conditionStatus === "GOOD"
	    ).length;

	    const unhealthyCount = this.inventory.length - healthyCount;

	    const riskCount = this.inventoryIntelligence.filter(item =>
	        ["HIGH", "CRITICAL"].includes(
	            String(item.riskLevel || item.riskStatus || "").toUpperCase()
	        )
	    ).length;

	    const healthPercentage = this.inventory.length
	        ? Math.round((healthyCount / this.inventory.length) * 100)
	        : 0;

	    this.setText(["totalUnits"], this.number(totalUnits));
	    this.setText(["surplusUnits"], this.number(surplusUnits));
	    this.setText(["stockValue"], this.money(stockValue));
	    this.setText(["riskCount"], this.number(riskCount));
	    this.setText(["inventoryCount"], this.number(this.inventory.length));
	    this.setText(["healthyCount"], this.number(healthyCount));
	    this.setText(["unhealthyCount"], this.number(unhealthyCount));
	    this.setText(["healthPercentage"], healthPercentage + "%");
	},

	async analyzePricing(inventoryId) {

	    try {

	        const result = await this.api(
	            `/api/ai/analyze-pricing/${inventoryId}`,
	            { method: "POST" }
	        );

	        this.setText(
	            ["pricingInsight"],
	            result.recommendationText || "No pricing recommendation returned."
	        );

	    } catch (error) {

	        this.showError("AI pricing analysis failed: " + error.message);

	    }
	},

	async analyzeInventory(inventoryId) {

	    try {

	        const result = await this.api(
	            `/api/ai/analyze-inventory/${inventoryId}`,
	            { method: "POST" }
	        );

	        this.setText(
	            ["riskInsight"],
	            result.recommendationText || "No inventory analysis returned."
	        );

	    } catch (error) {

	        this.showError("AI inventory analysis failed: " + error.message);

	    }
	},

	openInventoryModal() {
	    const modal = document.getElementById("inventoryModal");
	    if (modal) modal.classList.add("active");
	},

	closeInventoryModal() {
	    const modal = document.getElementById("inventoryModal");
	    if (modal) modal.classList.remove("active");
	},
	
	async confirmTransfer(id) {

	    try {

	        await this.api(`/api/transfers/${id}/seller-confirm`, {
	            method: "POST"
	        });

	        alert("Seller confirmation submitted successfully.");

	        await this.loadTransfers();
	        await this.loadInventory();
	        this.updateStats();

	    } catch (error) {

	        this.showError("Transfer confirmation failed: " + error.message);

	    }
	}
};
window.SellerDashboard = SellerDashboard;

/* =========================================================
   HTML BUTTON FUNCTIONS
========================================================= */

function loadSellerDashboard() {
    return SellerDashboard.init();
}

function loadInventoryIntelligence() {
    return SellerDashboard.loadInventoryIntelligence();
}

function loadPricingIntelligence() {
    return SellerDashboard.loadPricingIntelligence();
}

function loadDemandIntelligence() {
    return SellerDashboard.loadDemandIntelligence();
}

function loadMatchIntelligence() {
    return SellerDashboard.loadMatchIntelligence();
}

function loadOffers() {
    return SellerDashboard.loadOffers();
}

function loadTransfers() {
    return SellerDashboard.loadTransfers();
}

function openInventoryModal() {
    SellerDashboard.openInventoryModal();
}

function closeInventoryModal() {
    SellerDashboard.closeInventoryModal();
}

function analyzeSellerInventory(id) {
    SellerDashboard.analyzeInventory(id);
}
function confirmSellerTransfer(id) {
    return SellerDashboard.confirmTransfer(id);
}

/* =========================================================
   INVENTORY FORM + SELLER DASHBOARD INITIALIZATION
========================================================= */

document.addEventListener("DOMContentLoaded", () => {

    const form = document.getElementById("inventoryForm");

    if (form) {

        form.addEventListener("submit", async (event) => {

            event.preventDefault();

            const button = document.getElementById("saveInventoryBtn");

            const data = Object.fromEntries(
                new FormData(form).entries()
            );

            if (button) {
                button.disabled = true;
                button.textContent = "Creating Product...";
            }

            try {

                await SellerDashboard.addInventory(data);

                form.reset();

            } catch (error) {

                console.error("Inventory submission failed:", error);

            } finally {

                if (button) {
                    button.disabled = false;
                    button.textContent = "Create Product & Add Inventory";
                }

            }

        });

    }

    // Initialize seller dashboard only once.
    if (
        document.getElementById("sellerDashboard") ||
        document.getElementById("inventoryTableBody") ||
        document.getElementById("inventoryBody")
    ) {

        SellerDashboard.init();

    }

});
