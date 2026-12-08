// DemoShop client logic. State lives in localStorage so it survives page navigation.
const PRODUCTS = [
  { id: 1, name: "Trail Running Shoes", category: "Footwear", price: 89.99 },
  { id: 2, name: "Waterproof Jacket", category: "Apparel", price: 129.5 },
  { id: 3, name: "Insulated Water Bottle", category: "Accessories", price: 24.0 },
  { id: 4, name: "Hiking Backpack 30L", category: "Bags", price: 74.25 },
  { id: 5, name: "Merino Wool Socks", category: "Apparel", price: 15.99 },
  { id: 6, name: "Headlamp 400 Lumen", category: "Accessories", price: 32.0 },
  { id: 7, name: "Camp Stove", category: "Gear", price: 54.75 },
  { id: 8, name: "Running Cap", category: "Apparel", price: 19.5 }
];
const USERS = { demo_user: "Passw0rd!", locked_user: "Passw0rd!" };
const TAX_RATE = 0.08;

const $ = (sel) => document.querySelector(sel);
const money = (n) => "$" + n.toFixed(2);
const store = {
  get user() { return localStorage.getItem("ds_user"); },
  set user(v) { v ? localStorage.setItem("ds_user", v) : localStorage.removeItem("ds_user"); },
  get cart() { return JSON.parse(localStorage.getItem("ds_cart") || "{}"); },
  set cart(v) { localStorage.setItem("ds_cart", JSON.stringify(v)); },
  get customer() { return JSON.parse(localStorage.getItem("ds_customer") || "null"); },
  set customer(v) { localStorage.setItem("ds_customer", JSON.stringify(v)); }
};

function cartCount() { return Object.values(store.cart).reduce((a, b) => a + b, 0); }
function cartLines() {
  const cart = store.cart;
  return Object.keys(cart).map((id) => ({ product: PRODUCTS.find((p) => p.id === Number(id)), qty: cart[id] }));
}
function totals() {
  const subtotal = cartLines().reduce((s, l) => s + l.product.price * l.qty, 0);
  const tax = Math.round(subtotal * TAX_RATE * 100) / 100;
  return { subtotal, tax, total: Math.round((subtotal + tax) * 100) / 100 };
}

function requireLogin() {
  if (!store.user) { window.location.href = "index.html?error=login-required"; return false; }
  return true;
}

function renderHeader() {
  const h = $("header");
  if (!h) return;
  h.innerHTML = `<span class="brand">DemoShop</span>
    <nav>
      <a href="inventory.html" data-test="nav-products">Products</a>
      <a href="cart.html" class="cart-link" data-test="nav-cart">Cart<span class="badge" data-test="cart-badge"
        ${cartCount() ? "" : 'style="display:none"'}>${cartCount()}</span></a>
      <button data-test="logout" id="logout">Logout</button>
    </nav>`;
  $("#logout").addEventListener("click", () => {
    store.user = null; store.cart = {}; localStorage.removeItem("ds_customer");
    window.location.href = "index.html";
  });
}

// ---------- pages ----------
function loginPage() {
  const params = new URLSearchParams(window.location.search);
  if (params.get("error") === "login-required") showError("You must log in to view that page.");
  $("#login-form").addEventListener("submit", (e) => {
    e.preventDefault();
    const u = $("#username").value.trim();
    const p = $("#password").value;
    if (!u) return showError("Username is required.");
    if (!p) return showError("Password is required.");
    if (USERS[u] !== p) return showError("Username and password do not match any user.");
    if (u === "locked_user") return showError("This account has been locked. Please contact support.");
    store.user = u;
    window.location.href = "inventory.html";
  });
  function showError(msg) {
    const el = $("#login-error");
    el.textContent = msg;
    el.style.display = "block";
  }
}

function inventoryPage() {
  if (!requireLogin()) return;
  renderHeader();
  $("#welcome").textContent = "Welcome, " + store.user;
  const search = $("#search");
  const sort = $("#sort");
  const draw = () => {
    const q = search.value.trim().toLowerCase();
    let list = PRODUCTS.filter((p) => p.name.toLowerCase().includes(q) || p.category.toLowerCase().includes(q));
    const s = sort.value;
    if (s === "price-asc") list.sort((a, b) => a.price - b.price);
    if (s === "price-desc") list.sort((a, b) => b.price - a.price);
    if (s === "name-asc") list.sort((a, b) => a.name.localeCompare(b.name));
    if (s === "name-desc") list.sort((a, b) => b.name.localeCompare(a.name));
    const cart = store.cart;
    $("#product-grid").innerHTML = list.length
      ? list.map((p) => `<div class="card product" data-test="product-card" data-id="${p.id}">
          <h3 data-test="product-name">${p.name}</h3>
          <div class="cat">${p.category}</div>
          <div class="price" data-test="product-price">${money(p.price)}</div>
          ${cart[p.id]
            ? `<button class="danger" data-test="remove-${p.id}" data-action="remove" data-id="${p.id}">Remove</button>`
            : `<button class="primary" data-test="add-${p.id}" data-action="add" data-id="${p.id}">Add to cart</button>`}
        </div>`).join("")
      : `<div class="empty" data-test="no-results">No products match "${search.value}".</div>`;
    $("#result-count").textContent = list.length + " product" + (list.length === 1 ? "" : "s");
  };
  $("#product-grid").addEventListener("click", (e) => {
    const btn = e.target.closest("button[data-action]");
    if (!btn) return;
    const cart = store.cart;
    const id = btn.dataset.id;
    if (btn.dataset.action === "add") cart[id] = (cart[id] || 0) + 1; else delete cart[id];
    store.cart = cart;
    renderHeader();
    draw();
  });
  search.addEventListener("input", draw);
  sort.addEventListener("change", draw);
  draw();
}

function cartPage() {
  if (!requireLogin()) return;
  renderHeader();
  const draw = () => {
    const lines = cartLines();
    $("#cart-body").innerHTML = lines.length
      ? lines.map((l) => `<tr data-test="cart-item" data-id="${l.product.id}">
          <td data-test="cart-item-name">${l.product.name}</td>
          <td>${money(l.product.price)}</td>
          <td><input class="qty" type="number" min="1" max="10" value="${l.qty}" data-test="qty-${l.product.id}" data-id="${l.product.id}"></td>
          <td><button class="danger" data-test="cart-remove-${l.product.id}" data-id="${l.product.id}">Remove</button></td>
        </tr>`).join("")
      : `<tr><td colspan="4" class="empty" data-test="cart-empty">Your cart is empty.</td></tr>`;
    $("#cart-subtotal").textContent = money(totals().subtotal);
    $("#checkout").disabled = lines.length === 0;
    renderHeader();
  };
  $("#cart-body").addEventListener("click", (e) => {
    const btn = e.target.closest("button[data-id]");
    if (!btn) return;
    const cart = store.cart; delete cart[btn.dataset.id]; store.cart = cart; draw();
  });
  $("#cart-body").addEventListener("change", (e) => {
    if (!e.target.matches("input.qty")) return;
    const q = Math.max(1, Math.min(10, parseInt(e.target.value, 10) || 1));
    const cart = store.cart; cart[e.target.dataset.id] = q; store.cart = cart; draw();
  });
  $("#continue-shopping").addEventListener("click", () => (window.location.href = "inventory.html"));
  $("#checkout").addEventListener("click", () => (window.location.href = "checkout.html"));
  draw();
}

function checkoutPage() {
  if (!requireLogin()) return;
  renderHeader();
  if (cartCount() === 0) { window.location.href = "cart.html"; return; }
  $("#checkout-form").addEventListener("submit", (e) => {
    e.preventDefault();
    const first = $("#first-name").value.trim();
    const last = $("#last-name").value.trim();
    const zip = $("#postal-code").value.trim();
    const err = $("#checkout-error");
    let msg = "";
    if (!first) msg = "First name is required.";
    else if (!last) msg = "Last name is required.";
    else if (!zip) msg = "Postal code is required.";
    else if (!/^[A-Za-z0-9 -]{3,10}$/.test(zip)) msg = "Postal code is invalid.";
    if (msg) { err.textContent = msg; err.style.display = "block"; return; }
    store.customer = { first, last, zip };
    window.location.href = "overview.html";
  });
  $("#cancel").addEventListener("click", () => (window.location.href = "cart.html"));
}

function overviewPage() {
  if (!requireLogin()) return;
  renderHeader();
  if (cartCount() === 0 || !store.customer) { window.location.href = "cart.html"; return; }
  const c = store.customer;
  $("#ship-to").textContent = `${c.first} ${c.last}, ${c.zip}`;
  $("#summary-body").innerHTML = cartLines().map((l) => `<tr data-test="summary-item">
      <td>${l.product.name}</td><td>${l.qty}</td><td>${money(l.product.price * l.qty)}</td></tr>`).join("");
  const t = totals();
  $("#subtotal").textContent = money(t.subtotal);
  $("#tax").textContent = money(t.tax);
  $("#total").textContent = money(t.total);
  $("#finish").addEventListener("click", () => {
    const orderId = "DS-" + Date.now().toString(36).toUpperCase();
    localStorage.setItem("ds_last_order", orderId);
    store.cart = {};
    window.location.href = "complete.html";
  });
  $("#cancel").addEventListener("click", () => (window.location.href = "inventory.html"));
}

function completePage() {
  if (!requireLogin()) return;
  renderHeader();
  $("#order-id").textContent = localStorage.getItem("ds_last_order") || "-";
  $("#back-home").addEventListener("click", () => (window.location.href = "inventory.html"));
}

const PAGES = { login: loginPage, inventory: inventoryPage, cart: cartPage, checkout: checkoutPage, overview: overviewPage, complete: completePage };
document.addEventListener("DOMContentLoaded", () => {
  const fn = PAGES[document.body.dataset.page];
  if (fn) fn();
});
