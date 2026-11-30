package mobildev.iosm.com.ecom;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import mobildev.iosm.com.ecom.Model.Users;
import mobildev.iosm.com.ecom.PreValent.PreValent;
import mobildev.iosm.com.ecom.data.SessionPrefs;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button joinBtn = findViewById(R.id.join_btn);
        Button loginBtn = findViewById(R.id.main_login_btn);

        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            }
        });
        joinBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, RegisterActivity.class));
            }
        });

        SessionPrefs session = new SessionPrefs(this);
        if (!TextUtils.isEmpty(session.phone()) && !TextUtils.isEmpty(session.password())) {
            ProgressDialog loadingBar = new ProgressDialog(this);
            loadingBar.setTitle("Already Logged In");
            loadingBar.setMessage("Please wait ...");
            loadingBar.setCanceledOnTouchOutside(false);
            loadingBar.show();
            ShopRepository.Result<Users> result = ShopRepository.get()
                    .login(session.phone(), session.password(), session.admin());
            loadingBar.dismiss();
            if (result.success) {
                PreValent.CurrentOnLineUser = result.data;
                PreValent.IsAdmin = session.admin();
                Class<?> target = session.admin() ? AdminCategoryActivity.class : HomeActivity.class;
                startActivity(new Intent(MainActivity.this, target));
                finish();
            } else {
                session.clear();
                Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
            }
        }
    }
}
