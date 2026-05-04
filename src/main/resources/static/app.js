const state = {
    boots: [],
    users: [],
    shops: [],
    countries: [],
    orders: [],
    currentUserId: localStorage.getItem("yourkicks.currentUserId")
};

const money = new Intl.NumberFormat("ru-KZ", {
    style: "currency",
    currency: "KZT",
    maximumFractionDigits: 0
});

const byId = (id) => document.getElementById(id);
const currentUser = () => state.users.find((user) => String(user.id) === String(state.currentUserId));
const isAdmin = () => currentUser()?.role === "ADMIN";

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
        let message = `Ошибка запроса: ${response.status}`;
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

    if (state.currentUserId && !currentUser()) {
        state.currentUserId = null;
        localStorage.removeItem("yourkicks.currentUserId");
    }

    render();
}

function render() {
    byId("bootCount").textContent = state.boots.length;
    byId("shopCount").textContent = state.shops.length;
    byId("orderCount").textContent = state.orders.length;
    renderAccount();
    renderFilters();
    renderBoots();
    renderOrderForm();
    renderShops();
    renderOrders();
    renderAdminForms();
}

function renderAccount() {
    const user = currentUser();
    const accountBadge = byId("accountBadge");
    const accountButton = byId("accountButton");
    const logoutButton = byId("logoutButton");

    if (!user) {
        accountBadge.textContent = "Гость";
        accountBadge.className = "account-badge";
        accountButton.textContent = "Войти";
        logoutButton.classList.add("hidden");
        return;
    }

    accountBadge.textContent = `${user.fullName} | ${user.role}`;
    accountBadge.className = `account-badge ${user.role === "ADMIN" ? "admin" : "customer"}`;
    accountButton.textContent = "Сменить аккаунт";
    logoutButton.classList.remove("hidden");
}

function renderFilters() {
    const brands = [...new Set(state.boots.map((boot) => boot.brand))].sort();
    const brandFilter = byId("brandFilter");
    const selected = brandFilter.value;
    brandFilter.innerHTML = `<option value="">Все бренды</option>`;
    brands.forEach((brand) => {
        const option = document.createElement("option");
        option.value = brand;
        option.textContent = brand;
        brandFilter.appendChild(option);
    });
    brandFilter.value = selected;
}

function bootImageUrl(boot) {
    return boot.imageUrl || "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=900&q=80";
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
        const shop = boot.shop ? `${boot.shop.name}, ${boot.shop.city}` : "Магазин не указан";
        return `
            <article class="boot-card">
                <img src="${escapeHtml(bootImageUrl(boot))}" alt="${escapeHtml(boot.name)}">
                <div class="boot-body">
                    <div class="boot-title">
                        <h3>${escapeHtml(boot.name)}</h3>
                        <span class="price">${money.format(boot.price)}</span>
                    </div>
                    <p class="meta">${escapeHtml(boot.brand)} | Размер ${escapeHtml(boot.size)} | Остаток ${escapeHtml(boot.stockQuantity)}</p>
                    <p class="meta">${escapeHtml(shop)}</p>
                    <button class="button secondary full" type="button" onclick="selectBoot(${boot.id})">Заказать эту пару</button>
                </div>
            </article>
        `;
    }).join("");
}

function renderOrderForm() {
    byId("bootSelect").innerHTML = state.boots.map((boot) => `
        <option value="${boot.id}">#${boot.id} ${escapeHtml(boot.name)} | ${money.format(boot.price)}</option>
    `).join("");

    const notice = byId("orderAuthNotice");
    const form = byId("orderForm");
    const user = currentUser();

    if (!user) {
        notice.textContent = "Войдите или зарегистрируйтесь перед оформлением заказа.";
        notice.className = "notice";
        form.classList.add("disabled-form");
        return;
    }

    notice.textContent = `Заказ оформляется от имени ${user.fullName} (${user.role}).`;
    notice.className = user.role === "ADMIN" ? "notice admin" : "notice success";
    form.classList.remove("disabled-form");
}

function renderShops() {
    byId("shopsList").innerHTML = state.shops.map((shop) => {
        const country = shop.country ? `${shop.country.name} (${shop.country.code})` : "Страна не указана";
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
        byId("ordersList").innerHTML = `<div class="order-item">Заказов пока нет.</div>`;
        return;
    }

    byId("ordersList").innerHTML = state.orders.map((order) => {
        const items = order.items.map((item) => `${item.boot.name} x ${item.quantity}`).join(", ");
        return `
            <div class="order-item">
                <strong>Заказ #${order.id} | ${escapeHtml(order.status)} | ${money.format(order.totalPrice)}</strong>
                <span class="meta">${escapeHtml(order.user.fullName)} | ${escapeHtml(order.deliveryAddress)}</span><br>
                <span class="meta">${escapeHtml(items)}</span>
            </div>
        `;
    }).join("");
}

function renderAdminForms() {
    byId("loginUserSelect").innerHTML = state.users.map((user) => `
        <option value="${user.id}">${escapeHtml(user.fullName)} | ${escapeHtml(user.role)} | ${escapeHtml(user.email)}</option>
    `).join("");

    const adminSection = byId("admin");
    const adminLocked = byId("adminLocked");

    if (!isAdmin()) {
        adminSection.classList.add("hidden");
        adminLocked.classList.remove("hidden");
        return;
    }

    adminLocked.classList.add("hidden");
    adminSection.classList.remove("hidden");
    byId("adminPrivileges").innerHTML = `
        <span class="privilege">Вход: ${escapeHtml(currentUser().fullName)}</span>
        <span class="privilege">Может менять каталог</span>
        <span class="privilege">Может менять адреса магазинов</span>
        <span class="privilege">Может менять страны</span>
    `;

    byId("countryEditSelect").innerHTML = `<option value="">Создать новую страну</option>` + state.countries.map((country) => `
        <option value="${country.id}">#${country.id} ${escapeHtml(country.name)}</option>
    `).join("");

    byId("shopEditSelect").innerHTML = `<option value="">Создать новый магазин</option>` + state.shops.map((shop) => `
        <option value="${shop.id}">#${shop.id} ${escapeHtml(shop.name)}</option>
    `).join("");

    byId("bootEditSelect").innerHTML = `<option value="">Создать новые кроссовки</option>` + state.boots.map((boot) => `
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
    if (!currentUser()) {
        showMessage("accountMessage", "Зарегистрируйтесь или войдите перед заказом.", "error");
        openAccountModal("register");
        return;
    }
    byId("bootSelect").value = String(id);
    byId("order").scrollIntoView({ behavior: "smooth", block: "start" });
}

function showMessage(elementId, text, type) {
    const message = byId(elementId);
    message.className = `message ${type || ""}`.trim();
    message.textContent = text;
}

function openAccountModal(tab = "login") {
    byId("accountModal").classList.remove("hidden");
    byId("accountModal").setAttribute("aria-hidden", "false");
    setAccountTab(tab);
}

function closeAccountModal() {
    byId("accountModal").classList.add("hidden");
    byId("accountModal").setAttribute("aria-hidden", "true");
    showMessage("accountMessage", "");
}

function setAccountTab(tab) {
    const isRegister = tab === "register";
    byId("loginForm").classList.toggle("hidden", isRegister);
    byId("registerForm").classList.toggle("hidden", !isRegister);
    byId("loginTab").classList.toggle("active", !isRegister);
    byId("registerTab").classList.toggle("active", isRegister);
}

function signIn(userId) {
    state.currentUserId = String(userId);
    localStorage.setItem("yourkicks.currentUserId", state.currentUserId);
    render();
}

function logout() {
    state.currentUserId = null;
    localStorage.removeItem("yourkicks.currentUserId");
    render();
}

async function submitLogin(event) {
    event.preventDefault();
    signIn(byId("loginUserSelect").value);
    closeAccountModal();
}

async function submitOrder(event) {
    event.preventDefault();

    const user = currentUser();
    if (!user) {
        showMessage("orderMessage", "Чтобы оформить заказ, нужно зарегистрироваться или войти.", "error");
        openAccountModal("register");
        return;
    }

    showMessage("orderMessage", "Создаём заказ...");
    const payload = {
        userId: Number(user.id),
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
        showMessage("orderMessage", `Заказ #${order.id} успешно создан для ${user.fullName}.`, "success");
        await loadData();
    } catch (error) {
        showMessage("orderMessage", error.message, "error");
    }
}

async function submitRegistration(event) {
    event.preventDefault();
    showMessage("accountMessage", "Регистрируем пользователя...");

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
        await loadData();
        signIn(user.id);
        closeAccountModal();
        showMessage("orderMessage", `Вы зарегистрированы и вошли как ${user.fullName}. Теперь можно оформить заказ.`, "success");
    } catch (error) {
        showMessage("accountMessage", error.message, "error");
    }
}

function ensureAdmin() {
    if (!isAdmin()) {
        throw new Error("Войдите как YOURKICKS Admin, чтобы использовать админ-права.");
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
        showMessage("countryMessage", id ? "Страна обновлена." : "Страна создана.", "success");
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
        showMessage("shopMessage", id ? "Магазин обновлён." : "Магазин создан.", "success");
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
        showMessage("bootMessage", id ? "Кроссовки обновлены." : "Кроссовки созданы.", "success");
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
byId("loginForm").addEventListener("submit", submitLogin);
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
byId("accountButton").addEventListener("click", () => openAccountModal("login"));
byId("heroAccountButton").addEventListener("click", () => openAccountModal("register"));
byId("logoutButton").addEventListener("click", logout);
byId("closeAccountModal").addEventListener("click", closeAccountModal);
byId("loginTab").addEventListener("click", () => setAccountTab("login"));
byId("registerTab").addEventListener("click", () => setAccountTab("register"));
byId("accountModal").addEventListener("click", (event) => {
    if (event.target.id === "accountModal") {
        closeAccountModal();
    }
});

loadData().catch((error) => {
    document.body.innerHTML = `<main class="section"><div class="panel"><h1>Не удалось загрузить фронтенд</h1><p>${escapeHtml(error.message)}</p></div></main>`;
});
