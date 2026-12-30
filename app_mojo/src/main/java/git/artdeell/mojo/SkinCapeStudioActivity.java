package git.artdeell.mojo;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class SkinCapeStudioActivity extends AppCompatActivity {
    private ImageView preview;
    private TextView status;
    private boolean selectingSkin;
    private ActivityResultLauncher<String[]> imagePicker;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        imagePicker = registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if (uri != null) importImage(uri, selectingSkin);
        });
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(Color.rgb(16, 25, 48));
        TextView title = new TextView(this);
        title.setText(R.string.skin_cape_studio_title);
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        root.addView(title);
        status = new TextView(this);
        status.setTextColor(Color.LTGRAY);
        status.setText(R.string.skin_cape_not_selected);
        root.addView(status);
        preview = new ImageView(this);
        preview.setAdjustViewBounds(true);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        imageParams.setMargins(0, 20, 0, 20);
        root.addView(preview, imageParams);
        Button skin = new Button(this);
        skin.setText(R.string.skin_cape_pick_skin);
        skin.setOnClickListener(v -> { selectingSkin = true; imagePicker.launch(new String[]{"image/png"}); });
        root.addView(skin);
        Button showSkin = new Button(this);
        showSkin.setText(R.string.skin_cape_show_skin);
        showSkin.setOnClickListener(v -> loadSaved("skin.png"));
        root.addView(showSkin);
        Button cape = new Button(this);
        cape.setText(R.string.skin_cape_pick_cape);
        cape.setOnClickListener(v -> { selectingSkin = false; imagePicker.launch(new String[]{"image/png"}); });
        root.addView(cape);
        Button showCape = new Button(this);
        showCape.setText(R.string.skin_cape_show_cape);
        showCape.setOnClickListener(v -> loadSaved("cape.png"));
        root.addView(showCape);
        TextView note = new TextView(this);
        note.setText(R.string.skin_cape_note);
        note.setTextColor(Color.LTGRAY);
        note.setPadding(0, 12, 0, 0);
        root.addView(note);
        setContentView(root);
        loadSaved("skin.png");
    }

    private void importImage(Uri uri, boolean skin) {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            if (bitmap == null) throw new IllegalArgumentException();
            boolean valid = skin
                    ? ((bitmap.getWidth() == 64 && bitmap.getHeight() == 64) ||
                       (bitmap.getWidth() == 64 && bitmap.getHeight() == 32))
                    : (bitmap.getWidth() == 64 && bitmap.getHeight() == 32);
            if (!valid) {
                Toast.makeText(this, skin ? R.string.skin_cape_invalid_skin : R.string.skin_cape_invalid_cape,
                        Toast.LENGTH_LONG).show();
                bitmap.recycle();
                return;
            }
            File dir = new File(getFilesDir(), "mobile-client-appearance");
            if (!dir.exists() && !dir.mkdirs()) throw new IllegalStateException();
            String name = skin ? "skin.png" : "cape.png";
            File target = new File(dir, name);
            try (FileOutputStream out = new FileOutputStream(target)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            }
            preview.setImageBitmap(bitmap);
            status.setText(getString(R.string.skin_cape_saved, name));
        } catch (Exception e) {
            Toast.makeText(this, R.string.skin_cape_not_selected, Toast.LENGTH_LONG).show();
        }
    }

    private void loadSaved(String name) {
        File file = new File(new File(getFilesDir(), "mobile-client-appearance"), name);
        if (file.isFile()) {
            Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
            if (bitmap != null) {
                preview.setImageBitmap(bitmap);
                status.setText(getString(R.string.skin_cape_saved, name));
            } else {
                status.setText(R.string.skin_cape_not_selected);
            }
        }
    }
}
