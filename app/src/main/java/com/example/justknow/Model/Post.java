package com.example.justknow.Model;

import com.google.firebase.firestore.Exclude;

import java.util.Date;

/** A post in the "posts" Firestore collection. */
public class Post {

    public static final String QUESTION = "question";
    public static final String BLOG = "blog";

    private String image, user, caption, type;
    private Date time;
    private long commentCount;
    private String id; // Firestore document id, filled in after loading

    public Post() {
    }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public String getUser() { return user; }
    public void setUser(String user) { this.user = user; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }

    /** "question" or "blog". Only posts made from the জিজ্ঞাসা tab are questions; older posts have no type and count as blog posts. */
    public String getType() { return type == null ? BLOG : type; }
    public void setType(String type) { this.type = type; }

    public Date getTime() { return time; }
    public void setTime(Date time) { this.time = time; }

    public long getCommentCount() { return commentCount; }
    public void setCommentCount(long commentCount) { this.commentCount = commentCount; }

    @Exclude public String getId() { return id; }
    @Exclude public void setId(String id) { this.id = id; }
}
