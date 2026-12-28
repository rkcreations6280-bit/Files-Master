package com.mt.filesmaster;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;
import com.mt.filesmaster.ui.HomeFragment;
import com.mt.filesmaster.ui.PlaceholderFragment;

public class MainActivity extends AppCompatActivity {
    private static final String KEY_TAB = "tab";
    private int selectedTab = R.id.nav_home;

    private View navHome;
    private View navNetwork;
    private View navSharing;
    private View navSettings;
    private ImageView iconHome, iconNetwork, iconSharing, iconSettings;
    private TextView labelHome, labelNetwork, labelSharing, labelSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        final View content = findViewById(R.id.content);
        final MaterialCardView bottomBar = findViewById(R.id.bottom_bar);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            content.setPadding(bars.left, bars.top, bars.right, 0);
            // bottom bar ko system nav se upar rakho
            bottomBar.setTranslationY(-bars.bottom);
            findViewById(R.id.fab).setTranslationY(-bars.bottom);
            return insets;
        });

        // content bottom bar ke peeche na chhupe
        bottomBar.addOnLayoutChangeListener((bar, l, t, r, b, ol, ot, or, ob) ->
                content.post(() -> content.setPadding(
                        content.getPaddingLeft(),
                        content.getPaddingTop(),
                        content.getPaddingRight(),
                        bar.getHeight() + (int) (-bottomBar.getTranslationY()) + getResources().getDimensionPixelSize(R.dimen.space_m) * 2)));

        bindNav();

        if (savedInstanceState != null) {
            selectedTab = savedInstanceState.getInt(KEY_TAB, R.id.nav_home);
        }
        selectTab(selectedTab, false);

        findViewById(R.id.fab).setOnClickListener(v ->
                Snackbar.make(v, R.string.coming_soon, Snackbar.LENGTH_SHORT).setAnchorView(v).show());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_TAB, selectedTab);
    }

    private void bindNav() {
        navHome = findViewById(R.id.nav_home);
        navNetwork = findViewById(R.id.nav_network);
        navSharing = findViewById(R.id.nav_sharing);
        navSettings = findViewById(R.id.nav_settings);

        iconHome = findViewById(R.id.icon_home);
        iconNetwork = findViewById(R.id.icon_network);
        iconSharing = findViewById(R.id.icon_sharing);
        iconSettings = findViewById(R.id.icon_settings);

        labelHome = findViewById(R.id.label_home);
        labelNetwork = findViewById(R.id.label_network);
        labelSharing = findViewById(R.id.label_sharing);
        labelSettings = findViewById(R.id.label_settings);

        navHome.setOnClickListener(v -> selectTab(R.id.nav_home, true));
        navNetwork.setOnClickListener(v -> selectTab(R.id.nav_network, true));
        navSharing.setOnClickListener(v -> selectTab(R.id.nav_sharing, true));
        navSettings.setOnClickListener(v -> selectTab(R.id.nav_settings, true));
    }

    private void selectTab(int id, boolean userClick) {
        if (userClick && id == selectedTab) return;
        selectedTab = id;

        int primary = ContextCompat.getColor(this, R.color.primary);
        int muted = ContextCompat.getColor(this, R.color.on_surface_variant);

        setNavStyle(iconHome, labelHome, id == R.id.nav_home, primary, muted);
        setNavStyle(iconNetwork, labelNetwork, id == R.id.nav_network, primary, muted);
        setNavStyle(iconSharing, labelSharing, id == R.id.nav_sharing, primary, muted);
        setNavStyle(iconSettings, labelSettings, id == R.id.nav_settings, primary, muted);

        if (id == R.id.nav_home) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.content, new HomeFragment())
                    .commit();
            return;
        }

        CharSequence title;
        if (id == R.id.nav_network) title = getString(R.string.nav_network);
        else if (id == R.id.nav_sharing) title = getString(R.string.nav_sharing);
        else title = getString(R.string.nav_settings);

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.content, PlaceholderFragment.newInstance(title))
                .commit();
    }

    private void setNavStyle(ImageView icon, TextView label, boolean selected, int primary, int muted) {
        int color = selected ? primary : muted;
        icon.setColorFilter(color);
        label.setTextColor(color);
    }
}
