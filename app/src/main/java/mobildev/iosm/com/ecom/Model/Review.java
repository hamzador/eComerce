package mobildev.iosm.com.ecom.Model;

public class Review {
    private String rid;
    private String pid;
    private String phone;
    private String username;
    private int rating = 5;
    private String comment = "";
    private String date = "";

    public Review() {
    }

    public String stars() {
        StringBuilder builder = new StringBuilder();
        int value = Math.max(1, Math.min(5, rating));
        for (int i = 0; i < 5; i++) {
            builder.append(i < value ? "★" : "☆");
        }
        return builder.toString();
    }

    public String getRid() {
        return rid;
    }

    public void setRid(String rid) {
        this.rid = rid;
    }

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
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

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = Math.max(1, Math.min(5, rating));
    }

    public String getComment() {
        return comment == null ? "" : comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getDate() {
        return date == null ? "" : date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
