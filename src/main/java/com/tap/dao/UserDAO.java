package com.tap.dao;

import com.tap.model.Page;
import com.tap.model.User;
import com.tap.model.UserStats;

public interface UserDAO {
    User findById(long id);
    User findByEmail(String email);
    /** @return the new user's id. @throws DuplicateEmailException when the email is taken. */
    long create(User user);
    void updateProfile(long id, String name, String bio, String avatarUrl);
    boolean updateRole(long id, String role);
    boolean delete(long id);
    Page<User> list(int page, int size);
    int count();
    /** Posts, drafts, comments received and likes received for one author. */
    UserStats stats(long userId);
    /** Site-wide totals for the admin page (users, posts, comments). */
    UserStats siteStats();
}
