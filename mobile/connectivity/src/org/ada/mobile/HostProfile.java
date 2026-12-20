package org.ada.mobile;

import java.net.URI;

public record HostProfile(String id, String name, String primary, String alternative,
                          String preferredProvider, String shortcutPackage, boolean autoReconnect) {
    public HostProfile {
        name = name.trim();
        if (name.isEmpty() || name.length() > 80) throw new IllegalArgumentException("Enter a short profile name.");
        primary = httpsOrigin(primary);
        alternative = alternative.trim();
        if (!alternative.isEmpty()) alternative = httpsOrigin(alternative);
        if (primary.equals(alternative)) throw new IllegalArgumentException("Enter a different alternative endpoint.");
        preferredProvider = preferredProvider.trim();
        shortcutPackage = shortcutPackage.trim();
        if (preferredProvider.length() > 80 || shortcutPackage.length() > 180
                || (!shortcutPackage.isEmpty() &&
                    !shortcutPackage.matches("[A-Za-z_][A-Za-z0-9_]*(?:\\.[A-Za-z0-9_]+)+")))
            throw new IllegalArgumentException("Enter a provider name and a valid optional Android package.");
    }

    public String endpoint(boolean useAlternative) {
        if (useAlternative && alternative.isEmpty()) throw new IllegalArgumentException("No alternative endpoint saved.");
        return useAlternative ? alternative : primary;
    }

    public static String httpsOrigin(String address) {
        URI u = URI.create(address.trim());
        if (!"https".equals(u.getScheme()) || u.getHost() == null || u.getUserInfo() != null
                || u.getQuery() != null || u.getFragment() != null
                || !(u.getRawPath().isEmpty() || "/".equals(u.getRawPath()))
                || u.getPort() > 65535 || u.getPort() == 0)
            throw new IllegalArgumentException("Enter an exact HTTPS Host origin, without a path.");
        return "https://" + u.getRawAuthority();
    }
}
