package mobildev.iosm.com.ecom.Model;

import java.util.ArrayList;
import java.util.List;

public class Order {
    public static final String STATE_PENDING = "pending";
    public static final String STATE_SHIPPED = "shipped";
    public static final String STATE_DELIVERED = "delivered";
    public static final String STATE_NOT_SHIPPED = STATE_PENDING;

    public static final String PAYMENT_COD = "cod";

    private String oid;
    private String name;
    private String phone;
    private String address;
    private String city;
    private String date;
    private String time;
    private String totalAmount;
    private String state;
    private String paymentMethod = PAYMENT_COD;
    private String promoCode = "";
    private int subtotal;
    private int discount;
    private int shipping;
    private int vat;
    private List<Cart> products = new ArrayList<Cart>();

    public Order() {
    }

    public static String normalizeState(String raw) {
        if (raw == null) {
            return STATE_PENDING;
        }
        if ("Not Shipped".equalsIgnoreCase(raw) || "en attente".equalsIgnoreCase(raw)) {
            return STATE_PENDING;
        }
        if ("Shipped".equalsIgnoreCase(raw) || "expédiée".equalsIgnoreCase(raw)
                || "expediee".equalsIgnoreCase(raw)) {
            return STATE_SHIPPED;
        }
        if ("Delivered".equalsIgnoreCase(raw) || "livrée".equalsIgnoreCase(raw)
                || "livree".equalsIgnoreCase(raw)) {
            return STATE_DELIVERED;
        }
        return raw;
    }

    public String labelFr() {
        String normalized = normalizeState(state);
        if (STATE_SHIPPED.equals(normalized)) {
            return "Expédiée";
        }
        if (STATE_DELIVERED.equals(normalized)) {
            return "Livrée";
        }
        return "En attente";
    }

    public String paymentLabelFr() {
        return "Paiement à la livraison";
    }

    public String getOid() {
        return oid;
    }

    public void setOid(String oid) {
        this.oid = oid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(String totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getState() {
        return normalizeState(state);
    }

    public void setState(String state) {
        this.state = normalizeState(state);
    }

    public String getPaymentMethod() {
        return paymentMethod == null || paymentMethod.isEmpty() ? PAYMENT_COD : paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPromoCode() {
        return promoCode == null ? "" : promoCode;
    }

    public void setPromoCode(String promoCode) {
        this.promoCode = promoCode;
    }

    public int getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(int subtotal) {
        this.subtotal = subtotal;
    }

    public int getDiscount() {
        return discount;
    }

    public void setDiscount(int discount) {
        this.discount = discount;
    }

    public int getShipping() {
        return shipping;
    }

    public void setShipping(int shipping) {
        this.shipping = shipping;
    }

    public int getVat() {
        return vat;
    }

    public void setVat(int vat) {
        this.vat = vat;
    }

    public List<Cart> getProducts() {
        return products;
    }

    public void setProducts(List<Cart> products) {
        this.products = products == null ? new ArrayList<Cart>() : products;
    }
}
