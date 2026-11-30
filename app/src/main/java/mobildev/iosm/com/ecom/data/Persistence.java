package mobildev.iosm.com.ecom.data;

public interface Persistence {
    String load();

    void save(String payload);
}
