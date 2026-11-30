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
                return Result.fail("Please fill name, phone and password");
            }
            String key = phone.trim();
            if (users().has(key) || admins().has(key)) {
                return Result.fail("This phone number already exists");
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
            return Result.fail("Unable to create account");
        }
    }

    public Result<Users> login(String phone, String password, boolean admin) {
        try {
            if (isBlank(phone) || isBlank(password)) {
                return Result.fail("Please write your phone number and password");
            }
            JSONObject table = admin ? admins() : users();
            if (!table.has(phone.trim())) {
                return Result.fail("Account with this phone number does not exist");
            }
            JSONObject user = table.getJSONObject(phone.trim());
            if (!password.equals(user.optString("password"))) {
                return Result.fail("Password is incorrect");
            }
            return Result.ok(toUser(user));
        } catch (JSONException e) {
            return Result.fail("Unable to login");
        }
    }

    public Result<Void> resetPassword(String phone, String newPassword) {
        try {
            if (isBlank(phone) || isBlank(newPassword)) {
                return Result.fail("Please write your phone number and a new password");
            }
            String key = phone.trim();
            JSONObject table;
            if (users().has(key)) {
                table = users();
            } else if (admins().has(key)) {
                table = admins();
            } else {
                return Result.fail("Account with this phone number does not exist");
            }
            table.getJSONObject(key).put("password", newPassword);
            persist();
            return Result.ok(null);
        } catch (JSONException e) {
            return Result.fail("Unable to reset password");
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
                    String needle = query.trim().toLowerCase(Locale.US);
                    String name = safe(product.getPname()).toLowerCase(Locale.US);
                    String description = safe(product.getDescription()).toLowerCase(Locale.US);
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
        try {
            if (product == null || isBlank(product.getPname()) || isBlank(product.getPrice())
                    || isBlank(product.getDescription()) || isBlank(product.getImage())) {
                return Result.fail("Name, description, price and image are required");
            }
            if (isBlank(product.getPid())) {
                product.setPid(String.valueOf(System.currentTimeMillis()));
            }
            products().put(product.getPid(), productToJson(product));
            persist();
            return Result.ok(product);
        } catch (JSONException e) {
            return Result.fail("Unable to save product");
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

    public void addToCart(String phone, Cart item) {
        if (isBlank(phone) || item == null || isBlank(item.getPid())) {
            return;
        }
        try {
            JSONObject userCart = cartFor(phone);
            if (userCart.has(item.getPid())) {
                JSONObject existing = userCart.getJSONObject(item.getPid());
                int quantity = parseQuantity(existing.optString("quantity"))
                        + parseQuantity(item.getQuantity());
                existing.put("quantity", String.valueOf(quantity));
                existing.put("price", item.getPrice());
                existing.put("pname", item.getPname());
            } else {
                userCart.put(item.getPid(), cartToJson(item));
            }
            persist();
        } catch (JSONException ignored) {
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

    public void updateCartQuantity(String phone, String pid, int quantity) {
        try {
            JSONObject userCart = cartFor(phone);
            if (!userCart.has(pid)) {
                return;
            }
            if (quantity <= 0) {
                userCart.remove(pid);
            } else {
                userCart.getJSONObject(pid).put("quantity", String.valueOf(quantity));
            }
            persist();
        } catch (JSONException ignored) {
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

    public static int lineTotal(Cart item) {
        if (item == null) {
            return 0;
        }
        return parsePrice(item.getPrice()) * parseQuantity(item.getQuantity());
    }

    public Result<Order> placeOrder(String phone, String name, String address, String city,
                                    String date, String time) {
        try {
            List<Cart> items = getCart(phone);
            if (items.isEmpty()) {
                return Result.fail("Your cart is empty");
            }
            if (isBlank(name) || isBlank(address) || isBlank(city)) {
                return Result.fail("Please fill name, address and city");
            }
            Order order = new Order();
            order.setOid("O" + System.currentTimeMillis());
            order.setName(name.trim());
            order.setPhone(phone);
            order.setAddress(address.trim());
            order.setCity(city.trim());
            order.setDate(date);
            order.setTime(time);
            order.setTotalAmount(String.valueOf(cartTotal(phone)));
            order.setState(Order.STATE_NOT_SHIPPED);
            order.setProducts(new ArrayList<Cart>(items));
            orders().put(order.getOid(), orderToJson(order));
            carts().put(phone, new JSONObject());
            persist();
            return Result.ok(order);
        } catch (JSONException e) {
            return Result.fail("Unable to place order");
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
        List<Order> result = new ArrayList<Order>();
        try {
            JSONObject table = orders();
            Iterator<String> keys = table.keys();
            while (keys.hasNext()) {
                result.add(toOrder(table.getJSONObject(keys.next())));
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
        try {
            if (oid == null || !orders().has(oid)) {
                return false;
            }
            orders().getJSONObject(oid).put("state", Order.STATE_SHIPPED);
            persist();
            return true;
        } catch (JSONException e) {
            return false;
        }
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
        addSeed(products, "p1", "Classic Cotton Tee", "Soft everyday t-shirt", "149", "tshirts", "tshirts");
        addSeed(products, "p2", "Training Jersey", "Breathable sports shirt", "199", "sports", "sports");
        addSeed(products, "p3", "Summer Dress", "Light floral dress", "299", "femaleDresses", "female_dresses");
        addSeed(products, "p4", "Knit Sweater", "Warm knitted sweater", "249", "sweather", "sweather");
        addSeed(products, "p5", "Urban Sunglasses", "UV protection glasses", "129", "glasses", "glasses");
        addSeed(products, "p6", "Leather Tote", "Daily leather bag", "349", "purses_bags", "purses_bags");
        addSeed(products, "p7", "Baseball Cap", "Adjustable cotton cap", "89", "hats", "hats");
        addSeed(products, "p8", "City Sneakers", "Comfortable walking shoes", "399", "shoess", "shoess");
        addSeed(products, "p9", "Wireless Headphones", "Bluetooth over-ear headset", "459", "headphoness", "headphoness");
        addSeed(products, "p10", "14 Inch Notebook", "Everyday laptop", "4999", "laptops", "laptops");
        addSeed(products, "p11", "Analog Watch", "Classic wrist watch", "279", "watches", "watches");
        addSeed(products, "p12", "Smartphone X", "6.5 inch dual SIM phone", "3299", "mobiles", "mobiles");
    }

    private void addSeed(JSONObject products, String pid, String name, String description,
                         String price, String category, String drawable) throws JSONException {
        JSONObject product = new JSONObject();
        product.put("pid", pid);
        product.put("pname", name);
        product.put("description", description);
        product.put("price", price);
        product.put("image", "drawable:" + drawable);
        product.put("category", category);
        product.put("date", "01/01/2026");
        product.put("time", "10:00:00");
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
