package com.example.justknow.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.justknow.AddPostActivity;
import com.example.justknow.Adapter.PostAdapter;
import com.example.justknow.Model.Post;
import com.example.justknow.R;
import com.example.justknow.databinding.FragmentHomeBinding;
import com.example.justknow.findmydoc;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

/** Home: shortcut buttons and the community feed, split into questions and blog posts. */
public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private final List<Post> posts = new ArrayList<>();
    private PostAdapter adapter;
    private final List<Post> allPosts = new ArrayList<>();
    private String currentType = Post.QUESTION;

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);

        adapter = new PostAdapter(requireActivity(), posts);
        adapter.setOnPostDeleted(this::loadPosts);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);
        binding.swipeRefresh.setOnRefreshListener(this::loadPosts);

        binding.feedTabs.addOnTabSelectedListener(new com.google.android.material.tabs.TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(com.google.android.material.tabs.TabLayout.Tab tab) {
                currentType = tab.getPosition() == 0 ? Post.QUESTION : Post.BLOG;
                showCurrentType();
            }
            @Override public void onTabUnselected(com.google.android.material.tabs.TabLayout.Tab tab) { }
            @Override public void onTabReselected(com.google.android.material.tabs.TabLayout.Tab tab) {
                binding.recyclerView.smoothScrollToPosition(0);
            }
        });
        binding.q.setOnClickListener(v -> binding.feedTabs.selectTab(binding.feedTabs.getTabAt(0)));
        binding.blog.setOnClickListener(v -> binding.feedTabs.selectTab(binding.feedTabs.getTabAt(1)));

        // The + button posts into whichever feed is open.
        requireActivity().findViewById(R.id.fab).setOnClickListener(v -> startActivity(
                new Intent(requireContext(), AddPostActivity.class).putExtra(AddPostActivity.EXTRA_TYPE, currentType)));
        binding.help.setOnClickListener(v -> NavHostFragment.findNavController(this).navigate(R.id.nav_disease));
        binding.doc.setOnClickListener(v -> startActivity(new Intent(requireContext(), findmydoc.class)));

        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadPosts(); // also picks up a post just added in AddPostActivity
    }

    private void loadPosts() {
        binding.swipeRefresh.setRefreshing(true);
        FirebaseFirestore.getInstance().collection("posts")
                .orderBy("time", Query.Direction.DESCENDING)
                .limit(100)
                .get()
                .addOnCompleteListener(task -> {
                    if (binding == null) return;
                    binding.swipeRefresh.setRefreshing(false);
                    if (!task.isSuccessful()) {
                        Toast.makeText(getContext(), "পোস্ট লোড করা যায়নি", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    allPosts.clear();
                    for (DocumentSnapshot doc : task.getResult()) {
                        Post post = doc.toObject(Post.class);
                        if (post != null) {
                            post.setId(doc.getId());
                            allPosts.add(post);
                        }
                    }
                    showCurrentType();
                });
    }

    /** Filters on the phone, so Firestore needs no extra index. */
    private void showCurrentType() {
        if (binding == null) return;
        posts.clear();
        for (Post p : allPosts) if (currentType.equals(p.getType())) posts.add(p);
        adapter.notifyDataSetChanged();
        binding.emptyText.setText(Post.QUESTION.equals(currentType)
                ? "এখনো কোনো প্রশ্ন নেই। + চেপে প্রশ্ন করুন।" : "এখনো কোনো ব্লগ নেই। + চেপে লিখুন।");
        binding.emptyText.setVisibility(posts.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
