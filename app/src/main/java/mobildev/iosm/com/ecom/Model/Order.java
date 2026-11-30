package mobildev.iosm.com.ecom.Model;

import java.util.ArrayList;
import java.util.List;

public class Order {
    public static final String STATE_NOT_SHIPPED = "Not Shipped";
    public static final String STATE_SHIPPED = "Shipped";

    private String oid;
    private String name;
    private String phone;
    private String address;
    private String city;
    private String date;
    private String time;
    private String totalAmount;
    private String state;
    private List<Cart> products = new ArrayList<Cart>();

    public Order() {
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
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public List<Cart> getProducts() {
        return products;
    }

    public void setProducts(List<Cart> products) {
        this.products = products == null ? new ArrayList<Cart>() : products;
    }
}
