package mobildev.iosm.com.ecom;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import mobildev.iosm.com.ecom.Model.Users;
import mobildev.iosm.com.ecom.PreValent.PreValent;
import mobildev.iosm.com.ecom.data.SessionPrefs;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class LoginActivity extends AppCompatActivity {
    private EditText inputPhoneNbr, inputPassword;
    private Button loginBtn;
    private ProgressDialog loadingBar;
    private CheckBox checkBoxRememberMe;
    private TextView adminLink, notAdminLink;
    private boolean adminMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        loginBtn = findViewById(R.id.login_btn);
        inputPassword = findViewById(R.id.login_password_input);
        inputPhoneNbr = findViewById(R.id.login_nbrPhone_input);
        notAdminLink = findViewById(R.id.not_admin_panel_link);
        adminLink = findViewById(R.id.admin_panel_link);
        checkBoxRememberMe = findViewById(R.id.remember_me_chk);
        TextView forgetPassword = findViewById(R.id.link_forget_password);
        loadingBar = new ProgressDialog(this);

        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUsers();
            }
        });
        adminLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginBtn.setText("Login Admin");
                adminLink.setVisibility(View.INVISIBLE);
                notAdminLink.setVisibility(View.VISIBLE);
                adminMode = true;
            }
        });
        notAdminLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginBtn.setText("Login");
                adminLink.setVisibility(View.VISIBLE);
                notAdminLink.setVisibility(View.INVISIBLE);
                adminMode = false;
            }
        });
        forgetPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, ForgetPasswordActivity.class));
            }
        });
    }

    private void loginUsers() {
        String password = inputPassword.getText().toString();
        String phoneNbr = inputPhoneNbr.getText().toString();

        if (TextUtils.isEmpty(phoneNbr)) {
            Toast.makeText(this, "Please write your phone number", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please write your password", Toast.LENGTH_SHORT).show();
            return;
        }

        loadingBar.setTitle("Login Account");
        loadingBar.setMessage("Please wait while we check the credentials.");
        loadingBar.setCanceledOnTouchOutside(false);
        loadingBar.show();

        ShopRepository.Result<Users> result = ShopRepository.get().login(phoneNbr.trim(), password, adminMode);
        loadingBar.dismiss();
        if (!result.success) {
            Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
            return;
        }

        PreValent.CurrentOnLineUser = result.data;
        PreValent.IsAdmin = adminMode;
        if (checkBoxRememberMe.isChecked()) {
            new SessionPrefs(this).remember(phoneNbr.trim(), password, adminMode);
        } else {
            new SessionPrefs(this).clear();
        }

        Toast.makeText(this, adminMode ? "Welcome Admin" : "Logged in successfully", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, adminMode ? AdminCategoryActivity.class : HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
