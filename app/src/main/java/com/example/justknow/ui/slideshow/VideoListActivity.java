package com.example.justknow.ui.slideshow;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.justknow.R;
import com.example.justknow.databinding.ActivityVideoListBinding;

import java.util.List;

/** Shows the YouTube videos for one section's saved keyword. */
public class VideoListActivity extends AppCompatActivity {

    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_GROUP = "group";
    public static final String EXTRA_KEYWORD = "keyword";

    private ActivityVideoListBinding binding;
    private VideoAdapter adapter;
    private YouTubeRepository repository;
    private String keyword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVideoListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        keyword = getIntent().getStringExtra(EXTRA_KEYWORD);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getIntent().getStringExtra(EXTRA_TITLE));
            getSupportActionBar().setSubtitle(getIntent().getStringExtra(EXTRA_GROUP));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        adapter = new VideoAdapter(video -> {
            Intent intent = new Intent(this, VideoPlayerActivity.class);
            intent.putExtra(VideoPlayerActivity.EXTRA_VIDEO_ID, video.videoId);
            intent.putExtra(VideoPlayerActivity.EXTRA_TITLE, video.title);
            intent.putExtra(VideoPlayerActivity.EXTRA_CHANNEL, video.channelTitle);
            startActivity(intent);
        });
        binding.videoList.setLayoutManager(new LinearLayoutManager(this));
        binding.videoList.setAdapter(adapter);

        repository = new YouTubeRepository(this);
        binding.swipeRefresh.setOnRefreshListener(() -> load(true));
        binding.retryButton.setOnClickListener(v -> load(true));
        load(false);
    }

    private void load(boolean forceRefresh) {
        if (!binding.swipeRefresh.isRefreshing()) {
            binding.progress.setVisibility(View.VISIBLE);
        }
        binding.messageGroup.setVisibility(View.GONE);

        repository.getVideos(keyword, forceRefresh, new YouTubeRepository.Callback() {
            @Override
            public void onResult(List<YouTubeVideo> videos) {
                if (isFinishing() || isDestroyed()) return;
                binding.progress.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                adapter.setVideos(videos);
                if (videos.isEmpty()) {
                    showMessage(getString(R.string.videos_none_found));
                }
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                binding.progress.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                showMessage(message);
            }
        });
    }

    private void showMessage(String message) {
        binding.messageText.setText(message);
        binding.messageGroup.setVisibility(View.VISIBLE);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
