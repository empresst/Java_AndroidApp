package com.example.justknow.Adapter;

import android.app.Activity;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.justknow.Model.Post;
import com.example.justknow.R;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.PostViewHolder> {

    private final List<Post> mlist;
    private final Activity context;
    private final FirebaseFirestore firestore = FirebaseFirestore.getInstance();

    public PostAdapter(Activity context, List<Post> mlist) {
        this.mlist = mlist;
        this.context = context;
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new PostViewHolder(LayoutInflater.from(context).inflate(R.layout.each_post, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder h, int position) {
        Post post = mlist.get(position);
        h.caption.setText(post.getCaption());
        h.date.setText(post.getTime() == null ? "" : DateFormat.format("dd/MM/yyyy", post.getTime()));
        if (post.getImage() == null || post.getImage().isEmpty()) {
            h.postPic.setVisibility(View.GONE);
            Glide.with(context).clear(h.postPic);
        } else {
            h.postPic.setVisibility(View.VISIBLE);
            Glide.with(context).load(post.getImage()).into(h.postPic);
        }
        long n = post.getCommentCount();
        h.commentBtn.setText(n > 0 ? "💬 মন্তব্য (" + String.format(new java.util.Locale("bn", "BD"), "%d", n) + ")" : "💬 মন্তব্য করুন");
        h.commentBtn.setOnClickListener(v -> context.startActivity(
                new android.content.Intent(context, com.example.justknow.CommentsActivity.class)
                        .putExtra(com.example.justknow.CommentsActivity.EXTRA_POST_ID, post.getId())
                        .putExtra(com.example.justknow.CommentsActivity.EXTRA_CAPTION, post.getCaption())));

        h.username.setText("");
        h.profilePic.setImageResource(R.drawable.ma);
        String userId = post.getUser();
        if (userId == null) return;
        h.itemView.setTag(userId);
        firestore.collection("Users").document(userId).get().addOnSuccessListener(doc -> {
            if (!userId.equals(h.itemView.getTag()) || context.isDestroyed()) return; // row was reused
            String name = doc.getString("name");
            h.username.setText(name != null ? name : "ব্যবহারকারী");
            Glide.with(context).load(doc.getString("image")).placeholder(R.drawable.ma).into(h.profilePic);
        });
    }

    @Override
    public int getItemCount() {
        return mlist.size();
    }

    static class PostViewHolder extends RecyclerView.ViewHolder {
        final ImageView postPic;
        final CircleImageView profilePic;
        final TextView username, date, caption;
        final com.google.android.material.button.MaterialButton commentBtn;

        PostViewHolder(@NonNull View v) {
            super(v);
            postPic = v.findViewById(R.id.user_post);
            profilePic = v.findViewById(R.id.profile_pic);
            username = v.findViewById(R.id.username_tv);
            date = v.findViewById(R.id.date_tv);
            caption = v.findViewById(R.id.caption_tv);
            commentBtn = v.findViewById(R.id.commentBtn);
        }
    }
}
