package com.tap.web;

import com.tap.util.ImageUpload;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@WebServlet("/uploads/*")
public class UploadedImageServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        String name = pathInfo != null && pathInfo.startsWith("/") ? pathInfo.substring(1) : null;
        Path image = ImageUpload.fileForName(name);
        if (image == null || !Files.isRegularFile(image)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        resp.setContentType(ImageUpload.contentType(name));
        resp.setContentLengthLong(Files.size(image));
        resp.setHeader("Cache-Control", "public, max-age=31536000, immutable");
        resp.setHeader("Cross-Origin-Resource-Policy", "same-origin");
        try (InputStream input = Files.newInputStream(image)) {
            input.transferTo(resp.getOutputStream());
        }
    }
}
