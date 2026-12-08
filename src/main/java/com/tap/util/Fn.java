package com.tap.util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Static methods exposed to JSP pages as EL functions (see WEB-INF/inkwell.tld). Used as ${i:h(x)}. */
public final class Fn {
    private Fn() {}
    public static String h(Object o) { return Text.escape(o); }
    public static String md(String s) { return Markdown.toHtml(s); }
    public static String cover(long id, String cls) { return CoverArt.svg(id, cls); }
    public static String heroArt() { return CoverArt.heroStreaks(); }
    public static String date(java.util.Date d) { return Text.date(d); }
    public static String plural(long n, String word) { return Text.plural(n, word); }
    public static String imageUrl(String value, String contextPath) {
        if (value == null) return "";
        return ImageUpload.isUploadedCover(value) ? (contextPath == null ? "" : contextPath) + value : value;
    }
    public static String enc(String s) { return s == null ? "" : URLEncoder.encode(s, StandardCharsets.UTF_8); }
    public static boolean isUrl(String s) { return Text.isHttpUrl(s); }
    public static String initial(String name) {
        if (name == null || name.isBlank()) return "?";
        return name.strip().substring(0, name.strip().offsetByCodePoints(0, 1)).toUpperCase();
    }
}
