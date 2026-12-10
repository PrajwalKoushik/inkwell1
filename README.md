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

## Set up MySQL

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p inkwell_db < database/seed_demo.sql
```

The schema command creates `inkwell_db` and its seven tables. Loading `seed_demo.sql` is optional and is for local testing only; it creates demo accounts with the known password `password123`. Never load demo data into a public or production database.

Verify the database:

```sql
USE inkwell_db;
SHOW TABLES;
SELECT id, title, published, views FROM posts ORDER BY published_at DESC;
```

To reset the local database, run `mysql -u root -p < database/reset.sql`, then run `schema.sql` again.

## Tables

`users` · `posts` (draft = `published 0`, FULLTEXT index on title+content) · `tags` · `post_tags` · `comments` (self-reference for replies) · `post_likes` · `bookmarks`.
Foreign keys use `ON DELETE CASCADE`, so deleting a user, post or comment removes everything that depends on it.

## Configure, build, and run

Requirements: JDK 21+, Maven 3.9+, MySQL 8+, and Tomcat 10.1.

1. Create the MySQL database using the commands above. This application uses MySQL; PostgreSQL services such as Neon are not compatible with its JDBC driver and SQL.
2. Configure the database connection. Environment variables override the classpath `db.properties` file:

   ```text
   INKWELL_DB_URL=jdbc:mysql://127.0.0.1:3306/inkwell_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8
   INKWELL_DB_USER=root
   INKWELL_DB_PASSWORD=your-local-mysql-password
   ```

   The URL, username, and password must belong to a MySQL server and database that Tomcat can reach. For a one-session PowerShell setup, set these variables in the same window used to start Tomcat:

   ```powershell
   $env:INKWELL_DB_URL = 'jdbc:mysql://127.0.0.1:3306/inkwell_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8'
   $env:INKWELL_DB_USER = 'root'
   $env:INKWELL_DB_PASSWORD = 'your-local-mysql-password'
   ```

   Replace the password locally; do not commit real credentials. If Tomcat is launched by an IDE or service, configure these variables for that Tomcat process, not only in a separate terminal.

   Alternatively, copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` and set the local values there. This file is git-ignored. Environment variables take precedence over its values.

3. Build the deployable WAR:

   ```bash
   mvn clean package
   ```

4. Copy `target/inkwell.war` into Tomcat's `webapps` directory and start or restart Tomcat. With the filename `inkwell.war`, open `http://localhost:8080/inkwell/`. If deployed as `ROOT.war`, open `http://localhost:8080/`.

After changing `src/main/resources/db.properties`, rebuild and redeploy the WAR; editing the source file does not update an already-deployed Tomcat application. After changing environment variables, restart Tomcat so the running process picks them up.

### Database connection troubleshooting

The generic error page can also be shown for a server error: `WEB-INF/web.xml` maps both HTTP 404 and 500 responses to the same JSP. If Explore, sign-in, or registration fails, check Tomcat's `localhost` log for the underlying exception. `Access denied` means the MySQL username/password or account host is wrong; `Unknown database` usually means the URL names a database that has not been created. Confirm the schema is loaded and that the configured credentials work from the machine running Tomcat.

Uploaded images are stored outside the WAR in `$CATALINA_BASE/inkwell-uploads` by default. Set the `inkwell.upload.dir` Java system property or `INKWELL_UPLOAD_DIR` environment variable to use another persistent directory.

The application is context-path aware, so it can also run under a different Tomcat context. Passwords are stored as PBKDF2-HMAC-SHA256 hashes; users are created with the `user` role. Promote the first admin directly in MySQL, or use the seeded `admin@demo.com` account for local testing.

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

## Vercel deployment status

This checkout does not currently include `vercel.json` or `Dockerfile.vercel`, so it is not ready for Vercel container deployment until those files are added. A Vercel deployment token authenticates deployment operations; it is not a database credential. Configure `INKWELL_DB_URL`, `INKWELL_DB_USER`, and `INKWELL_DB_PASSWORD` with credentials for a reachable MySQL database. PostgreSQL/Neon credentials are not compatible.
