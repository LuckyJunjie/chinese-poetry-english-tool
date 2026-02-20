-- 古诗词英文学习库生成工具 V3 数据库脚本
-- 创建日期: 2026-02-20

-- 创建数据库
CREATE DATABASE IF NOT EXISTS poetry_db 
    DEFAULT CHARACTER SET utf8mb4 
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE poetry_db;

-- 诗人表
CREATE TABLE IF NOT EXISTS poets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '诗人姓名',
    dynasty VARCHAR(50) COMMENT '朝代',
    bio TEXT COMMENT '简介',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_name (name),
    INDEX idx_dynasty (dynasty)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='诗人表';

-- 标签表
CREATE TABLE IF NOT EXISTS tags (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name_cn VARCHAR(50) NOT NULL COMMENT '中文名称',
    name_en VARCHAR(50) NOT NULL COMMENT '英文名称',
    color VARCHAR(20) DEFAULT '#1B2A4A' COMMENT '颜色',
    icon VARCHAR(50) COMMENT '图标',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_name_en (name_en)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';

-- 诗歌表
CREATE TABLE IF NOT EXISTS poems (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title_cn VARCHAR(200) NOT NULL COMMENT '中文标题',
    title_en VARCHAR(200) COMMENT '英文标题',
    author VARCHAR(100) COMMENT '诗人',
    dynasty VARCHAR(50) COMMENT '朝代',
    content_cn TEXT NOT NULL COMMENT '中文原文',
    pinyin_json JSON COMMENT '拼音(JSON数组)',
    translation_draft TEXT COMMENT '翻译草稿',
    translation_published TEXT COMMENT '发布版翻译',
    keywords JSON COMMENT '生词列表',
    cultural_tip TEXT COMMENT '文化小贴士',
    audio_url VARCHAR(500) COMMENT '音频URL',
    image_url VARCHAR(500) COMMENT '图片URL',
    status VARCHAR(20) DEFAULT 'draft' COMMENT '状态: draft/pending_review/reviewed/published',
    difficulty INT DEFAULT 1 COMMENT '难度星级(1-5)',
    is_free BOOLEAN DEFAULT FALSE COMMENT '是否免费',
    llm_review_report JSON COMMENT 'LLM审核报告',
    llm_review_status VARCHAR(20) COMMENT 'LLM审核状态',
    llm_reviewed_at DATETIME COMMENT 'LLM审核时间',
    batch_task_id BIGINT COMMENT '关联批量任务',
    tag_ids JSON COMMENT '标签ID列表',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_author (author),
    INDEX idx_dynasty (dynasty),
    INDEX idx_batch_task_id (batch_task_id),
    FULLTEXT INDEX ft_content (title_cn, content_cn)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='诗歌表';

-- 批量任务表
CREATE TABLE IF NOT EXISTS batch_tasks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    type VARCHAR(20) NOT NULL COMMENT '任务类型: generate/review',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态: pending/running/completed/failed',
    total INT DEFAULT 0 COMMENT '总数',
    completed INT DEFAULT 0 COMMENT '已完成',
    failed INT DEFAULT 0 COMMENT '失败数',
    created_by VARCHAR(100) COMMENT '创建人',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    completed_at DATETIME COMMENT '完成时间',
    config_json JSON COMMENT '配置JSON',
    result_json JSON COMMENT '结果JSON',
    INDEX idx_status (status),
    INDEX idx_type (type),
    INDEX idx_created_by (created_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='批量任务表';

-- 书籍标题生成任务表
CREATE TABLE IF NOT EXISTS title_gen_tasks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    book_name VARCHAR(200) NOT NULL COMMENT '书籍名称',
    expected_count INT COMMENT '预期数量',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态: pending/running/completed/partial/failed',
    max_attempts INT DEFAULT 3 COMMENT '最大尝试次数',
    attempts_made INT DEFAULT 0 COMMENT '已尝试次数',
    final_list JSON COMMENT '最终列表',
    raw_results JSON COMMENT '原始结果(多次)',
    consistency_log TEXT COMMENT '一致性日志',
    created_by VARCHAR(100) COMMENT '创建人',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    completed_at DATETIME COMMENT '完成时间',
    INDEX idx_status (status),
    INDEX idx_book_name (book_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='书籍标题生成任务表';

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(加密)',
    role VARCHAR(20) DEFAULT 'editor' COMMENT '角色: admin/editor',
    enabled BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    description VARCHAR(255) COMMENT '描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 审核日志表
CREATE TABLE IF NOT EXISTS review_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    poem_id BIGINT COMMENT '诗歌ID',
    batch_task_id BIGINT COMMENT '批量任务ID',
    request_json JSON COMMENT '请求JSON',
    response_json JSON COMMENT '响应JSON',
    token_used INT DEFAULT 0 COMMENT '消耗token',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_poem_id (poem_id),
    INDEX idx_batch_task_id (batch_task_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核日志表';

-- 初始化默认管理员账号 (密码: admin123)
INSERT INTO users (username, password, role, enabled) 
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'admin', TRUE)
ON DUPLICATE KEY UPDATE username=username;

-- 初始化默认标签
INSERT INTO tags (name_cn, name_en, color, icon) VALUES
('自然', 'Nature', '#4CAF50', 'leaf'),
('情感', 'Feelings', '#E91E63', 'heart'),
('节日', 'Festivals', '#FF9800', 'star'),
('哲理', 'Wisdom', '#9C27B0', 'lightbulb'),
('山水', 'Landscape', '#00BCD4', 'mountain')
ON DUPLICATE KEY UPDATE name_cn=name_cn;

-- 初始化默认诗人示例
INSERT INTO poets (name, dynasty, bio) VALUES
('李白', '唐', '诗仙，代表作《静夜思》《将进酒》'),
('杜甫', '唐', '诗圣，代表作《春望》《登高》'),
('王维', '唐', '诗佛，代表作《山居秋暝》《九月九日忆山东兄弟》'),
('白居易', '唐', '诗魔，代表作《赋得古原草送别》《琵琶行》'),
('苏轼', '宋', '东坡居士，代表作《水调歌头》《念奴娇》')
ON DUPLICATE KEY UPDATE name=name;

-- 初始化默认配置
INSERT INTO system_config (config_key, config_value, description) VALUES
('llm_provider', 'openai', 'LLM提供商'),
('llm_model', 'gpt-4', 'LLM模型'),
('max_free_poems', '5', '免费诗歌最大数量'),
('batch_concurrent_limit', '5', '批量任务并发数'),
('max_daily_llm_requests', '1000', '每日LLM请求上限')
ON DUPLICATE KEY UPDATE config_key=config_key;
