package org.ada.mobile;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.LinkProperties;
import android.os.Handler;
import java.util.function.Consumer;

/** Observe Android's application default network, including VPN and underlying transport. */
public final class AndroidNetworkMonitor implements NetworkMonitor {
    private final ConnectivityManager manager;
    private final Handler handler;
    private Consumer<ConnectivityState.Link> listener;
    private Network lastNetwork;
    private ConnectivityState.Link last;
    private final Runnable update = this::publish;
    private final ConnectivityManager.NetworkCallback callback = new ConnectivityManager.NetworkCallback() {
        @Override public void onAvailable(Network network) { changed(); }
        @Override public void onLost(Network network) { changed(); }
        @Override public void onCapabilitiesChanged(Network network, NetworkCapabilities caps) { changed(); }
        @Override public void onLinkPropertiesChanged(Network network, LinkProperties properties) {
            // DNS and routing can change without a different transport or default network.
            last = null;
            changed();
        }
    };
    private boolean registered;

    public AndroidNetworkMonitor(Context context, Handler handler) {
        manager = context.getSystemService(ConnectivityManager.class);
        this.handler = handler;
    }

    @Override public ConnectivityState.Link snapshot() {
        return describe(activeNetwork());
    }

    private Network activeNetwork() {
        try {
            return manager == null ? null : manager.getActiveNetwork();
        } catch (SecurityException e) {
            return null;
        }
    }

    private ConnectivityState.Link describe(Network network) {
        if (manager == null) return ConnectivityState.Link.unknown();
        try {
            if (network == null) {
                manager.getActiveNetwork(); // Distinguish a null network from unavailable permission.
                return new ConnectivityState.Link(ConnectivityState.Availability.OFFLINE,
                    ConnectivityState.Transport.UNKNOWN, ConnectivityState.Vpn.UNKNOWN, null);
            }
            NetworkCapabilities caps = manager.getNetworkCapabilities(network);
            if (caps == null) return ConnectivityState.Link.unknown();
            return ConnectivityState.Link.fromCapabilities(
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI),
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET),
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR),
                caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN));
        } catch (SecurityException e) {
            return ConnectivityState.Link.unknown();
        }
    }

    @Override public void start(Consumer<ConnectivityState.Link> listener) {
        stop();
        this.listener = listener;
        if (manager != null) {
            try {
                manager.registerDefaultNetworkCallback(callback, handler);
                registered = true;
            } catch (SecurityException ignored) {}
        }
        publish();
    }

    @Override public void stop() {
        if (registered) {
            manager.unregisterNetworkCallback(callback);
            registered = false;
        }
        handler.removeCallbacks(update);
        listener = null;
        last = null;
        lastNetwork = null;
    }

    private void changed() {
        handler.removeCallbacks(update);
        if (listener != null) handler.postDelayed(update, 250);
    }

    private void publish() {
        if (listener == null) return;
        Network network = activeNetwork();
        ConnectivityState.Link link = describe(network);
        if (link.equals(last) && java.util.Objects.equals(network, lastNetwork)) return;
        last = link;
        lastNetwork = network;
        listener.accept(link);
    }
}
