package com.example.justknow.ui.slideshow;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.justknow.R;

import java.util.ArrayList;
import java.util.List;

/** List of YouTube videos with thumbnail, title and channel name. */
public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.Holder> {

    public interface OnVideoClick {
        void onClick(YouTubeVideo video);
    }

    private final List<YouTubeVideo> videos = new ArrayList<>();
    private final OnVideoClick listener;

    public VideoAdapter(OnVideoClick listener) {
        this.listener = listener;
    }

    public void setVideos(List<YouTubeVideo> newVideos) {
        videos.clear();
        videos.addAll(newVideos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_video, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        final YouTubeVideo video = videos.get(position);
        h.title.setText(video.title);
        h.channel.setText(video.channelTitle);
        Glide.with(h.thumbnail).load(video.thumbnailUrl).centerCrop().into(h.thumbnail);
        h.itemView.setOnClickListener(v -> listener.onClick(video));
    }

    @Override
    public int getItemCount() {
        return videos.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ImageView thumbnail;
        final TextView title;
        final TextView channel;

        Holder(View v) {
            super(v);
            thumbnail = v.findViewById(R.id.videoThumbnail);
            title = v.findViewById(R.id.videoTitle);
            channel = v.findViewById(R.id.videoChannel);
        }
    }
}
