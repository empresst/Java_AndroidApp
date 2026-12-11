package com.example.justknow.ui.slideshow;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * One tappable section on the Videos screen. Each section has a saved search keyword;
 * tapping it shows only the YouTube videos that match that keyword.
 *
 * To add, remove or change a section, edit {@link #ALL} below.
 */
public class VideoSection {

    public final String group;     // heading the section is listed under, e.g. "Trimester 1"
    public final String title;     // shown on the card
    public final String subtitle;  // short description shown under the title
    public final String keyword;   // the saved YouTube search keyword

    public VideoSection(String group, String title, String subtitle, String keyword) {
        this.group = group;
        this.title = title;
        this.subtitle = subtitle;
        this.keyword = keyword;
    }

    /** All sections, in display order. A new heading starts whenever {@code group} changes. */
    public static final List<VideoSection> ALL = Collections.unmodifiableList(Arrays.asList(
            // ---- Trimester 1 (weeks 1-12) ----
            new VideoSection("প্রথম ত্রৈমাসিক (১–১২ সপ্তাহ)", "খাবার ও পুষ্টি",
                    "শুরুর দিকে কী খাবেন, কী এড়াবেন",
                    "first trimester pregnancy diet what to eat"),
            new VideoSection("প্রথম ত্রৈমাসিক (১–১২ সপ্তাহ)", "নিরাপদ ব্যায়াম",
                    "শুরুর দিকের হালকা ব্যায়াম",
                    "first trimester safe pregnancy exercises"),
            new VideoSection("প্রথম ত্রৈমাসিক (১–১২ সপ্তাহ)", "বমি বমি ভাব কমানো",
                    "বমি ভাব ও ক্লান্তি কমানোর উপায়",
                    "morning sickness relief tips pregnancy"),

            // ---- Trimester 2 (weeks 13-26) ----
            new VideoSection("দ্বিতীয় ত্রৈমাসিক (১৩–২৬ সপ্তাহ)", "খাবার ও পুষ্টি",
                    "আয়রন, ক্যালসিয়াম ও স্বাস্থ্যকর খাবার",
                    "second trimester pregnancy nutrition healthy meals"),
            new VideoSection("দ্বিতীয় ত্রৈমাসিক (১৩–২৬ সপ্তাহ)", "গর্ভকালীন যোগব্যায়াম",
                    "শক্ত ও সচল থাকুন",
                    "second trimester prenatal yoga workout"),
            new VideoSection("দ্বিতীয় ত্রৈমাসিক (১৩–২৬ সপ্তাহ)", "কোমর ব্যথা কমানো",
                    "কোমর ও পিঠের স্ট্রেচিং",
                    "pregnancy back pain relief stretches"),

            // ---- Trimester 3 (weeks 27-40) ----
            new VideoSection("তৃতীয় ত্রৈমাসিক (২৭–৪০ সপ্তাহ)", "খাবার ও পুষ্টি",
                    "শেষ সপ্তাহগুলোতে সঠিক খাবার",
                    "third trimester pregnancy diet"),
            new VideoSection("তৃতীয় ত্রৈমাসিক (২৭–৪০ সপ্তাহ)", "প্রসবের জন্য ব্যায়াম",
                    "প্রসবের জন্য শরীর প্রস্তুত করুন",
                    "third trimester exercises for easy labour"),
            new VideoSection("তৃতীয় ত্রৈমাসিক (২৭–৪০ সপ্তাহ)", "শ্বাস-প্রশ্বাস ও প্রসব প্রস্তুতি",
                    "শ্বাসের কৌশল ও কী আশা করবেন",
                    "labour breathing techniques childbirth preparation"),

            // ---- Any time ----
            new VideoSection("যেকোনো সময়", "মানসিক স্বাস্থ্য ও বিশ্রাম",
                    "গর্ভাবস্থায় মন শান্ত রাখুন",
                    "pregnancy meditation relaxation anxiety"),
            new VideoSection("যেকোনো সময়", "নবজাতকের যত্ন",
                    "শিশুর জন্য প্রস্তুতি",
                    "newborn baby care basics for new mothers")
    ));

    /**
     * YouTube video IDs that should never be shown, even if a keyword search returns them.
     * The ID is the part after "v=" in a YouTube link, e.g. youtube.com/watch?v=VIDEO_ID
     */
    public static final Set<String> BLOCKED_VIDEO_IDS = new HashSet<>(Arrays.<String>asList(
            // "VIDEO_ID_HERE",
    ));

    /** YouTube channel IDs whose videos should never be shown. */
    public static final Set<String> BLOCKED_CHANNEL_IDS = new HashSet<>(Arrays.<String>asList(
            // "CHANNEL_ID_HERE",
    ));
}
