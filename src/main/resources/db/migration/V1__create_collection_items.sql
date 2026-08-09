CREATE TABLE IF NOT EXISTS collection_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    collection_status ENUM('COMPLETED','DROPPED','IN_PROGRESS','ON_HOLD','OWNED','WISHLIST') NOT NULL,
    cover_url VARCHAR(1000),
    created_at DATETIME(6) NOT NULL,
    description LONGTEXT,
    finish_date DATE,
    media_type ENUM('BOOK','GAME','MOVIE','SERIES') NOT NULL,
    notes LONGTEXT,
    original_title VARCHAR(255),
    platform VARCHAR(255),
    rating DECIMAL(3, 1),
    start_date DATE,
    title VARCHAR(255) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_collection_items_rating
        CHECK (rating IS NULL OR (rating >= 0.0 AND rating <= 10.0))
);
