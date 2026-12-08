package com.tap.web;

import com.tap.util.Csrf;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/*")
public class SecurityFilter implements Filter {
    @Override
    public void init(FilterConfig filterConfig) {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        req.setCharacterEncoding("UTF-8");
        res.setCharacterEncoding("UTF-8");
        res.setHeader("X-Content-Type-Options", "nosniff");
        res.setHeader("X-Frame-Options", "DENY");
        res.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");

        if (req.getRequestURI().startsWith(req.getContextPath() + "/static/")) {
            chain.doFilter(request, response);
            return;
        }
        boolean multipart = req.getContentType() != null
                && req.getContentType().toLowerCase().startsWith("multipart/form-data");
        if ("POST".equalsIgnoreCase(req.getMethod()) && multipart) {
            try {
                req.getParts();
            } catch (IllegalStateException e) {
                res.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE, "Cover images must be 5 MB or smaller.");
                return;
            }
        }
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            try {
                if (!Csrf.valid(req)) {
                    res.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or expired form token. Reload the page and try again.");
                    return;
                }
            } catch (IllegalStateException e) {
                if (multipart) {
                    res.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE, "Cover images must be 5 MB or smaller.");
                    return;
                }
                throw e;
            }
        }
        req.setAttribute("csrf", Csrf.token(req.getSession(true)));
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}
