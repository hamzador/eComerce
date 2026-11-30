package mobildev.iosm.com.ecom.Model;

import java.util.ArrayList;
import java.util.List;

public class Promo {
    public static final String TYPE_PERCENT = "percent";
    public static final String TYPE_AMOUNT = "amount";
    public static final String TYPE_SHIPPING = "shipping";

    private String code = "";
    private String type = TYPE_PERCENT;
    private int value;
    private boolean active = true;
    private String label = "";

    public Promo() {
    }

    public Promo(String code, String type, int value, String label) {
        this.code = code == null ? "" : code.trim().toUpperCase();
        this.type = type;
        this.value = value;
        this.label = label;
        this.active = true;
    }

    public static List<Promo> defaults() {
        List<Promo> list = new ArrayList<Promo>();
        list.add(new Promo("WELCOME10", TYPE_PERCENT, 10, "−10 %"));
        list.add(new Promo("ATLAS50", TYPE_AMOUNT, 50, "−50 DH"));
        list.add(new Promo("LIVRAISON", TYPE_SHIPPING, 0, "Livraison offerte"));
        return list;
    }

    public String describe() {
        if (TYPE_PERCENT.equals(type)) {
            return "Code " + code + " : −" + value + " %";
        }
        if (TYPE_AMOUNT.equals(type)) {
            return "Code " + code + " : −" + value + " DH";
        }
        return "Code " + code + " : frais de port offerts";
    }

    public String getCode() {
        return code == null ? "" : code;
    }

    public void setCode(String code) {
        this.code = code == null ? "" : code.trim().toUpperCase();
    }

    public String getType() {
        return type == null ? TYPE_PERCENT : type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = Math.max(0, value);
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getLabel() {
        return label == null ? "" : label;
    }

    public void setLabel(String label) {
        this.label = label;
    }
}
