package com.tap.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** Cross-site request forgery protection: every form carries the session's random token in a hidden field. */
public final class Csrf {
    public static final String ATTR = "csrf";
    public static final String PARAM = "_csrf";
    private static final SecureRandom RND = new SecureRandom();

    private Csrf() {}

    public static String token(HttpSession session) {
        Object t = session.getAttribute(ATTR);
        if (t == null) {
            byte[] b = new byte[24];
            RND.nextBytes(b);
            t = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
            session.setAttribute(ATTR, t);
        }
        return (String) t;
    }

    public static boolean valid(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        String sent = req.getParameter(PARAM);
        if (s == null || sent == null || s.getAttribute(ATTR) == null) return false;
        return MessageDigest.isEqual(sent.getBytes(StandardCharsets.UTF_8), ((String) s.getAttribute(ATTR)).getBytes(StandardCharsets.UTF_8));
    }
}
