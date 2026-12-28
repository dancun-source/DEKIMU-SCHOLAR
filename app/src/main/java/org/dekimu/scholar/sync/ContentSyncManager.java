package org.dekimu.scholar.sync;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.dekimu.scholar.BuildConfig;
import org.dekimu.scholar.R;
import org.dekimu.scholar.models.ScholarshipItem;
import org.dekimu.scholar.repositories.DataRepository;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Coordinates one-way refresh of remote DEKIMU content into the local Room cache.
 *
 * The UI always reads Room first, so every screen keeps working offline. When a
 * real API base URL is supplied at build time and the device has validated
 * internet access, this manager updates the cache in the background. It never
 * fabricates data and leaves the local snapshot untouched on failure.
 */
public final class ContentSyncManager {

    public enum State {
        IDLE,
        OFFLINE,
        NOT_CONFIGURED,
        SYNCING,
        SYNCED,
        ERROR
    }

    public interface Listener {
        void onStateChanged(State state, String message);
    }

    private static final String TAG = "ContentSync";

    private static ContentSyncManager instance;

    private final Context appContext;
    private final NetworkMonitor networkMonitor;
    private final RemoteContentSource remoteContentSource;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Set<Listener> listeners = new CopyOnWriteArraySet<>();

    private volatile State state;
    private volatile String message;
    private volatile boolean syncing;

    public static synchronized ContentSyncManager getInstance(Context context) {
        if (instance == null) {
            instance = new ContentSyncManager(context.getApplicationContext());
        }
        return instance;
    }

    private ContentSyncManager(Context context) {
        appContext = context;
        networkMonitor = NetworkMonitor.getInstance(context);
        remoteContentSource = new HttpRemoteContentSource(BuildConfig.DEKIMU_API_BASE_URL);

        if (!networkMonitor.isOnline()) {
            setState(State.OFFLINE, appContext.getString(R.string.sync_status_offline), false);
        } else if (!remoteContentSource.isConfigured()) {
            setState(State.NOT_CONFIGURED,
                    appContext.getString(R.string.sync_status_not_configured), false);
        } else {
            setState(State.IDLE, appContext.getString(R.string.sync_status_idle), false);
        }
    }

    public void addListener(Listener listener) {
        if (listener == null) {
            return;
        }
        listeners.add(listener);
        mainHandler.post(() -> listener.onStateChanged(state, message));
    }

    public void removeListener(Listener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    public State getState() {
        return state;
    }

    public String getMessage() {
        return message;
    }

    public boolean isConfigured() {
        return remoteContentSource.isConfigured();
    }

    public boolean isOnline() {
        return networkMonitor.isOnline();
    }

    /** Safe to call repeatedly. The local cache remains the source of truth. */
    public void refreshIfPossible() {
        if (syncing) {
            return;
        }
        if (!networkMonitor.isOnline()) {
            setState(State.OFFLINE, appContext.getString(R.string.sync_status_offline), true);
            return;
        }
        if (!remoteContentSource.isConfigured()) {
            setState(State.NOT_CONFIGURED,
                    appContext.getString(R.string.sync_status_not_configured), true);
            return;
        }

        syncing = true;
        setState(State.SYNCING, appContext.getString(R.string.sync_status_refreshing), true);

        executor.execute(() -> {
            try {
                List<ScholarshipItem> items = remoteContentSource.fetchScholarships();
                DataRepository repository = DataRepository.getInstance(appContext);
                repository.applyRemoteScholarships(items);
                setState(State.SYNCED,
                        appContext.getString(R.string.sync_status_updated, repository.getLastUpdated()),
                        true);
            } catch (Exception exception) {
                Log.w(TAG, "Remote content refresh failed", exception);
                setState(State.ERROR, appContext.getString(R.string.sync_status_failed), true);
            } finally {
                syncing = false;
            }
        });
    }

    private void setState(State nextState, String nextMessage, boolean notifyListeners) {
        state = nextState;
        message = nextMessage;
        if (!notifyListeners) {
            return;
        }
        mainHandler.post(() -> {
            for (Listener listener : listeners) {
                listener.onStateChanged(state, message);
            }
        });
    }
}
