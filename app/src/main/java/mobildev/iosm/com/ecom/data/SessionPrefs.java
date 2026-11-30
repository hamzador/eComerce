package mobildev.iosm.com.ecom.data;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionPrefs {
    private static final String PREFS = "ecom_session";
    private static final String PHONE = "phone";
    private static final String PASSWORD = "password";
    private static final String ADMIN = "admin";

    private final SharedPreferences prefs;

    public SessionPrefs(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void remember(String phone, String password, boolean admin) {
        prefs.edit()
                .putString(PHONE, phone)
                .putString(PASSWORD, password)
                .putBoolean(ADMIN, admin)
                .apply();
    }

    public void clear() {
        prefs.edit().clear().apply();
    }

    public String phone() {
        return prefs.getString(PHONE, "");
    }

    public String password() {
        return prefs.getString(PASSWORD, "");
    }

    public boolean admin() {
        return prefs.getBoolean(ADMIN, false);
    }
}
