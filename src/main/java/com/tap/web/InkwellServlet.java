package com.tap.web;

import com.tap.dao.CommentDAO;
import com.tap.dao.DuplicateEmailException;
import com.tap.dao.FollowDAO;
import com.tap.dao.PostDAO;
import com.tap.dao.ReactionDAO;
import com.tap.dao.TagDAO;
import com.tap.dao.UserDAO;
import com.tap.dao.impl.CommentDAOImpl;
import com.tap.dao.impl.FollowDAOImpl;
import com.tap.dao.impl.PostDAOImpl;
import com.tap.dao.impl.ReactionDAOImpl;
import com.tap.dao.impl.TagDAOImpl;
import com.tap.dao.impl.UserDAOImpl;
import com.tap.model.Comment;
import com.tap.model.Page;
import com.tap.model.Post;
import com.tap.model.User;
import com.tap.util.ImageUpload;
import com.tap.util.LoginThrottle;
import com.tap.util.Markdown;
import com.tap.util.PasswordUtil;
import com.tap.util.Text;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

@WebServlet(urlPatterns = {"", "/feed", "/post", "/login", "/register", "/logout", "/write",
        "/edit", "/action", "/comment", "/follow", "/profile", "/saved", "/admin"})
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 5L * 1024 * 1024, maxRequestSize = 6L * 1024 * 1024)
public class InkwellServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int PAGE_SIZE = 9;
    private static final int MAX_CONTENT = 100_000;

    private final PostDAO posts = new PostDAOImpl();
    private final UserDAO users = new UserDAOImpl();
    private final CommentDAO comments = new CommentDAOImpl();
    private final FollowDAO follows = new FollowDAOImpl();
    private final ReactionDAO reactions = new ReactionDAOImpl();
    private final TagDAO tags = new TagDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        switch (path) {
            case "", "/", "/feed" -> showFeed(req, resp);
            case "/post" -> showPost(req, resp);
            case "/login" -> showAuth(req, resp, "login");
            case "/register" -> showAuth(req, resp, "register");
            case "/write" -> showEditor(req, resp, null);
            case "/edit" -> {
                Post post = findPost(req);
                if (post == null) resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                else showEditor(req, resp, post);
            }
            case "/profile" -> showProfile(req, resp);
            case "/saved" -> showSaved(req, resp);
            case "/admin" -> showAdmin(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/login" -> login(req, resp);
            case "/register" -> register(req, resp);
            case "/logout" -> logout(req, resp);
            case "/write" -> savePost(req, resp, null);
            case "/edit" -> savePost(req, resp, findPost(req));
            case "/action" -> postAction(req, resp);
            case "/comment" -> addComment(req, resp);
            case "/follow" -> updateFollow(req, resp);
            case "/profile" -> updateProfile(req, resp);
            case "/admin" -> adminAction(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showFeed(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User viewer = currentUser(req);
        boolean following = "following".equals(req.getParameter("mode"));
        if (following && viewer == null) {
            redirect(req, resp, "/login?next=%2Ffeed%3Fmode%3Dfollowing");
            return;
        }
        String q = Text.trim(req.getParameter("q"));
        String tag = Text.trim(req.getParameter("tag")).toLowerCase(Locale.ROOT);
        int pageNumber = positiveInt(req.getParameter("page"), 1);
        Page<Post> page = following
                ? posts.listFollowing(q, tag, viewer.getId(), pageNumber, PAGE_SIZE)
                : posts.listPublished(q, tag, 0, pageNumber, PAGE_SIZE);
        req.setAttribute("page", page);
        req.setAttribute("q", q);
        req.setAttribute("tag", tag);
        req.setAttribute("feedMode", following ? "following" : "for-you");
        req.setAttribute("pagerUrl", following ? "/feed" : "/");
        if (following) req.setAttribute("pagerQuery", "mode=following");
        req.setAttribute("topTags", tags.top(12));
        req.setAttribute("siteStats", users.siteStats());
        req.setAttribute("title", following ? "Stories from writers you follow"
                : q.isEmpty() && tag.isEmpty() ? "Stories from the community" : "Explore stories");
        forward(req, resp, "feed");
    }

    private void showPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long id = positiveLong(req.getParameter("id"));
        User viewer = currentUser(req);
        Post post = posts.findById(id, viewer == null ? 0 : viewer.getId());
        if (post == null || (!post.isPublished() && !canEdit(viewer, post))) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (post.isPublished()) {
            posts.incrementViews(id);
            post = posts.findById(id, viewer == null ? 0 : viewer.getId());
            if (post == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }
        boolean uploadedCover = post != null && ImageUpload.isUploadedCover(post.getCoverUrl());
        req.setAttribute("hasUploadedCover", uploadedCover);
        req.setAttribute("formCoverUrl", uploadedCover ? "" : post == null ? "" : post.getCoverUrl());
        req.setAttribute("post", post);
        req.setAttribute("postHtml", Markdown.toHtml(post.getContent()));
        req.setAttribute("comments", comments.threads(id));
        req.setAttribute("title", post.getTitle());
        forward(req, resp, "post");
    }

    private void showAuth(HttpServletRequest req, HttpServletResponse resp, String view) throws ServletException, IOException {
        if (currentUser(req) != null) {
            redirect(req, resp, "/");
            return;
        }
        req.setAttribute("title", view.equals("login") ? "Sign in" : "Create your account");
        forward(req, resp, view);
    }

    private void showEditor(HttpServletRequest req, HttpServletResponse resp, Post post) throws ServletException, IOException {
        if (requireUser(req, resp) == null) return;
        if (post != null && !canEdit(currentUser(req), post)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        boolean uploadedCover = post != null && ImageUpload.isUploadedCover(post.getCoverUrl());
        req.setAttribute("formCoverUrl", uploadedCover ? "" : post == null ? "" : post.getCoverUrl());
        req.setAttribute("post", post);
        req.setAttribute("title", post == null ? "Write a story" : "Edit story");
        forward(req, resp, "editor");
    }

    private void showProfile(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User viewer = currentUser(req);
        long id = positiveLong(req.getParameter("id"));
        if (id == 0 && viewer != null) id = viewer.getId();
        User profile = users.findById(id);
        if (profile == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        boolean isSelf = viewer != null && viewer.getId() == profile.getId();
        boolean canViewPrivate = viewer != null && (isSelf || viewer.isAdmin());
        Page<Post> page = canViewPrivate
                ? posts.listByAuthor(profile.getId(), positiveInt(req.getParameter("page"), 1), PAGE_SIZE)
                : posts.listPublished("", "", profile.getId(), positiveInt(req.getParameter("page"), 1), PAGE_SIZE);
        req.setAttribute("profile", profile);
        req.setAttribute("isOwner", isSelf);
        boolean canFollow = viewer != null && viewer.getId() != profile.getId();
        req.setAttribute("canFollow", canFollow);
        req.setAttribute("viewerFollows", canFollow && follows.isFollowing(viewer.getId(), profile.getId()));
        req.setAttribute("followerCount", follows.countFollowers(profile.getId()));
        req.setAttribute("followingCount", follows.countFollowing(profile.getId()));
        req.setAttribute("page", page);
        req.setAttribute("pagerUrl", "/profile");
        req.setAttribute("pagerQuery", "id=" + profile.getId());
        if (canViewPrivate) req.setAttribute("profileStats", users.stats(profile.getId()));
        req.setAttribute("title", profile.getName());
        forward(req, resp, "profile");
    }

    private void showSaved(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = requireUser(req, resp);
        if (user == null) return;
        req.setAttribute("page", posts.listBookmarked(user.getId(), positiveInt(req.getParameter("page"), 1), PAGE_SIZE));
        req.setAttribute("pagerUrl", "/saved");
        req.setAttribute("title", "Your reading list");
        forward(req, resp, "saved");
    }

    private void showAdmin(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = requireAdmin(req, resp);
        if (user == null) return;
        int pageNumber = positiveInt(req.getParameter("page"), 1);
        Page<Post> allPosts = posts.listAll(pageNumber, PAGE_SIZE);
        req.setAttribute("siteStats", users.siteStats());
        req.setAttribute("postsPage", allPosts);
        req.setAttribute("page", allPosts);
        req.setAttribute("usersPage", users.list(pageNumber, PAGE_SIZE));
        req.setAttribute("pagerUrl", "/admin");
        req.setAttribute("title", "Admin dashboard");
        forward(req, resp, "admin");
    }

    private void login(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String email = Text.trim(req.getParameter("email")).toLowerCase(Locale.ROOT);
        String password = req.getParameter("password");
        String key = req.getRemoteAddr() + ":" + email;
        if (!Text.isEmail(email) || password == null || password.length() > 128 || LoginThrottle.blocked(key)) {
            req.setAttribute("error", LoginThrottle.blocked(key)
                    ? "Too many sign-in attempts. Please wait ten minutes and try again."
                    : "Email or password is incorrect.");
            req.setAttribute("title", "Sign in");
            forward(req, resp, "login");
            return;
        }
        User user = users.findByEmail(email);
        if (user == null || !PasswordUtil.verify(password, user.getPasswordHash())) {
            LoginThrottle.fail(key);
            req.setAttribute("error", "Email or password is incorrect.");
            req.setAttribute("title", "Sign in");
            forward(req, resp, "login");
            return;
        }
        LoginThrottle.reset(key);
        HttpSession old = req.getSession(false);
        if (old != null) old.invalidate();
        HttpSession session = req.getSession(true);
        session.setAttribute("user", user.forSession());
        redirect(req, resp, Text.safeNext(req.getParameter("next"), "/"));
    }

    private void register(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String name = Text.trim(req.getParameter("name"));
        String email = Text.trim(req.getParameter("email")).toLowerCase(Locale.ROOT);
        String password = req.getParameter("password");
        String error = null;
        if (name.length() < 2 || name.length() > 60) error = "Your name must be between 2 and 60 characters.";
        else if (!Text.isEmail(email)) error = "Enter a valid email address.";
        else if (password == null || password.length() < 8 || password.length() > 128) error = "Use a password between 8 and 128 characters.";
        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("title", "Create your account");
            forward(req, resp, "register");
            return;
        }
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(PasswordUtil.hash(password));
        try {
            user.setId(users.create(user));
        } catch (DuplicateEmailException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("title", "Create your account");
            forward(req, resp, "register");
            return;
        }
        HttpSession old = req.getSession(false);
        if (old != null) old.invalidate();
        req.getSession(true).setAttribute("user", user.forSession());
        flash(req, "Welcome to Inkwell. Your account is ready.");
        redirect(req, resp, "/");
    }

    private void logout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) session.invalidate();
        redirect(req, resp, "/");
    }

    private void savePost(HttpServletRequest req, HttpServletResponse resp, Post existing)
            throws IOException, ServletException {
        User user = requireUser(req, resp);
        if (user == null) return;
        if ("/edit".equals(req.getServletPath()) && existing == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (existing != null && !canEdit(user, existing)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String title = Text.trim(req.getParameter("title"));
        String content = req.getParameter("content");
        if (content == null) content = "";
        String formCoverUrl = Text.trim(req.getParameter("coverUrl"));
        String coverUrl = formCoverUrl;
        boolean removeCover = "true".equals(req.getParameter("removeCover"));
        Part coverImage;
        try {
            coverImage = req.getPart("coverImage");
        } catch (IllegalStateException e) {
            resp.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE, "Cover images must be 5 MB or smaller.");
            return;
        }
        boolean hasCoverImage = coverImage != null && coverImage.getSize() > 0;
        if (!hasCoverImage && removeCover) {
            coverUrl = "";
        } else if (!hasCoverImage && coverUrl.isEmpty() && existing != null
                && ImageUpload.isUploadedCover(existing.getCoverUrl())) {
            coverUrl = existing.getCoverUrl();
        }
        String rawTags = req.getParameter("tags");
        String error = null;
        List<String> parsedTags = List.of();
        if (title.isEmpty() || title.length() > 200) error = "A title is required (up to 200 characters).";
        else if (content.isBlank() || content.length() > MAX_CONTENT) error = "Story content is required and must be at most 100,000 characters.";
        else if (!hasCoverImage && !coverUrl.isEmpty() && !Text.isHttpUrl(coverUrl)
                && !(existing != null && coverUrl.equals(existing.getCoverUrl())
                && ImageUpload.isUploadedCover(coverUrl))) error = "Cover image must be an http or https URL.";
        else {
            try {
                parsedTags = Text.parseTags(rawTags);
            } catch (IllegalArgumentException e) {
                error = e.getMessage();
            }
        }
        String uploadedCoverUrl = null;
        if (error == null && hasCoverImage) {
            try {
                uploadedCoverUrl = ImageUpload.save(coverImage);
                coverUrl = uploadedCoverUrl;
            } catch (IllegalArgumentException e) {
                error = e.getMessage();
            }
        }
        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("title", existing == null ? "Write a story" : "Edit story");
            req.setAttribute("post", existing);
            req.setAttribute("formTitle", title);
            req.setAttribute("formContent", content);
            req.setAttribute("formCoverUrl", formCoverUrl);
            req.setAttribute("formTags", rawTags);
            req.setAttribute("hasUploadedCover", existing != null && ImageUpload.isUploadedCover(existing.getCoverUrl()));
            req.setAttribute("removeCover", removeCover);
            forward(req, resp, "editor");
            return;
        }
        boolean publish = "publish".equals(req.getParameter("submit"));
        Post post = existing == null ? new Post() : existing;
        post.setAuthorId(user.getId());
        post.setTitle(title);
        post.setContent(content);
        post.setCoverUrl(coverUrl);
        post.setPublished(publish);
        long postId;
        try {
            if (existing == null) {
                postId = posts.create(post, parsedTags);
            } else {
                posts.update(post, parsedTags);
                postId = existing.getId();
            }
        } catch (RuntimeException e) {
            if (uploadedCoverUrl != null) {
                try {
                    ImageUpload.delete(uploadedCoverUrl);
                } catch (IOException cleanupError) {
                    e.addSuppressed(cleanupError);
                }
            }
            throw e;
        }
        if (existing != null && !existing.getCoverUrl().equals(coverUrl)
                && ImageUpload.isUploadedCover(existing.getCoverUrl())) {
            try {
                ImageUpload.delete(existing.getCoverUrl());
            } catch (IOException cleanupError) {
                getServletContext().log("Could not remove a replaced cover image.", cleanupError);
            }
        }
        flash(req, publish ? "Your story is published." : "Draft saved.");
        redirect(req, resp, "/post?id=" + postId);
    }

    private void postAction(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = currentUser(req);
        String action = req.getParameter("action");
        long postId = positiveLong(req.getParameter("postId"));
        if ("deleteComment".equals(action)) {
            if (user == null) {
                redirect(req, resp, "/login");
                return;
            }
            Comment comment = comments.findById(positiveLong(req.getParameter("commentId")));
            if (comment == null || comment.getPostId() != postId) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if (user.getId() != comment.getAuthorId() && user.getId() != comment.getPostAuthorId() && !user.isAdmin()) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            comments.delete(comment.getId());
            redirect(req, resp, "/post?id=" + postId + "#comments");
            return;
        }
        Post post = posts.findById(postId, user == null ? 0 : user.getId());
        if (post == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if ("delete".equals(action)) {
            if (user == null) {
                redirect(req, resp, "/login");
                return;
            }
            if (!canEdit(user, post)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            if (!posts.delete(postId)) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            cleanupUploadedCover(post.getCoverUrl());
            flash(req, "Story deleted.");
            redirect(req, resp, "/profile?id=" + post.getAuthorId());
            return;
        }
        if (!post.isPublished()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (user == null) {
            redirect(req, resp, "/login?next=" + Text.safeNext("/post?id=" + postId, "/"));
            return;
        }
        switch (action == null ? "" : action) {
            case "like" -> {
                if (post.isLikedByMe()) reactions.unlike(postId, user.getId());
                else reactions.like(postId, user.getId());
            }
            case "bookmark" -> {
                if (post.isBookmarked()) reactions.unbookmark(postId, user.getId());
                else reactions.bookmark(postId, user.getId());
            }
            default -> {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        }
        redirect(req, resp, safeReturn(req.getParameter("returnTo"), "/post?id=" + postId));
    }

    private void addComment(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = currentUser(req);
        if (user == null) {
            redirect(req, resp, "/login");
            return;
        }
        long postId = positiveLong(req.getParameter("postId"));
        Post post = posts.findById(postId, user.getId());
        if (post == null || !post.isPublished()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String body = Text.trim(req.getParameter("body"));
        if (body.isEmpty() || body.length() > 2000) {
            flashError(req, "Comments must be between 1 and 2,000 characters.");
            redirect(req, resp, "/post?id=" + postId + "#comments");
            return;
        }
        long parentId = positiveLong(req.getParameter("parentId"));
        try {
            comments.add(postId, user.getId(), parentId, body);
        } catch (IllegalArgumentException e) {
            flashError(req, e.getMessage());
        }
        redirect(req, resp, "/post?id=" + postId + "#comments");
    }

    private void updateFollow(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = requireUser(req, resp);
        if (user == null) return;
        long targetId = positiveLong(req.getParameter("targetId"));
        if (targetId == 0) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        if (targetId == user.getId()) {
            flashError(req, "You cannot follow your own account.");
            redirect(req, resp, "/profile?id=" + user.getId());
            return;
        }
        if (users.findById(targetId) == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String action = req.getParameter("action");
        if ("follow".equals(action)) {
            follows.follow(user.getId(), targetId);
            flash(req, "You are now following this writer.");
        } else if ("unfollow".equals(action)) {
            follows.unfollow(user.getId(), targetId);
            flash(req, "You unfollowed this writer.");
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        redirect(req, resp, "/profile?id=" + targetId);
    }

    private void updateProfile(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = requireUser(req, resp);
        if (user == null) return;
        String name = Text.trim(req.getParameter("name"));
        String bio = Text.trim(req.getParameter("bio"));
        String avatar = Text.trim(req.getParameter("avatarUrl"));
        if (name.length() < 2 || name.length() > 60 || bio.length() > 500
                || (!avatar.isEmpty() && !Text.isHttpUrl(avatar))) {
            flashError(req, "Check your name, bio (up to 500 characters), and avatar URL.");
            redirect(req, resp, "/profile?id=" + user.getId());
            return;
        }
        users.updateProfile(user.getId(), name, bio, avatar);
        User updated = users.findById(user.getId());
        req.getSession().setAttribute("user", updated.forSession());
        flash(req, "Profile updated.");
        redirect(req, resp, "/profile?id=" + user.getId());
    }

    private void adminAction(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User admin = requireAdmin(req, resp);
        if (admin == null) return;
        String action = req.getParameter("action");
        long id = positiveLong(req.getParameter("id"));
        if ("deletePost".equals(action)) {
            Post post = posts.findById(id, admin.getId());
            if (post == null || !posts.delete(id)) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            cleanupUploadedCover(post.getCoverUrl());
        } else if ("deleteUser".equals(action)) {
            if (id == admin.getId()) {
                flashError(req, "You cannot delete your own admin account.");
                redirect(req, resp, "/admin");
                return;
            }
            List<String> uploadedCovers = uploadedCovers(id);
            if (!users.delete(id)) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            for (String cover : uploadedCovers) cleanupUploadedCover(cover);
        } else if ("role".equals(action)) {
            String role = req.getParameter("role");
            if (id == admin.getId() || !("user".equals(role) || "admin".equals(role))) {
                flashError(req, "That role change is not allowed.");
                redirect(req, resp, "/admin");
                return;
            }
            if (!users.updateRole(id, role)) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        flash(req, "Admin changes saved.");
        redirect(req, resp, "/admin");
    }

    private List<String> uploadedCovers(long authorId) {
        List<String> covers = new java.util.ArrayList<>();
        Page<Post> page = posts.listByAuthor(authorId, 1, PAGE_SIZE);
        for (int pageNumber = 1; pageNumber <= page.getPages(); pageNumber++) {
            if (pageNumber > 1) page = posts.listByAuthor(authorId, pageNumber, PAGE_SIZE);
            for (Post post : page.getItems()) {
                if (ImageUpload.isUploadedCover(post.getCoverUrl())) covers.add(post.getCoverUrl());
            }
        }
        return covers;
    }

    private void cleanupUploadedCover(String coverUrl) {
        if (!ImageUpload.isUploadedCover(coverUrl)) return;
        try {
            ImageUpload.delete(coverUrl);
        } catch (IOException e) {
            getServletContext().log("Could not remove an uploaded cover image.", e);
        }
    }

    private Post findPost(HttpServletRequest req) {
        return posts.findById(positiveLong(req.getParameter("id")), 0);
    }

    private User requireAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = requireUser(req, resp);
        if (user != null && !user.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }
        return user;
    }

    private User requireUser(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = currentUser(req);
        if (user == null) {
            String next = req.getRequestURI().substring(req.getContextPath().length());
            redirect(req, resp, "/login?next=" + next);
            return null;
        }
        return user;
    }

    private User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        Object value = session == null ? null : session.getAttribute("user");
        if (!(value instanceof User user)) return null;
        User current = users.findById(user.getId());
        if (current == null) {
            session.invalidate();
            return null;
        }
        session.setAttribute("user", current.forSession());
        return current;
    }

    private static boolean canEdit(User user, Post post) {
        return user != null && (user.isAdmin() || user.getId() == post.getAuthorId());
    }

    private void forward(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        if (req.getAttribute("title") == null) req.setAttribute("title", "Inkwell");
        Object flash = req.getSession().getAttribute("flash");
        Object flashError = req.getSession().getAttribute("flashError");
        if (flash != null) {
            req.setAttribute("flash", flash);
            req.getSession().removeAttribute("flash");
        }
        if (flashError != null) {
            req.setAttribute("flashError", flashError);
            req.getSession().removeAttribute("flashError");
        }
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, resp);
    }

    private static void flash(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flash", message);
    }

    private static void flashError(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashError", message);
    }

    private static String safeReturn(String value, String fallback) {
        if (value == null || !value.startsWith("/post?id=") || value.contains("&")) return fallback;
        return Text.safeNext(value, fallback);
    }

    private static int positiveInt(String value, int fallback) {
        try {
            int parsed = Integer.parseInt(value);
            return parsed > 0 ? Math.min(parsed, 1_000_000) : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static long positiveLong(String value) {
        try {
            long parsed = Long.parseLong(value);
            return parsed > 0 ? parsed : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }
}
