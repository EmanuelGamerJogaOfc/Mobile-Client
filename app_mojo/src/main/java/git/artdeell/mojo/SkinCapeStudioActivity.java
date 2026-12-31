package git.artdeell.mojo;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.ScrollView;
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
    private TextView cosmeticStatus;
    private boolean selectingSkin;
    private ActivityResultLauncher<String[]> imagePicker;
    private Spinner categoryPicker;
    private Spinner cosmeticPicker;

    private final String[] categories = {"Capas", "Asas", "Chapéus", "Acessórios", "Partículas"};
    private final String[][] cosmetics = {
        {"Capa clássica", "Capa rubi", "Capa safira", "Capa esmeralda", "Capa solar", "Capa lunar", "Capa nebula", "Capa pixel", "Capa real", "Capa fantasma", "Capa magma", "Capa oceano", "Capa floresta", "Capa arco-íris", "Capa comemorativa"},
        {"Asas angelicais", "Asas sombrias", "Asas de fogo", "Asas de gelo", "Asas mecânicas", "Asas de cristal", "Asas solares", "Asas lunares", "Asas espectrais", "Asas pixel", "Asas de néon", "Asas da natureza", "Asas cósmicas", "Asas douradas", "Asas comemorativas"},
        {"Coroa real", "Boné urbano", "Capuz", "Chapéu de mago", "Capacete espacial", "Orelhas de gato", "Chifres", "Tiara", "Cartola", "Capacete medieval", "Gorro", "Máscara superior", "Halo", "Chapéu pixel", "Chapéu comemorativo"},
        {"Óculos", "Cachecol", "Mochila", "Fone gamer", "Máscara", "Colar", "Ombreira", "Broche", "Rádio", "Mini mascote", "Luvas", "Cinto", "Emblema MC", "Acessório cósmico", "Acessório comemorativo"},
        {"Partículas azuis", "Partículas vermelhas", "Partículas verdes", "Partículas douradas", "Partículas roxas", "Estrelas", "Corações", "Neve", "Chamas", "Bolhas", "Folhas", "Faíscas", "Portal", "Arco-íris", "Partículas comemorativas"}
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) selectingSkin = state.getBoolean("selectingSkin");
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

        TextView catalogTitle = new TextView(this);
        catalogTitle.setText(R.string.cosmetic_catalog_title);
        catalogTitle.setTextColor(Color.WHITE);
        catalogTitle.setTextSize(20);
        catalogTitle.setPadding(0, 18, 0, 8);
        root.addView(catalogTitle);

        categoryPicker = new Spinner(this);
        categoryPicker.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories));
        root.addView(categoryPicker);
        cosmeticPicker = new Spinner(this);
        cosmeticPicker.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, cosmetics[0]));
        root.addView(cosmeticPicker);
        categoryPicker.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                cosmeticPicker.setAdapter(new ArrayAdapter<>(SkinCapeStudioActivity.this, android.R.layout.simple_spinner_dropdown_item, cosmetics[position]));
                String saved = getPreferences(MODE_PRIVATE).getString("cosmetic_" + position, "");
                if (!saved.isEmpty()) {
                    for (int i = 0; i < cosmetics[position].length; i++) {
                        if (cosmetics[position][i].equals(saved)) { cosmeticPicker.setSelection(i); break; }
                    }
                }
                updateCosmeticStatus();
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        cosmeticPicker.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) { updateCosmeticStatus(); }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        Button saveCosmetic = new Button(this);
        saveCosmetic.setText(R.string.cosmetic_save_selection);
        saveCosmetic.setOnClickListener(v -> {
            int category = categoryPicker.getSelectedItemPosition();
            String item = (String) cosmeticPicker.getSelectedItem();
            getPreferences(MODE_PRIVATE).edit().putString("cosmetic_" + category, item).apply();
            updateCosmeticStatus();
            Toast.makeText(this, R.string.cosmetic_saved, Toast.LENGTH_SHORT).show();
        });
        root.addView(saveCosmetic);
        cosmeticStatus = new TextView(this);
        cosmeticStatus.setTextColor(Color.LTGRAY);
        cosmeticStatus.setPadding(0, 4, 0, 8);
        root.addView(cosmeticStatus);
        TextView limitation = new TextView(this);
        limitation.setText(R.string.cosmetic_catalog_note);
        limitation.setTextColor(Color.LTGRAY);
        root.addView(limitation);

        status = new TextView(this);
        status.setTextColor(Color.LTGRAY);
        status.setText(R.string.skin_cape_not_selected);
        root.addView(status);
        preview = new ImageView(this);
        preview.setAdjustViewBounds(true);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int previewHeight = (int) (180 * getResources().getDisplayMetrics().density + 0.5f);
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, previewHeight);
        imageParams.setMargins(0, 12, 0, 12);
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
        note.setPadding(0, 8, 0, 0);
        root.addView(note);
        ScrollView scroll = new ScrollView(this);\n        scroll.setFillViewport(true);\n        scroll.setVerticalScrollBarEnabled(true);\n        scroll.addView(root, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));\n        setContentView(scroll);
        loadSaved("skin.png");
        updateCosmeticStatus();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean("selectingSkin", selectingSkin);
    }

    private void updateCosmeticStatus() {
        if (cosmeticStatus == null || categoryPicker == null || cosmeticPicker == null) return;
        int category = categoryPicker.getSelectedItemPosition();
        String selected = (String) cosmeticPicker.getSelectedItem();
        String saved = getPreferences(MODE_PRIVATE).getString("cosmetic_" + category, "");
        cosmeticStatus.setText(getString(R.string.cosmetic_selected_status, selected == null ? "" : selected,
                saved.isEmpty() ? getString(R.string.cosmetic_none_saved) : saved));
    }

    private void importImage(Uri uri, boolean skin) {
        try (InputStream boundsStream = getContentResolver().openInputStream(uri);
             InputStream in = getContentResolver().openInputStream(uri)) {
            if (boundsStream == null || in == null) throw new IllegalArgumentException();
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(boundsStream, null, bounds);
            if (bounds.outWidth > 64 || bounds.outHeight > 64) {
                Toast.makeText(this, skin ? R.string.skin_cape_invalid_skin : R.string.skin_cape_invalid_cape, Toast.LENGTH_LONG).show();
                return;
            }
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            if (bitmap == null) throw new IllegalArgumentException();
            boolean valid = skin
                    ? ((bitmap.getWidth() == 64 && bitmap.getHeight() == 64) || (bitmap.getWidth() == 64 && bitmap.getHeight() == 32))
                    : (bitmap.getWidth() == 64 && bitmap.getHeight() == 32);
            if (!valid) {
                Toast.makeText(this, skin ? R.string.skin_cape_invalid_skin : R.string.skin_cape_invalid_cape, Toast.LENGTH_LONG).show();
                bitmap.recycle();
                return;
            }
            File dir = new File(getFilesDir(), "mobile-client-appearance");
            if (!dir.exists() && !dir.mkdirs()) throw new IllegalStateException();
            String name = skin ? "skin.png" : "cape.png";
            File target = new File(dir, name);
            try (FileOutputStream out = new FileOutputStream(target)) {
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) throw new IllegalStateException();
            }
            if (!skin) copyCapeToGame(bitmap);
            preview.setImageBitmap(bitmap);
            status.setText(getString(R.string.skin_cape_saved, name));
        } catch (Exception e) {
            Toast.makeText(this, R.string.skin_cape_not_selected, Toast.LENGTH_LONG).show();
        }
    }

    /** Copies an imported cape to the selected Minecraft instance for the 1.8.9 cape mod. */
    private void copyCapeToGame(Bitmap bitmap) throws java.io.IOException {
        git.artdeell.mojo.instances.Instance instance =
                git.artdeell.mojo.instances.Instances.loadSelectedInstance();
        if (instance == null) return;
        File dir = new File(instance.getGameDirectory(), "mobileclient");
        if (!dir.exists() && !dir.mkdirs()) throw new java.io.IOException("Could not create cape folder");
        try (FileOutputStream out = new FileOutputStream(new File(dir, "cape.png"))) {
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                throw new java.io.IOException("Could not save cape");
            }
        }
    }

    private void loadSaved(String name) {
        File file = new File(new File(getFilesDir(), "mobile-client-appearance"), name);
        if (file.isFile()) {
            Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
            if (bitmap != null) {
                preview.setImageBitmap(bitmap);
                status.setText(getString(R.string.skin_cape_saved, name));
            } else status.setText(R.string.skin_cape_not_selected);
        }
    }
}
