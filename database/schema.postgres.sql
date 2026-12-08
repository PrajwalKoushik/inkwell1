-- ============================================================================
--  Inkwell: database schema (PostgreSQL / Neon)
--  Safe to re-run: it only creates what is missing.
-- ============================================================================

CREATE TABLE IF NOT EXISTS users (
  id            BIGSERIAL       PRIMARY KEY,
  name          VARCHAR(60)     NOT NULL,
  email         VARCHAR(254)    NOT NULL UNIQUE,
  password_hash VARCHAR(200)    NOT NULL,
  role          VARCHAR(10)     NOT NULL DEFAULT 'user' CHECK (role IN ('user', 'admin')),
  bio           VARCHAR(500)    NOT NULL DEFAULT '',
  avatar_url    VARCHAR(500)    NOT NULL DEFAULT '',
  created_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS posts (
  id           BIGSERIAL       PRIMARY KEY,
  author_id    BIGINT          NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  title        VARCHAR(200)    NOT NULL,
  content      TEXT            NOT NULL,
  cover_url    VARCHAR(500)    NOT NULL DEFAULT '',
  published    SMALLINT        NOT NULL DEFAULT 0,
  views        INTEGER         NOT NULL DEFAULT 0,
  created_at   TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
  published_at TIMESTAMP       NULL DEFAULT NULL
);

CREATE INDEX IF NOT EXISTS idx_posts_public ON posts (published, published_at);
CREATE INDEX IF NOT EXISTS idx_posts_author ON posts (author_id, created_at);
CREATE INDEX IF NOT EXISTS idx_posts_fts ON posts USING GIN (to_tsvector('english', title || ' ' || content));

CREATE TABLE IF NOT EXISTS tags (
  id   SERIAL      PRIMARY KEY,
  name VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS post_tags (
  post_id BIGINT  NOT NULL REFERENCES posts (id) ON DELETE CASCADE,
  tag_id  INTEGER NOT NULL REFERENCES tags (id)  ON DELETE CASCADE,
  PRIMARY KEY (post_id, tag_id)
);

CREATE INDEX IF NOT EXISTS idx_post_tags_tag ON post_tags (tag_id);

CREATE TABLE IF NOT EXISTS comments (
  id         BIGSERIAL     PRIMARY KEY,
  post_id    BIGINT        NOT NULL REFERENCES posts (id)    ON DELETE CASCADE,
  author_id  BIGINT        NOT NULL REFERENCES users (id)    ON DELETE CASCADE,
  parent_id  BIGINT        NULL DEFAULT NULL REFERENCES comments (id) ON DELETE CASCADE,
  body       VARCHAR(2000) NOT NULL,
  created_at TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_comments_post ON comments (post_id, created_at);
CREATE INDEX IF NOT EXISTS idx_comments_parent ON comments (parent_id);

CREATE TABLE IF NOT EXISTS post_likes (
  post_id    BIGINT    NOT NULL REFERENCES posts (id) ON DELETE CASCADE,
  user_id    BIGINT    NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (post_id, user_id)
);

CREATE INDEX IF NOT EXISTS idx_likes_user ON post_likes (user_id);

CREATE TABLE IF NOT EXISTS bookmarks (
  user_id    BIGINT    NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  post_id    BIGINT    NOT NULL REFERENCES posts (id) ON DELETE CASCADE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, post_id)
);

CREATE INDEX IF NOT EXISTS idx_bookmarks_post ON bookmarks (post_id);

CREATE TABLE IF NOT EXISTS follows (
  follower_id BIGINT    NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  followed_id BIGINT    NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (follower_id, followed_id),
  CONSTRAINT chk_follows_not_self CHECK (follower_id <> followed_id)
);

CREATE INDEX IF NOT EXISTS idx_follows_followed ON follows (followed_id, follower_id);
