package org.ada.mobile;

import java.util.function.Consumer;

public interface NetworkMonitor {
    ConnectivityState.Link snapshot();
    void start(Consumer<ConnectivityState.Link> listener);
    void stop();
}
