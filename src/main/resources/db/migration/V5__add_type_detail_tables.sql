-- M5 类型专属详情表（准备脚本）
-- 当前开发库仍由 Hibernate ddl-auto=update 创建/更新表结构（KI-003）。
-- M8 引入 Flyway 时，需先盘点已有数据库并采用安全基线或兼容策略，
-- 防止本脚本在表已存在时重复执行；此文件作为可追踪的目标结构记录。

CREATE TABLE IF NOT EXISTS book_details (
    id BIGINT NOT NULL AUTO_INCREMENT,
    collection_item_id BIGINT NOT NULL,
    author VARCHAR(255),
    publisher VARCHAR(255),
    isbn VARCHAR(32),
    publication_date DATE,
    total_pages INT,
    PRIMARY KEY (id),
    CONSTRAINT uk_book_details_collection_item UNIQUE (collection_item_id),
    CONSTRAINT fk_book_details_collection_item
        FOREIGN KEY (collection_item_id) REFERENCES collection_items (id)
);

CREATE TABLE IF NOT EXISTS screen_details (
    id BIGINT NOT NULL AUTO_INCREMENT,
    collection_item_id BIGINT NOT NULL,
    director VARCHAR(255),
    cast LONGTEXT,
    release_date DATE,
    duration_minutes INT,
    total_episodes INT,
    PRIMARY KEY (id),
    CONSTRAINT uk_screen_details_collection_item UNIQUE (collection_item_id),
    CONSTRAINT fk_screen_details_collection_item
        FOREIGN KEY (collection_item_id) REFERENCES collection_items (id)
);

CREATE TABLE IF NOT EXISTS game_details (
    id BIGINT NOT NULL AUTO_INCREMENT,
    collection_item_id BIGINT NOT NULL,
    developer VARCHAR(255),
    publisher VARCHAR(255),
    release_date DATE,
    playtime_hours DECIMAL(7, 1),
    completed TINYINT(1),
    all_achievements TINYINT(1),
    PRIMARY KEY (id),
    CONSTRAINT uk_game_details_collection_item UNIQUE (collection_item_id),
    CONSTRAINT fk_game_details_collection_item
        FOREIGN KEY (collection_item_id) REFERENCES collection_items (id)
);
