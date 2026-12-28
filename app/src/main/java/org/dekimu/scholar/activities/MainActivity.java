package org.dekimu.scholar.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import org.dekimu.scholar.BuildConfig;
import org.dekimu.scholar.R;
import org.dekimu.scholar.databinding.ActivityMainBinding;
import org.dekimu.scholar.repositories.DataRepository;
import org.dekimu.scholar.sync.ContentSyncManager;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private static final Set<Integer> TOP_LEVEL_DESTINATIONS = new HashSet<>(Arrays.asList(
            R.id.nav_home,
            R.id.nav_learn,
            R.id.nav_opportunities,
            R.id.nav_explore,
            R.id.nav_profile
    ));

    private ActivityMainBinding binding;
    private NavController navController;
    private ContentSyncManager syncManager;

    private final ContentSyncManager.Listener syncListener = this::renderSyncStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DataRepository.getInstance(getApplicationContext());
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        // Android 15+ draws edge to edge: keep content clear of system bars and keyboard.
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        // Genuine backdrop blur where the platform supports it (API 31+).
        // On API 24-30 the layered radial glow drawable stays soft on its own.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                binding.vGlassBackdrop.setRenderEffect(
                        RenderEffect.createBlurEffect(36f, 36f, Shader.TileMode.CLAMP));
            } catch (RuntimeException ignored) {
                // Graceful fallback: ambient glow is already smooth without blur.
            }
        }

        syncManager = ContentSyncManager.getInstance(this);
        syncManager.addListener(syncListener);
        binding.cardSyncStatus.setOnClickListener(v -> {
            if (!syncManager.isConfigured()) {
                Toast.makeText(this,
                        getString(R.string.sync_not_configured_toast),
                        Toast.LENGTH_LONG).show();
                return;
            }
            syncManager.refreshIfPossible();
        });

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            androidx.navigation.ui.AppBarConfiguration appBarConfiguration = new androidx.navigation.ui.AppBarConfiguration.Builder(
                    R.id.nav_home, R.id.nav_learn, R.id.nav_opportunities, R.id.nav_explore, R.id.nav_profile)
                    .build();
            NavigationUI.setupWithNavController(binding.toolbar, navController, appBarConfiguration);
            NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

            // Keep the primary navigation bar on primary destinations only.
            // Secondary screens (detail, admin, portal, story) get the full height
            // and never leave a stale "Home" item selected.
            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                boolean topLevel = TOP_LEVEL_DESTINATIONS.contains(destination.getId());
                binding.bottomNavigation.setVisibility(topLevel ? View.VISIBLE : View.GONE);
                // Home has its own name plate; screens with a page header need no second title.
                int id = destination.getId();
                binding.toolbar.setVisibility(id == R.id.nav_home ? View.GONE : View.VISIBLE);
                String label = String.valueOf(destination.getLabel());
                if (id == R.id.nav_opportunities || id == R.id.nav_explore
                        || "About DEKIMU".equals(label) || "Scholarships Hub".equals(label)) {
                    binding.toolbar.setTitle("");
                }
            });

            handleIncomingNavigation(getIntent());
        }
    }

    private void renderSyncStatus(ContentSyncManager.State state, String message) {
        if (binding == null) {
            return;
        }

        boolean show = state == ContentSyncManager.State.OFFLINE
                || state == ContentSyncManager.State.SYNCING
                || state == ContentSyncManager.State.ERROR
                || (state == ContentSyncManager.State.NOT_CONFIGURED && BuildConfig.DEBUG);

        binding.cardSyncStatus.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.tvSyncAction.setVisibility(state == ContentSyncManager.State.ERROR
                ? View.VISIBLE : View.GONE);
        if (!show) {
            return;
        }

        int background;
        int foreground;
        switch (state) {
            case ERROR:
                background = R.color.state_danger_bg;
                foreground = R.color.state_danger;
                break;
            case SYNCING:
                background = R.color.state_info_bg;
                foreground = R.color.state_info;
                break;
            case OFFLINE:
            default:
                background = R.color.state_warning_bg;
                foreground = R.color.state_warning;
                break;
        }

        binding.tvSyncStatus.setText(message);
        binding.cardSyncStatus.setCardBackgroundColor(ContextCompat.getColor(this, background));
        binding.ivSyncStatus.setImageTintList(
                ColorStateList.valueOf(ContextCompat.getColor(this, foreground)));
        binding.tvSyncAction.setTextColor(ContextCompat.getColor(this, foreground));
    }

    /** Internal test/deep-link fallback: --es goto nav_chapter etc. */
    private void handleIncomingNavigation(Intent intent) {
        if (navController == null || intent == null) {
            return;
        }
        navController.handleDeepLink(intent);
        String target = intent.getStringExtra("goto");
        if (target != null) {
            int id = getResources().getIdentifier(target, "id", getPackageName());
            if (id != 0) {
                navController.navigate(id);
            }
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIncomingNavigation(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        return (navController != null && navController.navigateUp()) || super.onSupportNavigateUp();
    }

    @Override
    protected void onDestroy() {
        if (syncManager != null) {
            syncManager.removeListener(syncListener);
        }
        super.onDestroy();
    }
}
