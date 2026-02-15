CREATE DATABASE search_engine_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE search_engine_db;


CREATE TABLE documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    url TEXT NOT NULL,
    title VARCHAR(1000),

    raw_html LONGTEXT,
    cleaned_text LONGTEXT,

    domain VARCHAR(255),

    crawl_status ENUM('PENDING','CRAWLED','FAILED') DEFAULT 'PENDING',

    http_status INT,

    content_hash VARCHAR(64),

    last_crawled TIMESTAMP NULL,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    UNIQUE KEY uk_url (url(512)),
    INDEX idx_domain (domain),
    INDEX idx_status (crawl_status),
    INDEX idx_last_crawled (last_crawled)
);


CREATE TABLE terms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    term VARCHAR(255) NOT NULL,

    document_frequency INT DEFAULT 0,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY uk_term (term),
    INDEX idx_df (document_frequency)
);


CREATE TABLE inverted_index (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    term_id BIGINT NOT NULL,

    document_id BIGINT NOT NULL,

    term_frequency INT NOT NULL,

    tf DOUBLE,
    idf DOUBLE,
    tf_idf DOUBLE,

    positions TEXT,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY uk_term_doc (term_id, document_id),

    INDEX idx_term (term_id),
    INDEX idx_doc (document_id),
    INDEX idx_tfidf (tf_idf),

    CONSTRAINT fk_inv_term
        FOREIGN KEY (term_id) REFERENCES terms(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_inv_doc
        FOREIGN KEY (document_id) REFERENCES documents(id)
        ON DELETE CASCADE
);


CREATE TABLE crawl_queue (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    url TEXT NOT NULL,

    priority INT DEFAULT 5,

    depth INT DEFAULT 0,

    status ENUM('WAITING','PROCESSING','DONE','FAILED')
           DEFAULT 'WAITING',

    retry_count INT DEFAULT 0,

    last_attempt TIMESTAMP NULL,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY uk_queue_url (url(512)),
    INDEX idx_status (status),
    INDEX idx_priority (priority)
);


CREATE TABLE search_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    query TEXT NOT NULL,

    normalized_query TEXT,

    user_ip VARCHAR(100),

    user_agent TEXT,

    results_count INT,

    response_time_ms INT,

    searched_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_query (query(512)),
    INDEX idx_time (searched_at)
);


CREATE TABLE click_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    search_log_id BIGINT NOT NULL,

    document_id BIGINT NOT NULL,

    position INT,

    clicked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_search (search_log_id),
    INDEX idx_doc (document_id),

    CONSTRAINT fk_click_search
        FOREIGN KEY (search_log_id)
        REFERENCES search_logs(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_click_doc
        FOREIGN KEY (document_id)
        REFERENCES documents(id)
        ON DELETE CASCADE
);


CREATE TABLE popular_queries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    query VARCHAR(500) NOT NULL,

    search_count INT DEFAULT 1,

    last_searched TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY uk_query (query),
    INDEX idx_count (search_count)
);


CREATE TABLE autocomplete_terms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    term VARCHAR(255) NOT NULL,

    frequency INT DEFAULT 1,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY uk_term (term),
    INDEX idx_freq (frequency)
);


CREATE TABLE system_stats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    metric_name VARCHAR(255),

    metric_value DOUBLE,

    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_metric (metric_name),
    INDEX idx_time (recorded_at)
);


SET GLOBAL max_allowed_packet = 268435456;
SET GLOBAL innodb_buffer_pool_size = 1073741824;


INSERT INTO crawl_queue (url, priority)
VALUES
('https://en.wikipedia.org/wiki/Main_Page', 1),
('https://medium.com', 2),
('https://github.com/trending', 2),
('https://www.reddit.com/r/programming', 2);
