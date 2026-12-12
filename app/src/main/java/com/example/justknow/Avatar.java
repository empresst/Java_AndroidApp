package com.example.justknow;

import android.widget.ImageView;

import com.bumptech.glide.Glide;

/**
 * Profile pictures. Users who never uploaded a photo get one of 12 illustrated avatars, picked
 * from their user id so each person always keeps the same one.
 *
 * Avatars: "Lorelei" by Lisa Wischofsky via DiceBear, CC0 1.0 (public domain),
 * https://www.figma.com/community/file/1198749693280469639
 */
public final class Avatar {

    private static final int[] AVATARS = {
            R.drawable.avatar_01, R.drawable.avatar_02, R.drawable.avatar_03, R.drawable.avatar_04,
            R.drawable.avatar_05, R.drawable.avatar_06, R.drawable.avatar_07, R.drawable.avatar_08,
            R.drawable.avatar_09, R.drawable.avatar_10, R.drawable.avatar_11, R.drawable.avatar_12,
    };

    private Avatar() {
    }

    /** The default avatar for a user id. */
    public static int defaultFor(String userId) {
        int h = (userId == null ? "" : userId).hashCode();
        return AVATARS[Math.floorMod(h, AVATARS.length)];
    }

    public static void show(ImageView view, String userId, String name, String imageUrl) {
        int fallback = defaultFor(userId);
        if (imageUrl != null && !imageUrl.isEmpty()) {
            // Old photos in the (now locked) Firebase Storage fail to load: fall back to the avatar.
            Glide.with(view).load(imageUrl).placeholder(R.drawable.avatar_loading).error(fallback).into(view);
        } else {
            Glide.with(view).clear(view);
            view.setImageResource(fallback);
        }
    }
}
