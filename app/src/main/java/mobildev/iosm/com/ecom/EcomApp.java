package mobildev.iosm.com.ecom;

import android.app.Application;

import mobildev.iosm.com.ecom.data.SharedPrefsPersistence;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class EcomApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ShopRepository.init(new SharedPrefsPersistence(this));
    }
}
