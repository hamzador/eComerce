const KEY = "ecom_web_v1";
const VAT = 20;
const SHIP = 30;
const FREE_FROM = 500;
const PRODUCTS = [
  ["p1", "Tee-shirt coton classique", "Tee-shirt du quotidien, coton doux", 149, "tshirts", "👕", 30],
  ["p2", "Maillot d'entraînement", "Maillot respirant pour le sport", 199, "sports", "🏅", 20],
  ["p3", "Robe d'été", "Robe légère à motif floral", 299, "femaleDresses", "👗", 15],
  ["p4", "Pull en maille", "Pull chaud en maille", 249, "sweather", "🧥", 12],
  ["p5", "Lunettes urbaines", "Lunettes avec protection UV", 129, "glasses", "😎", 10],
  ["p6", "Sac cabas en cuir", "Sac cabas pour tous les jours", 349, "purses_bags", "👜", 8],
  ["p7", "Casquette", "Casquette coton réglable", 89, "hats", "🧢", 6],
  ["p8", "Baskets ville", "Baskets confortables pour marcher", 399, "shoess", "👟", 10],
  ["p9", "Casque sans fil", "Casque Bluetooth circum-aural", 459, "headphoness", "🎧", 7],
  ["p10", "Ordinateur 14 pouces", "Portable du quotidien", 4999, "laptops", "💻", 4],
  ["p11", "Montre analogique", "Montre classique", 279, "watches", "⌚", 9],
  ["p12", "Smartphone X", "Téléphone 6,5 pouces dual SIM", 3299, "mobiles", "📱", 5]
];
const CATS = [
  ["tshirts", "Tee-shirts"], ["sports", "Sport"], ["femaleDresses", "Robes"],
  ["sweather", "Pulls"], ["glasses", "Lunettes"], ["purses_bags", "Sacs"],
  ["hats", "Chapeaux"], ["shoess", "Chaussures"], ["headphoness", "Casques"],
  ["laptops", "Ordinateurs"], ["watches", "Montres"], ["mobiles", "Téléphones"]
];

function seed() {
  return {
    users: {
      "0612345678": { username: "Hamza", phone: "0612345678", password: "user123", address: "12 Rue Atlas, Casablanca", admin: false }
    },
    admins: { "0000": { username: "Admin", phone: "0000", password: "admin", admin: true } },
    products: PRODUCTS.map(([pid, pname, description, price, category, emoji, stock]) =>
      ({ pid, pname, description, price, category, emoji, stock })),
    carts: {},
    orders: [],
    session: null
  };
}

function load() {
  try {
    const raw = localStorage.getItem(KEY);
    if (!raw) return seed();
    const db = JSON.parse(raw);
    if (!db.products || !db.products.length) db.products = seed().products;
    db.carts = db.carts || {};
    db.orders = db.orders || [];
    db.users = db.users || seed().users;
    db.admins = db.admins || seed().admins;
    return db;
  } catch (e) {
    return seed();
  }
}
function save() { localStorage.setItem(KEY, JSON.stringify(db)); }
let db = load();

function esc(value) {
  return String(value == null ? "" : value)
    .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;").replace(/'/g, "&#39;");
}
function toast(msg) {
  const el = document.getElementById("toast");
  el.textContent = msg;
  el.classList.remove("hidden");
  setTimeout(() => el.classList.add("hidden"), 2200);
}
function quote(subtotal, code) {
  const c = (code || "").trim().toUpperCase();
  let discount = 0, free = false, message = "", valid = true;
  if (c === "WELCOME10") { discount = Math.floor(subtotal / 10); message = "Code WELCOME10 : −10 %"; }
  else if (c === "ATLAS50") { discount = Math.min(50, subtotal); message = "Code ATLAS50 : −50 DH"; }
  else if (c === "LIVRAISON") { free = true; message = "Livraison offerte"; }
  else if (c) { valid = false; message = "Code promo inconnu"; }
  const after = Math.max(0, subtotal - discount);
  const shipping = free || after >= FREE_FROM ? 0 : SHIP;
  const vat = Math.floor(after * VAT / 100);
  return { subtotal, discount, shipping, vat, total: after + shipping + vat, message, valid, code: c };
}
function cartOf(phone) { return db.carts[phone] || []; }
function setCart(phone, items) { db.carts[phone] = items; save(); }
function subtotal(phone) {
  return cartOf(phone).reduce((s, i) => s + i.price * i.quantity, 0);
}
function product(pid) { return db.products.find((p) => p.pid === pid); }
function user() { return db.session; }
function isAdmin() { return !!(user() && user().admin); }

function go(name, arg) {
  location.hash = arg ? name + "/" + encodeURIComponent(arg) : name;
}
function parseHash() {
  const raw = (location.hash || "#welcome").slice(1);
  const [name, ...rest] = raw.split("/");
  return { name: name || "welcome", arg: rest.length ? decodeURIComponent(rest.join("/")) : "" };
}

function render() {
  const { name, arg } = parseHash();
  const header = document.getElementById("app-header");
  const welcome = document.getElementById("welcome");
  const view = document.getElementById("view");
  const authed = !!user();
  header.classList.toggle("hidden", !authed);
  welcome.classList.toggle("hidden", authed || name !== "welcome");
  if (authed) {
    document.getElementById("nav").innerHTML = isAdmin()
      ? `<button class="ghost" data-go="admin-orders">Commandes</button>
         <button class="ghost" data-go="admin-products">Catalogue</button>
         <button class="ghost" data-go="logout">Déconnexion</button>`
      : `<button class="ghost" data-go="home">Boutique</button>
         <button class="ghost" data-go="search">Recherche</button>
         <button class="ghost" data-go="categories">Catégories</button>
         <button class="ghost" data-go="cart">Panier</button>
         <button class="ghost" data-go="orders">Commandes</button>
         <button class="ghost" data-go="settings">Profil</button>
         <button class="ghost" data-go="logout">Déconnexion</button>`;
  }
  if (!authed && ["home", "cart", "orders", "settings", "product", "checkout", "confirm", "admin-orders", "admin-products", "admin-edit"].includes(name)) {
    go("login");
    return;
  }
  const pages = {
    welcome: () => { view.innerHTML = ""; },
    login: () => view.innerHTML = authForm(false),
    register: () => view.innerHTML = authForm(true),
    reset: () => {
      view.innerHTML = `<div class="auth card"><h2>Mot de passe oublié</h2>
        <input id="phone" placeholder="Numéro de téléphone" />
        <input id="password" type="password" placeholder="Nouveau mot de passe" />
        <button type="button" id="resetbtn">Réinitialiser</button></div>`;
      document.getElementById("resetbtn").addEventListener("click", () => {
        const phone = document.getElementById("phone").value.trim();
        const password = document.getElementById("password").value;
        const u = db.users[phone] || db.admins[phone];
        if (!u) { toast("Aucun compte avec ce numéro"); return; }
        u.password = password;
        save();
        toast("Mot de passe mis à jour");
        go("login");
      });
    },
    home: () => renderCatalog(db.products),
    search: () => renderCatalog(filterProducts("", document.getElementById("q") ? document.getElementById("q").value : arg), true),
    categories: () => renderCategories(),
    category: () => renderCatalog(filterProducts(arg, ""), false, CATS.find((c) => c[0] === arg)?.[1] || arg),
    product: () => renderProduct(arg),
    cart: () => renderCart(),
    checkout: () => renderCheckout(),
    confirm: () => renderConfirm(arg),
    orders: () => renderOrders(false),
    settings: () => renderSettings(),
    "admin-orders": () => renderOrders(true),
    "admin-products": () => renderAdminProducts(),
    "admin-edit": () => renderAdminEdit(arg),
    logout: () => { db.session = null; save(); go("welcome"); }
  };
  (pages[name] || pages.welcome)();
}

function authForm(register) {
  return `<div class="auth card">
    <h2>${register ? "Créer un compte" : "Connexion"}</h2>
    <p class="muted">Démo client 0612345678 / user123 — Admin 0000 / admin</p>
    ${register ? `<input id="name" placeholder="Nom" />` : ""}
    <input id="phone" placeholder="Numéro de téléphone" value="${register ? "" : "0612345678"}" />
    <input id="password" type="password" placeholder="Mot de passe" value="${register ? "" : "user123"}" />
    ${register ? "" : `<label><input id="admin" type="checkbox" /> Je suis admin</label>`}
    ${register ? "" : `<p><a href="#reset">Mot de passe oublié ?</a></p>`}
    <button type="button" id="submit">${register ? "Créer le compte" : "Connexion"}</button>
  </div>`;
}

function filterProducts(category, query) {
  const q = (query || "").toLowerCase();
  return db.products.filter((p) => {
    if (category && p.category !== category) return false;
    if (q && !(`${p.pname} ${p.description}`).toLowerCase().includes(q)) return false;
    return true;
  });
}

function renderCatalog(list, withSearch, title) {
  const view = document.getElementById("view");
  view.innerHTML = `
    <h2>${esc(title || "Boutique")}</h2>
    ${withSearch || parseHash().name === "search" ? `<input id="q" placeholder="Rechercher un produit" />` : ""}
    <div class="grid">${list.map(card).join("") || `<p>Aucun produit pour le moment.</p>`}</div>`;
  const q = document.getElementById("q");
  if (q) q.addEventListener("input", () => {
    document.querySelector(".grid").innerHTML = filterProducts("", q.value).map(card).join("") || "<p>Aucun produit pour le moment.</p>";
  });
}
function card(p) {
  return `<article class="product">
    <div class="thumb">${p.emoji || "🛍️"}</div>
    <div class="body">
      <strong>${esc(p.pname)}</strong>
      <span class="muted">${esc(p.description)}</span>
      <span class="price">${p.price} DH</span>
      <span class="stock ${p.stock > 0 ? "ok" : "out"}">${p.stock > 0 ? "Stock : " + p.stock : "Rupture de stock"}</span>
      <button type="button" data-go="product/${p.pid}">Voir</button>
    </div>
  </article>`;
}
function renderCategories() {
  document.getElementById("view").innerHTML = `<h2>Catégories</h2><div class="grid">${
    CATS.map(([id, label]) => `<button type="button" data-go="category/${id}">${esc(label)}</button>`).join("")
  }</div>`;
}
function renderProduct(pid) {
  const p = product(pid);
  const view = document.getElementById("view");
  if (!p) { view.innerHTML = "<p>Produit introuvable</p>"; return; }
  view.innerHTML = `<div class="card">
    <div class="thumb" style="height:180px;border-radius:16px">${p.emoji}</div>
    <h2>${esc(p.pname)}</h2>
    <p>${esc(p.description)}</p>
    <p class="price">${p.price} DH</p>
    <p class="stock ${p.stock > 0 ? "ok" : "out"}">${p.stock > 0 ? "Stock : " + p.stock : "Rupture de stock"}</p>
    <label>Quantité <input id="qty" type="number" min="1" max="${p.stock}" value="1" /></label>
    <button type="button" id="add" ${p.stock ? "" : "disabled"}>${p.stock ? "Ajouter au panier" : "Rupture de stock"}</button>
  </div>`;
  document.getElementById("add")?.addEventListener("click", () => {
    const qty = Math.max(1, parseInt(document.getElementById("qty").value, 10) || 1);
    const items = cartOf(user().phone);
    const existing = items.find((i) => i.pid === p.pid);
    const next = (existing ? existing.quantity : 0) + qty;
    if (next > p.stock) { toast("Stock insuffisant (" + p.stock + ")"); return; }
    if (existing) existing.quantity = next;
    else items.push({ pid: p.pid, pname: p.pname, price: p.price, quantity: qty });
    setCart(user().phone, items);
    toast("Ajouté au panier");
    go("cart");
  });
}
function renderCart() {
  const items = cartOf(user().phone);
  const promo = window._promo || "";
  const q = quote(subtotal(user().phone), promo);
  document.getElementById("view").innerHTML = `<h2>Panier</h2>${
    items.length ? `<table>${items.map((i) => `<tr>
      <td>${esc(i.pname)}</td><td>Qté ${i.quantity}</td><td>${i.price * i.quantity} DH</td>
      <td><button class="ghost" data-act="rm" data-pid="${esc(i.pid)}">Retirer</button></td>
    </tr>`).join("")}</table>
    <div class="card">
      <input id="promo" placeholder="Code promo WELCOME10 · ATLAS50 · LIVRAISON" value="${esc(promo)}" />
      <button type="button" id="apply">Appliquer</button>
      <p>${esc(q.message || "WELCOME10 · ATLAS50 · LIVRAISON")}</p>
      <p>Sous-total : ${q.subtotal} DH</p>
      <p>Remise : −${q.discount} DH</p>
      <p>Livraison : ${q.shipping ? q.shipping + " DH" : "Offerte"}</p>
      <p>TVA 20 % : ${q.vat} DH</p>
      <p><strong>Total : ${q.total} DH</strong></p>
      <button type="button" id="next" ${q.valid ? "" : "disabled"}>Commander</button>
    </div>` : "<p>Votre panier est vide.</p>"
  }`;
  document.getElementById("apply")?.addEventListener("click", () => {
    window._promo = document.getElementById("promo").value;
    renderCart();
  });
  document.getElementById("next")?.addEventListener("click", () => go("checkout"));
  document.querySelectorAll("[data-act=rm]").forEach((btn) => btn.addEventListener("click", () => {
    setCart(user().phone, cartOf(user().phone).filter((i) => i.pid !== btn.dataset.pid));
    renderCart();
  }));
}
function renderCheckout() {
  const q = quote(subtotal(user().phone), window._promo || "");
  const u = user();
  document.getElementById("view").innerHTML = `<div class="card">
    <h2>Confirmer la commande</h2>
    <p><strong>Paiement à la livraison.</strong> Vous payez au livreur, aucun paiement en ligne.</p>
    <p>Sous-total ${q.subtotal} DH · Remise −${q.discount} DH · Livraison ${q.shipping || "offerte"} · TVA ${q.vat} DH</p>
    <p><strong>Total ${q.total} DH</strong></p>
    <input id="name" value="${esc(u.username)}" placeholder="Nom" />
    <input id="phone" value="${esc(u.phone)}" disabled />
    <input id="address" value="${esc((u.address || "").split(",")[0] || "")}" placeholder="Adresse" />
    <input id="city" value="${esc((u.address || "").split(",")[1] || "Casablanca").trim()}" placeholder="Ville" />
    <button type="button" id="place">Confirmer la commande • ${q.total} DH</button>
  </div>`;
  document.getElementById("place").addEventListener("click", () => {
    const name = document.getElementById("name").value.trim();
    const address = document.getElementById("address").value.trim();
    const city = document.getElementById("city").value.trim();
    const items = cartOf(u.phone);
    if (!items.length) { toast("Votre panier est vide"); return; }
    if (!name || !address || !city) { toast("Merci de renseigner le nom, l'adresse et la ville"); return; }
    for (const item of items) {
      const p = product(item.pid);
      if (!p || p.stock < item.quantity) { toast("Stock insuffisant pour " + item.pname); return; }
    }
    const qq = quote(subtotal(u.phone), window._promo || "");
    if (!qq.valid) { toast(qq.message); return; }
    items.forEach((item) => { product(item.pid).stock -= item.quantity; });
    const oid = "O" + Date.now();
    const now = new Date();
    const date = now.toLocaleDateString("fr-FR");
    db.orders.push({
      oid, name, phone: u.phone, address, city, date,
      time: now.toLocaleTimeString("fr-FR"),
      totalAmount: String(qq.total), subtotal: qq.subtotal, discount: qq.discount,
      shipping: qq.shipping, vat: qq.vat, promoCode: qq.code,
      paymentMethod: "cod", state: "pending", products: items
    });
    u.username = name;
    u.address = address + ", " + city;
    if (db.users[u.phone]) {
      db.users[u.phone].username = name;
      db.users[u.phone].address = u.address;
    }
    setCart(u.phone, []);
    save();
    go("confirm", oid);
  });
}
function label(state) {
  return state === "shipped" ? "Expédiée" : state === "delivered" ? "Livrée" : "En attente";
}
function renderConfirm(oid) {
  const o = db.orders.find((x) => x.oid === oid);
  document.getElementById("view").innerHTML = `<div class="card confirm">
    <h2>Commande confirmée</h2>
    <p>Commande ${esc(oid)}</p>
    <p>Paiement à la livraison</p>
    ${o ? `<p>${esc(o.name)}<br>${esc(o.address)}, ${esc(o.city)}<br>Total : ${esc(o.totalAmount)} DH<br>${label(o.state)}</p>` : ""}
    <button type="button" data-go="orders">Voir mes commandes</button>
    <button type="button" class="ghost" data-go="home">Retour à la boutique</button>
  </div>`;
}
function renderOrders(admin) {
  const list = admin ? db.orders : db.orders.filter((o) => o.phone === user().phone);
  const today = new Date().toLocaleDateString("fr-FR");
  const revenue = db.orders.filter((o) => o.date === today).reduce((s, o) => s + Number(o.totalAmount || 0), 0);
  document.getElementById("view").innerHTML = `
    ${admin ? `<div class="banner">CA du jour : ${revenue} DH</div>
      <select id="filter"><option value="">Toutes</option><option value="pending">En attente</option>
      <option value="shipped">Expédiées</option><option value="delivered">Livrées</option></select>` : "<h2>Mes commandes</h2>"}
    <div id="olist">${orderCards(list, admin)}</div>`;
  document.getElementById("filter")?.addEventListener("change", (e) => {
    const f = e.target.value;
    document.getElementById("olist").innerHTML = orderCards(f ? db.orders.filter((o) => o.state === f) : db.orders, true);
    bindOrderBtns(true);
  });
  bindOrderBtns(admin);
}
function orderCards(list, admin) {
  if (!list.length) return "<p>Aucune commande.</p>";
  return list.map((o) => `<div class="card" style="margin-bottom:12px">
    <strong>${esc(o.name)}</strong> · ${esc(o.phone)}<br>
    ${esc(o.address)}, ${esc(o.city)}<br>
    Total : ${esc(o.totalAmount)} DH · ${label(o.state)} · Paiement à la livraison
    <div class="row" style="margin-top:8px">
      ${admin && o.state === "pending" ? `<button data-ship="${esc(o.oid)}">Expédier</button>` : ""}
      ${admin && o.state === "shipped" ? `<button class="ok" data-deliv="${esc(o.oid)}">Marquer livrée</button>` : ""}
    </div>
    <ul>${(o.products || []).map((p) => `<li>${esc(p.pname)} × ${p.quantity}</li>`).join("")}</ul>
  </div>`).join("");
}
function bindOrderBtns(admin) {
  if (!admin) return;
  document.querySelectorAll("[data-ship]").forEach((b) => b.addEventListener("click", () => {
    const o = db.orders.find((x) => x.oid === b.dataset.ship);
    if (o) o.state = "shipped";
    save(); renderOrders(true);
  }));
  document.querySelectorAll("[data-deliv]").forEach((b) => b.addEventListener("click", () => {
    const o = db.orders.find((x) => x.oid === b.dataset.deliv);
    if (o) o.state = "delivered";
    save(); renderOrders(true);
  }));
}
function renderSettings() {
  const u = user();
  document.getElementById("view").innerHTML = `<div class="card">
    <h2>Profil</h2>
    <input id="name" value="${esc(u.username)}" />
    <input id="phone" value="${esc(u.phone)}" disabled />
    <input id="address" value="${esc(u.address || "")}" />
    <button type="button" id="savep">Enregistrer</button>
  </div>`;
  document.getElementById("savep").addEventListener("click", () => {
    u.username = document.getElementById("name").value.trim();
    u.address = document.getElementById("address").value.trim();
    if (db.users[u.phone]) {
      db.users[u.phone].username = u.username;
      db.users[u.phone].address = u.address;
    }
    save(); toast("Profil enregistré");
  });
}
function renderAdminProducts() {
  document.getElementById("view").innerHTML = `<h2>Catalogue</h2>
    <button type="button" data-go="admin-edit/_new">Ajouter un produit</button>
    <div class="grid">${db.products.map((p) => `<article class="product"><div class="thumb">${p.emoji}</div>
      <div class="body"><strong>${esc(p.pname)}</strong><span class="price">${p.price} DH</span>
      <span>Stock : ${p.stock}</span>
      <button type="button" data-go="admin-edit/${p.pid}">Modifier</button>
      <button type="button" class="danger" data-del="${p.pid}">Supprimer</button></div></article>`).join("")}</div>`;
  document.querySelectorAll("[data-del]").forEach((b) => b.addEventListener("click", () => {
    db.products = db.products.filter((p) => p.pid !== b.dataset.del);
    save(); renderAdminProducts();
  }));
}
function renderAdminEdit(pid) {
  const p = pid === "_new" ? { pid: "p" + Date.now(), pname: "", description: "", price: 0, category: "tshirts", emoji: "🛍️", stock: 20 } : product(pid);
  if (!p) { go("admin-products"); return; }
  document.getElementById("view").innerHTML = `<div class="card"><h2>${pid === "_new" ? "Ajouter" : "Modifier"} le produit</h2>
    <input id="pname" value="${esc(p.pname)}" placeholder="Nom" />
    <input id="description" value="${esc(p.description)}" placeholder="Description" />
    <input id="price" type="number" value="${p.price}" />
    <input id="stock" type="number" value="${p.stock}" />
    <select id="category">${CATS.map(([id, label]) => `<option value="${id}" ${p.category === id ? "selected" : ""}>${esc(label)}</option>`).join("")}</select>
    <button type="button" id="savepr">Enregistrer</button></div>`;
  document.getElementById("savepr").addEventListener("click", () => {
    const next = {
      ...p,
      pname: document.getElementById("pname").value.trim(),
      description: document.getElementById("description").value.trim(),
      price: Number(document.getElementById("price").value),
      stock: Math.max(0, parseInt(document.getElementById("stock").value, 10) || 0),
      category: document.getElementById("category").value
    };
    if (!next.pname || !next.description || !next.price) { toast("Nom, description et prix obligatoires"); return; }
    const i = db.products.findIndex((x) => x.pid === p.pid);
    if (i >= 0) db.products[i] = next; else db.products.push(next);
    save(); toast("Produit enregistré"); go("admin-products");
  });
}

document.body.addEventListener("click", (e) => {
  const t = e.target.closest("[data-go]");
  if (t) {
    e.preventDefault();
    const parts = t.getAttribute("data-go").split("/");
    go(parts[0], parts.slice(1).join("/"));
  }
});
document.body.addEventListener("click", (e) => {
  if (e.target.id !== "submit") return;
  const register = parseHash().name === "register";
  const phone = document.getElementById("phone").value.trim();
  const password = document.getElementById("password").value;
  if (register) {
    const username = document.getElementById("name").value.trim();
    if (!username || !phone || !password) { toast("Merci de tout renseigner"); return; }
    if (db.users[phone] || db.admins[phone]) { toast("Ce numéro existe déjà"); return; }
    db.users[phone] = { username, phone, password, address: "", admin: false };
    db.session = db.users[phone];
    save(); toast("Compte créé, bienvenue"); go("home");
    return;
  }
  const admin = document.getElementById("admin")?.checked;
  const table = admin ? db.admins : db.users;
  const found = table[phone];
  if (!found || found.password !== password) { toast("Identifiants incorrects"); return; }
  db.session = { ...found, admin: !!admin };
  save();
  go(admin ? "admin-orders" : "home");
});

window.addEventListener("hashchange", render);
if (!location.hash) location.hash = "welcome";
render();
