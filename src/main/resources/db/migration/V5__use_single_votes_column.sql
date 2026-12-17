ALTER TABLE posts
ADD COLUMN votes integer NOT NULL DEFAULT 0;

UPDATE posts
SET votes = upvotes - downvotes;

ALTER TABLE posts
DROP COLUMN upvotes,
DROP COLUMN downvotes;

