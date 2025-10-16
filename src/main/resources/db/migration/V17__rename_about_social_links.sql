ALTER TABLE about
    RENAME COLUMN twitter_link TO facebook_link;

ALTER TABLE about
    RENAME COLUMN linkedin_link TO youtube_link;

UPDATE about
SET facebook_link = REPLACE(facebook_link, 'twitter.com', 'facebook.com'),
    youtube_link = REPLACE(youtube_link, 'linkedin.com', 'youtube.com');
