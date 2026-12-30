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

    /**
     * Exports every local/offline account. Authentication tokens are deliberately
     * excluded; offline profiles are recreated with local-only credentials.
     */
    public static int exportLocalProfiles(OutputStream output) throws IOException {
        Accounts loaded = load();
        org.json.JSONArray profiles = new org.json.JSONArray();
        for(Account account : loaded.accounts) {
            if(account == null || !account.isLocal() || account.authType != AuthType.LOCAL) continue;
            try {
                JSONObject profile = new JSONObject();
                profile.put("username", account.username);
                profile.put("profileId", account.profileId);
                if(account.xuid != null) profile.put("xuid", account.xuid);
                profile.put("expiresAt", account.expiresAt);
                profiles.put(profile);
            } catch (JSONException e) {
                throw new IOException("Could not read an offline profile.", e);
            }
        }
        if(profiles.length() == 0) throw new IOException("No offline accounts were found.");
        try {
            JSONObject backup = new JSONObject();
            backup.put("format", "mobile-client-offline-accounts");
            backup.put("version", 2);
            backup.put("accounts", profiles);
            output.write(backup.toString(2).getBytes(StandardCharsets.UTF_8));
            output.flush();
            return profiles.length();
        } catch (JSONException e) {
            throw new IOException("Could not create the offline accounts backup.", e);
        }
    }

    /**
     * Imports a v2 multi-account backup or a v1 single-account backup.
     * Only local profiles are accepted; Microsoft/Ely.by credentials are never imported.
     */
    public static int importLocalProfiles(InputStream input) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[4096];
        int count;
        while((count = input.read(data)) != -1) {
            if(buffer.size() + count > 1024 * 1024) {
                throw new IOException("The account backup is too large.");
            }
            buffer.write(data, 0, count);
        }
        try {
            JSONObject backup = new JSONObject(new String(buffer.toByteArray(), StandardCharsets.UTF_8));
            String format = backup.optString("format", "");
            int version = backup.optInt("version", -1);
            org.json.JSONArray profiles;
            if("mobile-client-offline-accounts".equals(format) && version == 2) {
                profiles = backup.optJSONArray("accounts");
            } else if("mobile-client-offline".equals(format) && version == 1) {
                profiles = new org.json.JSONArray();
                JSONObject legacy = new JSONObject();
                legacy.put("username", backup.optString("username", ""));
                profiles.put(legacy);
            } else if(backup.has("username")) {
                // MojoLauncher stores each account as an individual JSON object.
                // Only import local profiles; never copy Microsoft/Ely.by tokens.
                String accessToken = backup.optString("accessToken", "");
                String authType = backup.optString("authType", "LOCAL");
                if(!"0".equals(accessToken) || backup.optBoolean("isMicrosoft", false)
                        || !"LOCAL".equalsIgnoreCase(authType)) {
                    throw new IOException("Only local/offline Mojo accounts can be imported.");
                }
                profiles = new org.json.JSONArray();
                JSONObject localProfile = new JSONObject();
                localProfile.put("username", backup.optString("username", ""));
                localProfile.put("profileId", backup.optString("profileId", ""));
                if(backup.has("xuid") && !backup.isNull("xuid")) localProfile.put("xuid", backup.optString("xuid"));
                localProfile.put("expiresAt", backup.optLong("expiresAt", 0L));
                profiles.put(localProfile);
            } else {
                throw new IOException("This is not a supported offline accounts backup.");
            }
            if(profiles == null || profiles.length() == 0 || profiles.length() > 100) {
                throw new IOException("The backup has no accounts or contains too many accounts.");
            }

            int imported = 0;
            Account lastImported = null;
            Accounts existingAccounts = load();
            java.util.HashSet<String> knownUsernames = new java.util.HashSet<>();
            for(Account existing : existingAccounts.accounts) {
                if(existing != null && existing.isLocal() && existing.username != null) {
                    knownUsernames.add(existing.username.toLowerCase(java.util.Locale.ROOT));
                }
            }
            for(int i = 0; i < profiles.length(); i++) {
                JSONObject profile = profiles.optJSONObject(i);
                if(profile == null) continue;
                String username = profile.optString("username", "").trim();
                if(!username.matches("^[a-zA-Z0-9_]{3,16}$")) continue;
                if(!knownUsernames.add(username.toLowerCase(java.util.Locale.ROOT))) continue;

                String profileId = profile.optString("profileId", "");
                try {
                    profileId = UUID.fromString(profileId).toString();
                } catch (IllegalArgumentException invalidProfileId) {
                    profileId = UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes(StandardCharsets.UTF_8)).toString();
                }
                final String savedProfileId = profileId;
                String xuid = profile.has("xuid") && !profile.isNull("xuid") ? profile.optString("xuid", null) : null;
                if(xuid != null && !xuid.matches("[0-9]{1,20}")) xuid = null;
                final String savedXuid = xuid;
                final long savedExpiresAt = Math.max(0L, profile.optLong("expiresAt", 0L));
                lastImported = create(new Setter() {
                    @Override
                    public void writeAccount(Account newAccount) {
                        newAccount.username = username;
                        newAccount.accessToken = "0";
                        newAccount.refreshToken = "0";
                        newAccount.profileId = savedProfileId;
                        newAccount.xuid = savedXuid;
                        newAccount.expiresAt = savedExpiresAt;
                        newAccount.authType = AuthType.LOCAL;
                        newAccount.isMicrosoft = false;
                    }
                });
                imported++;
            }
            if(imported == 0) throw new IOException("No new valid offline accounts were found in this backup.");
            setCurrent(lastImported);
            return imported;
        } catch (JSONException e) {
            throw new IOException("The offline accounts backup is damaged.", e);
        }
    }

	public interface Setter {
		void writeAccount(Account account) throws IOException;
	}
}
