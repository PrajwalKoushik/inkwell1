-- ============================================================================
--  Inkwell: demo data (4 users, 9 posts incl. 1 draft, comments, likes, saves)
--  Run AFTER schema.sql on an empty database:
--      mysql -u root -p inkwell_db < database/seed_demo.sql
--  Every demo account uses the password:  password123
--      admin@demo.com (admin), priya@demo.com, arjun@demo.com, sara@demo.com
-- ============================================================================
USE inkwell_db;
SET NAMES utf8mb4;

-- users
INSERT INTO users (id, name, email, password_hash, role, bio, created_at) VALUES
  (1, 'Demo Admin', 'admin@demo.com', 'obLD1OX2BxgpOktcbX6PkA==:d7iGv+DgXGuoJeSZtolimkqaz/WtfXX4c6ARSiA/1dk=', 'admin', 'Keeps the lights on at Inkwell and writes the occasional announcement.', NOW() - INTERVAL 30 DAY),
  (2, 'Priya Nair', 'priya@demo.com', 'obLD1OX2BxgpOktcbX6PkA==:d7iGv+DgXGuoJeSZtolimkqaz/WtfXX4c6ARSiA/1dk=', 'user', 'Backend engineer. Writes about performance, the JVM and small systems.', NOW() - INTERVAL 30 DAY),
  (3, 'Arjun Mehta', 'arjun@demo.com', 'obLD1OX2BxgpOktcbX6PkA==:d7iGv+DgXGuoJeSZtolimkqaz/WtfXX4c6ARSiA/1dk=', 'user', 'Designer who codes. Interfaces, type and the value of restraint.', NOW() - INTERVAL 30 DAY),
  (4, 'Sara Khan', 'sara@demo.com', 'obLD1OX2BxgpOktcbX6PkA==:d7iGv+DgXGuoJeSZtolimkqaz/WtfXX4c6ARSiA/1dk=', 'user', 'Technical writer. Clear explanations of unclear things.', NOW() - INTERVAL 30 DAY);

-- tags
INSERT INTO tags (id, name) VALUES
  (1, 'java'),
  (2, 'performance'),
  (3, 'writing'),
  (4, 'docs'),
  (5, 'design'),
  (6, 'ux'),
  (7, 'announcements'),
  (8, 'search'),
  (9, 'markdown'),
  (10, 'css'),
  (11, 'memory');

-- posts (published_at = when the post went public; NULL for drafts)
INSERT INTO posts (id, author_id, title, content, cover_url, published, views, created_at, updated_at, published_at) VALUES
  (1, 2, 'Why a HashMap beats a database for small apps', '# Constant time, no server

Most blog-sized datasets fit comfortably in memory. A **HashMap** gives constant-time lookups by id, and an append-only log gives you durability without running a database at all.

## What you get

- Reads that never touch the disk
- A tiny memory footprint
- One process, nothing to configure

## The shape of it

```java
Map<Long, Post> posts = new HashMap<>();
Post p = posts.get(id); // O(1)
```

> The trade-off is simple: everything must fit in RAM. For tens of thousands of posts that is a few dozen megabytes.

If your data outgrows memory, that is the day to reach for a database. Until then, keep it simple.', '', 1, 214, NOW() - INTERVAL 21 DAY - INTERVAL 0 HOUR, NOW() - INTERVAL 21 DAY - INTERVAL 0 HOUR, NOW() - INTERVAL 21 DAY - INTERVAL 0 HOUR),
  (2, 4, 'How to write documentation people actually read', 'Good documentation is mostly editing. Say one thing per paragraph, put the answer first, and cut every sentence that does not change what the reader will do next.

## A quick checklist

1. Start with what the reader wants to achieve
2. Show the shortest working example
3. Explain the why only after the how
4. Link to details instead of repeating them

Read it aloud. If you stumble, your reader will too.', '', 1, 156, NOW() - INTERVAL 17 DAY - INTERVAL 1 HOUR, NOW() - INTERVAL 17 DAY - INTERVAL 1 HOUR, NOW() - INTERVAL 17 DAY - INTERVAL 1 HOUR),
  (3, 3, 'Designing calm interfaces', 'Dark surfaces, thin borders and a single accent colour go a long way. Restraint is the whole trick.

## Three rules I keep coming back to

- **One accent.** If everything is highlighted, nothing is.
- **Hairlines over boxes.** A 1px border separates without shouting.
- **Generous space.** Padding is a feature, not wasted room.

Calm interfaces are not empty. They are *decided*.', '', 1, 189, NOW() - INTERVAL 13 DAY - INTERVAL 2 HOUR, NOW() - INTERVAL 13 DAY - INTERVAL 2 HOUR, NOW() - INTERVAL 13 DAY - INTERVAL 2 HOUR),
  (4, 1, 'Welcome to Inkwell', 'Inkwell is a small, fast blog platform written in plain Java. It keeps everything in memory, saves to an append-only log, and runs happily in a 64 MB heap.

## What you can do here

- Write posts in **Markdown** with a live preview
- Save **drafts** and publish when you are ready
- Organise with **tags** and find anything with search
- Reply to comments, like posts and save them for later

Sign in, write something, and say hello.', '', 1, 305, NOW() - INTERVAL 11 DAY - INTERVAL 3 HOUR, NOW() - INTERVAL 11 DAY - INTERVAL 3 HOUR, NOW() - INTERVAL 11 DAY - INTERVAL 3 HOUR),
  (5, 2, 'Search without a search engine', 'An inverted index maps each word to the set of posts containing it. Looking up a word is one hash lookup, and multi-word queries intersect the smallest sets first.

## Typeahead for free

Keep the words in a sorted set as well, and the last word of a query can be a *prefix*: typing `jav` finds `java`.

```java
for (String w : words.subSet(t, true, t + "\\uffff", true)) {
    union.addAll(index.get(w));
}
```

It is not Elasticsearch. It does not need to be.', '', 1, 132, NOW() - INTERVAL 9 DAY - INTERVAL 4 HOUR, NOW() - INTERVAL 9 DAY - INTERVAL 4 HOUR, NOW() - INTERVAL 9 DAY - INTERVAL 4 HOUR),
  (6, 4, 'A short guide to Markdown', 'Markdown lets you format text without leaving the keyboard.

## The essentials

Use a hash for headings, asterisks for bold and italic, square brackets for links, and a dash at the start of a line for lists.

```
# Heading
**bold** and *italic*
[a link](https://example.com)
- a list item
> a quote
```

That covers ninety percent of what you will ever write.', '', 1, 98, NOW() - INTERVAL 6 DAY - INTERVAL 0 HOUR, NOW() - INTERVAL 6 DAY - INTERVAL 0 HOUR, NOW() - INTERVAL 6 DAY - INTERVAL 0 HOUR),
  (7, 3, 'Dark mode is a design decision, not a toggle', 'Inverting colours is not a dark theme. A good dark interface has its own hierarchy: surfaces step up in lightness, borders replace shadows, and the accent colour does more work.

## Practical tips

1. Avoid pure black backgrounds; use a very dark grey
2. Separate layers with hairline borders
3. Keep body text at around 6:1 contrast, not maximum

Design it on purpose and it will feel calm.', '', 1, 77, NOW() - INTERVAL 3 DAY - INTERVAL 1 HOUR, NOW() - INTERVAL 3 DAY - INTERVAL 1 HOUR, NOW() - INTERVAL 3 DAY - INTERVAL 1 HOUR),
  (8, 2, 'Running Java in 64 MB', 'Use the serial garbage collector, cap the heap, shrink thread stacks, and skip the framework. The JDK ships an HTTP server that is plenty for a blog.

## The flags

```bash
java -Xms16m -Xmx64m -XX:+UseSerialGC -Xss256k -jar inkwell.jar
```

With ten thousand posts the process sat at about 80 MB resident. Requests stayed around a fifth of a millisecond.', '', 1, 41, NOW() - INTERVAL 1 DAY - INTERVAL 2 HOUR, NOW() - INTERVAL 1 DAY - INTERVAL 2 HOUR, NOW() - INTERVAL 1 DAY - INTERVAL 2 HOUR),
  (9, 2, 'Notes on append-only logs', 'Draft: why an append-only log makes crash recovery boring, and what compaction costs.

- Replay on start
- Skip a torn last line
- Compact into a fresh file', '', 0, 0, NOW() - INTERVAL 0 DAY - INTERVAL 3 HOUR, NOW() - INTERVAL 0 DAY - INTERVAL 3 HOUR, NULL);

-- post_tags
INSERT INTO post_tags (post_id, tag_id) VALUES
  (1, 1),
  (1, 2),
  (2, 3),
  (2, 4),
  (3, 5),
  (3, 6),
  (4, 7),
  (5, 8),
  (5, 1),
  (6, 3),
  (6, 9),
  (7, 5),
  (7, 10),
  (8, 1),
  (8, 2),
  (8, 11),
  (9, 1);

-- comments (parent_id points at the comment being replied to)
INSERT INTO comments (id, post_id, author_id, parent_id, body, created_at) VALUES
  (1, 1, 3, NULL, 'The log replay at startup is a great idea. Did you measure boot time with a large log?', NOW() - INTERVAL 20 DAY),
  (2, 1, 2, 1, 'Yes, about 0.4 seconds for 100k posts. Compaction at startup keeps it bounded.', NOW() - INTERVAL 20 DAY),
  (3, 1, 4, NULL, 'Clear and practical. The trade-offs section is what most posts skip.', NOW() - INTERVAL 19 DAY),
  (4, 2, 3, NULL, 'Short sentences, one idea per paragraph. This is the style guide I wish every team had.', NOW() - INTERVAL 16 DAY),
  (5, 3, 4, NULL, 'One accent colour is such a good constraint. Everything else just falls into place.', NOW() - INTERVAL 12 DAY),
  (6, 3, 2, NULL, 'Agreed. Thin borders also make dense tables feel calm.', NOW() - INTERVAL 12 DAY),
  (7, 3, 3, 6, 'Exactly why the tables here use hairlines instead of zebra stripes.', NOW() - INTERVAL 11 DAY),
  (8, 5, 4, NULL, 'Prefix search on the last word is a lovely touch.', NOW() - INTERVAL 8 DAY),
  (9, 7, 2, NULL, 'Would you ship a light theme too?', NOW() - INTERVAL 2 DAY),
  (10, 7, 3, 9, 'Eventually, as a second token set rather than inverted colours.', NOW() - INTERVAL 2 DAY),
  (11, 8, 3, NULL, '64 MB is wild. How many posts fit?', NOW() - INTERVAL 1 DAY),
  (12, 8, 2, 11, 'Tens of thousands of typical posts. RAM is the only limit.', NOW() - INTERVAL 1 DAY);

-- likes
INSERT INTO post_likes (post_id, user_id) VALUES
  (1, 3),
  (1, 4),
  (1, 1),
  (2, 2),
  (2, 3),
  (3, 2),
  (3, 4),
  (4, 2),
  (4, 3),
  (4, 4),
  (5, 3),
  (5, 4),
  (6, 2),
  (6, 3),
  (6, 1),
  (7, 2),
  (7, 4),
  (7, 1),
  (8, 3),
  (8, 4);

-- bookmarks (saved for later)
INSERT INTO bookmarks (user_id, post_id) VALUES
  (1, 3),
  (1, 5),
  (2, 2),
  (2, 7);
