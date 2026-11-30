package mobildev.iosm.com.ecom;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import mobildev.iosm.com.ecom.data.ShopRepository;

public class ForgetPasswordActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forget_password);

        final EditText phoneInput = findViewById(R.id.forget_phone_input);
        final EditText passwordInput = findViewById(R.id.forget_password_input);
        Button resetBtn = findViewById(R.id.forget_reset_btn);

        resetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ShopRepository.Result<Void> result = ShopRepository.get().resetPassword(
                        phoneInput.getText().toString(),
                        passwordInput.getText().toString()
                );
                Toast.makeText(ForgetPasswordActivity.this, result.success
                        ? "Password updated. You can login now."
                        : result.message, Toast.LENGTH_LONG).show();
                if (result.success) {
                    finish();
                }
            }
        });
    }
}
