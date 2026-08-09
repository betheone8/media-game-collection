CREATE TABLE IF NOT EXISTS tags (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_tags_name UNIQUE (name)
);

CREATE TABLE IF NOT EXISTS collection_item_tags (
    collection_item_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    PRIMARY KEY (collection_item_id, tag_id),
    CONSTRAINT fk_collection_item_tags_item
        FOREIGN KEY (collection_item_id) REFERENCES collection_items (id),
    CONSTRAINT fk_collection_item_tags_tag
        FOREIGN KEY (tag_id) REFERENCES tags (id)
);

CREATE TABLE IF NOT EXISTS experience_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    collection_item_id BIGINT NOT NULL,
    content TINYTEXT NOT NULL,
    recorded_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_experience_logs_item
        FOREIGN KEY (collection_item_id) REFERENCES collection_items (id)
);
