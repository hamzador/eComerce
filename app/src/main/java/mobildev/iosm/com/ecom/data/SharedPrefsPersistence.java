package mobildev.iosm.com.ecom.data;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefsPersistence implements Persistence {
    private static final String PREFS = "ecom_shop_store";
    private static final String KEY = "shop_db";
    private final SharedPreferences prefs;

    public SharedPrefsPersistence(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    @Override
    public String load() {
        return prefs.getString(KEY, "");
    }

    @Override
    public void save(String payload) {
        prefs.edit().putString(KEY, payload == null ? "" : payload).apply();
    }
}
