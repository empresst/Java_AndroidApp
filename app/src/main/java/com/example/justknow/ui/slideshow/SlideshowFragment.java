package com.example.justknow.ui.slideshow;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.justknow.databinding.FragmentSlideshowBinding;

/**
 * Videos screen: a list of sections grouped by trimester. Tapping a section opens
 * {@link VideoListActivity}, which shows only the YouTube videos for that section's keyword.
 */
public class SlideshowFragment extends Fragment {

    private FragmentSlideshowBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSlideshowBinding.inflate(inflater, container, false);

        binding.sectionList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.sectionList.setAdapter(new SectionAdapter(VideoSection.ALL, section -> {
            Intent intent = new Intent(requireContext(), VideoListActivity.class);
            intent.putExtra(VideoListActivity.EXTRA_TITLE, section.title);
            intent.putExtra(VideoListActivity.EXTRA_GROUP, section.group);
            intent.putExtra(VideoListActivity.EXTRA_KEYWORD, section.keyword);
            startActivity(intent);
        }));

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
