package mobildev.iosm.com.ecom;

import android.content.Context;
import android.net.Uri;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public final class ImageBinder {
    private ImageBinder() {
    }

    public static void bind(ImageView view, String image) {
        if (view == null) {
            return;
        }
        if (image == null || image.trim().isEmpty()) {
            view.setImageResource(R.drawable.select_product_image);
            return;
        }
        if (image.startsWith("drawable:")) {
            String name = image.substring("drawable:".length());
            int id = view.getResources().getIdentifier(name, "drawable", view.getContext().getPackageName());
            view.setImageResource(id != 0 ? id : R.drawable.select_product_image);
            return;
        }
        File file = new File(image);
        if (file.exists()) {
            view.setImageURI(Uri.fromFile(file));
        } else {
            view.setImageResource(R.drawable.select_product_image);
        }
    }

    public static String copyToInternal(Context context, Uri uri, String folder) {
        if (context == null || uri == null) {
            return null;
        }
        InputStream input = null;
        OutputStream output = null;
        try {
            File dir = new File(context.getFilesDir(), folder);
            if (!dir.exists() && !dir.mkdirs()) {
                return null;
            }
            File dest = new File(dir, System.currentTimeMillis() + ".jpg");
            input = context.getContentResolver().openInputStream(uri);
            if (input == null) {
                return null;
            }
            output = new FileOutputStream(dest);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            output.flush();
            return dest.getAbsolutePath();
        } catch (Exception e) {
            return null;
        } finally {
            try {
                if (input != null) {
                    input.close();
                }
            } catch (Exception ignored) {
            }
            try {
                if (output != null) {
                    output.close();
                }
            } catch (Exception ignored) {
            }
        }
    }
}
