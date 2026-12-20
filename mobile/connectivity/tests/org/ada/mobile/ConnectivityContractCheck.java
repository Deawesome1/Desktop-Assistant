package org.ada.mobile;

public final class ConnectivityContractCheck {
    public static void main(String[] args) {
        var local = ConnectivityState.Link.fromCapabilities(true, false, false, false);
        require(local.transport() == ConnectivityState.Transport.WIFI);
        require(local.vpn() == ConnectivityState.Vpn.INACTIVE);
        var tunneled = ConnectivityState.Link.fromCapabilities(false, false, true, true);
        require(tunneled.transport() == ConnectivityState.Transport.CELLULAR);
        require(tunneled.vpn() == ConnectivityState.Vpn.ACTIVE);
        require(tunneled.confirmedProvider() == null);
        var retry = new ConnectionRecovery(2, 10);
        for (long delay : new long[]{2, 4, 8, 10, 10}) require(retry.retryDelay() == delay);
        retry.reset();
        require(retry.retryDelay() == 2);
        var profile = new HostProfile("example", "Example", "https://ada.example:8443/",
            "https://alt.example:8444", "", "", true);
        require(profile.endpoint(false).equals("https://ada.example:8443"));
        require(profile.endpoint(true).equals("https://alt.example:8444"));
        try {
            HostProfile.httpsOrigin("http://ada.example");
            throw new AssertionError("Cleartext origin accepted");
        } catch (IllegalArgumentException expected) {
            // Plain HTTP never qualifies as an endpoint.
        }
        System.out.println("Connectivity contract checks passed.");
    }

    private static void require(boolean condition) {
        if (!condition) throw new AssertionError("Connectivity contract check failed");
    }
}
