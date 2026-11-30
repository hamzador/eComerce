package mobildev.iosm.com.ecom.Model;

public class Users {
    private String password;
    private String phone;
    private String username;
    private String address;
    private String image;

    public Users() {
    }

    public Users(String password, String phone, String username) {
        this.password = password;
        this.phone = phone;
        this.username = username;
        this.address = "";
        this.image = "drawable:profile";
    }

    public Users(String password, String phone, String username, String address, String image) {
        this.password = password;
        this.phone = phone;
        this.username = username;
        this.address = address;
        this.image = image;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getAddress() {
        return address == null ? "" : address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getImage() {
        return image == null || image.isEmpty() ? "drawable:profile" : image;
    }

    public void setImage(String image) {
        this.image = image;
    }
}
