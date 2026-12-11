package com.example.justknow.ui.slideshow;

/** One video returned by a YouTube keyword search. */
public class YouTubeVideo {

    public final String videoId;
    public final String title;
    public final String channelTitle;
    public final String thumbnailUrl;

    public YouTubeVideo(String videoId, String title, String channelTitle, String thumbnailUrl) {
        this.videoId = videoId;
        this.title = title;
        this.channelTitle = channelTitle;
        this.thumbnailUrl = thumbnailUrl;
    }
}
