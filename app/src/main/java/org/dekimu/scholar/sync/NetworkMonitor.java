package org.dekimu.scholar.sync;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Process-wide connectivity state. Callbacks are delivered on the main thread so
 * screens can update status text without managing their own executors.
 */
public final class NetworkMonitor {

    public interface Listener {
        void onConnectivityChanged(boolean online);
    }

    private static NetworkMonitor instance;

    private final ConnectivityManager connectivityManager;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Set<Listener> listeners = new CopyOnWriteArraySet<>();
    private volatile boolean online;

    public static synchronized NetworkMonitor getInstance(Context context) {
        if (instance == null) {
            instance = new NetworkMonitor(context.getApplicationContext());
        }
        return instance;
    }

    private NetworkMonitor(Context context) {
        connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        online = checkOnline();
        registerCallback();
    }

    public boolean isOnline() {
        return online;
    }

    public void addListener(Listener listener) {
        if (listener == null) {
            return;
        }
        listeners.add(listener);
        mainHandler.post(() -> listener.onConnectivityChanged(online));
    }

    public void removeListener(Listener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    private void registerCallback() {
        if (connectivityManager == null) {
            return;
        }
        try {
            connectivityManager.registerDefaultNetworkCallback(new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(@NonNull Network network) {
                    refresh();
                }

                @Override
                public void onLost(@NonNull Network network) {
                    refresh();
                }

                @Override
                public void onCapabilitiesChanged(@NonNull Network network,
                                                  @NonNull NetworkCapabilities networkCapabilities) {
                    refresh();
                }
            });
        } catch (SecurityException ignored) {
            // ACCESS_NETWORK_STATE is declared; keep the last known state if a device policy blocks it.
        }
    }

    private void refresh() {
        boolean next = checkOnline();
        if (next == online) {
            return;
        }
        online = next;
        mainHandler.post(() -> {
            for (Listener listener : listeners) {
                listener.onConnectivityChanged(online);
            }
        });
    }

    private boolean checkOnline() {
        if (connectivityManager == null) {
            return false;
        }
        Network network = connectivityManager.getActiveNetwork();
        if (network == null) {
            return false;
        }
        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }
}
