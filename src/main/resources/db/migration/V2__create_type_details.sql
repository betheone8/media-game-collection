CREATE TABLE IF NOT EXISTS book_details (
    id BIGINT NOT NULL AUTO_INCREMENT,
    collection_item_id BIGINT NOT NULL,
    author VARCHAR(255),
    publisher VARCHAR(255),
    isbn VARCHAR(32),
    publication_date DATE,
    total_pages INT,
    current_pages INT,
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
    current_episode INT,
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
    progress_percent INT,
    PRIMARY KEY (id),
    CONSTRAINT uk_game_details_collection_item UNIQUE (collection_item_id),
    CONSTRAINT fk_game_details_collection_item
        FOREIGN KEY (collection_item_id) REFERENCES collection_items (id)
);
