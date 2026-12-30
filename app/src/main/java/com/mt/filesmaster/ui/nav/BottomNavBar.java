package com.mt.filesmaster.ui.nav;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import com.mt.filesmaster.R;

/** Floating bottom nav: 4 tabs + beech mein add button. */
public class BottomNavBar extends FrameLayout {
    public interface Listener {
        void onTabSelected(int id);
    }

    private static final int[] TABS =
            {R.id.nav_home, R.id.nav_network, R.id.nav_sharing, R.id.nav_settings};

    private Listener listener;

    public BottomNavBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        setClipChildren(false);
        inflate(context, R.layout.view_bottom_nav, this);
        bind(R.id.nav_home, R.drawable.ic_nav_home, R.string.nav_home);
        bind(R.id.nav_network, R.drawable.ic_nav_network, R.string.nav_network);
        bind(R.id.nav_sharing, R.drawable.ic_nav_sharing, R.string.nav_sharing);
        bind(R.id.nav_settings, R.drawable.ic_nav_settings, R.string.nav_settings);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void select(int id) {
        for (int tab : TABS) findViewById(tab).setSelected(tab == id);
    }

    public View addButton() {
        return findViewById(R.id.nav_add);
    }

    private void bind(int id, int icon, int title) {
        View item = findViewById(id);
        ((ImageView) item.findViewById(R.id.nav_icon)).setImageResource(icon);
        ((TextView) item.findViewById(R.id.nav_label)).setText(title);
        item.setContentDescription(getContext().getString(title));
        item.setOnClickListener(v -> {
            if (listener != null && !v.isSelected()) listener.onTabSelected(id);
        });
    }

    /** Landscape/tablet par bar poori width na faile. */
    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int max = getResources().getDimensionPixelSize(R.dimen.nav_max_width);
        if (MeasureSpec.getSize(widthSpec) > max) {
            widthSpec = MeasureSpec.makeMeasureSpec(max, MeasureSpec.EXACTLY);
        }
        super.onMeasure(widthSpec, heightSpec);
    }
}
