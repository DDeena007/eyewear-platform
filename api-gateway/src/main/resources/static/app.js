const api = {
    products: () => request("/api/catalog/products"),
    stock: () => request("/api/inventory"),
    orders: () => request("/api/orders"),
    placeOrder: body => request("/api/orders", { method: "POST", body }),
    restock: (sku, quantity) => request(`/api/inventory/${sku}/restock`, { method: "POST", body: { quantity } })
};

async function request(url, { method = "GET", body } = {}) {
    const response = await fetch(url, {
        method,
        headers: { "Content-Type": "application/json" },
        body: body ? JSON.stringify(body) : undefined
    });
    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
        throw new Error(data.detail || `Request failed (${response.status})`);
    }
    return data;
}

const rupees = value => `\u20B9${Number(value).toLocaleString("en-IN")}`;

function setMessage(text, type) {
    const message = document.getElementById("message");
    message.textContent = text;
    message.className = type;
}

async function renderCatalog() {
    const [products, stock] = await Promise.all([api.products(), api.stock()]);
    const stockBySku = Object.fromEntries(stock.map(item => [item.sku, item]));
    document.getElementById("catalog").innerHTML = products.map(p => {
        const item = stockBySku[p.sku] || { available: 0, reserved: 0 };
        return `<tr><td>${p.sku}</td><td>${p.name}</td><td>${p.brand}</td><td>${p.category}</td>
            <td>${rupees(p.price)}</td><td>${item.available}</td><td>${item.reserved}</td>
            <td><button class="small" data-sku="${p.sku}">Restock +5</button></td></tr>`;
    }).join("");
    const select = document.getElementById("sku");
    const selected = select.value;
    select.innerHTML = products.map(p => `<option value="${p.sku}">${p.name} (${p.sku})</option>`).join("");
    if (selected) {
        select.value = selected;
    }
}

async function renderOrders() {
    const orders = await api.orders();
    document.getElementById("orders").innerHTML = orders.map(o =>
        `<tr><td>${o.id.slice(0, 8)}</td><td>${o.customerName}</td><td>${o.productName}</td><td>${o.quantity}</td>
         <td>${rupees(o.totalAmount)}</td><td><span class="badge ${o.status}">${o.status}</span></td>
         <td>${o.statusReason}</td></tr>`).join("");
}

async function refresh() {
    try {
        await Promise.all([renderCatalog(), renderOrders()]);
    } catch (error) {
        setMessage(`Services not ready: ${error.message}`, "error");
    }
}

document.getElementById("order-form").addEventListener("submit", async event => {
    event.preventDefault();
    try {
        const order = await api.placeOrder({
            customerName: document.getElementById("customer").value.trim(),
            sku: document.getElementById("sku").value,
            quantity: Number(document.getElementById("quantity").value)
        });
        setMessage(`Order ${order.id.slice(0, 8)} accepted (PENDING). Status updates after inventory reservation.`, "ok");
        await refresh();
    } catch (error) {
        setMessage(error.message, "error");
    }
});

document.getElementById("catalog").addEventListener("click", async event => {
    const sku = event.target.dataset.sku;
    if (!sku) {
        return;
    }
    try {
        await api.restock(sku, 5);
        setMessage(`Restocked ${sku} by 5`, "ok");
        await refresh();
    } catch (error) {
        setMessage(error.message, "error");
    }
});

refresh();
setInterval(refresh, 2000);
