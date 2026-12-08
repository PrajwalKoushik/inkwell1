# Inkwell (Servlet + JSP + MySQL)

A dynamic, server-rendered writing community: **Java 21**, **Jakarta Servlets 6**, **JSP/JSTL 3**, **JDBC**, and **MySQL 8** on **Tomcat 10.1**. Members can publish Markdown stories, save drafts, follow writers and topics, browse a personalized following feed, like and bookmark stories, comment, and manage a profile. Admin accounts can manage posts, users, and roles.

## Status

| Part | State |
|---|---|
| Database schema and sample data (`database/`) | Ready |
| JDBC DAOs, models, validation, password hashing, Markdown rendering | Ready |
| Servlet routes, authentication, session/CSRF protection | Ready |
| JSP views, dynamic feed, profiles, editing, comments, likes, saves, admin | Ready |
| Cover image uploads (JPEG, PNG, GIF; 5 MB maximum) | Ready |
| Maven WAR build and Tomcat deployment | Ready |

## Set up the database (works now)

```bash
mysql -u root -p < database/schema.sql          # creates inkwell_db and the 7 tables
mysql -u root -p inkwell_db < database/seed_demo.sql   # optional demo data (password: password123)
```

Check it:

```sql
USE inkwell_db;
SHOW TABLES;
SELECT id, title, published, views FROM posts ORDER BY published_at DESC;
```

Start over: `mysql -u root -p < database/reset.sql` then run `schema.sql` again.

## Tables

`users` · `posts` (draft = `published 0`, FULLTEXT index on title+content) · `tags` · `post_tags` · `comments` (self-reference for replies) · `post_likes` · `bookmarks`.
Foreign keys use `ON DELETE CASCADE`, so deleting a user, post or comment removes everything that depends on it.

## Build and run

Requirements: JDK 21+, Maven 3.9+, MySQL 8+, and Tomcat 10.1.

1. Create the database and (optionally) sample data using the SQL commands above.
2. Set database connection settings. Environment variables override `src/main/resources/db.properties`:

   ```text
   INKWELL_DB_URL=jdbc:mysql://localhost:3306/inkwell_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8
   INKWELL_DB_USER=root
   INKWELL_DB_PASSWORD=your-password
   ```

   For local file-based configuration, copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` and set your password there. The local properties file is git-ignored.

3. Build the deployable WAR:

   ```bash
   mvn clean package
   ```

4. Copy `target/inkwell.war` into Tomcat's `webapps` directory and start Tomcat. Open `http://localhost:8080/inkwell/`.

Uploaded images are stored outside the WAR in `$CATALINA_BASE/inkwell-uploads` by default. Set the `inkwell.upload.dir` Java system property or `INKWELL_UPLOAD_DIR` environment variable to use another persistent directory.

The application is context-path aware, so it can also run under a different Tomcat context. Passwords are stored as PBKDF2-HMAC-SHA256 hashes; users are created with the `user` role. Promote the first admin directly in MySQL, or use the seeded `admin@demo.com` account for local testing.

## Deploy to Railway

The project includes a multi-stage Docker build for Tomcat 10.1 and Java 21. In Railway, create a project with a MySQL service and deploy this repository as a Docker service. The container deploys the WAR at the root URL and listens on Railway's `PORT`.

Configure these variables on the Tomcat service, using Railway's reference syntax for the MySQL service (shown here as `MySQL`):

```text
INKWELL_DB_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useSSL=true&serverTimezone=UTC&characterEncoding=UTF-8
INKWELL_DB_USER=${{MySQL.MYSQLUSER}}
INKWELL_DB_PASSWORD=${{MySQL.MYSQLPASSWORD}}
INKWELL_UPLOAD_DIR=/data/inkwell-uploads
```

Attach a persistent Railway volume to the Tomcat service at `/data`; without it, uploaded covers are lost when the service is replaced. Create the database tables by running `database/schema.sql` against the Railway MySQL service. Do not load `database/seed_demo.sql` on a public deployment because it creates a demo account with a known password. Promote an administrator directly in the database after registering the intended admin account.

## Vercel container build

Vercel can build `Dockerfile.vercel` as a custom container image. Configure `INKWELL_DB_URL`, `INKWELL_DB_USER`, and `INKWELL_DB_PASSWORD` with an external MySQL service before deploying; the PostgreSQL variables on an existing Vercel project are not compatible with this app.

This deployment target is not production-ready without additional state management: Vercel containers are stateless and can scale across instances, while this app keeps servlet sessions in memory and cover uploads on the local filesystem. Login sessions can be lost across instances, and uploaded files are temporary. Use a shared session store and durable object storage, or deploy the existing Tomcat Docker service on a platform with persistent volumes.

## Features

- Public paginated story feed with full-text/search fallback and topic filters.
- Follow/unfollow writers, see follower counts, and browse a personalized Following feed.
- Registration, sign-in throttling, session fixation protection, and CSRF-checked forms.
- Create, edit, publish, and privately save Markdown drafts.
- Upload JPEG, PNG, or GIF cover images up to 5 MB, or use an external image URL.
- Post detail pages with view counts, likes, bookmarks, threaded comments, and replies.
- Public writer profiles with editable bio/avatar and personal stats.
- Admin dashboard for post and account moderation and role changes.
- Responsive layout with a persistent light/dark theme toggle.

## Run the DAO smoke test (optional)

Needs the MySQL JDBC driver jar (`mysql-connector-j-8.x.jar`) and `servlet-api` on the classpath:

```bash
javac -cp "servlet-api.jar" -d out $(find src/main/java -name "*.java")
javac -cp out -d out tools/DaoSmoke.java
INKWELL_DB_PASSWORD=your_password java -cp "out:mysql-connector-j-8.4.0.jar" DaoSmoke
```

Expect `ALL DAO CHECKS PASSED`.

## Eclipse

Import the folder as an existing Maven project. Configure a Tomcat 10.1 server runtime and deploy the `inkwell` WAR artifact. The Servlet API is supplied by Tomcat; Maven packages JSTL and the MySQL JDBC driver.
