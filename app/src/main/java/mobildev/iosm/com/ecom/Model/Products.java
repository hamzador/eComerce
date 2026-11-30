package mobildev.iosm.com.ecom.Model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Products {
    private String pname;
    private String description;
    private String price;
    private String image;
    private String category;
    private String pid;
    private String date;
    private String time;
    private int stock = 20;
    private List<String> sizes = new ArrayList<String>();
    private List<String> colors = new ArrayList<String>();
    private String photoUrl = "";

    public Products() {
    }

    public Products(String pname, String description, String price, String image,
                    String category, String pid, String date, String time) {
        this(pname, description, price, image, category, pid, date, time, 20);
    }

    public Products(String pname, String description, String price, String image,
                    String category, String pid, String date, String time, int stock) {
        this.pname = pname;
        this.description = description;
        this.price = price;
        this.image = image;
        this.category = category;
        this.pid = pid;
        this.date = date;
        this.time = time;
        this.stock = stock;
    }

    public String getPname() {
        return pname;
    }

    public void setPname(String pname) {
        this.pname = pname;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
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

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = Math.max(0, stock);
    }

    public boolean isInStock() {
        return stock > 0;
    }

    public List<String> getSizes() {
        return sizes == null ? new ArrayList<String>() : sizes;
    }

    public void setSizes(List<String> sizes) {
        this.sizes = sizes == null ? new ArrayList<String>() : new ArrayList<String>(sizes);
    }

    public List<String> getColors() {
        return colors == null ? new ArrayList<String>() : colors;
    }

    public void setColors(List<String> colors) {
        this.colors = colors == null ? new ArrayList<String>() : new ArrayList<String>(colors);
    }

    public String getPhotoUrl() {
        return photoUrl == null ? "" : photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public static List<String> defaultSizes(String category) {
        if ("shoess".equals(category)) {
            return Arrays.asList("39", "40", "41", "42", "43");
        }
        if ("tshirts".equals(category) || "sports".equals(category)
                || "femaleDresses".equals(category) || "sweather".equals(category)
                || "hats".equals(category)) {
            return Arrays.asList("S", "M", "L", "XL");
        }
        return Arrays.asList("Unique");
    }

    public static List<String> defaultColors(String category) {
        if ("laptops".equals(category) || "mobiles".equals(category)
                || "headphoness".equals(category) || "watches".equals(category)
                || "glasses".equals(category)) {
            return Arrays.asList("Noir", "Argent");
        }
        if ("purses_bags".equals(category)) {
            return Arrays.asList("Camel", "Noir");
        }
        return Arrays.asList("Noir", "Blanc", "Bleu");
    }
}
