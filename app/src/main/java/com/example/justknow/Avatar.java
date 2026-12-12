package com.example.justknow;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

/**
 * Profile pictures. Users who never uploaded a photo get a colored circle with the first letter
 * of their name; the color comes from their user id, so each person keeps the same distinct color.
 */
public final class Avatar {

    private static final int[] COLORS = {
            0xFFE75480, 0xFF8E44AD, 0xFF2E86C1, 0xFF17A589, 0xFFD68910,
            0xFFCB4335, 0xFF1ABC9C, 0xFF5D6D7E, 0xFFAF7AC5, 0xFF52BE80,
    };

    private Avatar() {
    }

    public static void show(ImageView view, String userId, String name, String imageUrl) {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            // Old photos in the (now locked) Firebase Storage fail to load: fall back to the letter avatar.
            android.graphics.drawable.BitmapDrawable fallback =
                    new android.graphics.drawable.BitmapDrawable(view.getResources(), letter(userId, name));
            Glide.with(view).load(imageUrl).placeholder(fallback).error(fallback).into(view);
        } else {
            Glide.with(view).clear(view);
            view.setImageBitmap(letter(userId, name));
        }
    }

    private static Bitmap letter(String userId, String name) {
        int size = 128;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        int color = COLORS[Math.abs((userId == null ? "" : userId).hashCode()) % COLORS.length];
        c.drawColor(color);

        String initial = "?";
        if (name != null && !name.trim().isEmpty()) {
            initial = new String(Character.toChars(name.trim().codePointAt(0))).toUpperCase();
        }
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.WHITE);
        p.setTextSize(size * 0.5f);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setTextAlign(Paint.Align.CENTER);
        float y = size / 2f - (p.descent() + p.ascent()) / 2f;
        c.drawText(initial, size / 2f, y, p);
        return bmp;
    }
}
