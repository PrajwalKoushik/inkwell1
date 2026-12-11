# Inkwell — Full-Stack Java Writing Community

A dynamic, server-rendered publishing platform built with **Java 21**, **Jakarta Servlets 6**, **JSP/JSTL 3**, **JDBC**, and **MySQL 8** on **Apache Tomcat 10.1**, containerized with **Docker** and deployed on **Railway**.

**Live Demo:** [https://inkwell1-production.up.railway.app/](https://inkwell1-production.up.railway.app/)

---

## Tech Stack

- **Backend:** Java 21, Jakarta Servlets 6, JSP/JSTL 3, JDBC (`mysql-connector-j`)
- **Database:** MySQL 8 (`users`, `posts`, `tags`, `post_tags`, `comments`, `post_likes`, `bookmarks`, `follows`)
- **Server & Build:** Apache Tomcat 10.1, Maven 3.9 (WAR packaging)
- **Deployment:** Multi-stage `Dockerfile` + Railway (App + Managed MySQL)

---

## Key Features

- **Authentication & Security:** Registration, login throttling, session fixation protection, PBKDF2-HMAC-SHA256 password hashing, and CSRF-protected forms (`SecurityFilter`).
- **Publishing & Markdown:** Create, edit, delete, and save private drafts or publish Markdown stories with tags.
- **Cover Image Uploads:** Upload JPEG, PNG, or GIF cover images (up to 5 MB) or link external images.
- **Social & Engagement:** Paginated public feed with search and topic filters, personalized Following feed, likes, bookmarks, and threaded comments/replies.
- **Profiles & Admin:** Public writer profiles with editable bio/avatar, plus an Admin dashboard for post and user moderation.
- **Responsive UI:** Clean editorial layout with persistent light/dark theme support.

---

## Run Locally with Docker

1. **Load the MySQL schema:**
   ```bash
   mysql -u root -p < database/schema.sql
   mysql -u root -p inkwell_db < database/seed_demo.sql   # optional demo data
   ```
2. **Build and run the container:**
   ```bash
   docker build -t inkwell-servlet .
   docker run -p 8080:8080 \
     -e INKWELL_DB_URL="jdbc:mysql://host.docker.internal:3306/inkwell_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8" \
     -e INKWELL_DB_USER="root" \
     -e INKWELL_DB_PASSWORD="your-mysql-password" \
     inkwell-servlet
   ```
3. Open `http://localhost:8080/`.

---

## Run Locally with Maven & Tomcat

Requirements: **JDK 21+**, **Maven 3.9+**, **MySQL 8+**, **Tomcat 10.1**.

1. Configure `INKWELL_DB_URL`, `INKWELL_DB_USER`, and `INKWELL_DB_PASSWORD` (or copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties`).
2. Build the WAR:
   ```bash
   mvn clean package
   ```
3. Deploy `target/inkwell.war` to Tomcat's `webapps/` directory and open `http://localhost:8080/inkwell/`.

---

## Deploy on Railway

1. Connect this repository to Railway (uses [railway.toml](railway.toml) and [Dockerfile](Dockerfile)).
2. Add a **MySQL** service and import [database/schema.sql](database/schema.sql).
3. Set `INKWELL_DB_URL`, `INKWELL_DB_USER`, and `INKWELL_DB_PASSWORD` in your app service variables and generate a public domain on port `8080`.
