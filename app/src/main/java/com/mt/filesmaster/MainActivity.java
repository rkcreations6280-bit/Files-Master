package com.mt.filesmaster;

import android.os.Bundle;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.snackbar.Snackbar;
import com.mt.filesmaster.core.PermissionHelper;
import com.mt.filesmaster.feature.browser.BrowserFragment;
import com.mt.filesmaster.provider.local.LocalProvider;
import com.mt.filesmaster.ui.HomeFragment;
import com.mt.filesmaster.ui.PlaceholderFragment;
import com.mt.filesmaster.ui.nav.BottomNavBar;

public class MainActivity extends AppCompatActivity {
    private static final String KEY_TAB = "tab";
    private int selectedTab = R.id.nav_home;
    private int systemBottomInset;

    private View content;
    private BottomNavBar nav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        content = findViewById(R.id.content);
        nav = findViewById(R.id.bottom_nav);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            systemBottomInset = bars.bottom;
            content.setPadding(bars.left, bars.top, bars.right, content.getPaddingBottom());
            nav.setTranslationX((bars.left - bars.right) / 2f);
            nav.setTranslationY(-bars.bottom);
            updateContentBottomPadding();
            return insets;
        });
        nav.addOnLayoutChangeListener((bar, l, t, r, b, ol, ot, or, ob) ->
                content.post(this::updateContentBottomPadding));

        nav.setListener(this::showTab);
        nav.addButton().setOnClickListener(v -> showSnack(R.string.coming_soon));

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Fragment top = getSupportFragmentManager().findFragmentById(R.id.content);
                if (top instanceof BrowserFragment) {
                    ((BrowserFragment) top).handleBack();
                    return;
                }
                if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                    getSupportFragmentManager().popBackStack();
                    return;
                }
                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
                setEnabled(true);
            }
        });

        if (savedInstanceState == null) {
            showTab(selectedTab);
            // onCreate ke baad permission — crash avoid
            content.post(() -> {
                if (!isFinishing() && !PermissionHelper.hasAccess(MainActivity.this)) {
                    PermissionHelper.ensureAccess(MainActivity.this);
                }
            });
        } else {
            selectedTab = savedInstanceState.getInt(KEY_TAB, R.id.nav_home);
            nav.select(selectedTab);
        }
    }

    private void updateContentBottomPadding() {
        content.setPadding(content.getPaddingLeft(), content.getPaddingTop(),
                content.getPaddingRight(), nav.getHeight() + systemBottomInset);
    }

    public void showSnack(int messageRes) {
        Snackbar.make(content, messageRes, Snackbar.LENGTH_SHORT)
                .setAnchorView(nav.addButton())
                .show();
    }

    public void openLocalBrowser() {
        openLocalBrowser(null);
    }

    public void openLocalBrowser(String path) {
        String start = path != null ? path : "";
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.content, BrowserFragment.newInstance(
                        LocalProvider.ID, start, getString(R.string.internal_storage)))
                .addToBackStack("browser")
                .commit();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_TAB, selectedTab);
    }

    private void showTab(int id) {
        selectedTab = id;
        nav.select(id);

        // Tab change clears browser back stack
        getSupportFragmentManager().popBackStack(null,
                androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);

        Fragment fragment;
        if (id == R.id.nav_home) fragment = new HomeFragment();
        else if (id == R.id.nav_network) fragment = placeholder(R.string.nav_network);
        else if (id == R.id.nav_sharing) fragment = placeholder(R.string.nav_sharing);
        else fragment = placeholder(R.string.nav_settings);

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.content, fragment)
                .commit();
    }

    private Fragment placeholder(int title) {
        return PlaceholderFragment.newInstance(getString(title));
    }
}
