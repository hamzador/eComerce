package mobildev.iosm.com.ecom.Model;

public class Address {
    private String id;
    private String label;
    private String line;
    private String city;

    public Address() {
    }

    public Address(String id, String label, String line, String city) {
        this.id = id;
        this.label = label;
        this.line = line;
        this.city = city;
    }

    public String display() {
        String name = label == null || label.trim().isEmpty() ? "Adresse" : label.trim();
        return name + " — " + (line == null ? "" : line) + ", " + (city == null ? "" : city);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLabel() {
        return label == null ? "" : label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getLine() {
        return line == null ? "" : line;
    }

    public void setLine(String line) {
        this.line = line;
    }

    public String getCity() {
        return city == null ? "" : city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}
