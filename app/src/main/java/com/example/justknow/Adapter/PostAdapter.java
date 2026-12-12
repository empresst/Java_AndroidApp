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

    private Runnable onPostDeleted = () -> { };

    public PostAdapter(Activity context, List<Post> mlist) {
        this.mlist = mlist;
        this.context = context;
    }

    /** Called after the user deletes one of their own posts, so the screen can reload. */
    public void setOnPostDeleted(Runnable r) {
        onPostDeleted = r;
    }

    private static String myUid() {
        com.google.firebase.auth.FirebaseUser u = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        return u == null ? null : u.getUid();
    }

    /** Deletes the post's comments, then the post itself. */
    private void confirmDelete(Post post) {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(context)
                .setTitle("পোস্টটি মুছে ফেলবেন?")
                .setMessage("পোস্ট ও এর সব মন্তব্য স্থায়ীভাবে মুছে যাবে।")
                .setNegativeButton("বাতিল", null)
                .setPositiveButton("মুছুন", (d, w) -> {
                    com.google.firebase.firestore.DocumentReference ref = firestore.collection("posts").document(post.getId());
                    ref.collection("comments").get().continueWithTask(task -> {
                        com.google.firebase.firestore.WriteBatch batch = firestore.batch();
                        if (task.isSuccessful()) {
                            for (com.google.firebase.firestore.DocumentSnapshot c : task.getResult()) batch.delete(c.getReference());
                        }
                        batch.delete(ref);
                        return batch.commit();
                    }).addOnSuccessListener(x -> {
                        android.widget.Toast.makeText(context, "পোস্ট মুছে ফেলা হয়েছে", android.widget.Toast.LENGTH_SHORT).show();
                        onPostDeleted.run();
                    }).addOnFailureListener(e -> android.widget.Toast.makeText(context,
                            "মুছে ফেলা যায়নি: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show());
                })
                .show();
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

        String userId = post.getUser();
        boolean mine = userId != null && userId.equals(myUid());
        h.deletePost.setVisibility(mine ? View.VISIBLE : View.GONE);
        h.deletePost.setOnClickListener(v -> confirmDelete(post));

        h.username.setText("");
        h.profilePic.setImageResource(R.drawable.avatar_loading);
        if (userId == null) return;
        h.itemView.setTag(userId);
        firestore.collection("Users").document(userId).get().addOnSuccessListener(doc -> {
            if (!userId.equals(h.itemView.getTag()) || context.isDestroyed()) return; // row was reused
            String name = doc.getString("name");
            h.username.setText(name != null ? name : "ব্যবহারকারী");
            com.example.justknow.Avatar.show(h.profilePic, userId, name, doc.getString("image"));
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
        final android.widget.ImageButton deletePost;

        PostViewHolder(@NonNull View v) {
            super(v);
            postPic = v.findViewById(R.id.user_post);
            profilePic = v.findViewById(R.id.profile_pic);
            username = v.findViewById(R.id.username_tv);
            date = v.findViewById(R.id.date_tv);
            caption = v.findViewById(R.id.caption_tv);
            commentBtn = v.findViewById(R.id.commentBtn);
            deletePost = v.findViewById(R.id.deletePost);
        }
    }
}
