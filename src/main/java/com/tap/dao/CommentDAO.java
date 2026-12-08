package com.tap.dao;

import com.tap.model.Comment;
import java.util.List;

public interface CommentDAO {
    /** @param parentId id of the comment being replied to, or 0. Replies to replies attach to the top-level comment. */
    long add(long postId, long authorId, long parentId, String body);
    /** Top-level comments, each with its replies, oldest first. */
    List<Comment> threads(long postId);
    Comment findById(long id);
    /** Deleting a comment also deletes its replies (foreign key ON DELETE CASCADE). */
    boolean delete(long id);
}
