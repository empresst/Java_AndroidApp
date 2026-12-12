package com.example.justknow.ui.slideshow;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.justknow.R;

import java.util.ArrayList;
import java.util.List;

/** Shows the sections, with a heading row each time the group (trimester) changes. */
public class SectionAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnSectionClick {
        void onClick(VideoSection section);
    }

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_SECTION = 1;

    /** Each row is either a String (heading) or a VideoSection. */
    private final List<Object> rows = new ArrayList<>();
    private final OnSectionClick listener;

    public SectionAdapter(List<VideoSection> sections, OnSectionClick listener) {
        this.listener = listener;
        String lastGroup = null;
        for (VideoSection s : sections) {
            if (!s.group.equals(lastGroup)) {
                rows.add(s.group);
                lastGroup = s.group;
            }
            rows.add(s);
        }
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position) instanceof String ? TYPE_HEADER : TYPE_SECTION;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) {
            return new HeaderHolder(inflater.inflate(R.layout.item_video_header, parent, false));
        }
        return new SectionHolder(inflater.inflate(R.layout.item_video_section, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object row = rows.get(position);
        if (holder instanceof HeaderHolder) {
            ((HeaderHolder) holder).title.setText((String) row);
        } else {
            final VideoSection section = (VideoSection) row;
            SectionHolder h = (SectionHolder) holder;
            h.title.setText(section.title);
            h.subtitle.setText(section.subtitle);
            h.itemView.setOnClickListener(v -> listener.onClick(section));
        }
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class HeaderHolder extends RecyclerView.ViewHolder {
        final TextView title;

        HeaderHolder(View v) {
            super(v);
            title = v.findViewById(R.id.headerTitle);
        }
    }

    static class SectionHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView subtitle;

        SectionHolder(View v) {
            super(v);
            title = v.findViewById(R.id.sectionTitle);
            subtitle = v.findViewById(R.id.sectionSubtitle);
        }
    }
}
