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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.mt.filesmaster.ui.HomeFragment;
import com.mt.filesmaster.ui.PlaceholderFragment;

public class MainActivity extends AppCompatActivity {
    private static final String KEY_TAB = "tab";
    private int selectedTab = R.id.nav_home;
    private int systemBottomInset;

    private View content;
    private MaterialCardView bottomBar;
    private FloatingActionButton fab;

    private View navHome, navNetwork, navSharing, navSettings;
    private View bgHome, bgNetwork, bgSharing, bgSettings;
    private ImageView iconHome, iconNetwork, iconSharing, iconSettings;
    private TextView labelHome, labelNetwork, labelSharing, labelSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        content = findViewById(R.id.content);
        bottomBar = findViewById(R.id.bottom_bar);
        fab = findViewById(R.id.fab);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            systemBottomInset = bars.bottom;
            content.setPadding(bars.left, bars.top, bars.right, content.getPaddingBottom());
            bottomBar.setTranslationY(-bars.bottom);
            fab.setTranslationY(-bars.bottom);
            updateContentBottomPadding();
            return insets;
        });

        bottomBar.addOnLayoutChangeListener((bar, l, t, r, b, ol, ot, or, ob) ->
                updateContentBottomPadding());

        bindNav();

        if (savedInstanceState != null) {
            selectedTab = savedInstanceState.getInt(KEY_TAB, R.id.nav_home);
        }
        selectTab(selectedTab, false);

        fab.setOnClickListener(v -> showSnack(R.string.coming_soon));
    }

    /** Content ko bottom bar + FAB + system nav ke upar rakho. */
    private void updateContentBottomPadding() {
        int barH = bottomBar.getHeight();
        if (barH <= 0) return;
        int margin = getResources().getDimensionPixelSize(R.dimen.space_m);
        // FAB bar ke upar half bahar; thoda extra room
        int fabExtra = getResources().getDimensionPixelSize(R.dimen.space_l);
        int bottom = barH + margin + systemBottomInset + fabExtra;
        content.setPadding(content.getPaddingLeft(), content.getPaddingTop(),
                content.getPaddingRight(), bottom);
    }

    /** Snackbar hamesha FAB ke upar — bar ke peeche nahi. */
    public void showSnack(int messageRes) {
        Snackbar.make(content, messageRes, Snackbar.LENGTH_SHORT)
                .setAnchorView(fab)
                .show();
    }

    public void showSnack(CharSequence message) {
        Snackbar.make(content, message, Snackbar.LENGTH_SHORT)
                .setAnchorView(fab)
                .show();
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

        bgHome = findViewById(R.id.bg_home);
        bgNetwork = findViewById(R.id.bg_network);
        bgSharing = findViewById(R.id.bg_sharing);
        bgSettings = findViewById(R.id.bg_settings);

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

        setNavStyle(iconHome, labelHome, bgHome, id == R.id.nav_home, primary, muted);
        setNavStyle(iconNetwork, labelNetwork, bgNetwork, id == R.id.nav_network, primary, muted);
        setNavStyle(iconSharing, labelSharing, bgSharing, id == R.id.nav_sharing, primary, muted);
        setNavStyle(iconSettings, labelSettings, bgSettings, id == R.id.nav_settings, primary, muted);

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

    private void setNavStyle(ImageView icon, TextView label, View bg,
                             boolean selected, int primary, int muted) {
        int color = selected ? primary : muted;
        icon.setColorFilter(color);
        label.setTextColor(color);
        label.setTypeface(null, selected ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        bg.setVisibility(selected ? View.VISIBLE : View.GONE);
    }
}
