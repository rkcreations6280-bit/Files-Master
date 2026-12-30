package com.mt.filesmaster.feature.browser;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.mt.filesmaster.MainActivity;
import com.mt.filesmaster.R;
import com.mt.filesmaster.core.FileNode;
import com.mt.filesmaster.core.PermissionHelper;
import com.mt.filesmaster.core.ProviderRegistry;
import com.mt.filesmaster.core.StorageProvider;
import com.mt.filesmaster.provider.local.LocalProvider;
import com.mt.filesmaster.ui.FileListAdapter;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Provider-agnostic browser. Phase 1: LocalProvider. */
public class BrowserFragment extends Fragment {
    private static final String ARG_PROVIDER = "provider";
    private static final String ARG_PATH = "path";
    private static final String ARG_TITLE = "title";

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    private String providerId;
    private String path;
    private String title;

    private RecyclerView list;
    private ProgressBar loading;
    private View empty;
    private View error;
    private TextView errorMessage;
    private View permission;
    private TextView titleView;
    private TextView subtitleView;
    private TextView breadcrumb;
    private FileListAdapter adapter;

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

        adapter = new FileListAdapter(new FileListAdapter.Listener() {
            @Override
            public void onOpen(FileNode node) {
                if (node.directory) {
                    navigateTo(node.path, node.name);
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

        titleView.setText(title);
        load();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Settings se wapas aane par permission re-check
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
        StorageProvider provider = ProviderRegistry.get(providerId);
        if (!(provider instanceof LocalProvider)) {
            popSelf();
            return true;
        }
        LocalProvider local = (LocalProvider) provider;
        String root = local.rootPath();
        if (path == null || path.isEmpty() || path.equals(root)) {
            popSelf();
            return true;
        }
        int slash = path.lastIndexOf('/');
        if (slash <= 0) {
            navigateTo(root, title);
        } else {
            String parent = path.substring(0, slash);
            if (parent.isEmpty()) parent = root;
            String name = parent.equals(root) ? title : parent.substring(parent.lastIndexOf('/') + 1);
            navigateTo(parent, name.equals(root) ? title : name);
        }
        return true;
    }

    private void navigateTo(String newPath, String displayName) {
        path = newPath;
        if (displayName != null && !displayName.isEmpty()) {
            // keep toolbar title as storage name; breadcrumb shows path
        }
        load();
    }

    private void popSelf() {
        if (getParentFragmentManager().getBackStackEntryCount() > 0) {
            getParentFragmentManager().popBackStack();
        } else if (getActivity() != null) {
            getActivity().getOnBackPressedDispatcher().onBackPressed();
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

        if (provider instanceof LocalProvider && (path == null || path.isEmpty())) {
            path = ((LocalProvider) provider).rootPath();
        }

        showState(loading);
        final String loadPath = path;
        io.execute(() -> {
            try {
                List<FileNode> nodes = provider.list(loadPath);
                main.post(() -> {
                    if (!isAdded()) return;
                    adapter.setItems(nodes);
                    updateHeader(nodes.size());
                    showState(nodes.isEmpty() ? empty : list);
                });
            } catch (Exception e) {
                main.post(() -> {
                    if (!isAdded()) return;
                    showError(e.getMessage() != null ? e.getMessage() : getString(R.string.error_list));
                });
            }
        });
    }

    private void updateHeader(int count) {
        subtitleView.setText(getString(R.string.items_count_fmt, count));
        StorageProvider provider = ProviderRegistry.get(providerId);
        String root = provider instanceof LocalProvider
                ? ((LocalProvider) provider).rootPath() : "/";
        if (path == null || path.equals(root)) {
            breadcrumb.setText(getString(R.string.internal_storage));
        } else {
            String rel = path.startsWith(root) ? path.substring(root.length()) : path;
            if (rel.startsWith("/")) rel = rel.substring(1);
            breadcrumb.setText(getString(R.string.internal_storage) + " / " + rel.replace("/", " / "));
        }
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
