package com.tap.dao;

import com.tap.model.Page;
import com.tap.model.Post;
import java.util.List;

public interface PostDAO {
    /** Public list. q = search words, tag = tag name, authorId = 0 for everyone. */
    Page<Post> listPublished(String q, String tag, long authorId, int page, int size);
    /** Published posts by writers the given user follows. */
    Page<Post> listFollowing(String q, String tag, long followerId, int page, int size);
    /** The author's own posts, drafts included. */
    Page<Post> listByAuthor(long authorId, int page, int size);
    /** Posts the user saved for later. */
    Page<Post> listBookmarked(long userId, int page, int size);
    /** Every post (admin). */
    Page<Post> listAll(int page, int size);
    /** One post with counters; viewerId (0 if anonymous) fills likedByMe and bookmarked. */
    Post findById(long id, long viewerId);
    long create(Post post, List<String> tags);
    void update(Post post, List<String> tags);
    boolean delete(long id);
    void incrementViews(long id);
}
