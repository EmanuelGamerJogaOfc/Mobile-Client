package git.artdeell.mojo.fragments;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.InputStream;
import java.io.OutputStream;

import com.kdt.mcgui.ProgressLayout;

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.authenticator.accounts.Accounts;
import git.artdeell.mojo.progresskeeper.ProgressKeeper;

public class SelectAuthFragment extends Fragment {
    public static final String TAG = "AUTH_SELECT_FRAGMENT";

    private final ActivityResultLauncher<String> exportProfile =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("application/json"),
                    this::writeOfflineProfile);
    private final ActivityResultLauncher<String[]> importProfile =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(),
                    this::readOfflineProfile);

    public SelectAuthFragment(){
        super(R.layout.fragment_select_auth_method);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Button mMicrosoftButton = view.findViewById(R.id.button_microsoft_authentication);
        Button mLocalButton = view.findViewById(R.id.button_local_authentication);
        Button mElyByButton = view.findViewById(R.id.button_elyby_authentication);

        mMicrosoftButton.setOnClickListener(v -> launchAuthFragment(MicrosoftLoginFragment.class, MicrosoftLoginFragment.TAG));
        mLocalButton.setOnClickListener(v -> launchAuthFragment(LocalLoginFragment.class, LocalLoginFragment.TAG));
        mElyByButton.setOnClickListener(v -> launchAuthFragment(ElyByLoginFragment.class, ElyByLoginFragment.TAG));

        view.findViewById(R.id.button_import_offline_profile).setOnClickListener(v ->
                importProfile.launch(new String[]{"application/json", "text/json", "text/plain"}));
        view.findViewById(R.id.button_export_offline_profile).setOnClickListener(v ->
                exportProfile.launch("mobile-client-offline.json"));
    }

    private void writeOfflineProfile(Uri uri) {
        if(uri == null) return;
        try {
            int exported;
            try(OutputStream output = requireContext().getContentResolver().openOutputStream(uri)) {
                if(output == null) throw new java.io.IOException("Could not open the selected file.");
                exported = Accounts.exportLocalProfiles(output);
            }
            Toast.makeText(requireContext(), getString(R.string.offline_profiles_exported, exported), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(requireContext(), getString(R.string.offline_profile_export_error, safeErrorMessage(e)), Toast.LENGTH_LONG).show();
        }
    }

    private void readOfflineProfile(Uri uri) {
        if(uri == null) return;
        try(InputStream input = requireContext().getContentResolver().openInputStream(uri)) {
            if(input == null) throw new java.io.IOException("Could not open the selected file.");
            int imported = Accounts.importLocalProfiles(input);
            Toast.makeText(requireContext(), getString(R.string.offline_profiles_imported, imported), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(requireContext(), getString(R.string.offline_profile_import_error, safeErrorMessage(e)), Toast.LENGTH_LONG).show();
        }
    }

    private String safeErrorMessage(Exception exception) {
        String message = exception.getLocalizedMessage();
        return message == null || message.trim().isEmpty()
                ? getString(R.string.offline_profile_unknown_error) : message;
    }

    private void launchAuthFragment(Class<? extends Fragment> fragmentClass, String fragmentTag) {
        if(!ProgressLayout.ensureNoOngoingTasks(requireContext(), ProgressLayout.AUTHENTICATE)) return;
        Tools.swapFragment(requireActivity(), fragmentClass, fragmentTag, null);
    }
}
