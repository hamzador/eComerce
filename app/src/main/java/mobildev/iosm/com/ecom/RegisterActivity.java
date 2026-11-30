package mobildev.iosm.com.ecom;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import mobildev.iosm.com.ecom.Model.Users;
import mobildev.iosm.com.ecom.PreValent.PreValent;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class RegisterActivity extends AppCompatActivity {
    private EditText inputUsername, inputPassword, inputPhoneNbr;
    private ProgressDialog loadingBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        Button createAccountBtn = findViewById(R.id.register_btn);
        inputPassword = findViewById(R.id.register_password_input);
        inputUsername = findViewById(R.id.register_username_input);
        inputPhoneNbr = findViewById(R.id.register_nbrPhone_input);
        loadingBar = new ProgressDialog(this);

        createAccountBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createAccount();
            }
        });
    }

    private void createAccount() {
        String username = inputUsername.getText().toString();
        String password = inputPassword.getText().toString();
        String phoneNbr = inputPhoneNbr.getText().toString();

        if (TextUtils.isEmpty(username)) {
            Toast.makeText(this, "Please write your username", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please write your password", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(phoneNbr)) {
            Toast.makeText(this, "Please write your phone number", Toast.LENGTH_SHORT).show();
            return;
        }

        loadingBar.setTitle("Create Account");
        loadingBar.setMessage("Please wait while we create your account.");
        loadingBar.setCanceledOnTouchOutside(false);
        loadingBar.show();

        ShopRepository.Result<Users> result = ShopRepository.get().register(username, phoneNbr, password);
        loadingBar.dismiss();
        if (!result.success) {
            Toast.makeText(this, result.message, Toast.LENGTH_LONG).show();
            return;
        }

        PreValent.CurrentOnLineUser = result.data;
        PreValent.IsAdmin = false;
        Toast.makeText(this, "Congratulations, your account has been created", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
