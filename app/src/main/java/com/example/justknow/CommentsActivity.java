package com.example.justknow;

import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.justknow.databinding.ActivityCommentsBinding;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

/** Comments on one post, stored in posts/{postId}/comments. */
public class CommentsActivity extends AppCompatActivity {

    public static final String EXTRA_POST_ID = "post_id";
    public static final String EXTRA_CAPTION = "caption";

    private ActivityCommentsBinding binding;
    private DocumentReference postRef;
    private final List<DocumentSnapshot> comments = new ArrayList<>();
    private final CommentAdapter adapter = new CommentAdapter();
    private final Map<String, DocumentSnapshot> users = new HashMap<>(); // name/photo cache

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCommentsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String postId = getIntent().getStringExtra(EXTRA_POST_ID);
        if (postId == null) {
            finish();
            return;
        }
        postRef = FirebaseFirestore.getInstance().collection("posts").document(postId);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.postCaption.setText(getIntent().getStringExtra(EXTRA_CAPTION));
        binding.commentList.setLayoutManager(new LinearLayoutManager(this));
        binding.commentList.setAdapter(adapter);
        binding.sendBtn.setOnClickListener(v -> send());
        load();
    }

    private void load() {
        postRef.collection("comments").orderBy("time", Query.Direction.ASCENDING).get()
                .addOnSuccessListener(snap -> {
                    comments.clear();
                    comments.addAll(snap.getDocuments());
                    adapter.notifyDataSetChanged();
                    binding.emptyText.setVisibility(comments.isEmpty() ? View.VISIBLE : View.GONE);
                    if (!comments.isEmpty()) binding.commentList.scrollToPosition(comments.size() - 1);
                })
                .addOnFailureListener(e -> Toast.makeText(this, "মন্তব্য লোড করা যায়নি", Toast.LENGTH_SHORT).show());
    }

    private void send() {
        String text = binding.commentInput.getText().toString().trim();
        if (text.isEmpty()) return;
        binding.sendBtn.setEnabled(false);

        Map<String, Object> c = new HashMap<>();
        c.put("user", FirebaseAuth.getInstance().getCurrentUser().getUid());
        c.put("text", text);
        c.put("time", FieldValue.serverTimestamp());
        postRef.collection("comments").add(c)
                .addOnSuccessListener(ref -> {
                    postRef.update("commentCount", FieldValue.increment(1));
                    binding.commentInput.setText("");
                    binding.sendBtn.setEnabled(true);
                    load();
                })
                .addOnFailureListener(e -> {
                    binding.sendBtn.setEnabled(true);
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.Holder> {

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_comment, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            DocumentSnapshot c = comments.get(position);
            h.text.setText(c.getString("text"));
            Timestamp t = c.getTimestamp("time");
            h.date.setText(t == null ? "" : DateFormat.format("dd/MM/yyyy", t.toDate()));
            h.name.setText("");
            h.pic.setImageResource(R.drawable.avatar_loading);

            String uid = c.getString("user");
            boolean mine = uid != null && uid.equals(FirebaseAuth.getInstance().getUid());
            h.delete.setVisibility(mine ? View.VISIBLE : View.GONE);
            h.delete.setOnClickListener(v -> confirmDelete(c));
            if (uid == null) return;
            h.itemView.setTag(uid);
            DocumentSnapshot cached = users.get(uid);
            if (cached != null) {
                showUser(h, cached);
            } else {
                FirebaseFirestore.getInstance().collection("Users").document(uid).get().addOnSuccessListener(u -> {
                    users.put(uid, u);
                    if (uid.equals(h.itemView.getTag()) && !isDestroyed()) showUser(h, u);
                });
            }
        }

        private void confirmDelete(DocumentSnapshot c) {
            new com.google.android.material.dialog.MaterialAlertDialogBuilder(CommentsActivity.this)
                    .setTitle("মন্তব্যটি মুছে ফেলবেন?")
                    .setNegativeButton("বাতিল", null)
                    .setPositiveButton("মুছুন", (d, w) -> c.getReference().delete()
                            .addOnSuccessListener(x -> {
                                postRef.update("commentCount", FieldValue.increment(-1));
                                load();
                            })
                            .addOnFailureListener(e -> Toast.makeText(CommentsActivity.this,
                                    "মুছে ফেলা যায়নি: " + e.getMessage(), Toast.LENGTH_LONG).show()))
                    .show();
        }

        private void showUser(Holder h, DocumentSnapshot u) {
            String name = u.getString("name");
            h.name.setText(name != null ? name : "ব্যবহারকারী");
            Avatar.show(h.pic, u.getId(), name, u.getString("image"));
        }

        @Override
        public int getItemCount() {
            return comments.size();
        }

        class Holder extends RecyclerView.ViewHolder {
            final CircleImageView pic;
            final TextView name, date, text;
            final android.widget.ImageButton delete;

            Holder(View v) {
                super(v);
                pic = v.findViewById(R.id.commentPic);
                name = v.findViewById(R.id.commentName);
                date = v.findViewById(R.id.commentDate);
                text = v.findViewById(R.id.commentText);
                delete = v.findViewById(R.id.deleteComment);
            }
        }
    }
}
