package com.example.justknow.ui.slideshow;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;

import com.example.justknow.BuildConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fetches YouTube videos for a saved keyword.
 *
 * Every keyword search costs 100 of the 10,000 free daily API units, so results are cached
 * on the phone for {@link #CACHE_DURATION_MS}. Within that time, opening the same section
 * again uses the saved results and costs nothing.
 */
public class YouTubeRepository {

    public interface Callback {
        void onResult(List<YouTubeVideo> videos);
        void onError(String message);
    }

    private static final long CACHE_DURATION_MS = 24L * 60 * 60 * 1000; // 24 hours
    private static final int MAX_RESULTS = 20;
    private static final String PREFS = "youtube_video_cache";
    private static final String SEARCH_URL = "https://www.googleapis.com/youtube/v3/search";

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private final SharedPreferences prefs;

    public YouTubeRepository(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /**
     * Returns cached videos if they are fresh, otherwise searches YouTube.
     * If the search fails but older cached results exist, those are returned instead.
     * The callback always runs on the main thread.
     */
    public void getVideos(final String keyword, final boolean forceRefresh, final Callback callback) {
        EXECUTOR.execute(() -> {
            String cachedJson = prefs.getString(dataKey(keyword), null);
            long savedAt = prefs.getLong(timeKey(keyword), 0);
            boolean fresh = System.currentTimeMillis() - savedAt < CACHE_DURATION_MS;

            if (cachedJson != null && fresh && !forceRefresh) {
                try {
                    deliver(callback, parse(cachedJson));
                    return;
                } catch (JSONException ignored) {
                    // Corrupt cache: fall through and search again.
                }
            }

            try {
                String json = search(keyword);
                List<YouTubeVideo> videos = parse(json);
                prefs.edit()
                        .putString(dataKey(keyword), json)
                        .putLong(timeKey(keyword), System.currentTimeMillis())
                        .apply();
                deliver(callback, videos);
            } catch (Exception e) {
                if (cachedJson != null) {
                    try {
                        deliver(callback, parse(cachedJson)); // show older results while offline
                        return;
                    } catch (JSONException ignored) {
                    }
                }
                final String message = e.getMessage() != null ? e.getMessage() : "ভিডিও লোড করা যায়নি। ইন্টারনেট সংযোগ দেখুন।";
                MAIN.post(() -> callback.onError(message));
            }
        });
    }

    private static void deliver(final Callback callback, final List<YouTubeVideo> videos) {
        MAIN.post(() -> callback.onResult(videos));
    }

    private static String search(String keyword) throws IOException {
        String apiKey = BuildConfig.YOUTUBE_API_KEY;
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IOException("YouTube API key is missing. Add YOUTUBE_API_KEY to local.properties and rebuild.");
        }

        Uri uri = Uri.parse(SEARCH_URL).buildUpon()
                .appendQueryParameter("part", "snippet")
                .appendQueryParameter("type", "video")
                .appendQueryParameter("q", keyword)
                .appendQueryParameter("maxResults", String.valueOf(MAX_RESULTS))
                .appendQueryParameter("safeSearch", "strict")      // family-safe results only
                .appendQueryParameter("videoEmbeddable", "true")   // must play inside the app
                .appendQueryParameter("relevanceLanguage", "en")
                .appendQueryParameter("key", apiKey)
                .build();

        HttpURLConnection conn = (HttpURLConnection) new URL(uri.toString()).openConnection();
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(15000);
        try {
            int code = conn.getResponseCode();
            InputStream stream = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
            String body = stream != null ? readAll(stream) : "";
            if (code < 200 || code >= 300) {
                throw new IOException(describeError(code, body));
            }
            return body;
        } finally {
            conn.disconnect();
        }
    }

    private static String describeError(int code, String body) {
        String reason = "";
        try {
            JSONObject error = new JSONObject(body).getJSONObject("error");
            JSONArray errors = error.optJSONArray("errors");
            if (errors != null && errors.length() > 0) {
                reason = errors.getJSONObject(0).optString("reason");
            }
        } catch (JSONException ignored) {
        }
        if ("quotaExceeded".equals(reason) || "dailyLimitExceeded".equals(reason)) {
            return "আজকের ভিডিও সীমা শেষ। আগামীকাল আবার চেষ্টা করুন।";
        }
        if ("keyInvalid".equals(reason) || code == 400 || code == 403) {
            return "YouTube refused the request (" + code + (reason.isEmpty() ? "" : ", " + reason)
                    + "). Check the API key and its restrictions.";
        }
        return "YouTube error " + code;
    }

    private static List<YouTubeVideo> parse(String json) throws JSONException {
        List<YouTubeVideo> videos = new ArrayList<>();
        JSONArray items = new JSONObject(json).optJSONArray("items");
        if (items == null) return videos;

        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            JSONObject id = item.optJSONObject("id");
            JSONObject snippet = item.optJSONObject("snippet");
            if (id == null || snippet == null) continue;

            String videoId = id.optString("videoId", "");
            String channelId = snippet.optString("channelId", "");
            if (videoId.isEmpty()
                    || VideoSection.BLOCKED_VIDEO_IDS.contains(videoId)
                    || VideoSection.BLOCKED_CHANNEL_IDS.contains(channelId)) {
                continue;
            }

            String thumb = "https://img.youtube.com/vi/" + videoId + "/hqdefault.jpg";
            JSONObject thumbs = snippet.optJSONObject("thumbnails");
            if (thumbs != null && thumbs.optJSONObject("high") != null) {
                thumb = thumbs.getJSONObject("high").optString("url", thumb);
            }

            videos.add(new YouTubeVideo(
                    videoId,
                    decode(snippet.optString("title")),
                    decode(snippet.optString("channelTitle")),
                    thumb));
        }
        return videos;
    }

    /** YouTube titles contain HTML entities such as &amp;#39; — turn them back into normal text. */
    @SuppressWarnings("deprecation")
    private static String decode(String text) {
        return Html.fromHtml(text).toString();
    }

    private static String readAll(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }

    private static String dataKey(String keyword) {
        return "data_" + keyword;
    }

    private static String timeKey(String keyword) {
        return "time_" + keyword;
    }
}
