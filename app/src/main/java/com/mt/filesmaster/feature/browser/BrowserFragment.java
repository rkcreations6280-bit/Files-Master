package com.mt.filesmaster.feature.browser;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip;
import com.mt.filesmaster.MainActivity;
import com.mt.filesmaster.R;
import com.mt.filesmaster.core.FileNode;
import com.mt.filesmaster.core.PermissionHelper;
import com.mt.filesmaster.core.ProviderRegistry;
import com.mt.filesmaster.core.StorageProvider;
import com.mt.filesmaster.core.StorageVolumes;
import com.mt.filesmaster.provider.local.LocalProvider;
import com.mt.filesmaster.ui.FileListAdapter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BrowserFragment extends Fragment {
    private static final String ARG_PROVIDER = "provider";
    private static final String ARG_PATH = "path";
    private static final String ARG_TITLE = "title";

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    private String providerId;
    private String path;
    private String title;
    private String rootPath;

    private RecyclerView list;
    private ProgressBar loading;
    private View empty;
    private View error;
    private TextView errorMessage;
    private View permission;
    private TextView titleView;
    private TextView subtitleView;
    private LinearLayout breadcrumb;
    private TextView sectionTitle;
    private TextView storageUsedLabel;
    private TextView storagePctLabel;
    private ProgressBar storageProgress;
    private FileListAdapter adapter;
    private List<FileNode> allNodes = new ArrayList<>();
    private int filterMode; // 0 all, 1 folders only

    public static BrowserFragment newInstance(String providerId, String path, String title) {
        BrowserFragment f = new BrowserFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PROVIDER, providerId);
        args.putString(ARG_PATH, path);
        args.putString(ARG_TITLE, title);
        f.setArguments(args);
        return f;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle args = requireArguments();
        providerId = args.getString(ARG_PROVIDER, LocalProvider.ID);
        path = args.getString(ARG_PATH, "");
        title = args.getString(ARG_TITLE, getString(R.string.internal_storage));
        if (savedInstanceState != null) {
            path = savedInstanceState.getString(ARG_PATH, path);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_browser, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        titleView = view.findViewById(R.id.title);
        subtitleView = view.findViewById(R.id.subtitle);
        breadcrumb = view.findViewById(R.id.breadcrumb);
        list = view.findViewById(R.id.list);
        loading = view.findViewById(R.id.loading);
        empty = view.findViewById(R.id.empty);
        error = view.findViewById(R.id.error);
        errorMessage = view.findViewById(R.id.error_message);
        permission = view.findViewById(R.id.permission);
        sectionTitle = view.findViewById(R.id.section_title);
        storageUsedLabel = view.findViewById(R.id.storage_used_label);
        storagePctLabel = view.findViewById(R.id.storage_pct_label);
        storageProgress = view.findViewById(R.id.storage_progress);

        adapter = new FileListAdapter(new FileListAdapter.Listener() {
            @Override
            public void onOpen(FileNode node) {
                if (node.directory) {
                    navigateTo(node.path);
                } else if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).showSnack(R.string.coming_soon);
                }
            }

            @Override
            public void onMore(FileNode node, View anchor) {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).showSnack(R.string.coming_soon);
                }
            }
        });
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);

        view.findViewById(R.id.btn_back).setOnClickListener(v -> handleBack());
        view.findViewById(R.id.btn_retry).setOnClickListener(v -> load());
        view.findViewById(R.id.btn_grant).setOnClickListener(v ->
                PermissionHelper.ensureAccess(requireActivity()));
        view.findViewById(R.id.btn_search).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).showSnack(R.string.coming_soon);
            }
        });

        Chip chipAll = view.findViewById(R.id.chip_all);
        Chip chipFolders = view.findViewById(R.id.chip_folders);
        chipAll.setOnClickListener(v -> {
            filterMode = 0;
            applyFilter();
        });
        chipFolders.setOnClickListener(v -> {
            filterMode = 1;
            applyFilter();
        });
        view.findViewById(R.id.chip_recent).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).showSnack(R.string.coming_soon);
            }
            chipAll.setChecked(true);
        });
        view.findViewById(R.id.chip_large).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).showSnack(R.string.coming_soon);
            }
            chipAll.setChecked(true);
        });

        titleView.setText(R.string.browser_title);
        load();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (permission.getVisibility() == View.VISIBLE
                && PermissionHelper.hasAccess(requireActivity())) {
            load();
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(ARG_PATH, path);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        io.shutdownNow();
    }

    public boolean handleBack() {
        ensureRoot();
        if (path == null || path.isEmpty() || path.equals(rootPath)) {
            popSelf();
            return true;
        }
        int slash = path.lastIndexOf('/');
        if (slash <= 0) {
            navigateTo(rootPath);
        } else {
            String parent = path.substring(0, slash);
            if (parent.isEmpty()) parent = rootPath;
            navigateTo(parent);
        }
        return true;
    }

    private void ensureRoot() {
        if (rootPath != null) return;
        StorageProvider provider = ProviderRegistry.get(providerId);
        if (provider instanceof LocalProvider) {
            rootPath = ((LocalProvider) provider).rootPath();
        } else {
            rootPath = "/";
        }
    }

    private void navigateTo(String newPath) {
        path = newPath;
        load();
    }

    private void popSelf() {
        if (getParentFragmentManager().getBackStackEntryCount() > 0) {
            getParentFragmentManager().popBackStack();
        }
    }

    private void load() {
        if (!PermissionHelper.hasAccess(requireActivity())) {
            showState(permission);
            return;
        }

        final StorageProvider provider = ProviderRegistry.get(providerId);
        if (provider == null) {
            showError(getString(R.string.error_list));
            return;
        }

        ensureRoot();
        if (path == null || path.isEmpty()) path = rootPath;

        showState(loading);
        bindStorageCard();
        final String loadPath = path;
        io.execute(() -> {
            try {
                final List<FileNode> nodes = provider.list(loadPath);
                main.post(() -> {
                    if (!isAdded()) return;
                    allNodes = nodes;
                    applyFilter();
                    updateHeader();
                    buildBreadcrumb();
                });
            } catch (Exception e) {
                main.post(() -> {
                    if (!isAdded()) return;
                    showError(e.getMessage() != null ? e.getMessage() : getString(R.string.error_list));
                });
            }
        });
    }

    private void applyFilter() {
        List<FileNode> shown = new ArrayList<>();
        for (FileNode n : allNodes) {
            if (filterMode == 1 && !n.directory) continue;
            shown.add(n);
        }
        adapter.setItems(shown);
        sectionTitle.setText(getString(R.string.section_files_fmt, shown.size()));
        showState(shown.isEmpty() ? empty : list);
    }

    private void bindStorageCard() {
        StorageVolumes.Volume vol = StorageVolumes.primary(requireContext());
        if (vol == null) {
            storageUsedLabel.setText("—");
            storagePctLabel.setText("");
            storageProgress.setProgress(0);
            return;
        }
        storageUsedLabel.setText(getString(R.string.storage_used_short_fmt,
                FileListAdapter.formatSize(vol.usedBytes()),
                FileListAdapter.formatSize(vol.totalBytes)));
        storagePctLabel.setText(vol.usedPercent() + "%");
        storageProgress.setProgress(vol.usedPercent());
        subtitleView.setText(getString(R.string.storage_used_fmt,
                FileListAdapter.formatSize(vol.usedBytes()),
                FileListAdapter.formatSize(vol.totalBytes))
                + " (" + vol.usedPercent() + "% used)");
    }

    private void updateHeader() {
        // subtitle already set in bindStorageCard
    }

    private void buildBreadcrumb() {
        breadcrumb.removeAllViews();
        ensureRoot();

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        addCrumb(inflater, getString(R.string.breadcrumb_home), null, true);
        addSep();
        addCrumb(inflater, title != null ? title : getString(R.string.internal_storage),
                rootPath, path.equals(rootPath));

        if (path != null && !path.equals(rootPath) && path.startsWith(rootPath)) {
            String rel = path.substring(rootPath.length());
            if (rel.startsWith("/")) rel = rel.substring(1);
            if (!rel.isEmpty()) {
                String[] parts = rel.split("/");
                StringBuilder accum = new StringBuilder(rootPath);
                for (int i = 0; i < parts.length; i++) {
                    if (parts[i].isEmpty()) continue;
                    accum.append('/').append(parts[i]);
                    final String target = accum.toString();
                    boolean last = i == parts.length - 1;
                    addSep();
                    addCrumb(inflater, parts[i], target, last);
                }
            }
        }
    }

    private void addSep() {
        TextView sep = new TextView(requireContext());
        sep.setText(" › ");
        sep.setTextSize(13f);
        sep.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.on_surface_variant));
        breadcrumb.addView(sep);
    }

    private void addCrumb(LayoutInflater inflater, String label, final String targetPath,
                          boolean current) {
        TextView chip = new TextView(requireContext());
        chip.setText(label);
        chip.setTextSize(13f);
        int pad = getResources().getDimensionPixelSize(R.dimen.space_s);
        chip.setPadding(pad, pad / 2, pad, pad / 2);
        if (current) {
            chip.setBackgroundResource(R.drawable.bg_storage_slot);
            chip.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.on_surface));
        } else {
            chip.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.primary));
            chip.setOnClickListener(v -> {
                if (targetPath == null) {
                    popSelf();
                } else {
                    navigateTo(targetPath);
                }
            });
        }
        breadcrumb.addView(chip);
    }

    private void showError(String msg) {
        errorMessage.setText(msg);
        showState(error);
    }

    private void showState(View visible) {
        list.setVisibility(visible == list ? View.VISIBLE : View.GONE);
        loading.setVisibility(visible == loading ? View.VISIBLE : View.GONE);
        empty.setVisibility(visible == empty ? View.VISIBLE : View.GONE);
        error.setVisibility(visible == error ? View.VISIBLE : View.GONE);
        permission.setVisibility(visible == permission ? View.VISIBLE : View.GONE);
    }
}
