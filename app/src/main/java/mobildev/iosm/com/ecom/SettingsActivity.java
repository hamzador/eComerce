package mobildev.iosm.com.ecom;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import de.hdodenhof.circleimageview.CircleImageView;
import mobildev.iosm.com.ecom.Model.Users;
import mobildev.iosm.com.ecom.PreValent.PreValent;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class SettingsActivity extends AppCompatActivity {
    private static final int PICK_IMAGE = 21;
    private CircleImageView profileImage;
    private EditText nameInput, addressInput, phoneInput;
    private String imagePath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!PreValent.requireUser(this)) {
            return;
        }
        setContentView(R.layout.activity_settings);

        profileImage = findViewById(R.id.settings_profile_image);
        nameInput = findViewById(R.id.settings_name);
        addressInput = findViewById(R.id.settings_address);
        phoneInput = findViewById(R.id.settings_phone);
        Button saveBtn = findViewById(R.id.settings_save_btn);

        Users user = PreValent.CurrentOnLineUser;
        imagePath = user.getImage();
        nameInput.setText(user.getUsername());
        addressInput.setText(user.getAddress());
        phoneInput.setText(user.getPhone());
        phoneInput.setEnabled(false);
        ImageBinder.bind(profileImage, imagePath);

        profileImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.setType("image/*");
                startActivityForResult(intent, PICK_IMAGE);
            }
        });

        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Users updated = ShopRepository.get().updateProfile(
                        PreValent.CurrentOnLineUser.getPhone(),
                        nameInput.getText().toString(),
                        addressInput.getText().toString(),
                        imagePath
                );
                if (updated == null) {
                    Toast.makeText(SettingsActivity.this, R.string.empty_products, Toast.LENGTH_SHORT).show();
                    return;
                }
                PreValent.CurrentOnLineUser = updated;
                Toast.makeText(SettingsActivity.this, R.string.profile_updated, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            String copied = ImageBinder.copyToInternal(this, uri, "profiles");
            if (copied != null) {
                imagePath = copied;
                ImageBinder.bind(profileImage, imagePath);
            } else {
                Toast.makeText(this, "Unable to read image", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
