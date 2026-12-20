# Android connectivity interfaces for ADA

These interfaces keep the application default network, VPN, Host reachability, authentication and execution availability independent. They contain no service addresses or account details. The Android adapter requires only network state access for its observations. The consuming application needs Internet permission for its own HTTPS calls.

- `NetworkMonitor` reports a `ConnectivityState.Link`. Start it on the main thread while the UI is active, and stop it when leaving the active lifecycle. `AndroidNetworkMonitor` observes the application's default network using Android's callback API. A VPN transport says nothing about the provider's identity.
- `NetworkProvider` supplies a user-invoked Android shortcut. An application can supply an optional preferred label and exact Android package, or open Android VPN settings. The shortcut grants no ability to manage a tunnel, and the preference is separate from measured link state. The generic adapter works regardless of the VPN implementation. [Android network state](https://developer.android.com/develop/connectivity/network-ops/reading-network-state).
- `HostProfile` validates exact HTTPS origins and requires an explicit choice of any alternative. Per-origin authentication and persistence belong to the consuming application. `ConnectionRecovery` supplies capped exponential delays. Recovery code should use safe health and session checks. An interruption should never cause a previously dispatched action to be replayed automatically.
- Credential UI can use the system Autofill provider independently of network provider preferences. No password manager integration is required for manual entry. [Android Autofill](https://developer.android.com/identity/autofill/autofill-optimize).

Run the provider-independent contract checks with JDK 17 or newer.

```sh
cd mobile/connectivity
mkdir -p build/check
javac -d build/check src/org/ada/mobile/{ConnectivityState,HostProfile,ConnectionRecovery}.java \
  tests/org/ada/mobile/ConnectivityContractCheck.java
java -cp build/check org.ada.mobile.ConnectivityContractCheck
```

The Android adapter is compiled against Android SDK 35 by the calling application. Device testing is required for VPN behavior, physical transports, Android settings, and Autofill provider interactions.
