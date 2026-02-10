-- Emotion Particles Database Schema v1.0
-- Date: 2026-02-03

-- =============================================================================
-- USERS TABLE
-- =============================================================================
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    avatar_url VARCHAR(255),
    nickname VARCHAR(50),
    gender TINYINT,
    birthday DATE,
    bio VARCHAR(200),
    settings TEXT,
    role TINYINT NOT NULL DEFAULT 1 COMMENT '1=user, 2=admin',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1=normal, 2=frozen, 3=deleted',
    last_login_at DATETIME,
    email_verified TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_status ON users(status);

-- =============================================================================
-- EMOTION TAGS TABLE (predefined emotions)
-- =============================================================================
CREATE TABLE emotion_tags (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(20) NOT NULL,
    color VARCHAR(10) NOT NULL,
    emoji VARCHAR(5) NOT NULL,
    description VARCHAR(100),
    is_active TINYINT NOT NULL DEFAULT 1,
    sort_order INT NOT NULL DEFAULT 0
);

-- Insert default emotion tags
INSERT INTO emotion_tags (name, color, emoji, description, sort_order) VALUES
('HAPPY', '#FFD93D', '😊', 'Feeling happy and joyful', 1),
('SAD', '#74B9FF', '😢', 'Feeling sad or down', 2),
('ANGRY', '#FF6B6B', '😠', 'Feeling angry or frustrated', 3),
('ANXIOUS', '#A29BFE', '😰', 'Feeling anxious or worried', 4),
('CALM', '#55EFC4', '😌', 'Feeling calm and peaceful', 5),
('NEUTRAL', '#B2BEC3', '😐', 'Feeling neutral or indifferent', 6);

-- =============================================================================
-- DIARIES TABLE (quick logs + diary entries)
-- =============================================================================
CREATE TABLE diaries (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    record_type TINYINT NOT NULL DEFAULT 2 COMMENT '1=quick log, 2=diary',
    title VARCHAR(100),
    content TEXT,
    emotion_tags TEXT COMMENT 'JSON array of tag IDs',
    images TEXT COMMENT 'JSON array of image URLs',
    is_draft TINYINT NOT NULL DEFAULT 0,
    is_public TINYINT NOT NULL DEFAULT 0,
    mood_level TINYINT COMMENT '1-5 scale',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
CREATE INDEX idx_diaries_user_id ON diaries(user_id);
CREATE INDEX idx_diaries_created_at ON diaries(created_at);
CREATE INDEX idx_diaries_user_date ON diaries(user_id, created_at);

-- =============================================================================
-- TREEHOLES TABLE (anonymous public posts)
-- =============================================================================
CREATE TABLE treeholes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    emotion_tags TEXT COMMENT 'JSON array of tag IDs',
    like_count INT NOT NULL DEFAULT 0,
    comment_count INT NOT NULL DEFAULT 0,
    is_anonymous TINYINT NOT NULL DEFAULT 1,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1=normal, 2=reviewing, 3=deleted',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
CREATE INDEX idx_treeholes_status ON treeholes(status);
CREATE INDEX idx_treeholes_created_at ON treeholes(created_at);

-- =============================================================================
-- TREEHOLE INTERACTIONS TABLE
-- =============================================================================
CREATE TABLE treehole_interactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    treehole_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    interaction_type TINYINT NOT NULL DEFAULT 1 COMMENT '1=like',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_treehole_user (treehole_id, user_id),
    FOREIGN KEY (treehole_id) REFERENCES treeholes(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- =============================================================================
-- SUGGESTION TEMPLATES TABLE
-- =============================================================================
CREATE TABLE suggestion_templates (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    emotion_tag_id INT NOT NULL,
    suggestion_type VARCHAR(32) NOT NULL COMMENT 'COMFORT/ACTION/REFLECTION',
    title VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    resource_url VARCHAR(255),
    priority INT NOT NULL DEFAULT 0,
    is_active TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (emotion_tag_id) REFERENCES emotion_tags(id) ON DELETE CASCADE
);
CREATE INDEX idx_templates_emotion ON suggestion_templates(emotion_tag_id);

-- =============================================================================
-- USER SUGGESTIONS TABLE
-- =============================================================================
CREATE TABLE user_suggestions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    diary_id BIGINT,
    template_id BIGINT,
    suggestion_type VARCHAR(32) NOT NULL,
    content TEXT NOT NULL,
    source VARCHAR(32) NOT NULL DEFAULT 'TEMPLATE' COMMENT 'TEMPLATE/LLM/RULES',
    is_read TINYINT NOT NULL DEFAULT 0,
    is_favorite TINYINT NOT NULL DEFAULT 0,
    feedback TINYINT COMMENT '1=helpful, 0=not helpful',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (diary_id) REFERENCES diaries(id) ON DELETE SET NULL,
    FOREIGN KEY (template_id) REFERENCES suggestion_templates(id) ON DELETE SET NULL
);
CREATE INDEX idx_suggestions_user ON user_suggestions(user_id);
CREATE INDEX idx_suggestions_diary ON user_suggestions(diary_id);

-- =============================================================================
-- DIARY EMOTION RESULT TABLE (AI analysis output)
-- =============================================================================
CREATE TABLE diary_emotion_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    diary_id BIGINT NOT NULL,
    provider VARCHAR(32) NOT NULL DEFAULT 'ALIYUN',
    provider_version VARCHAR(32),
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/SUCCESS/FAILED',
    emotion_label VARCHAR(32) COMMENT 'HAPPY/SAD/ANGRY/ANXIOUS/CALM/NEUTRAL/UNKNOWN',
    sentiment_score DECIMAL(6,3),
    confidence DECIMAL(6,3),
    keywords TEXT COMMENT 'JSON array',
    extra_metrics TEXT COMMENT 'JSON',
    error_message VARCHAR(255),
    analyzed_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (diary_id) REFERENCES diaries(id) ON DELETE CASCADE
);
CREATE INDEX idx_emotion_result_diary ON diary_emotion_result(diary_id);
CREATE INDEX idx_emotion_result_status ON diary_emotion_result(status);

-- =============================================================================
-- EMOTION REPORT TABLE
-- =============================================================================
CREATE TABLE emotion_report (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    report_type VARCHAR(16) NOT NULL COMMENT 'DAILY/WEEKLY/KEYWORD',
    report_date DATE,
    period_start DATE,
    period_end DATE,
    keyword VARCHAR(64),
    inputs_snapshot TEXT COMMENT 'JSON',
    report_content TEXT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
CREATE INDEX idx_report_user ON emotion_report(user_id);
CREATE INDEX idx_report_type_date ON emotion_report(report_type, report_date);

-- =============================================================================
-- PUBLIC EMOTION STATS TABLE (daily aggregates)
-- =============================================================================
CREATE TABLE public_emotion_stats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    date DATE NOT NULL,
    emotion_tag_id INT NOT NULL,
    count INT NOT NULL DEFAULT 0,
    k_anonymity INT NOT NULL DEFAULT 5,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_date_emotion (date, emotion_tag_id),
    FOREIGN KEY (emotion_tag_id) REFERENCES emotion_tags(id) ON DELETE CASCADE
);

-- =============================================================================
-- EMOTION AGG BUCKET TABLE (hour/day cache for public feed)
-- =============================================================================
CREATE TABLE emotion_agg_bucket (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    bucket_type VARCHAR(8) NOT NULL COMMENT 'HOUR/DAY',
    bucket_start DATETIME NOT NULL,
    emotion_label VARCHAR(32) NOT NULL,
    count INT NOT NULL DEFAULT 0,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_bucket (bucket_type, bucket_start, emotion_label)
);
CREATE INDEX idx_bucket_start ON emotion_agg_bucket(bucket_start);

-- =============================================================================
-- AI CALL LOGS TABLE (audit trail - no text stored)
-- =============================================================================
CREATE TABLE ai_call_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    diary_id BIGINT,
    scene VARCHAR(32) NOT NULL,
    provider VARCHAR(32) NOT NULL,
    request_length INT,
    status VARCHAR(16) NOT NULL,
    http_code INT,
    error_message VARCHAR(255),
    latency_ms INT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_ai_logs_user ON ai_call_logs(user_id);
CREATE INDEX idx_ai_logs_created ON ai_call_logs(created_at);
