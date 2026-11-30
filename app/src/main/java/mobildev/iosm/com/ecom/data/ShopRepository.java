package mobildev.iosm.com.ecom.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import mobildev.iosm.com.ecom.Model.Cart;
import mobildev.iosm.com.ecom.Model.Order;
import mobildev.iosm.com.ecom.Model.Products;
import mobildev.iosm.com.ecom.Model.Users;

public class ShopRepository {
    public static final String DEMO_USER_PHONE = "0612345678";
    public static final String DEMO_USER_PASSWORD = "user123";
    public static final String DEMO_ADMIN_PHONE = "0000";
    public static final String DEMO_ADMIN_PASSWORD = "admin";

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
        return getProducts(null, null);
    }

    public List<Products> getProducts(String category, String query) {
        List<Products> result = new ArrayList<Products>();
        try {
            JSONObject table = products();
            Iterator<String> keys = table.keys();
            while (keys.hasNext()) {
                Products product = toProduct(table.getJSONObject(keys.next()));
                if (category != null && !category.trim().isEmpty()
                        && !category.equalsIgnoreCase(product.getCategory())) {
                    continue;
                }
                if (query != null && !query.trim().isEmpty()) {
                    String needle = query.trim().toLowerCase(Locale.FRENCH);
                    String name = safe(product.getPname()).toLowerCase(Locale.FRENCH);
                    String description = safe(product.getDescription()).toLowerCase(Locale.FRENCH);
                    if (!name.contains(needle) && !description.contains(needle)) {
                        continue;
                    }
                }
                result.add(product);
            }
        } catch (JSONException ignored) {
        }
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

    public Result<Void> addToCart(String phone, Cart item) {
        if (isBlank(phone) || item == null || isBlank(item.getPid())) {
            return Result.fail("Produit invalide");
        }
        try {
            Products product = getProduct(item.getPid());
            if (product == null) {
                return Result.fail("Produit introuvable");
            }
            JSONObject userCart = cartFor(phone);
            int already = 0;
            if (userCart.has(item.getPid())) {
                already = parseQuantity(userCart.getJSONObject(item.getPid()).optString("quantity"));
            }
            int requested = parseQuantity(item.getQuantity());
            int next = already + requested;
            if (product.getStock() <= 0) {
                return Result.fail("Rupture de stock");
            }
            if (next > product.getStock()) {
                return Result.fail("Stock insuffisant (" + product.getStock() + " disponible(s))");
            }
            if (userCart.has(item.getPid())) {
                JSONObject existing = userCart.getJSONObject(item.getPid());
                existing.put("quantity", String.valueOf(next));
                existing.put("price", item.getPrice());
                existing.put("pname", item.getPname());
            } else {
                userCart.put(item.getPid(), cartToJson(item));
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

    public Result<Void> updateCartQuantity(String phone, String pid, int quantity) {
        try {
            JSONObject userCart = cartFor(phone);
            if (!userCart.has(pid)) {
                return Result.fail("Article introuvable dans le panier");
            }
            if (quantity <= 0) {
                userCart.remove(pid);
                persist();
                return Result.ok(null);
            }
            Products product = getProduct(pid);
            if (product != null && quantity > product.getStock()) {
                return Result.fail("Stock insuffisant (" + product.getStock() + " disponible(s))");
            }
            userCart.getJSONObject(pid).put("quantity", String.valueOf(quantity));
            persist();
            return Result.ok(null);
        } catch (JSONException e) {
            return Result.fail("Impossible de modifier la quantité");
        }
    }

    public void removeFromCart(String phone, String pid) {
        try {
            cartFor(phone).remove(pid);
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
        return ShopPricing.quote(cartTotal(phone), promoCode);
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
                int needed = parseQuantity(item.getQuantity());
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
        int total = 0;
        if (isBlank(date)) {
            return 0;
        }
        for (Order order : getAllOrders()) {
            if (date.equals(order.getDate())) {
                total += parsePrice(order.getTotalAmount());
            }
        }
        return total;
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

            JSONObject demoUser = new JSONObject();
            demoUser.put("username", "Hamza");
            demoUser.put("phone", DEMO_USER_PHONE);
            demoUser.put("password", DEMO_USER_PASSWORD);
            demoUser.put("address", "12 Rue Atlas, Casablanca");
            demoUser.put("image", "drawable:profile");
            root.getJSONObject("users").put(DEMO_USER_PHONE, demoUser);

            JSONObject demoAdmin = new JSONObject();
            demoAdmin.put("username", "Admin");
            demoAdmin.put("phone", DEMO_ADMIN_PHONE);
            demoAdmin.put("password", DEMO_ADMIN_PASSWORD);
            demoAdmin.put("address", "");
            demoAdmin.put("image", "drawable:profile");
            root.getJSONObject("admins").put(DEMO_ADMIN_PHONE, demoAdmin);

            seedProducts(root.getJSONObject("products"));
            return root;
        } catch (JSONException e) {
            return new JSONObject();
        }
    }

    private void seedProducts(JSONObject products) throws JSONException {
        addSeed(products, "p1", "Tee-shirt coton classique", "Tee-shirt du quotidien, coton doux", "149", "tshirts", "tshirts", 30);
        addSeed(products, "p2", "Maillot d'entraînement", "Maillot respirant pour le sport", "199", "sports", "sports", 20);
        addSeed(products, "p3", "Robe d'été", "Robe légère à motif floral", "299", "femaleDresses", "female_dresses", 15);
        addSeed(products, "p4", "Pull en maille", "Pull chaud en maille", "249", "sweather", "sweather", 12);
        addSeed(products, "p5", "Lunettes urbaines", "Lunettes avec protection UV", "129", "glasses", "glasses", 10);
        addSeed(products, "p6", "Sac cabas en cuir", "Sac cabas pour tous les jours", "349", "purses_bags", "purses_bags", 8);
        addSeed(products, "p7", "Casquette", "Casquette coton réglable", "89", "hats", "hats", 6);
        addSeed(products, "p8", "Baskets ville", "Baskets confortables pour marcher", "399", "shoess", "shoess", 10);
        addSeed(products, "p9", "Casque sans fil", "Casque Bluetooth circum-aural", "459", "headphoness", "headphoness", 7);
        addSeed(products, "p10", "Ordinateur 14 pouces", "Portable du quotidien", "4999", "laptops", "laptops", 4);
        addSeed(products, "p11", "Montre analogique", "Montre classique", "279", "watches", "watches", 9);
        addSeed(products, "p12", "Smartphone X", "Téléphone 6,5 pouces dual SIM", "3299", "mobiles", "mobiles", 5);
    }

    private void addSeed(JSONObject products, String pid, String name, String description,
                         String price, String category, String drawable, int stock) throws JSONException {
        JSONObject product = new JSONObject();
        product.put("pid", pid);
        product.put("pname", name);
        product.put("description", description);
        product.put("price", price);
        product.put("image", "drawable:" + drawable);
        product.put("category", category);
        product.put("date", "01/01/2026");
        product.put("time", "10:00:00");
        product.put("stock", stock);
        products.put(pid, product);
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

    private JSONObject cartFor(String phone) throws JSONException {
        JSONObject table = carts();
        if (!table.has(phone)) {
            table.put(phone, new JSONObject());
        }
        return table.getJSONObject(phone);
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
        return json;
    }

    private Cart toCart(JSONObject json) {
        return new Cart(
                json.optString("pid"),
                json.optString("pname"),
                json.optString("price"),
                json.optString("quantity"),
                json.optString("discount")
        );
    }

    private JSONObject cartToJson(Cart item) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("pid", item.getPid());
        json.put("pname", item.getPname());
        json.put("price", item.getPrice());
        json.put("quantity", item.getQuantity());
        json.put("discount", item.getDiscount() == null ? "" : item.getDiscount());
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
