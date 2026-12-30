package com.mt.filesmaster.ui.nav;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;
import com.google.android.material.color.MaterialColors;
import com.mt.filesmaster.R;

/** Bottom bar ka background: rounded corners + beech mein + button ke liye curve. */
public class NotchedBarView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    public NotchedBarView(Context context, AttributeSet attrs) {
        super(context, attrs);
        int surface = MaterialColors.getColor(this, com.google.android.material.R.attr.colorSurface,
                0xFFFFFFFF);
        paint.setColor(surface);
        int shadow = androidx.core.content.ContextCompat.getColor(context, R.color.nav_shadow);
        paint.setShadowLayer(dimen(R.dimen.nav_shadow), 0, dimen(R.dimen.space_xs), shadow);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        float left = dimen(R.dimen.space_s);
        float right = w - left;
        float top = dimen(R.dimen.nav_overhang);
        float bottom = top + dimen(R.dimen.nav_bar_height);
        float r = dimen(R.dimen.radius_l);
        float cx = w / 2f;
        float half = dimen(R.dimen.nav_notch_half_width);
        float depth = top + dimen(R.dimen.nav_notch_depth);

        path.reset();
        path.moveTo(left, top + r);
        path.quadTo(left, top, left + r, top);
        path.lineTo(cx - half, top);
        path.cubicTo(cx - half * 0.68f, top, cx - half * 0.66f, depth, cx, depth);
        path.cubicTo(cx + half * 0.66f, depth, cx + half * 0.68f, top, cx + half, top);
        path.lineTo(right - r, top);
        path.quadTo(right, top, right, top + r);
        path.lineTo(right, bottom - r);
        path.quadTo(right, bottom, right - r, bottom);
        path.lineTo(left + r, bottom);
        path.quadTo(left, bottom, left, bottom - r);
        path.close();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawPath(path, paint);
    }

    private float dimen(int id) {
        return getResources().getDimension(id);
    }
}
