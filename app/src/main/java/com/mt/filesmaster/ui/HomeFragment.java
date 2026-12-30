package com.mt.filesmaster.ui;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.mt.filesmaster.MainActivity;
import com.mt.filesmaster.R;
import com.mt.filesmaster.core.PermissionHelper;
import com.mt.filesmaster.core.ProviderRegistry;
import com.mt.filesmaster.provider.local.LocalProvider;
import com.mt.filesmaster.ui.FileListAdapter;

/** Home: storage summary, categories, recent. Real data Phase 1 se. */
public class HomeFragment extends Fragment {

    private static final class Cat {
        final int nameRes;
        final int iconRes;
        final int colorRes;
        final String count;
        final String size;

        Cat(int nameRes, int iconRes, int colorRes, String count, String size) {
            this.nameRes = nameRes;
            this.iconRes = iconRes;
            this.colorRes = colorRes;
            this.count = count;
            this.size = size;
        }
    }

    private static final class Recent {
        final String name;
        final String meta;
        final int iconRes;
        final int colorRes;

        Recent(String name, String meta, int iconRes, int colorRes) {
            this.name = name;
            this.meta = meta;
            this.iconRes = iconRes;
            this.colorRes = colorRes;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        bindStorage(view);
        bindCategories(view);
        bindRecent(view);

        View.OnClickListener soon = v -> showSoon();
        view.findViewById(R.id.search_bar).setOnClickListener(soon);
        view.findViewById(R.id.btn_search_top).setOnClickListener(soon);
        view.findViewById(R.id.btn_settings_top).setOnClickListener(soon);
        view.findViewById(R.id.btn_clean_up).setOnClickListener(soon);
        view.findViewById(R.id.btn_see_all).setOnClickListener(soon);

        View.OnClickListener openLocal = v -> openLocal();
        view.findViewById(R.id.tv_internal_size).setOnClickListener(openLocal);
        view.findViewById(R.id.progress_internal).setOnClickListener(openLocal);
        view.findViewById(R.id.tv_internal_pct).setOnClickListener(openLocal);
    }

    private void openLocal() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).openLocalBrowser();
        }
    }

    private void bindStorage(View root) {
        TextView internalSize = root.findViewById(R.id.tv_internal_size);
        TextView internalPct = root.findViewById(R.id.tv_internal_pct);
        ProgressBar progressInternal = root.findViewById(R.id.progress_internal);
        TextView sdSize = root.findViewById(R.id.tv_sd_size);
        TextView sdPct = root.findViewById(R.id.tv_sd_pct);
        ProgressBar progressSd = root.findViewById(R.id.progress_sd);
        TextView total = root.findViewById(R.id.tv_total_used);

        LocalProvider local = (LocalProvider) ProviderRegistry.get(LocalProvider.ID);
        if (local != null && getActivity() != null
                && PermissionHelper.hasAccess(requireActivity())) {
            long totalB = local.totalBytes();
            long freeB = local.freeBytes();
            long usedB = Math.max(0, totalB - freeB);
            int pct = totalB > 0 ? (int) (usedB * 100 / totalB) : 0;
            internalSize.setText(getString(R.string.storage_used_fmt,
                    FileListAdapter.formatSize(usedB), FileListAdapter.formatSize(totalB)));
            internalPct.setText(getString(R.string.percent_used_fmt, pct));
            progressInternal.setProgress(pct);
            total.setText(getString(R.string.total_used_fmt,
                    FileListAdapter.formatSize(usedB), FileListAdapter.formatSize(totalB)));
        } else {
            internalSize.setText(getString(R.string.storage_used_fmt, "—", "—"));
            internalPct.setText(getString(R.string.percent_used_fmt, 0));
            progressInternal.setProgress(0);
            total.setText(getString(R.string.total_used_fmt, "—", "—"));
        }

        // SD: Phase 3
        sdSize.setText(getString(R.string.storage_used_fmt, "—", "—"));
        sdPct.setText(getString(R.string.percent_used_fmt, 0));
        progressSd.setProgress(0);
    }

    private void bindCategories(View root) {
        GridLayout grid = root.findViewById(R.id.categories_grid);
        grid.removeAllViews();

        Cat[] cats = {
                new Cat(R.string.cat_images, R.drawable.ic_cat_images, R.color.cat_images, "14,240", "12.4 GB"),
                new Cat(R.string.cat_videos, R.drawable.ic_cat_videos, R.color.cat_videos, "842", "24.1 GB"),
                new Cat(R.string.cat_audio, R.drawable.ic_cat_audio, R.color.cat_audio, "1,210", "3.8 GB"),
                new Cat(R.string.cat_documents, R.drawable.ic_cat_docs, R.color.cat_docs, "3,450", "1.2 GB"),
                new Cat(R.string.cat_downloads, R.drawable.ic_cat_downloads, R.color.cat_downloads, "520", "4.5 GB"),
                new Cat(R.string.cat_apps, R.drawable.ic_cat_apps, R.color.cat_apps, "142", "8.6 GB"),
                new Cat(R.string.cat_archives, R.drawable.ic_cat_archives, R.color.cat_archives, "68", "1.1 GB"),
                new Cat(R.string.cat_favorites, R.drawable.ic_cat_favorites, R.color.cat_favorites, "45", "—"),
        };

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        int gap = getResources().getDimensionPixelSize(R.dimen.space_s);
        int cols = 4;

        for (int i = 0; i < cats.length; i++) {
            Cat c = cats[i];
            View item = inflater.inflate(R.layout.item_category, grid, false);

            ImageView icon = item.findViewById(R.id.icon);
            View iconBg = item.findViewById(R.id.icon_bg);
            TextView name = item.findViewById(R.id.name);
            TextView count = item.findViewById(R.id.count);
            TextView size = item.findViewById(R.id.size);

            int color = ContextCompat.getColor(requireContext(), c.colorRes);
            icon.setImageResource(c.iconRes);
            icon.setColorFilter(0xFFFFFFFF);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(8));
            bg.setColor(color);
            iconBg.setBackground(bg);

            name.setText(c.nameRes);
            count.setText(getString(R.string.files_count_fmt, c.count));
            size.setText(c.size);

            item.setOnClickListener(v -> showSoon());

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = 0;
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            lp.columnSpec = GridLayout.spec(i % cols, 1f);
            lp.rowSpec = GridLayout.spec(i / cols);
            lp.setMargins(gap / 2, gap / 2, gap / 2, gap / 2);
            item.setLayoutParams(lp);
            grid.addView(item);
        }
    }

    private void bindRecent(View root) {
        GridLayout grid = root.findViewById(R.id.recent_grid);
        grid.removeAllViews();

        Recent[] items = {
                new Recent("Project_Proposal.pdf", "2.4 MB · 10 min ago",
                        R.drawable.ic_cat_docs, R.color.cat_images),
                new Recent("DSC_4829.jpg", "4.1 MB · 1 hr ago",
                        R.drawable.ic_cat_images, R.color.cat_audio),
                new Recent("Budget_2026.xlsx", "850 KB · 3 hr ago",
                        R.drawable.ic_cat_docs, R.color.cat_docs),
                new Recent("Conference_Record.mp3", "18 MB · Yesterday",
                        R.drawable.ic_cat_audio, R.color.cat_audio),
        };

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        int gap = getResources().getDimensionPixelSize(R.dimen.space_s);

        for (int i = 0; i < items.length; i++) {
            Recent r = items[i];
            View item = inflater.inflate(R.layout.item_recent, grid, false);

            ImageView icon = item.findViewById(R.id.icon);
            View iconBg = item.findViewById(R.id.icon_bg);
            TextView name = item.findViewById(R.id.name);
            TextView meta = item.findViewById(R.id.meta);

            int color = ContextCompat.getColor(requireContext(), r.colorRes);
            icon.setImageResource(r.iconRes);
            icon.setColorFilter(color);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(8));
            bg.setColor((color & 0x00FFFFFF) | 0x22000000);
            iconBg.setBackground(bg);

            name.setText(r.name);
            meta.setText(r.meta);

            item.setOnClickListener(v -> showSoon());

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = 0;
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            lp.columnSpec = GridLayout.spec(i % 2, 1f);
            lp.rowSpec = GridLayout.spec(i / 2);
            lp.setMargins(gap / 2, gap / 2, gap / 2, gap / 2);
            item.setLayoutParams(lp);
            grid.addView(item);
        }
    }

    private void showSoon() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).showSnack(R.string.coming_soon);
        }
    }

    private float dp(int value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics());
    }
}
