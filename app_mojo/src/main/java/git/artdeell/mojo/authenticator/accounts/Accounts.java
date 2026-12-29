package git.artdeell.mojo.authenticator.accounts;

import android.util.Log;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.authenticator.AuthType;
import git.artdeell.mojo.prefs.LauncherPreferences;
import git.artdeell.mojo.utils.FileUtils;
import git.artdeell.mojo.utils.JSONUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.json.JSONException;
import org.json.JSONObject;

public class Accounts {
	private static final String PROFILE_PREF_FILE = "selected_account_file";

	public final List<Account> accounts;
	public final int selectionIndex;

	private Accounts(List<Account> accounts, int selectionIndex) {
        this.accounts = accounts;
        this.selectionIndex = selectionIndex;
    }

	public static Accounts load() throws IOException {
		File accountsDir = new File(Tools.DIR_ACCOUNT_NEW);
        synchronized (Accounts.class) {
            FileUtils.ensureDirectory(accountsDir);
        }
		File[] accountFiles = accountsDir.listFiles();
		if(accountFiles == null) throw new IOException("Failed to create account directory");
		String selectedAccount = getSelectedAccount();
		ArrayList<Account> accounts = new ArrayList<>(accountFiles.length);
		int selectedAccountIdx = 0;
		for(File accFile : accountFiles) {
			Account account = loadAccount(accFile);
			if(account == null) continue;
			accounts.add(account);
			if(accFile.getName().equals(selectedAccount)) {
				selectedAccountIdx = accounts.size() - 1;
			}
		}
		accounts.trimToSize();
		return new Accounts(Collections.unmodifiableList(accounts), selectedAccountIdx);
	}

	private static Account loadAccount(File source) {
		Account acc;
		try {
			acc = JSONUtils.readFromFile(source, Account.class);
		}catch (Exception e) {
			Log.w("Accounts", "Failed to load account", e);
			return null;
		}
        if(acc == null) return null;
		acc.mSaveLocation = source;

		if (acc.accessToken == null) {
			acc.accessToken = "0";
		}
		if (acc.profileId == null) {
			acc.profileId = "00000000-0000-0000-0000-000000000000";
		}
		if (acc.username == null) {
			acc.username = "0";
		}
		if (acc.refreshToken == null) {
			acc.refreshToken = "0";
		}
		if(acc.authType == null) {
			acc.authType = acc.isMicrosoft ? AuthType.MICROSOFT : AuthType.LOCAL;
		}
		return acc;
	}

	private static String getSelectedAccount() {
		return LauncherPreferences.DEFAULT_PREF.getString(PROFILE_PREF_FILE, "");
	}

    public static Account getCurrent() {
		String selectedAccount = getSelectedAccount();
		return loadAccount(new File(Tools.DIR_ACCOUNT_NEW, selectedAccount));
    }

	private static File pickAccountPath() {
		File profilePath;
		do {
			String profileName = UUID.randomUUID().toString();
			profilePath = new File(Tools.DIR_ACCOUNT_NEW, profileName);
		} while(profilePath.exists());
		return profilePath;
	}

	public static Account create(Setter setter) throws IOException {
		Account account = new Account();
		setter.writeAccount(account);
		account.mSaveLocation = pickAccountPath();
		account.save();
		return account;
	}

	public static void setCurrent(Account account) {
		LauncherPreferences.DEFAULT_PREF
				.edit().putString(PROFILE_PREF_FILE, account.mSaveLocation.getName())
				.apply();
	}

	public static void delete(Account account) {
		boolean ignored = account.mSaveLocation.delete();
	}

    /** Exports only a local username; no Microsoft tokens or credentials are included. */
    public static void exportLocalProfile(Account account, OutputStream output) throws IOException {
        if(account == null || !account.isLocal() || account.authType != AuthType.LOCAL) {
            throw new IOException("Select a local profile before exporting.");
        }
        try {
            JSONObject profile = new JSONObject();
            profile.put("format", "mobile-client-offline");
            profile.put("version", 1);
            profile.put("username", account.username);
            output.write(profile.toString(2).getBytes(StandardCharsets.UTF_8));
            output.flush();
        } catch (JSONException e) {
            throw new IOException("Could not create the offline profile file.", e);
        }
    }

    /** Imports a portable local username profile and selects it in this launcher. */
    public static Account importLocalProfile(InputStream input) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[4096];
        int count;
        while((count = input.read(data)) != -1) buffer.write(data, 0, count);
        try {
            JSONObject profile = new JSONObject(new String(buffer.toByteArray(), StandardCharsets.UTF_8));
            if(!"mobile-client-offline".equals(profile.optString("format"))
                    || profile.optInt("version", -1) != 1) {
                throw new IOException("This is not a Mobile Client offline profile.");
            }
            String username = profile.optString("username", "");
            if(!username.matches("^[a-zA-Z0-9_]{3,16}$")) {
                throw new IOException("The username in this file is invalid.");
            }
            Account account = create(new Setter() {
                @Override
                public void writeAccount(Account newAccount) {
                    newAccount.username = username;
                    newAccount.accessToken = "0";
                    newAccount.refreshToken = "0";
                    newAccount.profileId = "00000000-0000-0000-0000-000000000000";
                    newAccount.authType = AuthType.LOCAL;
                    newAccount.isMicrosoft = false;
                }
            });
            setCurrent(account);
            return account;
        } catch (JSONException e) {
            throw new IOException("The offline profile file is damaged.", e);
        }
    }

	public interface Setter {
		void writeAccount(Account account) throws IOException;
	}
}
