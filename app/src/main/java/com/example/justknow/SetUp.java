package com.example.justknow;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

/** Profile screen: choose a name and profile photo. */
public class SetUp extends AppCompatActivity {

    private CircleImageView circleImageView;
    private EditText name;
    private ProgressBar pbar;
    private Uri imageUri;          // newly picked photo, if any
    private String existingImage;  // photo already saved, if any
    private String uid;
    private FirebaseFirestore firestore;

    private final ActivityResultLauncher<PickVisualMediaRequest> pickPhoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    imageUri = uri;
                    circleImageView.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_up);

        circleImageView = findViewById(R.id.pro_pic);
        name = findViewById(R.id.pro_name);
        Button savedata = findViewById(R.id.save);
        pbar = findViewById(R.id.progressBar2);
        pbar.setVisibility(View.INVISIBLE);

        firestore = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        firestore.collection("Users").document(uid).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                name.setText(doc.getString("name"));
                existingImage = doc.getString("image");
                Glide.with(SetUp.this).load(existingImage).placeholder(R.drawable.addpro).into(circleImageView);
            }
        });

        circleImageView.setOnClickListener(v -> pickPhoto.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));

        savedata.setOnClickListener(v -> save());
    }

    private void save() {
        String nname = name.getText().toString().trim();
        if (nname.isEmpty() || (imageUri == null && existingImage == null)) {
            Toast.makeText(this, "ছবি বেছে নিন এবং আপনার নাম লিখুন", Toast.LENGTH_SHORT).show();
            return;
        }
        pbar.setVisibility(View.VISIBLE);

        String image = existingImage;
        if (imageUri != null) {
            try {
                image = ImageUtil.toDataUrl(this, imageUri, 400);
            } catch (Exception e) {
                pbar.setVisibility(View.INVISIBLE);
                Toast.makeText(this, "ছবি লোড করা যায়নি", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Map<String, Object> map = new HashMap<>();
        map.put("name", nname);
        map.put("image", image);
        firestore.collection("Users").document(uid).set(map)
                .addOnSuccessListener(x -> {
                    Toast.makeText(this, "প্রোফাইল সংরক্ষণ হয়েছে", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    pbar.setVisibility(View.INVISIBLE);
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
