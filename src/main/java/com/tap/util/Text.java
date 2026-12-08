package com.tap.util;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

/** Small text helpers shared by the servlets, the DAOs and the JSP functions. */
public final class Text {
    private static final Pattern SPLIT = Pattern.compile("[^\\p{L}\\p{Nd}]+");
    private static final Pattern TAG = Pattern.compile("^[\\p{L}\\p{Nd}-]{2,30}$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern URL = Pattern.compile("^https?://\\S+$");
    private static final Pattern MD_LEAD = Pattern.compile("^\\s{0,3}(#{1,6}|>|[-*]|\\d+\\.|```\\w*)\\s*");
    private static final Pattern MD_LINK = Pattern.compile("\\[([^\\]]*)]\\([^)]*\\)");
    private static final Pattern MD_MARK = Pattern.compile("[*`_]");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);

    private Text() {}

    /** HTML-escape. Everything user-written goes through this before it reaches a page. */
    public static String escape(Object o) {
        if (o == null) return "";
        String s = o.toString();
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&': sb.append("&amp;"); break;
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '"': sb.append("&quot;"); break;
                case '\'': sb.append("&#39;"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String trim(String s) { return s == null ? "" : s.strip(); }

    public static boolean isEmail(String s) { return s != null && s.length() <= 254 && EMAIL.matcher(s).matches(); }

    public static boolean isHttpUrl(String s) { return s != null && !s.isEmpty() && s.length() <= 500 && URL.matcher(s).matches(); }

    /** Lower-case words (letters and digits only), 2..40 characters, at most 5. Used by search. */
    public static List<String> tokens(String q) {
        List<String> out = new ArrayList<>();
        if (q == null) return out;
        if (q.length() > 100) q = q.substring(0, 100);
        for (String t : SPLIT.split(q.toLowerCase(Locale.ROOT))) {
            if (t.length() >= 2 && t.length() <= 40 && !out.contains(t)) out.add(t);
            if (out.size() == 5) break;
        }
        return out;
    }

    /** "Java, web design" -> [java, web-design]. Throws IllegalArgumentException with a user-readable message. */
    public static List<String> parseTags(String raw) {
        Set<String> out = new LinkedHashSet<>();
        if (raw != null) {
            for (String part : raw.split(",")) {
                String t = part.strip().toLowerCase(Locale.ROOT).replaceAll("\\s+", "-");
                if (t.startsWith("#")) t = t.substring(1);
                if (t.isEmpty()) continue;
                if (!TAG.matcher(t).matches()) throw new IllegalArgumentException("Tags can use letters, numbers and dashes (2 to 30 characters).");
                out.add(t);
            }
        }
        if (out.size() > 5) throw new IllegalArgumentException("Use at most 5 tags.");
        return new ArrayList<>(out);
    }

    /** Plain-text teaser from Markdown: skips headings and code blocks, strips marks. */
    public static String excerpt(String md) {
        if (md == null) return "";
        String t = md.length() > 1500 ? md.substring(0, 1500) : md;
        StringBuilder sb = new StringBuilder();
        boolean fence = false;
        String firstHeading = null;
        for (String line : t.split("\n")) {
            String s = line.strip();
            if (s.startsWith("```")) { fence = !fence; continue; }
            if (fence || s.isEmpty()) continue;
            if (s.startsWith("#")) { if (firstHeading == null) firstHeading = s.replaceFirst("^#+\\s*", ""); continue; }
            s = MD_LEAD.matcher(s).replaceAll("");
            s = MD_LINK.matcher(s).replaceAll("$1");
            s = MD_MARK.matcher(s).replaceAll("").strip();
            if (s.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(s);
            if (sb.length() > 220) break;
        }
        String r = sb.length() > 0 ? sb.toString() : (firstHeading == null ? "" : firstHeading);
        return r.length() > 200 ? r.substring(0, 200) + "…" : r;
    }

    public static int readMins(int chars) { return Math.max(1, Math.round(chars / 1100f)); }

    public static String date(java.util.Date d) {
        return d == null ? "" : DATE.format(new java.sql.Timestamp(d.getTime()).toInstant().atZone(ZoneId.systemDefault()));
    }

    public static String plural(long n, String word) { return n + " " + word + (n == 1 ? "" : "s"); }

    /** Only allow redirecting back to a path inside this site. */
    public static String safeNext(String next, String fallback) {
        if (next == null || !next.startsWith("/") || next.startsWith("//") || next.contains("\\") || next.contains("\n") || next.contains("\r")) return fallback;
        return next;
    }
}
