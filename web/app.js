const KEY = "ecom_web_v2";
const VAT = 20;
const SHIP = 30;
const FREE_FROM = 500;
const LOW = 5;
const PHOTOS = {
  p1: "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=900&q=80",
  p2: "https://images.unsplash.com/photo-1517466787929-bc90951d0974?auto=format&fit=crop&w=900&q=80",
  p3: "https://images.unsplash.com/photo-1595777457583-95e059d581b8?auto=format&fit=crop&w=900&q=80",
  p4: "https://images.unsplash.com/photo-1434389677669-e08b4cac3105?auto=format&fit=crop&w=900&q=80",
  p5: "https://images.unsplash.com/photo-1572635196237-14b3f281503f?auto=format&fit=crop&w=900&q=80",
  p6: "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?auto=format&fit=crop&w=900&q=80",
  p7: "https://images.unsplash.com/photo-1529958030586-3aae4ca485ff?auto=format&fit=crop&w=900&q=80",
  p8: "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=80",
  p9: "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=900&q=80",
  p10: "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=900&q=80",
  p11: "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=900&q=80",
  p12: "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=900&q=80"
};
const PRODUCTS = [
  ["p1", "Tee-shirt coton classique", "Tee-shirt du quotidien, coton doux", 149, "tshirts", 30, "01/01/2026"],
  ["p2", "Maillot d'entraînement", "Maillot respirant pour le sport", 199, "sports", 20, "05/01/2026"],
  ["p3", "Robe d'été", "Robe légère à motif floral", 299, "femaleDresses", 15, "10/01/2026"],
  ["p4", "Pull en maille", "Pull chaud en maille", 249, "sweather", 12, "15/01/2026"],
  ["p5", "Lunettes urbaines", "Lunettes avec protection UV", 129, "glasses", 10, "20/01/2026"],
  ["p6", "Sac cabas en cuir", "Sac cabas pour tous les jours", 349, "purses_bags", 8, "25/01/2026"],
  ["p7", "Casquette", "Casquette coton réglable", 89, "hats", 6, "01/02/2026"],
  ["p8", "Baskets ville", "Baskets confortables pour marcher", 399, "shoess", 10, "08/02/2026"],
  ["p9", "Casque sans fil", "Casque Bluetooth circum-aural", 459, "headphoness", 7, "14/02/2026"],
  ["p10", "Ordinateur 14 pouces", "Portable du quotidien", 4999, "laptops", 4, "20/02/2026"],
  ["p11", "Montre analogique", "Montre classique", 279, "watches", 9, "01/03/2026"],
  ["p12", "Smartphone X", "Téléphone 6,5 pouces dual SIM", 3299, "mobiles", 5, "10/03/2026"]
];
const CATS = [
  ["tshirts", "Tee-shirts"], ["sports", "Sport"], ["femaleDresses", "Robes"],
  ["sweather", "Pulls"], ["glasses", "Lunettes"], ["purses_bags", "Sacs"],
  ["hats", "Chapeaux"], ["shoess", "Chaussures"], ["headphoness", "Casques"],
  ["laptops", "Ordinateurs"], ["watches", "Montres"], ["mobiles", "Téléphones"]
];

function sizesOf(cat) {
  if (cat === "shoess") return ["39", "40", "41", "42", "43"];
  if (["tshirts", "sports", "femaleDresses", "sweather", "hats"].includes(cat)) return ["S", "M", "L", "XL"];
  return ["Unique"];
}
function colorsOf(cat) {
  if (["laptops", "mobiles", "headphoness", "watches", "glasses"].includes(cat)) return ["Noir", "Argent"];
  if (cat === "purses_bags") return ["Camel", "Noir"];
  return ["Noir", "Blanc", "Bleu"];
}
function defaultPromos() {
  return [
    { code: "WELCOME10", type: "percent", value: 10, active: true, label: "−10 %" },
    { code: "ATLAS50", type: "amount", value: 50, active: true, label: "−50 DH" },
    { code: "LIVRAISON", type: "shipping", value: 0, active: true, label: "Livraison offerte" }
  ];
}
function seed() {
  return {
    users: {
      "0612345678": {
        username: "Hamza", phone: "0612345678", password: "user123",
        address: "12 Rue Atlas, Casablanca", admin: false, favorites: [],
        addresses: [{ id: "a-home", label: "Maison", line: "12 Rue Atlas", city: "Casablanca" }]
      }
    },
    admins: { "0000": { username: "Admin", phone: "0000", password: "admin", admin: true } },
    products: PRODUCTS.map(([pid, pname, description, price, category, stock, date]) => ({
      pid, pname, description, price, category, stock, date,
      photo: PHOTOS[pid], sizes: sizesOf(category), colors: colorsOf(category)
    })),
    carts: {},
    orders: [],
    reviews: [{ rid: "r-seed", pid: "p1", phone: "0612345678", username: "Hamza", rating: 5, comment: "Coton agréable, taille conforme.", date: "15/03/2026" }],
    promos: defaultPromos(),
    views: {},
    session: null
  };
}
function load() {
  try {
    const raw = localStorage.getItem(KEY);
    if (!raw) return seed();
    const db = JSON.parse(raw);
    const fresh = seed();
    db.products = (db.products && db.products.length) ? db.products.map((p) => ({
      ...p, photo: p.photo || PHOTOS[p.pid], sizes: p.sizes || sizesOf(p.category), colors: p.colors || colorsOf(p.category)
    })) : fresh.products;
    db.carts = db.carts || {};
    db.orders = db.orders || [];
    db.users = db.users || fresh.users;
    db.admins = db.admins || fresh.admins;
    db.reviews = db.reviews || fresh.reviews;
    db.promos = db.promos && db.promos.length ? db.promos : fresh.promos;
    db.views = db.views || {};
    Object.values(db.users).forEach((u) => {
      u.favorites = u.favorites || [];
      u.addresses = u.addresses || [];
    });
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
function photo(p) {
  const src = esc(p.photo || PHOTOS[p.pid] || "img/fallback.svg");
  return `<img class="photo" alt="${esc(p.pname)}" src="${src}" onerror="this.onerror=null;this.src='img/fallback.svg'" />`;
}
function parseDate(value) {
  const m = String(value || "").match(/^(\d{2})\/(\d{2})\/(\d{4})$/);
  return m ? new Date(+m[3], +m[2] - 1, +m[1]) : null;
}
function quote(subtotal, code) {
  const c = (code || "").trim().toUpperCase();
  let discount = 0, free = false, message = "", valid = true;
  if (c) {
    const promo = (db.promos || []).find((p) => p.active && p.code === c);
    if (!promo) { valid = false; message = "Code promo inconnu"; }
    else if (promo.type === "percent") { discount = Math.floor(subtotal * promo.value / 100); message = "Code " + c + " : −" + promo.value + " %"; }
    else if (promo.type === "amount") { discount = Math.min(promo.value, subtotal); message = "Code " + c + " : −" + promo.value + " DH"; }
    else { free = true; message = "Code " + c + " : frais de port offerts"; }
  }
  const after = Math.max(0, subtotal - discount);
  const shipping = free || after >= FREE_FROM ? 0 : SHIP;
  const vat = Math.floor(after * VAT / 100);
  return { subtotal, discount, shipping, vat, total: after + shipping + vat, message, valid, code: c };
}
function cartOf(phone) { return db.carts[phone] || []; }
function setCart(phone, items) { db.carts[phone] = items; save(); }
function lineKey(item) { return [item.pid, item.size || "", item.color || ""].join("|"); }
function subtotal(phone) { return cartOf(phone).reduce((s, i) => s + i.price * i.quantity, 0); }
function product(pid) { return db.products.find((p) => p.pid === pid); }
function user() { return db.session; }
function isAdmin() { return !!(user() && user().admin); }
function reviewsOf(pid) { return (db.reviews || []).filter((r) => r.pid === pid); }
function avgRating(pid) {
  const list = reviewsOf(pid);
  if (!list.length) return 0;
  return list.reduce((s, r) => s + r.rating, 0) / list.length;
}
function stars(n) { return "★★★★★☆☆☆☆☆".slice(5 - Math.round(n), 10 - Math.round(n)); }
function label(state) {
  return state === "shipped" ? "Expédiée" : state === "delivered" ? "Livrée" : state === "cancelled" ? "Annulée" : "En attente";
}
function go(name, arg) { location.hash = arg ? name + "/" + encodeURIComponent(arg) : name; }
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
         <button class="ghost" data-go="admin-promos">Promos</button>
         <button class="ghost" data-go="logout">Déconnexion</button>`
      : `<button class="ghost" data-go="home">Boutique</button>
         <button class="ghost" data-go="search">Recherche</button>
         <button class="ghost" data-go="categories">Catégories</button>
         <button class="ghost" data-go="favorites">Favoris</button>
         <button class="ghost" data-go="cart">Panier</button>
         <button class="ghost" data-go="orders">Commandes</button>
         <button class="ghost" data-go="settings">Profil</button>
         <button class="ghost" data-go="logout">Déconnexion</button>`;
  }
  const guarded = ["home", "cart", "orders", "settings", "product", "checkout", "confirm", "favorites", "receipt", "admin-orders", "admin-products", "admin-edit", "admin-promos"];
  if (!authed && guarded.includes(name)) { go("login"); return; }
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
        u.password = password; save(); toast("Mot de passe mis à jour"); go("login");
      });
    },
    home: () => renderCatalog(db.products, false, "Boutique", true),
    search: () => renderCatalog(db.products, true, "Recherche", true),
    categories: () => renderCategories(),
    category: () => renderCatalog(db.products.filter((p) => p.category === arg), false, CATS.find((c) => c[0] === arg)?.[1] || arg, true),
    product: () => renderProduct(arg),
    cart: () => renderCart(),
    checkout: () => renderCheckout(),
    confirm: () => renderConfirm(arg),
    receipt: () => renderReceipt(arg),
    orders: () => renderOrders(false),
    favorites: () => renderFavorites(),
    settings: () => renderSettings(),
    "admin-orders": () => renderOrders(true),
    "admin-products": () => renderAdminProducts(),
    "admin-edit": () => renderAdminEdit(arg),
    "admin-promos": () => renderAdminPromos(),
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

function filterList(list, q, category) {
  const query = (q || "").toLowerCase();
  const min = parseInt(document.getElementById("minp")?.value, 10);
  const max = parseInt(document.getElementById("maxp")?.value, 10);
  const sort = document.getElementById("sort")?.value || "name";
  const stockOnly = document.getElementById("stockonly")?.checked;
  let out = list.filter((p) => {
    if (category && p.category !== category) return false;
    if (query && !(`${p.pname} ${p.description}`).toLowerCase().includes(query)) return false;
    if (!Number.isNaN(min) && p.price < min) return false;
    if (!Number.isNaN(max) && p.price > max) return false;
    if (stockOnly && p.stock <= 0) return false;
    return true;
  });
  out = out.slice().sort((a, b) => {
    if (sort === "price_asc") return a.price - b.price;
    if (sort === "price_desc") return b.price - a.price;
    if (sort === "stock") return b.stock - a.stock;
    if (sort === "newest") return (parseDate(b.date) || 0) - (parseDate(a.date) || 0);
    return a.pname.localeCompare(b.pname, "fr");
  });
  return out;
}

function renderCatalog(list, withSearch, title, withFilters) {
  const view = document.getElementById("view");
  const hash = parseHash();
  view.innerHTML = `
    <h2>${esc(title || "Boutique")}</h2>
    ${withSearch || hash.name === "search" ? `<input id="q" placeholder="Rechercher un produit" />` : ""}
    ${withFilters ? `<div class="filters">
      <select id="sort">
        <option value="name">Nom</option>
        <option value="price_asc">Prix croissant</option>
        <option value="price_desc">Prix décroissant</option>
        <option value="newest">Nouveautés</option>
        <option value="stock">Stock</option>
      </select>
      <input id="minp" type="number" placeholder="Prix min" />
      <input id="maxp" type="number" placeholder="Prix max" />
      <label><input id="stockonly" type="checkbox" /> En stock</label>
    </div>` : ""}
    <div class="grid">${filterList(list).map(card).join("") || `<p>Aucun produit pour le moment.</p>`}</div>`;
  const redraw = () => {
    const q = document.getElementById("q")?.value || "";
    document.querySelector(".grid").innerHTML = filterList(list, q).map(card).join("") || "<p>Aucun produit pour le moment.</p>";
  };
  ["q", "sort", "minp", "maxp", "stockonly"].forEach((id) => {
    const el = document.getElementById(id);
    if (el) el.addEventListener(el.type === "checkbox" || el.tagName === "SELECT" ? "change" : "input", redraw);
  });
}
function card(p) {
  return `<article class="product">
    ${photo(p)}
    ${p.stock > 0 ? "" : `<span class="badge">Rupture</span>`}
    <div class="body">
      <strong>${esc(p.pname)}</strong>
      <span class="muted">${esc(p.description)}</span>
      <span class="price">${p.price} DH</span>
      <span class="stars">${reviewsOf(p.pid).length ? stars(avgRating(p.pid)) : ""}</span>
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
function selectedChip(group) {
  return document.querySelector(`[data-group="${group}"].on`)?.dataset.value || "";
}
function renderProduct(pid) {
  const p = product(pid);
  const view = document.getElementById("view");
  if (!p) { view.innerHTML = "<p>Produit introuvable</p>"; return; }
  const u = user();
  if (u && !u.admin) {
    db.views[u.phone] = [pid].concat((db.views[u.phone] || []).filter((id) => id !== pid)).slice(0, 12);
    save();
  }
  const fav = u && (u.favorites || []).includes(pid);
  let related = db.products.filter((x) => x.category === p.category && x.pid !== p.pid).slice(0, 4);
  if (!related.length) related = db.products.filter((x) => x.pid !== p.pid).slice(0, 4);
  const reviews = reviewsOf(pid);
  view.innerHTML = `<div class="card">
    ${photo(p)}
    <div class="row" style="margin-top:12px"><h2 style="flex:2">${esc(p.pname)}</h2>
      <button type="button" class="ghost" id="fav">${fav ? "Retirer des favoris" : "Ajouter aux favoris"}</button></div>
    <p class="stars">${reviews.length ? stars(avgRating(pid)) + " · " + reviews.length + " avis" : "Aucun avis pour le moment."}</p>
    <p>${esc(p.description)}</p>
    <p class="price">${p.price} DH</p>
    <p class="stock ${p.stock > 0 ? "ok" : "out"}">${p.stock > 0 ? "Stock : " + p.stock : "Rupture de stock"}</p>
    <p><strong>Taille</strong></p>
    <div class="chips">${(p.sizes || []).map((s, i) => `<button type="button" class="chip ${i === 0 ? "on" : ""}" data-group="size" data-value="${esc(s)}">${esc(s)}</button>`).join("")}</div>
    <p><strong>Couleur</strong></p>
    <div class="chips">${(p.colors || []).map((s, i) => `<button type="button" class="chip ${i === 0 ? "on" : ""}" data-group="color" data-value="${esc(s)}">${esc(s)}</button>`).join("")}</div>
    <label>Quantité <input id="qty" type="number" min="1" max="${p.stock}" value="1" /></label>
    <button type="button" id="add" ${p.stock ? "" : "disabled"}>${p.stock ? "Ajouter au panier" : "Rupture de stock"}</button>
  </div>
  ${related.length ? `<h3>Vous aimerez aussi</h3><div class="grid">${related.map(card).join("")}</div>` : ""}
  <div class="card" style="margin-top:16px">
    <h3>Avis clients</h3>
    ${reviews.map((r) => `<div class="review"><strong>${esc(r.username)}</strong> ${stars(r.rating)}<p>${esc(r.comment)}</p></div>`).join("") || "<p>Aucun avis pour le moment.</p>"}
    <h3>Votre avis</h3>
    <select id="rating">${[5, 4, 3, 2, 1].map((n) => `<option value="${n}">${n} / 5</option>`).join("")}</select>
    <textarea id="comment" placeholder="Commentaire"></textarea>
    <button type="button" id="rev">Publier l'avis</button>
  </div>`;
  document.querySelectorAll(".chip").forEach((chip) => chip.addEventListener("click", () => {
    document.querySelectorAll(`[data-group="${chip.dataset.group}"]`).forEach((c) => c.classList.remove("on"));
    chip.classList.add("on");
  }));
  document.getElementById("fav")?.addEventListener("click", () => {
    u.favorites = u.favorites || [];
    if (u.favorites.includes(pid)) u.favorites = u.favorites.filter((x) => x !== pid);
    else u.favorites.push(pid);
    if (db.users[u.phone]) db.users[u.phone].favorites = u.favorites;
    save(); renderProduct(pid);
  });
  document.getElementById("add")?.addEventListener("click", () => {
    const qty = Math.max(1, parseInt(document.getElementById("qty").value, 10) || 1);
    const size = selectedChip("size");
    const color = selectedChip("color");
    const items = cartOf(u.phone);
    const key = [p.pid, size, color].join("|");
    const existing = items.find((i) => lineKey(i) === key);
    const next = (existing ? existing.quantity : 0) + qty;
    const pidQty = items.filter((i) => i.pid === p.pid).reduce((s, i) => s + i.quantity, 0) - (existing ? existing.quantity : 0) + next;
    if (pidQty > p.stock) { toast("Stock insuffisant (" + p.stock + ")"); return; }
    if (existing) existing.quantity = next;
    else items.push({ pid: p.pid, pname: p.pname, price: p.price, quantity: qty, size, color });
    setCart(u.phone, items);
    toast("Ajouté au panier");
    go("cart");
  });
  document.getElementById("rev")?.addEventListener("click", () => {
    const rating = parseInt(document.getElementById("rating").value, 10);
    const comment = document.getElementById("comment").value.trim();
    const found = db.reviews.find((r) => r.phone === u.phone && r.pid === pid);
    const entry = found || { rid: "r" + Date.now(), pid, phone: u.phone };
    entry.username = u.username;
    entry.rating = rating;
    entry.comment = comment;
    entry.date = new Date().toLocaleDateString("fr-FR");
    if (!found) db.reviews.push(entry);
    save(); toast("Avis enregistré"); renderProduct(pid);
  });
}
function renderCart() {
  const items = cartOf(user().phone);
  const promo = window._promo || "";
  const q = quote(subtotal(user().phone), promo);
  document.getElementById("view").innerHTML = `<h2>Panier</h2>${
    items.length ? `<table>${items.map((i) => `<tr>
      <td>${esc(i.pname)}${i.size || i.color ? `<div class="muted">${esc((i.size || "") + " · " + (i.color || ""))}</div>` : ""}</td>
      <td>Qté ${i.quantity}</td><td>${i.price * i.quantity} DH</td>
      <td><button class="ghost" data-act="rm" data-key="${esc(lineKey(i))}">Retirer</button></td>
    </tr>`).join("")}</table>
    <div class="card">
      <input id="promo" placeholder="Code promo" value="${esc(promo)}" />
      <button type="button" id="apply">Appliquer</button>
      <p>${esc(q.message || db.promos.filter((p) => p.active).map((p) => p.code).join(" · "))}</p>
      <p>Sous-total : ${q.subtotal} DH</p>
      <p>Remise : −${q.discount} DH</p>
      <p>Livraison : ${q.shipping ? q.shipping + " DH" : "Offerte"}</p>
      <p>TVA 20 % : ${q.vat} DH</p>
      <p><strong>Total : ${q.total} DH</strong></p>
      <button type="button" id="next" ${q.valid ? "" : "disabled"}>Commander</button>
    </div>` : "<p>Votre panier est vide.</p>"
  }`;
  document.getElementById("apply")?.addEventListener("click", () => { window._promo = document.getElementById("promo").value; renderCart(); });
  document.getElementById("next")?.addEventListener("click", () => go("checkout"));
  document.querySelectorAll("[data-act=rm]").forEach((btn) => btn.addEventListener("click", () => {
    setCart(user().phone, cartOf(user().phone).filter((i) => lineKey(i) !== btn.dataset.key));
    renderCart();
  }));
}
function renderCheckout() {
  const q = quote(subtotal(user().phone), window._promo || "");
  const u = user();
  const addresses = u.addresses || [];
  document.getElementById("view").innerHTML = `<div class="card">
    <h2>Confirmer la commande</h2>
    <p><strong>Paiement à la livraison.</strong> Vous payez au livreur, aucun paiement en ligne.</p>
    <p>Sous-total ${q.subtotal} DH · Remise −${q.discount} DH · Livraison ${q.shipping || "offerte"} · TVA ${q.vat} DH</p>
    <p><strong>Total ${q.total} DH</strong></p>
    <select id="saved">${["<option value=''>Choisir une adresse</option>"].concat(addresses.map((a) => `<option value="${esc(a.id)}">${esc(a.display ? a.display : a.label + " — " + a.line + ", " + a.city)}</option>`)).join("")}</select>
    <input id="name" value="${esc(u.username)}" placeholder="Nom" />
    <input id="phone" value="${esc(u.phone)}" disabled />
    <input id="address" value="${esc((u.address || "").split(",")[0] || "")}" placeholder="Adresse" />
    <input id="city" value="${esc((u.address || "").split(",")[1] || "Casablanca").trim()}" placeholder="Ville" />
    <button type="button" id="place">Confirmer la commande • ${q.total} DH</button>
  </div>`;
  document.getElementById("saved").addEventListener("change", (e) => {
    const a = addresses.find((x) => x.id === e.target.value);
    if (a) { document.getElementById("address").value = a.line; document.getElementById("city").value = a.city; }
  });
  document.getElementById("place").addEventListener("click", () => {
    const name = document.getElementById("name").value.trim();
    const address = document.getElementById("address").value.trim();
    const city = document.getElementById("city").value.trim();
    const items = cartOf(u.phone);
    if (!items.length) { toast("Votre panier est vide"); return; }
    if (!name || !address || !city) { toast("Merci de renseigner le nom, l'adresse et la ville"); return; }
    for (const item of items) {
      const p = product(item.pid);
      const needed = items.filter((i) => i.pid === item.pid).reduce((s, i) => s + i.quantity, 0);
      if (!p || p.stock < needed) { toast("Stock insuffisant pour " + item.pname); return; }
    }
    const qq = quote(subtotal(u.phone), window._promo || "");
    if (!qq.valid) { toast(qq.message); return; }
    items.forEach((item) => { product(item.pid).stock -= item.quantity; });
    const oid = "O" + Date.now();
    const now = new Date();
    db.orders.push({
      oid, name, phone: u.phone, address, city,
      date: now.toLocaleDateString("fr-FR"),
      time: now.toLocaleTimeString("fr-FR"),
      totalAmount: String(qq.total), subtotal: qq.subtotal, discount: qq.discount,
      shipping: qq.shipping, vat: qq.vat, promoCode: qq.code,
      paymentMethod: "cod", state: "pending", products: items
    });
    u.username = name; u.address = address + ", " + city;
    if (db.users[u.phone]) { db.users[u.phone].username = name; db.users[u.phone].address = u.address; }
    setCart(u.phone, []); save(); go("confirm", oid);
  });
}
function renderConfirm(oid) {
  const o = db.orders.find((x) => x.oid === oid);
  document.getElementById("view").innerHTML = `<div class="card confirm">
    <h2>Commande confirmée</h2>
    <p>Commande ${esc(oid)}</p>
    <p>Paiement à la livraison</p>
    ${o ? `<p>${esc(o.name)}<br>${esc(o.address)}, ${esc(o.city)}<br>Total : ${esc(o.totalAmount)} DH<br>${label(o.state)}</p>` : ""}
    <button type="button" data-go="receipt/${esc(oid)}">Ticket / imprimer</button>
    <button type="button" data-go="orders">Voir mes commandes</button>
    <button type="button" class="ghost" data-go="home">Retour à la boutique</button>
  </div>`;
}
function receiptHtml(o) {
  if (!o) return "<p>Commande introuvable</p>";
  return `<div class="receipt card">
    <h2>eCom — ticket de commande</h2>
    <p>Commande ${esc(o.oid)}<br>${esc(o.date)} ${esc(o.time)}</p>
    <p>${esc(o.name)}<br>${esc(o.address)}, ${esc(o.city)}</p>
    <p>Paiement à la livraison · ${label(o.state)}</p>
    <ul>${(o.products || []).map((p) => `<li>${esc(p.pname)} ${p.size || p.color ? "(" + esc((p.size || "") + " " + (p.color || "")) + ")" : ""} × ${p.quantity}</li>`).join("")}</ul>
    ${o.promoCode ? `<p>Code ${esc(o.promoCode)}</p>` : ""}
    <p>Sous-total ${o.subtotal} DH<br>Remise −${o.discount} DH<br>Livraison ${o.shipping} DH<br>TVA ${o.vat} DH</p>
    <p><strong>Total ${esc(o.totalAmount)} DH</strong></p>
    <button type="button" id="print">Imprimer</button>
  </div>`;
}
function renderReceipt(oid) {
  const o = db.orders.find((x) => x.oid === oid);
  document.getElementById("view").innerHTML = receiptHtml(o);
  document.getElementById("print")?.addEventListener("click", () => window.print());
}
function inPeriod(o, from, to) {
  const d = parseDate(o.date);
  const a = parseDate(from);
  const b = parseDate(to);
  if (!d || !a || !b) return false;
  return d >= a && d <= b;
}
function renderOrders(admin) {
  const list = admin ? db.orders : db.orders.filter((o) => o.phone === user().phone);
  const today = new Date().toLocaleDateString("fr-FR");
  const revenueToday = db.orders.filter((o) => o.date === today && o.state !== "cancelled").reduce((s, o) => s + Number(o.totalAmount || 0), 0);
  document.getElementById("view").innerHTML = `
    ${admin ? `<div class="banner" id="revbanner">CA du jour : ${revenueToday} DH</div>
      <div class="filters">
        <select id="filter"><option value="">Toutes</option><option value="pending">En attente</option>
        <option value="shipped">Expédiées</option><option value="delivered">Livrées</option><option value="cancelled">Annulées</option></select>
        <input id="from" placeholder="Du jj/mm/aaaa" />
        <input id="to" placeholder="Au jj/mm/aaaa" />
        <button type="button" id="csv">Exporter CSV</button>
      </div>` : "<h2>Mes commandes</h2>"}
    <div id="olist">${orderCards(list, admin)}</div>`;
  const redraw = () => {
    const f = document.getElementById("filter")?.value || "";
    let rows = f ? db.orders.filter((o) => o.state === f) : db.orders;
    const from = document.getElementById("from")?.value.trim();
    const to = document.getElementById("to")?.value.trim();
    if (from && to) {
      rows = rows.filter((o) => inPeriod(o, from, to));
      const rev = rows.filter((o) => o.state !== "cancelled").reduce((s, o) => s + Number(o.totalAmount || 0), 0);
      document.getElementById("revbanner").textContent = "CA de la période : " + rev + " DH";
    }
    document.getElementById("olist").innerHTML = orderCards(rows, true);
    bindOrderBtns(true);
  };
  document.getElementById("filter")?.addEventListener("change", redraw);
  document.getElementById("from")?.addEventListener("input", redraw);
  document.getElementById("to")?.addEventListener("input", redraw);
  document.getElementById("csv")?.addEventListener("click", () => {
    const csv = ["oid,date,heure,nom,telephone,ville,etat,total,paiement,promo"]
      .concat(db.orders.map((o) => [o.oid, o.date, o.time, o.name, o.phone, o.city, label(o.state), o.totalAmount, "Paiement à la livraison", o.promoCode || ""].map((x) => `"${String(x || "").replace(/"/g, '""')}"`).join(",")))
      .join("\n");
    const a = document.createElement("a");
    a.href = URL.createObjectURL(new Blob([csv], { type: "text/csv;charset=utf-8" }));
    a.download = "commandes.csv";
    a.click();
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
      ${!admin && o.state === "pending" ? `<button class="danger" data-cancel="${esc(o.oid)}">Annuler la commande</button>` : ""}
      <button class="ghost" data-go="receipt/${esc(o.oid)}">Ticket</button>
    </div>
    <ul>${(o.products || []).map((p) => `<li>${esc(p.pname)} ${p.size || p.color ? "(" + esc((p.size || "") + " " + (p.color || "")) + ")" : ""} × ${p.quantity}</li>`).join("")}</ul>
  </div>`).join("");
}
function bindOrderBtns(admin) {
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
  document.querySelectorAll("[data-cancel]").forEach((b) => b.addEventListener("click", () => {
    const o = db.orders.find((x) => x.oid === b.dataset.cancel);
    if (!o || o.state !== "pending") return;
    (o.products || []).forEach((item) => { const p = product(item.pid); if (p) p.stock += item.quantity; });
    o.state = "cancelled";
    save(); toast("Commande annulée"); renderOrders(admin);
  }));
}
function renderFavorites() {
  const favs = (user().favorites || []).map(product).filter(Boolean);
  document.getElementById("view").innerHTML = `<h2>Mes favoris</h2>
    <div class="grid">${favs.map(card).join("") || "<p>Aucun favori pour le moment.</p>"}</div>`;
}
function renderSettings() {
  const u = user();
  const addresses = u.addresses || [];
  document.getElementById("view").innerHTML = `<div class="card">
    <h2>Profil</h2>
    <input id="name" value="${esc(u.username)}" />
    <input id="phone" value="${esc(u.phone)}" disabled />
    <input id="address" value="${esc(u.address || "")}" />
    <button type="button" id="savep">Enregistrer</button>
    <h3>Carnet d'adresses</h3>
    <div id="alist">${addresses.map((a) => `<p>${esc(a.label)} — ${esc(a.line)}, ${esc(a.city)}
      <button class="ghost" data-adel="${esc(a.id)}">Supprimer</button></p>`).join("") || "<p>Aucune adresse enregistrée.</p>"}</div>
    <input id="alabel" placeholder="Libellé (Maison, Bureau…)" />
    <input id="aline" placeholder="Adresse" />
    <input id="acity" placeholder="Ville" />
    <button type="button" id="addaddr">Ajouter l'adresse</button>
  </div>`;
  document.getElementById("savep").addEventListener("click", () => {
    u.username = document.getElementById("name").value.trim();
    u.address = document.getElementById("address").value.trim();
    if (db.users[u.phone]) { db.users[u.phone].username = u.username; db.users[u.phone].address = u.address; }
    save(); toast("Profil enregistré");
  });
  document.getElementById("addaddr").addEventListener("click", () => {
    const label = document.getElementById("alabel").value.trim() || "Adresse";
    const line = document.getElementById("aline").value.trim();
    const city = document.getElementById("acity").value.trim();
    if (!line || !city) { toast("Merci de renseigner l'adresse et la ville"); return; }
    u.addresses = u.addresses || [];
    u.addresses.push({ id: "a" + Date.now(), label, line, city });
    if (db.users[u.phone]) db.users[u.phone].addresses = u.addresses;
    save(); toast("Adresse enregistrée"); renderSettings();
  });
  document.querySelectorAll("[data-adel]").forEach((b) => b.addEventListener("click", () => {
    u.addresses = (u.addresses || []).filter((a) => a.id !== b.dataset.adel);
    if (db.users[u.phone]) db.users[u.phone].addresses = u.addresses;
    save(); renderSettings();
  }));
}
function renderAdminProducts() {
  const low = db.products.filter((p) => p.stock <= LOW);
  document.getElementById("view").innerHTML = `<h2>Catalogue</h2>
    ${low.length ? `<div class="banner warn">Stock bas : ${low.length} produit(s) — ${low.map((p) => esc(p.pname)).join(", ")}</div>` : ""}
    <button type="button" data-go="admin-edit/_new">Ajouter un produit</button>
    <div class="grid">${db.products.map((p) => `<article class="product">${photo(p)}${p.stock > 0 ? "" : `<span class="badge">Rupture</span>`}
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
  const p = pid === "_new" ? { pid: "p" + Date.now(), pname: "", description: "", price: 0, category: "tshirts", stock: 20, photo: "", sizes: sizesOf("tshirts"), colors: colorsOf("tshirts") } : product(pid);
  if (!p) { go("admin-products"); return; }
  document.getElementById("view").innerHTML = `<div class="card"><h2>${pid === "_new" ? "Ajouter" : "Modifier"} le produit</h2>
    <input id="pname" value="${esc(p.pname)}" placeholder="Nom" />
    <input id="description" value="${esc(p.description)}" placeholder="Description" />
    <input id="price" type="number" value="${p.price}" />
    <input id="stock" type="number" value="${p.stock}" />
    <input id="photo" value="${esc(p.photo || "")}" placeholder="URL de la photo" />
    <select id="category">${CATS.map(([id, label]) => `<option value="${id}" ${p.category === id ? "selected" : ""}>${esc(label)}</option>`).join("")}</select>
    <input id="sizes" value="${esc((p.sizes || []).join(", "))}" placeholder="Tailles séparées par des virgules" />
    <input id="colors" value="${esc((p.colors || []).join(", "))}" placeholder="Couleurs séparées par des virgules" />
    <button type="button" id="savepr">Enregistrer</button></div>`;
  document.getElementById("savepr").addEventListener("click", () => {
    const next = {
      ...p,
      pname: document.getElementById("pname").value.trim(),
      description: document.getElementById("description").value.trim(),
      price: Number(document.getElementById("price").value),
      stock: Math.max(0, parseInt(document.getElementById("stock").value, 10) || 0),
      photo: document.getElementById("photo").value.trim(),
      category: document.getElementById("category").value,
      sizes: document.getElementById("sizes").value.split(",").map((s) => s.trim()).filter(Boolean),
      colors: document.getElementById("colors").value.split(",").map((s) => s.trim()).filter(Boolean)
    };
    if (!next.pname || !next.description || !next.price) { toast("Nom, description et prix obligatoires"); return; }
    const i = db.products.findIndex((x) => x.pid === p.pid);
    if (i >= 0) db.products[i] = next; else db.products.push(next);
    save(); toast("Produit enregistré"); go("admin-products");
  });
}
function renderAdminPromos() {
  document.getElementById("view").innerHTML = `<h2>Codes promo</h2>
    ${(db.promos || []).map((p) => `<div class="card" style="margin-bottom:8px">
      <strong>${esc(p.code)}</strong> · ${esc(p.type === "percent" ? "Pourcentage" : p.type === "amount" ? "Montant" : "Livraison offerte")} ${p.value} ${p.active ? "" : "(inactif)"}
      <button class="danger" data-pdel="${esc(p.code)}">Supprimer</button>
    </div>`).join("")}
    <div class="card">
      <input id="pcode" placeholder="Code" />
      <select id="ptype"><option value="percent">Pourcentage</option><option value="amount">Montant</option><option value="shipping">Livraison offerte</option></select>
      <input id="pvalue" type="number" placeholder="Valeur" />
      <button type="button" id="psave">Enregistrer le code</button>
    </div>`;
  document.getElementById("psave").addEventListener("click", () => {
    const code = document.getElementById("pcode").value.trim().toUpperCase();
    if (!code) { toast("Le code promo est obligatoire"); return; }
    const promo = {
      code, type: document.getElementById("ptype").value,
      value: parseInt(document.getElementById("pvalue").value, 10) || 0, active: true
    };
    const i = db.promos.findIndex((p) => p.code === code);
    if (i >= 0) db.promos[i] = promo; else db.promos.push(promo);
    save(); toast("Code promo enregistré"); renderAdminPromos();
  });
  document.querySelectorAll("[data-pdel]").forEach((b) => b.addEventListener("click", () => {
    db.promos = db.promos.filter((p) => p.code !== b.dataset.pdel);
    save(); renderAdminPromos();
  }));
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
    db.users[phone] = { username, phone, password, address: "", admin: false, favorites: [], addresses: [] };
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
if ("serviceWorker" in navigator) {
  navigator.serviceWorker.register("./sw.js").catch(() => {});
}
