const state = {
    boots: [],
    users: [],
    shops: [],
    countries: [],
    orders: []
};

const money = new Intl.NumberFormat("ru-KZ", {
    style: "currency",
    currency: "KZT",
    maximumFractionDigits: 0
});

const byId = (id) => document.getElementById(id);

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

async function api(path, options = {}) {
    const response = await fetch(path, {
        headers: {
            "Content-Type": "application/json",
            ...(options.headers || {})
        },
        ...options
    });

    if (!response.ok) {
        let message = `Request failed: ${response.status}`;
        try {
            const error = await response.json();
            message = error.message || error.error || message;
        } catch {
            message = await response.text();
        }
        throw new Error(message);
    }

    if (response.status === 204) {
        return null;
    }
    return response.json();
}

async function loadData() {
    const [boots, users, shops, countries, orders] = await Promise.all([
        api("/api/boots"),
        api("/api/users"),
        api("/api/shops"),
        api("/api/countries"),
        api("/api/orders")
    ]);

    state.boots = boots;
    state.users = users;
    state.shops = shops;
    state.countries = countries;
    state.orders = orders;

    render();
}

function render() {
    byId("bootCount").textContent = state.boots.length;
    byId("shopCount").textContent = state.shops.length;
    byId("orderCount").textContent = state.orders.length;
    renderFilters();
    renderBoots();
    renderOrderForm();
    renderShops();
    renderOrders();
    renderAdminForms();
}

function renderFilters() {
    const brands = [...new Set(state.boots.map((boot) => boot.brand))].sort();
    const brandFilter = byId("brandFilter");
    const selected = brandFilter.value;
    brandFilter.innerHTML = `<option value="">All brands</option>`;
    brands.forEach((brand) => {
        const option = document.createElement("option");
        option.value = brand;
        option.textContent = brand;
        brandFilter.appendChild(option);
    });
    brandFilter.value = selected;
}

function bootImageUrl(boot) {
    if (boot.imageUrl) {
        return boot.imageUrl;
    }
    return "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=900&q=80";
}

function renderBoots() {
    const search = byId("searchInput").value.trim().toLowerCase();
    const brand = byId("brandFilter").value;
    const boots = state.boots.filter((boot) => {
        const matchesSearch = !search || boot.name.toLowerCase().includes(search);
        const matchesBrand = !brand || boot.brand === brand;
        return matchesSearch && matchesBrand;
    });

    byId("bootsGrid").innerHTML = boots.map((boot) => {
        const shop = boot.shop ? `${boot.shop.name}, ${boot.shop.city}` : "No shop";
        return `
            <article class="boot-card">
                <img src="${escapeHtml(bootImageUrl(boot))}" alt="${escapeHtml(boot.name)}">
                <div class="boot-body">
                    <div class="boot-title">
                        <h3>${escapeHtml(boot.name)}</h3>
                        <span class="price">${money.format(boot.price)}</span>
                    </div>
                    <p class="meta">${escapeHtml(boot.brand)} | Size ${escapeHtml(boot.size)} | Stock ${escapeHtml(boot.stockQuantity)}</p>
                    <p class="meta">${escapeHtml(shop)}</p>
                    <button class="button secondary full" type="button" onclick="selectBoot(${boot.id})">Order this boot</button>
                </div>
            </article>
        `;
    }).join("");
}

function renderOrderForm() {
    byId("userSelect").innerHTML = state.users.map((user) => `
        <option value="${user.id}">${escapeHtml(user.fullName)} (${escapeHtml(user.email)})</option>
    `).join("");

    byId("bootSelect").innerHTML = state.boots.map((boot) => `
        <option value="${boot.id}">#${boot.id} ${escapeHtml(boot.name)} | ${money.format(boot.price)}</option>
    `).join("");
}

function renderShops() {
    byId("shopsList").innerHTML = state.shops.map((shop) => {
        const country = shop.country ? `${shop.country.name} (${shop.country.code})` : "No country";
        return `
            <div class="list-item">
                <strong>${escapeHtml(shop.name)}</strong>
                <span class="meta">${escapeHtml(shop.city)}, ${escapeHtml(shop.address)}</span><br>
                <span class="meta">${escapeHtml(country)} | ${escapeHtml(shop.phone)}</span>
            </div>
        `;
    }).join("");
}

function renderOrders() {
    if (!state.orders.length) {
        byId("ordersList").innerHTML = `<div class="order-item">No orders yet.</div>`;
        return;
    }

    byId("ordersList").innerHTML = state.orders.map((order) => {
        const items = order.items.map((item) => `${item.boot.name} x ${item.quantity}`).join(", ");
        return `
            <div class="order-item">
                <strong>Order #${order.id} | ${escapeHtml(order.status)} | ${money.format(order.totalPrice)}</strong>
                <span class="meta">${escapeHtml(order.user.fullName)} | ${escapeHtml(order.deliveryAddress)}</span><br>
                <span class="meta">${escapeHtml(items)}</span>
            </div>
        `;
    }).join("");
}

function renderAdminForms() {
    const admins = state.users.filter((user) => user.role === "ADMIN");
    byId("adminSelect").innerHTML = admins.map((admin) => `
        <option value="${admin.id}">${escapeHtml(admin.fullName)} (${escapeHtml(admin.email)})</option>
    `).join("");

    byId("countryEditSelect").innerHTML = `<option value="">Create new country</option>` + state.countries.map((country) => `
        <option value="${country.id}">#${country.id} ${escapeHtml(country.name)}</option>
    `).join("");

    byId("shopEditSelect").innerHTML = `<option value="">Create new shop</option>` + state.shops.map((shop) => `
        <option value="${shop.id}">#${shop.id} ${escapeHtml(shop.name)}</option>
    `).join("");

    byId("bootEditSelect").innerHTML = `<option value="">Create new boot</option>` + state.boots.map((boot) => `
        <option value="${boot.id}">#${boot.id} ${escapeHtml(boot.name)}</option>
    `).join("");

    byId("shopCountrySelect").innerHTML = state.countries.map((country) => `
        <option value="${country.id}">${escapeHtml(country.name)} (${escapeHtml(country.code)})</option>
    `).join("");

    byId("bootShopSelect").innerHTML = state.shops.map((shop) => `
        <option value="${shop.id}">${escapeHtml(shop.name)} (${escapeHtml(shop.city)})</option>
    `).join("");
}

function selectBoot(id) {
    byId("bootSelect").value = String(id);
    byId("order").scrollIntoView({ behavior: "smooth", block: "start" });
}

function showMessage(elementId, text, type) {
    const message = byId(elementId);
    message.className = `message ${type || ""}`.trim();
    message.textContent = text;
}

async function submitOrder(event) {
    event.preventDefault();
    showMessage("orderMessage", "Creating order...");

    const payload = {
        userId: Number(byId("userSelect").value),
        deliveryAddress: byId("addressInput").value,
        items: [
            {
                bootId: Number(byId("bootSelect").value),
                quantity: Number(byId("quantityInput").value)
            }
        ]
    };

    try {
        const order = await api("/api/orders", {
            method: "POST",
            body: JSON.stringify(payload)
        });
        showMessage("orderMessage", `Order #${order.id} created successfully.`, "success");
        await loadData();
    } catch (error) {
        showMessage("orderMessage", error.message, "error");
    }
}

async function submitRegistration(event) {
    event.preventDefault();
    showMessage("registerMessage", "Registering user...");

    const payload = {
        fullName: byId("registerName").value,
        email: byId("registerEmail").value,
        phone: byId("registerPhone").value,
        role: "CUSTOMER"
    };

    try {
        const user = await api("/api/users", {
            method: "POST",
            body: JSON.stringify(payload)
        });
        byId("registerForm").reset();
        showMessage("registerMessage", `User #${user.id} registered. It is visible in Swagger GET /api/users.`, "success");
        await loadData();
        byId("userSelect").value = String(user.id);
    } catch (error) {
        showMessage("registerMessage", error.message, "error");
    }
}

function ensureAdmin() {
    if (!byId("adminSelect").value) {
        throw new Error("No admin user found. Seed data should create YOURKICKS Admin.");
    }
}

async function submitCountry(event) {
    event.preventDefault();
    try {
        ensureAdmin();
        const id = byId("countryEditSelect").value;
        const payload = {
            name: byId("countryName").value,
            code: byId("countryCode").value
        };
        await api(id ? `/api/countries/${id}` : "/api/countries", {
            method: id ? "PUT" : "POST",
            body: JSON.stringify(payload)
        });
        showMessage("countryMessage", id ? "Country updated." : "Country created.", "success");
        await loadData();
    } catch (error) {
        showMessage("countryMessage", error.message, "error");
    }
}

async function submitShop(event) {
    event.preventDefault();
    try {
        ensureAdmin();
        const id = byId("shopEditSelect").value;
        const payload = {
            name: byId("shopName").value,
            city: byId("shopCity").value,
            address: byId("shopAddress").value,
            phone: byId("shopPhone").value,
            countryId: Number(byId("shopCountrySelect").value)
        };
        await api(id ? `/api/shops/${id}` : "/api/shops", {
            method: id ? "PUT" : "POST",
            body: JSON.stringify(payload)
        });
        showMessage("shopMessage", id ? "Shop updated." : "Shop created.", "success");
        await loadData();
    } catch (error) {
        showMessage("shopMessage", error.message, "error");
    }
}

async function submitBoot(event) {
    event.preventDefault();
    try {
        ensureAdmin();
        const id = byId("bootEditSelect").value;
        const payload = {
            name: byId("bootName").value,
            brand: byId("bootBrand").value,
            description: byId("bootDescription").value,
            price: Number(byId("bootPrice").value),
            size: Number(byId("bootSize").value),
            stockQuantity: Number(byId("bootStock").value),
            imageUrl: byId("bootImage").value,
            shopId: Number(byId("bootShopSelect").value)
        };
        await api(id ? `/api/boots/${id}` : "/api/boots", {
            method: id ? "PUT" : "POST",
            body: JSON.stringify(payload)
        });
        showMessage("bootMessage", id ? "Boot updated." : "Boot created.", "success");
        await loadData();
    } catch (error) {
        showMessage("bootMessage", error.message, "error");
    }
}

function fillCountryForm() {
    const country = state.countries.find((item) => String(item.id) === byId("countryEditSelect").value);
    byId("countryName").value = country?.name || "";
    byId("countryCode").value = country?.code || "";
}

function fillShopForm() {
    const shop = state.shops.find((item) => String(item.id) === byId("shopEditSelect").value);
    byId("shopName").value = shop?.name || "";
    byId("shopCity").value = shop?.city || "";
    byId("shopAddress").value = shop?.address || "";
    byId("shopPhone").value = shop?.phone || "";
    byId("shopCountrySelect").value = shop?.country?.id ? String(shop.country.id) : byId("shopCountrySelect").value;
}

function fillBootForm() {
    const boot = state.boots.find((item) => String(item.id) === byId("bootEditSelect").value);
    byId("bootName").value = boot?.name || "";
    byId("bootBrand").value = boot?.brand || "";
    byId("bootPrice").value = boot?.price || "";
    byId("bootSize").value = boot?.size || "";
    byId("bootStock").value = boot?.stockQuantity || "";
    byId("bootImage").value = boot?.imageUrl || "";
    byId("bootDescription").value = boot?.description || "";
    byId("bootShopSelect").value = boot?.shop?.id ? String(boot.shop.id) : byId("bootShopSelect").value;
}

byId("searchInput").addEventListener("input", renderBoots);
byId("brandFilter").addEventListener("change", renderBoots);
byId("orderForm").addEventListener("submit", submitOrder);
byId("registerForm").addEventListener("submit", submitRegistration);
byId("countryForm").addEventListener("submit", submitCountry);
byId("shopForm").addEventListener("submit", submitShop);
byId("bootForm").addEventListener("submit", submitBoot);
byId("countryEditSelect").addEventListener("change", fillCountryForm);
byId("shopEditSelect").addEventListener("change", fillShopForm);
byId("bootEditSelect").addEventListener("change", fillBootForm);
byId("newCountryButton").addEventListener("click", () => {
    byId("countryEditSelect").value = "";
    fillCountryForm();
});
byId("newShopButton").addEventListener("click", () => {
    byId("shopEditSelect").value = "";
    fillShopForm();
});
byId("newBootButton").addEventListener("click", () => {
    byId("bootEditSelect").value = "";
    fillBootForm();
});
byId("refreshButton").addEventListener("click", loadData);

loadData().catch((error) => {
    document.body.innerHTML = `<main class="section"><div class="panel"><h1>Cannot load frontend</h1><p>${escapeHtml(error.message)}</p></div></main>`;
});
