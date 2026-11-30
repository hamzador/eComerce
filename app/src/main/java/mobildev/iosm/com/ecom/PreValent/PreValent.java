package mobildev.iosm.com.ecom.PreValent;

import android.app.Activity;
import android.content.Intent;

import mobildev.iosm.com.ecom.MainActivity;
import mobildev.iosm.com.ecom.Model.Users;

public class PreValent {
    public static Users CurrentOnLineUser;
    public static boolean IsAdmin;
    public static final String UserPhoneKey = "UserPhone";
    public static final String UserPasswordKey = "UserPassword";
    public static final String UserIsAdminKey = "UserIsAdmin";

    public static boolean requireUser(Activity activity) {
        if (CurrentOnLineUser == null) {
            Intent intent = new Intent(activity, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(intent);
            activity.finish();
            return false;
        }
        return true;
    }
}
