package com.mt.filesmaster;

import android.os.Bundle;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigationrail.NavigationRailView;
import com.google.android.material.snackbar.Snackbar;
import com.mt.filesmaster.ui.PlaceholderFragment;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        NavigationBarView nav = findViewById(R.id.nav);
        boolean rail = nav instanceof NavigationRailView;
        View content = findViewById(R.id.content);
        applyInsets(rail, content);

        if (rail) {
            nav.getMenu().findItem(R.id.nav_gap).setVisible(false);
        } else {
            // content bottom bar ke peeche na chhupe
            findViewById(R.id.bottom_bar).addOnLayoutChangeListener(
                    (bar, l, t, r, b, ol, ot, or, ob) -> content.post(() ->
                            content.setPadding(content.getPaddingLeft(), content.getPaddingTop(),
                                    content.getPaddingRight(), bar.getHeight())));
        }

        nav.setOnItemSelectedListener(item -> {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.content, PlaceholderFragment.newInstance(item.getTitle()))
                    .commit();
            return true;
        });
        if (savedInstanceState == null) nav.setSelectedItemId(R.id.nav_home);

        findViewById(R.id.fab).setOnClickListener(v ->
                Snackbar.make(v, R.string.coming_soon, Snackbar.LENGTH_SHORT).setAnchorView(v).show());
    }

    private void applyInsets(boolean rail, View content) {
        View target = rail ? findViewById(R.id.main) : content;
        ViewCompat.setOnApplyWindowInsetsListener(target, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, rail ? bars.bottom : v.getPaddingBottom());
            return rail ? WindowInsetsCompat.CONSUMED : insets;
        });
    }
}
