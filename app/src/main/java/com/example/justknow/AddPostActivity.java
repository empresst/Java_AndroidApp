package com.example.justknow;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.justknow.Model.Post;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/** New question or blog post: text, with an optional photo. */
public class AddPostActivity extends AppCompatActivity {

    private EditText mCaptionText;
    private ImageView iv;
    private ProgressBar progressBar;
    private Uri postImageUri;
    private String type; // Post.QUESTION or Post.BLOG
    private com.google.android.material.appbar.MaterialToolbar toolbar;

    public static final String EXTRA_TYPE = "type";

    private final ActivityResultLauncher<PickVisualMediaRequest> pickPhoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    postImageUri = uri;
                    iv.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_post);

        Button mAddPostBtn = findViewById(R.id.button3);
        mCaptionText = findViewById(R.id.captionPost);
        iv = findViewById(R.id.imageView6);
        progressBar = findViewById(R.id.postProgressBar);
        progressBar.setVisibility(View.INVISIBLE);

        // Starts on the tab the user came from; the radio buttons let them change it.
        type = Post.BLOG.equals(getIntent().getStringExtra(EXTRA_TYPE)) ? Post.BLOG : Post.QUESTION;
        toolbar = findViewById(R.id.toolbar2);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());
        android.widget.RadioGroup group = findViewById(R.id.typeGroup);
        group.check(Post.QUESTION.equals(type) ? R.id.typeQuestion : R.id.typeBlog);
        group.setOnCheckedChangeListener((g, checkedId) -> {
            type = checkedId == R.id.typeQuestion ? Post.QUESTION : Post.BLOG;
            updateLabels();
        });
        updateLabels();

        iv.setOnClickListener(v -> pickPhoto.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));
        mAddPostBtn.setOnClickListener(v -> post());
    }

    private void updateLabels() {
        boolean question = Post.QUESTION.equals(type);
        toolbar.setTitle(question ? "নতুন প্রশ্ন" : "নতুন পোস্ট");
        // The hint lives on the TextInputLayout that wraps the text field.
        ((com.google.android.material.textfield.TextInputLayout) mCaptionText.getParent().getParent())
                .setHint(question ? "আপনার প্রশ্ন লিখুন" : "আপনার অভিজ্ঞতা বা পরামর্শ লিখুন");
    }

    private void post() {
        String caption = mCaptionText.getText().toString().trim();
        if (caption.isEmpty()) {
            Toast.makeText(this, "কিছু লিখুন", Toast.LENGTH_SHORT).show();
            return;
        }
        progressBar.setVisibility(View.VISIBLE);

        String image = null; // photo is optional
        if (postImageUri != null) {
            try {
                image = ImageUtil.toDataUrl(this, postImageUri, 1024);
            } catch (Exception e) {
                progressBar.setVisibility(View.INVISIBLE);
                Toast.makeText(this, "ছবি লোড করা যায়নি", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Map<String, Object> postMap = new HashMap<>();
        postMap.put("image", image);
        postMap.put("user", FirebaseAuth.getInstance().getCurrentUser().getUid());
        postMap.put("caption", caption);
        postMap.put("time", FieldValue.serverTimestamp());
        postMap.put("type", type);
        postMap.put("commentCount", 0);

        FirebaseFirestore.getInstance().collection("posts").add(postMap)
                .addOnSuccessListener(ref -> {
                    Toast.makeText(this, "পোস্ট যোগ হয়েছে", Toast.LENGTH_SHORT).show();
                    finish(); // back to the feed, which refreshes on resume
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.INVISIBLE);
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
