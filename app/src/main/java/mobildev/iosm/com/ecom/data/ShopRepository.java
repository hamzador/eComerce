package mobildev.iosm.com.ecom.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import mobildev.iosm.com.ecom.Model.Address;
import mobildev.iosm.com.ecom.Model.Cart;
import mobildev.iosm.com.ecom.Model.Order;
import mobildev.iosm.com.ecom.Model.Products;
import mobildev.iosm.com.ecom.Model.Promo;
import mobildev.iosm.com.ecom.Model.Review;
import mobildev.iosm.com.ecom.Model.Users;

public class ShopRepository {
    public static final String DEMO_USER_PHONE = "0612345678";
    public static final String DEMO_USER_PASSWORD = "user123";
    public static final String DEMO_ADMIN_PHONE = "0000";
    public static final String DEMO_ADMIN_PASSWORD = "admin";
    public static final int LOW_STOCK_THRESHOLD = 5;

    private static ShopRepository instance;

    private final Persistence persistence;
    private JSONObject db;

    public static synchronized void init(Persistence persistence) {
        instance = new ShopRepository(persistence);
    }

    public static synchronized ShopRepository get() {
        if (instance == null) {
            throw new IllegalStateException("ShopRepository is not initialized");
        }
        return instance;
    }

    public ShopRepository(Persistence persistence) {
        this.persistence = persistence;
        String raw = persistence.load();
        if (raw == null || raw.trim().isEmpty()) {
            db = seed();
            persist();
        } else {
            try {
                db = new JSONObject(raw);
                ensureCollections();
                if (products().length() == 0) {
                    seedProducts(products());
                    persist();
                }
            } catch (JSONException e) {
                db = seed();
                persist();
            }
        }
    }

    public Result<Users> register(String username, String phone, String password) {
        try {
            if (isBlank(username) || isBlank(phone) || isBlank(password)) {
                return Result.fail("Merci de renseigner le nom, le téléphone et le mot de passe");
            }
            String key = phone.trim();
            if (users().has(key) || admins().has(key)) {
                return Result.fail("Ce numéro de téléphone existe déjà");
            }
            JSONObject user = new JSONObject();
            user.put("username", username.trim());
            user.put("phone", key);
            user.put("password", password);
            user.put("address", "");
            user.put("image", "drawable:profile");
            user.put("favorites", new JSONArray());
            user.put("addresses", new JSONArray());
            users().put(key, user);
            persist();
            return Result.ok(toUser(user));
        } catch (JSONException e) {
            return Result.fail("Impossible de créer le compte");
        }
    }

    public Result<Users> login(String phone, String password, boolean admin) {
        try {
            if (isBlank(phone) || isBlank(password)) {
                return Result.fail("Merci de renseigner le téléphone et le mot de passe");
            }
            JSONObject table = admin ? admins() : users();
            if (!table.has(phone.trim())) {
                return Result.fail("Aucun compte avec ce numéro de téléphone");
            }
            JSONObject user = table.getJSONObject(phone.trim());
            if (!password.equals(user.optString("password"))) {
                return Result.fail("Mot de passe incorrect");
            }
            return Result.ok(toUser(user));
        } catch (JSONException e) {
            return Result.fail("Connexion impossible");
        }
    }

    public Result<Void> resetPassword(String phone, String newPassword) {
        try {
            if (isBlank(phone) || isBlank(newPassword)) {
                return Result.fail("Merci de renseigner le téléphone et un nouveau mot de passe");
            }
            String key = phone.trim();
            JSONObject table;
            if (users().has(key)) {
                table = users();
            } else if (admins().has(key)) {
                table = admins();
            } else {
                return Result.fail("Aucun compte avec ce numéro de téléphone");
            }
            table.getJSONObject(key).put("password", newPassword);
            persist();
            return Result.ok(null);
        } catch (JSONException e) {
            return Result.fail("Impossible de réinitialiser le mot de passe");
        }
    }

    public Users updateProfile(String phone, String username, String address, String image) {
        try {
            if (!users().has(phone)) {
                return null;
            }
            JSONObject user = users().getJSONObject(phone);
            if (!isBlank(username)) {
                user.put("username", username.trim());
            }
            user.put("address", address == null ? "" : address.trim());
            if (!isBlank(image)) {
                user.put("image", image);
            }
            persist();
            return toUser(user);
        } catch (JSONException e) {
            return null;
        }
    }

    public List<Products> getProducts() {
        return getProducts(new ProductQuery());
    }

    public List<Products> getProducts(String category, String query) {
        return getProducts(ProductQuery.of(category, query));
    }

    public List<Products> getProducts(ProductQuery query) {
        List<Products> result = new ArrayList<Products>();
        ProductQuery filter = query == null ? new ProductQuery() : query;
        try {
            JSONObject table = products();
            Iterator<String> keys = table.keys();
            while (keys.hasNext()) {
                Products product = toProduct(table.getJSONObject(keys.next()));
                if (filter.category != null && !filter.category.trim().isEmpty()
                        && !filter.category.equalsIgnoreCase(product.getCategory())) {
                    continue;
                }
                if (filter.query != null && !filter.query.trim().isEmpty()) {
                    String needle = filter.query.trim().toLowerCase(Locale.FRENCH);
                    String name = safe(product.getPname()).toLowerCase(Locale.FRENCH);
                    String description = safe(product.getDescription()).toLowerCase(Locale.FRENCH);
                    if (!name.contains(needle) && !description.contains(needle)) {
                        continue;
                    }
                }
                int price = parsePrice(product.getPrice());
                if (filter.minPrice != null && price < filter.minPrice) {
                    continue;
                }
                if (filter.maxPrice != null && price > filter.maxPrice) {
                    continue;
                }
                if (filter.inStockOnly && !product.isInStock()) {
                    continue;
                }
                result.add(product);
            }
        } catch (JSONException ignored) {
        }
        sortProducts(result, filter.sort);
        return result;
    }

    public Products getProduct(String pid) {
        try {
            if (pid == null || !products().has(pid)) {
                return null;
            }
            return toProduct(products().getJSONObject(pid));
        } catch (JSONException e) {
            return null;
        }
    }

    public List<Products> getRelated(String pid, int limit) {
        Products source = getProduct(pid);
        List<Products> related = new ArrayList<Products>();
        if (source == null) {
            return related;
        }
        for (Products product : getProducts(source.getCategory(), null)) {
            if (!source.getPid().equals(product.getPid())) {
                related.add(product);
            }
            if (related.size() >= Math.max(1, limit)) {
                break;
            }
        }
        if (related.isEmpty()) {
            for (Products product : getProducts()) {
                if (!source.getPid().equals(product.getPid())) {
                    related.add(product);
                }
                if (related.size() >= Math.max(1, limit)) {
                    break;
                }
            }
        }
        return related;
    }

    public Result<Products> addProduct(Products product) {
        return saveProduct(product, false);
    }

    public Result<Products> updateProduct(Products product) {
        return saveProduct(product, true);
    }

    private Result<Products> saveProduct(Products product, boolean mustExist) {
        try {
            if (product == null || isBlank(product.getPname()) || isBlank(product.getPrice())
                    || isBlank(product.getDescription()) || isBlank(product.getImage())) {
                return Result.fail("Nom, description, prix et image sont obligatoires");
            }
            if (isBlank(product.getPid())) {
                product.setPid("p" + System.currentTimeMillis());
            }
            if (mustExist && !products().has(product.getPid())) {
                return Result.fail("Produit introuvable");
            }
            if (product.getSizes().isEmpty()) {
                product.setSizes(Products.defaultSizes(product.getCategory()));
            }
            if (product.getColors().isEmpty()) {
                product.setColors(Products.defaultColors(product.getCategory()));
            }
            products().put(product.getPid(), productToJson(product));
            persist();
            return Result.ok(product);
        } catch (JSONException e) {
            return Result.fail("Impossible d'enregistrer le produit");
        }
    }

    public boolean deleteProduct(String pid) {
        if (pid == null || !products().has(pid)) {
            return false;
        }
        products().remove(pid);
        persist();
        return true;
    }

    public List<Products> getLowStock() {
        return getLowStock(LOW_STOCK_THRESHOLD);
    }

    public List<Products> getLowStock(int threshold) {
        List<Products> result = new ArrayList<Products>();
        for (Products product : getProducts()) {
            if (product.getStock() <= threshold) {
                result.add(product);
            }
        }
        return result;
    }

    public Result<Void> addToCart(String phone, Cart item) {
        if (isBlank(phone) || item == null || isBlank(item.getPid())) {
            return Result.fail("Produit invalide");
        }
        try {
            Products product = getProduct(item.getPid());
            if (product == null) {
                return Result.fail("Produit introuvable");
            }
            if (!product.getSizes().isEmpty() && isBlank(item.getSize())) {
                item.setSize(product.getSizes().get(0));
            }
            if (!product.getColors().isEmpty() && isBlank(item.getColor())) {
                item.setColor(product.getColors().get(0));
            }
            JSONObject userCart = cartFor(phone);
            String key = item.lineKey();
            int already = 0;
            if (userCart.has(key)) {
                already = parseQuantity(userCart.getJSONObject(key).optString("quantity"));
            }
            int requested = parseQuantity(item.getQuantity());
            int next = already + requested;
            int pidQty = quantityForPid(userCart, item.getPid()) - already + next;
            if (product.getStock() <= 0) {
                return Result.fail("Rupture de stock");
            }
            if (pidQty > product.getStock()) {
                return Result.fail("Stock insuffisant (" + product.getStock() + " disponible(s))");
            }
            if (userCart.has(key)) {
                JSONObject existing = userCart.getJSONObject(key);
                existing.put("quantity", String.valueOf(next));
                existing.put("price", item.getPrice());
                existing.put("pname", item.getPname());
                existing.put("size", item.getSize());
                existing.put("color", item.getColor());
            } else {
                userCart.put(key, cartToJson(item));
            }
            persist();
            return Result.ok(null);
        } catch (JSONException e) {
            return Result.fail("Impossible d'ajouter au panier");
        }
    }

    public List<Cart> getCart(String phone) {
        List<Cart> items = new ArrayList<Cart>();
        try {
            JSONObject userCart = cartFor(phone);
            Iterator<String> keys = userCart.keys();
            while (keys.hasNext()) {
                items.add(toCart(userCart.getJSONObject(keys.next())));
            }
        } catch (JSONException ignored) {
        }
        return items;
    }

    public Result<Void> updateCartQuantity(String phone, String lineKey, int quantity) {
        try {
            JSONObject userCart = cartFor(phone);
            if (!userCart.has(lineKey)) {
                return Result.fail("Article introuvable dans le panier");
            }
            if (quantity <= 0) {
                userCart.remove(lineKey);
                persist();
                return Result.ok(null);
            }
            Cart item = toCart(userCart.getJSONObject(lineKey));
            Products product = getProduct(item.getPid());
            int others = quantityForPid(userCart, item.getPid()) - parseQuantity(item.getQuantity());
            if (product != null && others + quantity > product.getStock()) {
                return Result.fail("Stock insuffisant (" + product.getStock() + " disponible(s))");
            }
            userCart.getJSONObject(lineKey).put("quantity", String.valueOf(quantity));
            persist();
            return Result.ok(null);
        } catch (JSONException e) {
            return Result.fail("Impossible de modifier la quantité");
        }
    }

    public void removeFromCart(String phone, String lineKey) {
        try {
            cartFor(phone).remove(lineKey);
            persist();
        } catch (JSONException ignored) {
        }
    }

    public void clearCart(String phone) {
        try {
            carts().put(phone, new JSONObject());
            persist();
        } catch (JSONException ignored) {
        }
    }

    public int cartTotal(String phone) {
        int total = 0;
        for (Cart item : getCart(phone)) {
            total += lineTotal(item);
        }
        return total;
    }

    public ShopPricing.Quote quoteCart(String phone, String promoCode) {
        return ShopPricing.quote(cartTotal(phone), promoCode, getPromos());
    }

    public static int lineTotal(Cart item) {
        if (item == null) {
            return 0;
        }
        return parsePrice(item.getPrice()) * parseQuantity(item.getQuantity());
    }

    public Result<Order> placeOrder(String phone, String name, String address, String city,
                                    String date, String time) {
        return placeOrder(phone, name, address, city, date, time, "", ShopPricing.PAYMENT_COD);
    }

    public Result<Order> placeOrder(String phone, String name, String address, String city,
                                    String date, String time, String promoCode, String paymentMethod) {
        try {
            List<Cart> items = getCart(phone);
            if (items.isEmpty()) {
                return Result.fail("Votre panier est vide");
            }
            if (isBlank(name) || isBlank(address) || isBlank(city)) {
                return Result.fail("Merci de renseigner le nom, l'adresse et la ville");
            }
            for (Cart item : items) {
                Products product = getProduct(item.getPid());
                int needed = quantityForPidInList(items, item.getPid());
                if (product == null) {
                    return Result.fail("Un produit du panier n'existe plus");
                }
                if (product.getStock() < needed) {
                    return Result.fail("Stock insuffisant pour " + product.getPname());
                }
            }
            ShopPricing.Quote quote = quoteCart(phone, promoCode);
            if (!quote.promoValid) {
                return Result.fail(quote.promoMessage);
            }
            Order order = new Order();
            order.setOid("O" + System.currentTimeMillis());
            order.setName(name.trim());
            order.setPhone(phone);
            order.setAddress(address.trim());
            order.setCity(city.trim());
            order.setDate(date);
            order.setTime(time);
            order.setSubtotal(quote.subtotal);
            order.setDiscount(quote.discount);
            order.setShipping(quote.shipping);
            order.setVat(quote.vat);
            order.setPromoCode(quote.promoCode);
            order.setPaymentMethod(isBlank(paymentMethod) ? ShopPricing.PAYMENT_COD : paymentMethod);
            order.setTotalAmount(String.valueOf(quote.total));
            order.setState(Order.STATE_PENDING);
            order.setProducts(new ArrayList<Cart>(items));
            for (Cart item : items) {
                JSONObject productJson = products().getJSONObject(item.getPid());
                int stock = productJson.optInt("stock", 20) - parseQuantity(item.getQuantity());
                productJson.put("stock", Math.max(0, stock));
            }
            orders().put(order.getOid(), orderToJson(order));
            carts().put(phone, new JSONObject());
            persist();
            return Result.ok(order);
        } catch (JSONException e) {
            return Result.fail("Impossible de passer la commande");
        }
    }

    public List<Order> getOrdersForUser(String phone) {
        List<Order> result = new ArrayList<Order>();
        for (Order order : getAllOrders()) {
            if (phone != null && phone.equals(order.getPhone())) {
                result.add(order);
            }
        }
        return result;
    }

    public List<Order> getAllOrders() {
        return getOrders(null);
    }

    public List<Order> getOrders(String stateFilter) {
        List<Order> result = new ArrayList<Order>();
        String wanted = isBlank(stateFilter) ? null : Order.normalizeState(stateFilter);
        try {
            JSONObject table = orders();
            Iterator<String> keys = table.keys();
            while (keys.hasNext()) {
                Order order = toOrder(table.getJSONObject(keys.next()));
                if (wanted == null || wanted.equals(order.getState())) {
                    result.add(order);
                }
            }
        } catch (JSONException ignored) {
        }
        return result;
    }

    public Order getOrder(String oid) {
        try {
            if (oid == null || !orders().has(oid)) {
                return null;
            }
            return toOrder(orders().getJSONObject(oid));
        } catch (JSONException e) {
            return null;
        }
    }

    public boolean shipOrder(String oid) {
        return setOrderState(oid, Order.STATE_SHIPPED);
    }

    public boolean deliverOrder(String oid) {
        return setOrderState(oid, Order.STATE_DELIVERED);
    }

    public Result<Order> cancelOrder(String oid, String phone) {
        try {
            Order order = getOrder(oid);
            if (order == null) {
                return Result.fail("Commande introuvable");
            }
            if (phone != null && !phone.equals(order.getPhone())) {
                return Result.fail("Cette commande ne vous appartient pas");
            }
            if (!order.canCancel()) {
                return Result.fail("Seule une commande en attente peut être annulée");
            }
            if (order.getProducts() != null) {
                for (Cart item : order.getProducts()) {
                    if (products().has(item.getPid())) {
                        JSONObject productJson = products().getJSONObject(item.getPid());
                        int stock = productJson.optInt("stock", 0) + parseQuantity(item.getQuantity());
                        productJson.put("stock", stock);
                    }
                }
            }
            orders().getJSONObject(oid).put("state", Order.STATE_CANCELLED);
            persist();
            return Result.ok(getOrder(oid));
        } catch (JSONException e) {
            return Result.fail("Impossible d'annuler la commande");
        }
    }

    public boolean setOrderState(String oid, String state) {
        try {
            if (oid == null || !orders().has(oid)) {
                return false;
            }
            orders().getJSONObject(oid).put("state", Order.normalizeState(state));
            persist();
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    public int revenueForDate(String date) {
        return revenueBetween(date, date);
    }

    public int revenueBetween(String fromDate, String toDate) {
        int total = 0;
        Date from = parseShopDate(fromDate);
        Date to = parseShopDate(toDate);
        for (Order order : getAllOrders()) {
            if (Order.STATE_CANCELLED.equals(order.getState())) {
                continue;
            }
            if (isBlank(order.getDate())) {
                continue;
            }
            if (from == null || to == null) {
                if (!isBlank(fromDate) && fromDate.equals(order.getDate())) {
                    total += parsePrice(order.getTotalAmount());
                }
                continue;
            }
            Date current = parseShopDate(order.getDate());
            if (current == null) {
                continue;
            }
            if (!current.before(from) && !current.after(to)) {
                total += parsePrice(order.getTotalAmount());
            }
        }
        return total;
    }

    public String exportOrdersCsv() {
        StringBuilder csv = new StringBuilder();
        csv.append("oid,date,heure,nom,telephone,ville,etat,total,paiement,promo\n");
        for (Order order : getAllOrders()) {
            csv.append(csvCell(order.getOid())).append(',')
                    .append(csvCell(order.getDate())).append(',')
                    .append(csvCell(order.getTime())).append(',')
                    .append(csvCell(order.getName())).append(',')
                    .append(csvCell(order.getPhone())).append(',')
                    .append(csvCell(order.getCity())).append(',')
                    .append(csvCell(order.labelFr())).append(',')
                    .append(csvCell(order.getTotalAmount())).append(',')
                    .append(csvCell(order.paymentLabelFr())).append(',')
                    .append(csvCell(order.getPromoCode())).append('\n');
        }
        return csv.toString();
    }

    public List<Promo> getPromos() {
        List<Promo> result = new ArrayList<Promo>();
        try {
            JSONObject table = promos();
            Iterator<String> keys = table.keys();
            while (keys.hasNext()) {
                result.add(toPromo(table.getJSONObject(keys.next())));
            }
        } catch (JSONException ignored) {
        }
        if (result.isEmpty()) {
            return Promo.defaults();
        }
        return result;
    }

    public Promo getPromo(String code) {
        try {
            if (isBlank(code) || !promos().has(code.trim().toUpperCase())) {
                return null;
            }
            return toPromo(promos().getJSONObject(code.trim().toUpperCase()));
        } catch (JSONException e) {
            return null;
        }
    }

    public Result<Promo> savePromo(Promo promo) {
        try {
            if (promo == null || isBlank(promo.getCode())) {
                return Result.fail("Le code promo est obligatoire");
            }
            if (isBlank(promo.getType())) {
                promo.setType(Promo.TYPE_PERCENT);
            }
            if (promo.getLabel() == null || promo.getLabel().isEmpty()) {
                promo.setLabel(promo.describe());
            }
            promos().put(promo.getCode(), promoToJson(promo));
            persist();
            return Result.ok(promo);
        } catch (JSONException e) {
            return Result.fail("Impossible d'enregistrer le code promo");
        }
    }

    public boolean deletePromo(String code) {
        if (isBlank(code) || !promos().has(code.trim().toUpperCase())) {
            return false;
        }
        promos().remove(code.trim().toUpperCase());
        persist();
        return true;
    }

    public List<Review> getReviews(String pid) {
        List<Review> result = new ArrayList<Review>();
        try {
            JSONObject table = reviews();
            Iterator<String> keys = table.keys();
            while (keys.hasNext()) {
                Review review = toReview(table.getJSONObject(keys.next()));
                if (pid == null || pid.equals(review.getPid())) {
                    result.add(review);
                }
            }
        } catch (JSONException ignored) {
        }
        return result;
    }

    public float averageRating(String pid) {
        List<Review> list = getReviews(pid);
        if (list.isEmpty()) {
            return 0f;
        }
        int sum = 0;
        for (Review review : list) {
            sum += review.getRating();
        }
        return sum / (float) list.size();
    }

    public Result<Review> addReview(String phone, String pid, int rating, String comment, String date) {
        try {
            if (isBlank(phone) || isBlank(pid)) {
                return Result.fail("Avis invalide");
            }
            if (getProduct(pid) == null) {
                return Result.fail("Produit introuvable");
            }
            if (!users().has(phone)) {
                return Result.fail("Compte introuvable");
            }
            JSONObject user = users().getJSONObject(phone);
            JSONObject existing = findReview(phone, pid);
            JSONObject json = existing == null ? new JSONObject() : existing;
            if (existing == null) {
                json.put("rid", "r" + System.currentTimeMillis());
            }
            json.put("pid", pid);
            json.put("phone", phone);
            json.put("username", user.optString("username"));
            json.put("rating", Math.max(1, Math.min(5, rating)));
            json.put("comment", comment == null ? "" : comment.trim());
            json.put("date", date == null ? "" : date);
            reviews().put(json.getString("rid"), json);
            persist();
            return Result.ok(toReview(json));
        } catch (JSONException e) {
            return Result.fail("Impossible d'enregistrer l'avis");
        }
    }

    public boolean isFavorite(String phone, String pid) {
        try {
            JSONArray favorites = favoritesOf(phone);
            for (int i = 0; i < favorites.length(); i++) {
                if (pid != null && pid.equals(favorites.optString(i))) {
                    return true;
                }
            }
        } catch (JSONException ignored) {
        }
        return false;
    }

    public boolean toggleFavorite(String phone, String pid) {
        try {
            if (isBlank(phone) || isBlank(pid) || !users().has(phone)) {
                return false;
            }
            JSONArray favorites = favoritesOf(phone);
            int found = -1;
            for (int i = 0; i < favorites.length(); i++) {
                if (pid.equals(favorites.optString(i))) {
                    found = i;
                    break;
                }
            }
            if (found >= 0) {
                JSONArray next = new JSONArray();
                for (int i = 0; i < favorites.length(); i++) {
                    if (i != found) {
                        next.put(favorites.get(i));
                    }
                }
                users().getJSONObject(phone).put("favorites", next);
                persist();
                return false;
            }
            favorites.put(pid);
            users().getJSONObject(phone).put("favorites", favorites);
            persist();
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    public List<Products> getFavoriteProducts(String phone) {
        List<Products> result = new ArrayList<Products>();
        try {
            JSONArray favorites = favoritesOf(phone);
            for (int i = 0; i < favorites.length(); i++) {
                Products product = getProduct(favorites.optString(i));
                if (product != null) {
                    result.add(product);
                }
            }
        } catch (JSONException ignored) {
        }
        return result;
    }

    public List<Address> getAddresses(String phone) {
        List<Address> result = new ArrayList<Address>();
        try {
            JSONArray list = addressesOf(phone);
            for (int i = 0; i < list.length(); i++) {
                result.add(toAddress(list.getJSONObject(i)));
            }
        } catch (JSONException ignored) {
        }
        return result;
    }

    public Result<Address> addAddress(String phone, String label, String line, String city) {
        try {
            if (isBlank(phone) || !users().has(phone)) {
                return Result.fail("Compte introuvable");
            }
            if (isBlank(line) || isBlank(city)) {
                return Result.fail("Merci de renseigner l'adresse et la ville");
            }
            JSONObject json = new JSONObject();
            json.put("id", "a" + System.currentTimeMillis());
            json.put("label", isBlank(label) ? "Adresse" : label.trim());
            json.put("line", line.trim());
            json.put("city", city.trim());
            JSONArray list = addressesOf(phone);
            list.put(json);
            JSONObject user = users().getJSONObject(phone);
            user.put("addresses", list);
            if (isBlank(user.optString("address"))) {
                user.put("address", line.trim() + ", " + city.trim());
            }
            persist();
            return Result.ok(toAddress(json));
        } catch (JSONException e) {
            return Result.fail("Impossible d'enregistrer l'adresse");
        }
    }

    public boolean deleteAddress(String phone, String id) {
        try {
            if (!users().has(phone) || isBlank(id)) {
                return false;
            }
            JSONArray list = addressesOf(phone);
            JSONArray next = new JSONArray();
            boolean removed = false;
            for (int i = 0; i < list.length(); i++) {
                JSONObject json = list.getJSONObject(i);
                if (id.equals(json.optString("id"))) {
                    removed = true;
                } else {
                    next.put(json);
                }
            }
            if (removed) {
                users().getJSONObject(phone).put("addresses", next);
                persist();
            }
            return removed;
        } catch (JSONException e) {
            return false;
        }
    }

    public void recordView(String phone, String pid) {
        try {
            if (isBlank(phone) || isBlank(pid)) {
                return;
            }
            JSONArray existing = views().optJSONArray(phone);
            if (existing == null) {
                existing = new JSONArray();
            }
            JSONArray next = new JSONArray();
            next.put(pid);
            for (int i = 0; i < existing.length() && next.length() < 12; i++) {
                String value = existing.optString(i);
                if (!pid.equals(value)) {
                    next.put(value);
                }
            }
            views().put(phone, next);
            persist();
        } catch (JSONException ignored) {
        }
    }

    public List<Products> getRecentlyViewed(String phone) {
        List<Products> result = new ArrayList<Products>();
        JSONArray list = views().optJSONArray(phone);
        if (list == null) {
            return result;
        }
        for (int i = 0; i < list.length(); i++) {
            Products product = getProduct(list.optString(i));
            if (product != null) {
                result.add(product);
            }
        }
        return result;
    }

    public static int parsePrice(String price) {
        if (price == null) {
            return 0;
        }
        String cleaned = price.replace("DH", "").replace("dh", "")
                .replace("Price", "").replace("=", "").trim();
        cleaned = cleaned.replaceAll("[^0-9.]", "");
        if (cleaned.isEmpty()) {
            return 0;
        }
        try {
            return (int) Math.round(Double.parseDouble(cleaned));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static int parseQuantity(String quantity) {
        if (quantity == null) {
            return 0;
        }
        String cleaned = quantity.replaceAll("[^0-9]", "");
        if (cleaned.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(cleaned);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private JSONObject seed() {
        try {
            JSONObject root = new JSONObject();
            root.put("users", new JSONObject());
            root.put("admins", new JSONObject());
            root.put("products", new JSONObject());
            root.put("carts", new JSONObject());
            root.put("orders", new JSONObject());
            root.put("reviews", new JSONObject());
            root.put("promos", new JSONObject());
            root.put("views", new JSONObject());

            JSONObject demoUser = new JSONObject();
            demoUser.put("username", "Hamza");
            demoUser.put("phone", DEMO_USER_PHONE);
            demoUser.put("password", DEMO_USER_PASSWORD);
            demoUser.put("address", "12 Rue Atlas, Casablanca");
            demoUser.put("image", "drawable:profile");
            demoUser.put("favorites", new JSONArray());
            JSONArray addresses = new JSONArray();
            JSONObject home = new JSONObject();
            home.put("id", "a-home");
            home.put("label", "Maison");
            home.put("line", "12 Rue Atlas");
            home.put("city", "Casablanca");
            addresses.put(home);
            demoUser.put("addresses", addresses);
            root.getJSONObject("users").put(DEMO_USER_PHONE, demoUser);

            JSONObject demoAdmin = new JSONObject();
            demoAdmin.put("username", "Admin");
            demoAdmin.put("phone", DEMO_ADMIN_PHONE);
            demoAdmin.put("password", DEMO_ADMIN_PASSWORD);
            demoAdmin.put("address", "");
            demoAdmin.put("image", "drawable:profile");
            root.getJSONObject("admins").put(DEMO_ADMIN_PHONE, demoAdmin);

            seedProducts(root.getJSONObject("products"));
            seedPromos(root.getJSONObject("promos"));
            seedReviews(root.getJSONObject("reviews"));
            return root;
        } catch (JSONException e) {
            return new JSONObject();
        }
    }

    private void seedProducts(JSONObject products) throws JSONException {
        addSeed(products, "p1", "Tee-shirt coton classique", "Tee-shirt du quotidien, coton doux", "149", "tshirts", "tshirts", 30, "01/01/2026");
        addSeed(products, "p2", "Maillot d'entraînement", "Maillot respirant pour le sport", "199", "sports", "sports", 20, "05/01/2026");
        addSeed(products, "p3", "Robe d'été", "Robe légère à motif floral", "299", "femaleDresses", "female_dresses", 15, "10/01/2026");
        addSeed(products, "p4", "Pull en maille", "Pull chaud en maille", "249", "sweather", "sweather", 12, "15/01/2026");
        addSeed(products, "p5", "Lunettes urbaines", "Lunettes avec protection UV", "129", "glasses", "glasses", 10, "20/01/2026");
        addSeed(products, "p6", "Sac cabas en cuir", "Sac cabas pour tous les jours", "349", "purses_bags", "purses_bags", 8, "25/01/2026");
        addSeed(products, "p7", "Casquette", "Casquette coton réglable", "89", "hats", "hats", 6, "01/02/2026");
        addSeed(products, "p8", "Baskets ville", "Baskets confortables pour marcher", "399", "shoess", "shoess", 10, "08/02/2026");
        addSeed(products, "p9", "Casque sans fil", "Casque Bluetooth circum-aural", "459", "headphoness", "headphoness", 7, "14/02/2026");
        addSeed(products, "p10", "Ordinateur 14 pouces", "Portable du quotidien", "4999", "laptops", "laptops", 4, "20/02/2026");
        addSeed(products, "p11", "Montre analogique", "Montre classique", "279", "watches", "watches", 9, "01/03/2026");
        addSeed(products, "p12", "Smartphone X", "Téléphone 6,5 pouces dual SIM", "3299", "mobiles", "mobiles", 5, "10/03/2026");
    }

    private void addSeed(JSONObject products, String pid, String name, String description,
                         String price, String category, String drawable, int stock, String date) throws JSONException {
        JSONObject product = new JSONObject();
        product.put("pid", pid);
        product.put("pname", name);
        product.put("description", description);
        product.put("price", price);
        product.put("image", "drawable:" + drawable);
        product.put("category", category);
        product.put("date", date);
        product.put("time", "10:00:00");
        product.put("stock", stock);
        product.put("sizes", toJsonArray(Products.defaultSizes(category)));
        product.put("colors", toJsonArray(Products.defaultColors(category)));
        products.put(pid, product);
    }

    private void seedPromos(JSONObject table) throws JSONException {
        for (Promo promo : Promo.defaults()) {
            table.put(promo.getCode(), promoToJson(promo));
        }
    }

    private void seedReviews(JSONObject table) throws JSONException {
        JSONObject review = new JSONObject();
        review.put("rid", "r-seed");
        review.put("pid", "p1");
        review.put("phone", DEMO_USER_PHONE);
        review.put("username", "Hamza");
        review.put("rating", 5);
        review.put("comment", "Coton agréable, taille conforme.");
        review.put("date", "15/03/2026");
        table.put("r-seed", review);
    }

    private void persist() {
        persistence.save(db.toString());
    }

    private void ensureCollections() throws JSONException {
        if (!db.has("users")) {
            db.put("users", new JSONObject());
        }
        if (!db.has("admins")) {
            db.put("admins", new JSONObject());
        }
        if (!db.has("products")) {
            db.put("products", new JSONObject());
        }
        if (!db.has("carts")) {
            db.put("carts", new JSONObject());
        }
        if (!db.has("orders")) {
            db.put("orders", new JSONObject());
        }
        if (!db.has("reviews")) {
            db.put("reviews", new JSONObject());
        }
        if (!db.has("promos")) {
            db.put("promos", new JSONObject());
        }
        if (!db.has("views")) {
            db.put("views", new JSONObject());
        }
        if (promos().length() == 0) {
            seedPromos(promos());
        }
        Iterator<String> keys = products().keys();
        while (keys.hasNext()) {
            JSONObject product = products().getJSONObject(keys.next());
            String category = product.optString("category");
            if (!product.has("sizes") || product.optJSONArray("sizes") == null
                    || product.optJSONArray("sizes").length() == 0) {
                product.put("sizes", toJsonArray(Products.defaultSizes(category)));
            }
            if (!product.has("colors") || product.optJSONArray("colors") == null
                    || product.optJSONArray("colors").length() == 0) {
                product.put("colors", toJsonArray(Products.defaultColors(category)));
            }
        }
        persist();
    }

    private JSONObject users() {
        return db.optJSONObject("users") == null ? new JSONObject() : db.optJSONObject("users");
    }

    private JSONObject admins() {
        return db.optJSONObject("admins") == null ? new JSONObject() : db.optJSONObject("admins");
    }

    private JSONObject products() {
        return db.optJSONObject("products") == null ? new JSONObject() : db.optJSONObject("products");
    }

    private JSONObject carts() {
        return db.optJSONObject("carts") == null ? new JSONObject() : db.optJSONObject("carts");
    }

    private JSONObject orders() {
        return db.optJSONObject("orders") == null ? new JSONObject() : db.optJSONObject("orders");
    }

    private JSONObject reviews() {
        return db.optJSONObject("reviews") == null ? new JSONObject() : db.optJSONObject("reviews");
    }

    private JSONObject promos() {
        return db.optJSONObject("promos") == null ? new JSONObject() : db.optJSONObject("promos");
    }

    private JSONObject views() {
        return db.optJSONObject("views") == null ? new JSONObject() : db.optJSONObject("views");
    }

    private JSONObject cartFor(String phone) throws JSONException {
        JSONObject table = carts();
        if (!table.has(phone)) {
            table.put(phone, new JSONObject());
        }
        return table.getJSONObject(phone);
    }

    private JSONArray favoritesOf(String phone) throws JSONException {
        if (!users().has(phone)) {
            return new JSONArray();
        }
        JSONArray favorites = users().getJSONObject(phone).optJSONArray("favorites");
        return favorites == null ? new JSONArray() : favorites;
    }

    private JSONArray addressesOf(String phone) throws JSONException {
        if (!users().has(phone)) {
            return new JSONArray();
        }
        JSONArray addresses = users().getJSONObject(phone).optJSONArray("addresses");
        return addresses == null ? new JSONArray() : addresses;
    }

    private Users toUser(JSONObject json) {
        Users user = new Users();
        user.setUsername(json.optString("username"));
        user.setPhone(json.optString("phone"));
        user.setPassword(json.optString("password"));
        user.setAddress(json.optString("address"));
        user.setImage(json.optString("image", "drawable:profile"));
        return user;
    }

    private Products toProduct(JSONObject json) {
        Products product = new Products();
        product.setPid(json.optString("pid"));
        product.setPname(firstNonBlank(json.optString("pname"), json.optString("name")));
        product.setDescription(firstNonBlank(json.optString("description"), json.optString("Description")));
        product.setPrice(json.optString("price"));
        product.setImage(json.optString("image"));
        product.setCategory(json.optString("category"));
        product.setDate(json.optString("date"));
        product.setTime(json.optString("time"));
        product.setStock(json.optInt("stock", 20));
        product.setPhotoUrl(json.optString("photoUrl"));
        product.setSizes(toStringList(json.optJSONArray("sizes"), Products.defaultSizes(product.getCategory())));
        product.setColors(toStringList(json.optJSONArray("colors"), Products.defaultColors(product.getCategory())));
        return product;
    }

    private JSONObject productToJson(Products product) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("pid", product.getPid());
        json.put("pname", product.getPname());
        json.put("description", product.getDescription());
        json.put("price", product.getPrice());
        json.put("image", product.getImage());
        json.put("category", product.getCategory());
        json.put("date", product.getDate());
        json.put("time", product.getTime());
        json.put("stock", product.getStock());
        json.put("photoUrl", product.getPhotoUrl());
        json.put("sizes", toJsonArray(product.getSizes()));
        json.put("colors", toJsonArray(product.getColors()));
        return json;
    }

    private Cart toCart(JSONObject json) {
        return new Cart(
                json.optString("pid"),
                json.optString("pname"),
                json.optString("price"),
                json.optString("quantity"),
                json.optString("discount"),
                json.optString("size"),
                json.optString("color")
        );
    }

    private JSONObject cartToJson(Cart item) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("pid", item.getPid());
        json.put("pname", item.getPname());
        json.put("price", item.getPrice());
        json.put("quantity", item.getQuantity());
        json.put("discount", item.getDiscount() == null ? "" : item.getDiscount());
        json.put("size", item.getSize());
        json.put("color", item.getColor());
        return json;
    }

    private Order toOrder(JSONObject json) throws JSONException {
        Order order = new Order();
        order.setOid(json.optString("oid"));
        order.setName(json.optString("name"));
        order.setPhone(json.optString("phone"));
        order.setAddress(json.optString("address"));
        order.setCity(json.optString("city"));
        order.setDate(json.optString("date"));
        order.setTime(json.optString("time"));
        order.setTotalAmount(json.optString("totalAmount"));
        order.setState(json.optString("state"));
        order.setPaymentMethod(json.optString("paymentMethod", ShopPricing.PAYMENT_COD));
        order.setPromoCode(json.optString("promoCode"));
        order.setSubtotal(json.optInt("subtotal"));
        order.setDiscount(json.optInt("discount"));
        order.setShipping(json.optInt("shipping"));
        order.setVat(json.optInt("vat"));
        List<Cart> items = new ArrayList<Cart>();
        JSONArray products = json.optJSONArray("products");
        if (products != null) {
            for (int i = 0; i < products.length(); i++) {
                items.add(toCart(products.getJSONObject(i)));
            }
        }
        order.setProducts(items);
        return order;
    }

    private JSONObject orderToJson(Order order) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("oid", order.getOid());
        json.put("name", order.getName());
        json.put("phone", order.getPhone());
        json.put("address", order.getAddress());
        json.put("city", order.getCity());
        json.put("date", order.getDate());
        json.put("time", order.getTime());
        json.put("totalAmount", order.getTotalAmount());
        json.put("state", order.getState());
        json.put("paymentMethod", order.getPaymentMethod());
        json.put("promoCode", order.getPromoCode());
        json.put("subtotal", order.getSubtotal());
        json.put("discount", order.getDiscount());
        json.put("shipping", order.getShipping());
        json.put("vat", order.getVat());
        JSONArray products = new JSONArray();
        if (order.getProducts() != null) {
            for (Cart item : order.getProducts()) {
                products.put(cartToJson(item));
            }
        }
        json.put("products", products);
        return json;
    }

    private Promo toPromo(JSONObject json) {
        Promo promo = new Promo();
        promo.setCode(json.optString("code"));
        promo.setType(json.optString("type", Promo.TYPE_PERCENT));
        promo.setValue(json.optInt("value"));
        promo.setActive(json.optBoolean("active", true));
        promo.setLabel(json.optString("label"));
        return promo;
    }

    private JSONObject promoToJson(Promo promo) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("code", promo.getCode());
        json.put("type", promo.getType());
        json.put("value", promo.getValue());
        json.put("active", promo.isActive());
        json.put("label", promo.getLabel());
        return json;
    }

    private Review toReview(JSONObject json) {
        Review review = new Review();
        review.setRid(json.optString("rid"));
        review.setPid(json.optString("pid"));
        review.setPhone(json.optString("phone"));
        review.setUsername(json.optString("username"));
        review.setRating(json.optInt("rating", 5));
        review.setComment(json.optString("comment"));
        review.setDate(json.optString("date"));
        return review;
    }

    private Address toAddress(JSONObject json) {
        return new Address(
                json.optString("id"),
                json.optString("label"),
                json.optString("line"),
                json.optString("city")
        );
    }

    private JSONObject findReview(String phone, String pid) throws JSONException {
        JSONObject table = reviews();
        Iterator<String> keys = table.keys();
        while (keys.hasNext()) {
            JSONObject json = table.getJSONObject(keys.next());
            if (phone.equals(json.optString("phone")) && pid.equals(json.optString("pid"))) {
                return json;
            }
        }
        return null;
    }

    private int quantityForPid(JSONObject userCart, String pid) throws JSONException {
        int total = 0;
        Iterator<String> keys = userCart.keys();
        while (keys.hasNext()) {
            JSONObject item = userCart.getJSONObject(keys.next());
            if (pid.equals(item.optString("pid"))) {
                total += parseQuantity(item.optString("quantity"));
            }
        }
        return total;
    }

    private int quantityForPidInList(List<Cart> items, String pid) {
        int total = 0;
        for (Cart item : items) {
            if (pid.equals(item.getPid())) {
                total += parseQuantity(item.getQuantity());
            }
        }
        return total;
    }

    private void sortProducts(List<Products> products, String sort) {
        final String mode = sort == null ? ProductQuery.SORT_NAME : sort;
        Collections.sort(products, new Comparator<Products>() {
            @Override
            public int compare(Products left, Products right) {
                if (ProductQuery.SORT_PRICE_ASC.equals(mode)) {
                    return parsePrice(left.getPrice()) - parsePrice(right.getPrice());
                }
                if (ProductQuery.SORT_PRICE_DESC.equals(mode)) {
                    return parsePrice(right.getPrice()) - parsePrice(left.getPrice());
                }
                if (ProductQuery.SORT_STOCK.equals(mode)) {
                    return right.getStock() - left.getStock();
                }
                if (ProductQuery.SORT_NEWEST.equals(mode)) {
                    Date leftDate = parseShopDate(left.getDate());
                    Date rightDate = parseShopDate(right.getDate());
                    if (leftDate != null && rightDate != null) {
                        return rightDate.compareTo(leftDate);
                    }
                    return safe(right.getDate()).compareTo(safe(left.getDate()));
                }
                return safe(left.getPname()).compareToIgnoreCase(safe(right.getPname()));
            }
        });
    }

    private static Date parseShopDate(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).parse(value.trim());
        } catch (ParseException e) {
            return null;
        }
    }

    private static JSONArray toJsonArray(List<String> values) {
        JSONArray array = new JSONArray();
        if (values != null) {
            for (String value : values) {
                array.put(value);
            }
        }
        return array;
    }

    private static List<String> toStringList(JSONArray array, List<String> fallback) {
        List<String> result = new ArrayList<String>();
        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                String value = array.optString(i);
                if (!isBlank(value)) {
                    result.add(value);
                }
            }
        }
        if (result.isEmpty() && fallback != null) {
            result.addAll(fallback);
        }
        return result;
    }

    private static String csvCell(String value) {
        String raw = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + raw + "\"";
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String firstNonBlank(String first, String second) {
        if (!isBlank(first)) {
            return first;
        }
        return second;
    }

    public static final class Result<T> {
        public final boolean success;
        public final String message;
        public final T data;

        private Result(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        public static <T> Result<T> ok(T data) {
            return new Result<T>(true, "", data);
        }

        public static <T> Result<T> fail(String message) {
            return new Result<T>(false, message, null);
        }
    }
}
