-- M6 标签、进度与体验记录（准备脚本）
-- 当前开发库仍由 Hibernate ddl-auto=update 创建/更新表结构（KI-003）。
-- M8 引入 Flyway 时，需先盘点已有数据库并采用安全基线或兼容策略；
-- 本脚本中的 ALTER TABLE 语句用于全新数据库，已有库由 Hibernate 补充列。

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
    content LONGTEXT NOT NULL,
    recorded_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_experience_logs_item
        FOREIGN KEY (collection_item_id) REFERENCES collection_items (id)
);

ALTER TABLE book_details ADD COLUMN current_pages INT NULL;
ALTER TABLE screen_details ADD COLUMN current_episode INT NULL;
ALTER TABLE game_details ADD COLUMN progress_percent INT NULL;
