package com.example.justknow;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * DEBUG BUILD ONLY admin helper, started with adb:
 *   am start -n com.example.justknow/.SeedActivity --es mode list|profile|post|delete [--es ids id1,id2]
 * Output goes to logcat with tag SEED. Acts as the signed-in user.
 */
public class SeedActivity extends Activity {

    private static final String TAG = "SEED";
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String mode = getIntent().getStringExtra("mode");
        String ids = getIntent().getStringExtra("ids");
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                if ("list".equals(mode)) list();
                else if ("profile".equals(mode)) profile();
                else if ("post".equals(mode)) post();
                else if ("delete".equals(mode)) delete(ids);
                else if ("comments".equals(mode)) comments(getIntent().getStringExtra("post"), null);
                else if ("delcomments".equals(mode)) comments(getIntent().getStringExtra("post"), ids);
                Log.i(TAG, "DONE " + mode);
            } catch (Exception e) {
                Log.e(TAG, "FAILED " + mode + ": " + e);
            }
            runOnUiThread(this::finish);
        });
    }

    private String uid() {
        return FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    private void list() throws Exception {
        Log.i(TAG, "signed in as " + uid());
        for (DocumentSnapshot d : Tasks.await(db.collection("posts").orderBy("time", Query.Direction.DESCENDING).get())) {
            String user = d.getString("user");
            String name = "?";
            if (user != null) {
                DocumentSnapshot u = Tasks.await(db.collection("Users").document(user).get());
                if (u.exists()) name = u.getString("name");
            }
            String cap = String.valueOf(d.getString("caption")).replace('\n', ' ');
            if (cap.length() > 50) cap = cap.substring(0, 50) + "…";
            Log.i(TAG, "POST " + d.getId() + " | " + d.getTimestamp("time").toDate() + " | type=" + d.getString("type")
                    + " | user=" + user + " (" + name + ") | img=" + (d.getString("image") != null) + " | " + cap);
        }
    }

    private void profile() throws Exception {
        Bitmap logo = BitmapFactory.decodeResource(getResources(), R.drawable.ma);
        logo = Bitmap.createScaledBitmap(logo, 400, 400, true);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        logo.compress(Bitmap.CompressFormat.PNG, 100, out);
        Map<String, Object> m = new HashMap<>();
        m.put("name", "TryMamma টিম");
        m.put("image", "data:image/png;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP));
        Tasks.await(db.collection("Users").document(uid()).set(m));
        Log.i(TAG, "profile set for " + uid());
    }

    private void post() throws Exception {
        InputStream in = getAssets().open("team_posts.json");
        byte[] buf = new byte[in.available()];
        int n = in.read(buf);
        in.close();
        JSONArray arr = new JSONArray(new String(buf, 0, n, "UTF-8"));
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            Map<String, Object> p = new HashMap<>();
            p.put("caption", o.getString("caption"));
            p.put("type", o.getString("type"));
            p.put("user", uid());
            p.put("image", null);
            p.put("commentCount", 0);
            p.put("time", FieldValue.serverTimestamp());
            Task<?> t = db.collection("posts").add(p);
            Tasks.await(t);
            Thread.sleep(1500); // keeps the posting order in the feed
            Log.i(TAG, "posted " + (i + 1) + "/" + arr.length());
        }
    }

    /** Lists a post's comments; with ids, deletes those comments and lowers the post's count. */
    private void comments(String postId, String ids) throws Exception {
        com.google.firebase.firestore.DocumentReference post = db.collection("posts").document(postId);
        if (ids != null && !ids.isEmpty()) {
            String[] list = ids.split(",");
            for (String id : list) {
                Tasks.await(post.collection("comments").document(id.trim()).delete());
                Log.i(TAG, "deleted comment " + id.trim());
            }
            Tasks.await(post.update("commentCount", FieldValue.increment(-list.length)));
        }
        for (DocumentSnapshot c : Tasks.await(post.collection("comments").get())) {
            Log.i(TAG, "COMMENT " + c.getId() + " | user=" + c.getString("user") + " | " + c.getString("text"));
        }
        Log.i(TAG, "commentCount=" + Tasks.await(post.get()).getLong("commentCount"));
    }

    private void delete(String ids) throws Exception {
        if (ids == null || ids.isEmpty()) return;
        for (String id : ids.split(",")) {
            Tasks.await(db.collection("posts").document(id.trim()).delete());
            Log.i(TAG, "deleted " + id.trim());
        }
    }
}
