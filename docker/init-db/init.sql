CREATE DATABASE IF NOT EXISTS workhub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE workhub;

-- 书签表
CREATE TABLE bookmark (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    url VARCHAR(2048) NOT NULL,
    title VARCHAR(512),
    description VARCHAR(2048),
    favicon_url VARCHAR(512),
    cover_image VARCHAR(512),
    is_starred TINYINT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE bookmark_tag (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    bookmark_id BIGINT NOT NULL,
    name VARCHAR(64) NOT NULL,
    INDEX idx_bookmark_id (bookmark_id),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 笔记表
CREATE TABLE note (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(256) NOT NULL,
    content LONGTEXT,
    summary VARCHAR(1024),
    folder_id BIGINT,
    word_count INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FULLTEXT INDEX ft_title_content (title, content)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE note_folder (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    parent_id BIGINT,
    sort_order INT DEFAULT 0,
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE note_tag (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    note_id BIGINT NOT NULL,
    name VARCHAR(64) NOT NULL,
    INDEX idx_note_id (note_id),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 待办表
CREATE TABLE todo (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(256) NOT NULL,
    description VARCHAR(1024),
    priority ENUM('high', 'medium', 'low') DEFAULT 'medium',
    due_date DATE,
    completed TINYINT DEFAULT 0,
    completed_at DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 番茄钟记录表
CREATE TABLE pomodoro_session (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    todo_id BIGINT,
    duration INT NOT NULL COMMENT '实际时长(秒)',
    type ENUM('work', 'short_break', 'long_break') NOT NULL,
    completed TINYINT DEFAULT 0,
    started_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    ended_at DATETIME,
    INDEX idx_started_at (started_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 爬虫任务表
CREATE TABLE scraper_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    url VARCHAR(2048) NOT NULL,
    extract_mode ENUM('css', 'xpath', 'table', 'fulltext') NOT NULL,
    extract_rule TEXT COMMENT 'CSS选择器/XPath表达式',
    status ENUM('pending', 'running', 'completed', 'failed') DEFAULT 'pending',
    result_count INT DEFAULT 0,
    error_message VARCHAR(1024),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    completed_at DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE scraper_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id BIGINT NOT NULL,
    row_index INT NOT NULL,
    data JSON NOT NULL COMMENT '提取的数据行',
    INDEX idx_task_id (task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
