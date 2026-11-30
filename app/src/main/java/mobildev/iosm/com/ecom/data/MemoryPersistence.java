package mobildev.iosm.com.ecom.data;

public class MemoryPersistence implements Persistence {
    private String payload = "";

    @Override
    public String load() {
        return payload;
    }

    @Override
    public void save(String payload) {
        this.payload = payload == null ? "" : payload;
    }
}
