package org.ada.mobile;

import android.content.Intent;
import android.provider.Settings;

/** A user-initiated shortcut. Status adapters may separately confirm provider identity. */
public interface NetworkProvider {
    String label();
    Intent settingsIntent();

    static NetworkProvider platformSettings(String preferredLabel, String packageName) {
        return new NetworkProvider() {
            @Override public String label() { return preferredLabel; }

            @Override public Intent settingsIntent() {
                if (!packageName.matches("[A-Za-z_][A-Za-z0-9_]*(?:\\.[A-Za-z0-9_]+)+"))
                    return new Intent(Settings.ACTION_VPN_SETTINGS);
                return new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(packageName);
            }
        };
    }
}
