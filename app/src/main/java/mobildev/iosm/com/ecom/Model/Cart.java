package mobildev.iosm.com.ecom.Model;

public class Cart {

    private String pid, pname, price, quantity, discount, size, color;

    public Cart() {
    }

    public Cart(String pid, String pname, String price, String quantity, String discount) {
        this(pid, pname, price, quantity, discount, "", "");
    }

    public Cart(String pid, String pname, String price, String quantity, String discount,
                String size, String color) {
        this.pid = pid;
        this.pname = pname;
        this.price = price;
        this.quantity = quantity;
        this.discount = discount;
        this.size = size;
        this.color = color;
    }

    public String lineKey() {
        return (pid == null ? "" : pid) + "|" + getSize() + "|" + getColor();
    }

    public String variantLabel() {
        StringBuilder builder = new StringBuilder();
        if (getSize().length() > 0 && !"Unique".equalsIgnoreCase(getSize())) {
            builder.append("Taille ").append(getSize());
        }
        if (getColor().length() > 0) {
            if (builder.length() > 0) {
                builder.append(" · ");
            }
            builder.append(getColor());
        }
        return builder.toString();
    }

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public String getPname() {
        return pname;
    }

    public void setPname(String pname) {
        this.pname = pname;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public String getDiscount() {
        return discount;
    }

    public void setDiscount(String discount) {
        this.discount = discount;
    }

    public String getSize() {
        return size == null ? "" : size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getColor() {
        return color == null ? "" : color;
    }

    public void setColor(String color) {
        this.color = color;
    }
}
