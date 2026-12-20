package org.ada.mobile;

/** Shared UI and recovery state. A link, a trusted Host, and an enrolled device are separate facts. */
public final class ConnectivityState {
    private ConnectivityState() {}

    public enum Availability { UNKNOWN, OFFLINE, AVAILABLE }
    public enum Transport { WIFI, ETHERNET, CELLULAR, OTHER, UNKNOWN }
    public enum Vpn { UNKNOWN, INACTIVE, ACTIVE }
    public enum Host { UNCHECKED, READY, UNREACHABLE, UNEXPECTED_REPLY }
    public enum Dns { UNCHECKED, NO_ERROR_OBSERVED, FAILED }
    public enum Https { UNCHECKED, CONNECTED, TLS_ERROR, CONNECTION_FAILED }
    public enum Auth { SIGNED_OUT, SAVED_SESSION, SIGNED_IN, EXPIRED }
    public enum Execution { UNCHECKED, HOST_UNAVAILABLE, UNSUPPORTED, ENROLLMENT_REQUIRED, AVAILABLE }

    public record Link(Availability availability, Transport transport, Vpn vpn, String confirmedProvider) {
        public static Link unknown() {
            return new Link(Availability.UNKNOWN, Transport.UNKNOWN, Vpn.UNKNOWN, null);
        }

        public static Link fromCapabilities(boolean wifi, boolean ethernet, boolean cellular, boolean vpn) {
            Transport transport = ethernet ? Transport.ETHERNET : wifi ? Transport.WIFI :
                cellular ? Transport.CELLULAR : Transport.OTHER;
            return new Link(Availability.AVAILABLE, transport, vpn ? Vpn.ACTIVE : Vpn.INACTIVE, null);
        }
    }

    public record Reachability(Host host, Dns dns, Https https, boolean executionProtocol) {
        public static Reachability unchecked() {
            return new Reachability(Host.UNCHECKED, Dns.UNCHECKED, Https.UNCHECKED, false);
        }
    }
}
