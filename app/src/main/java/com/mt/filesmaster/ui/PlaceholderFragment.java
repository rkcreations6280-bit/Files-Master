package com.mt.filesmaster.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import com.mt.filesmaster.R;

/** Jab tak asli screen na bane. */
public class PlaceholderFragment extends Fragment {
    private static final String ARG_TITLE = "title";

    public PlaceholderFragment() {
        super(R.layout.fragment_placeholder);
    }

    public static PlaceholderFragment newInstance(CharSequence title) {
        PlaceholderFragment fragment = new PlaceholderFragment();
        Bundle args = new Bundle();
        args.putCharSequence(ARG_TITLE, title);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        TextView title = view.findViewById(R.id.tv_title);
        title.setText(requireArguments().getCharSequence(ARG_TITLE));
    }
}
