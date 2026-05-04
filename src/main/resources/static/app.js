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
        const image = boot.imageUrl || "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=900&q=80";
        return `
            <article class="boot-card">
                <img src="${image}?auto=format&fit=crop&w=900&q=80" alt="${boot.name}">
                <div class="boot-body">
                    <div class="boot-title">
                        <h3>${boot.name}</h3>
                        <span class="price">${money.format(boot.price)}</span>
                    </div>
                    <p class="meta">${boot.brand} · Size ${boot.size} · Stock ${boot.stockQuantity}</p>
                    <p class="meta">${shop}</p>
                    <button class="button secondary full" type="button" onclick="selectBoot(${boot.id})">Order this boot</button>
                </div>
            </article>
        `;
    }).join("");
}

function renderOrderForm() {
    byId("userSelect").innerHTML = state.users.map((user) => `
        <option value="${user.id}">${user.fullName} (${user.email})</option>
    `).join("");

    byId("bootSelect").innerHTML = state.boots.map((boot) => `
        <option value="${boot.id}">#${boot.id} ${boot.name} · ${money.format(boot.price)}</option>
    `).join("");
}

function renderShops() {
    byId("shopsList").innerHTML = state.shops.map((shop) => {
        const country = shop.country ? `${shop.country.name} (${shop.country.code})` : "No country";
        return `
            <div class="list-item">
                <strong>${shop.name}</strong>
                <span class="meta">${shop.city}, ${shop.address}</span><br>
                <span class="meta">${country} · ${shop.phone}</span>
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
                <strong>Order #${order.id} · ${order.status} · ${money.format(order.totalPrice)}</strong>
                <span class="meta">${order.user.fullName} · ${order.deliveryAddress}</span><br>
                <span class="meta">${items}</span>
            </div>
        `;
    }).join("");
}

function selectBoot(id) {
    byId("bootSelect").value = String(id);
    byId("order").scrollIntoView({ behavior: "smooth", block: "start" });
}

async function submitOrder(event) {
    event.preventDefault();
    const message = byId("orderMessage");
    message.className = "message";
    message.textContent = "Creating order...";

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
        message.classList.add("success");
        message.textContent = `Order #${order.id} created successfully.`;
        await loadData();
    } catch (error) {
        message.classList.add("error");
        message.textContent = error.message;
    }
}

byId("searchInput").addEventListener("input", renderBoots);
byId("brandFilter").addEventListener("change", renderBoots);
byId("orderForm").addEventListener("submit", submitOrder);
byId("refreshButton").addEventListener("click", loadData);

loadData().catch((error) => {
    document.body.innerHTML = `<main class="section"><div class="panel"><h1>Cannot load frontend</h1><p>${error.message}</p></div></main>`;
});
