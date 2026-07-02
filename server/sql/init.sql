-- 创建数据库
CREATE DATABASE IF NOT EXISTS personal_homepage
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE personal_homepage;

-- 博客文章表
CREATE TABLE IF NOT EXISTS blog (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL COMMENT '文章标题',
    summary VARCHAR(500) COMMENT '文章摘要',
    content LONGTEXT COMMENT '文章内容(Markdown)',
    cover_image VARCHAR(500) COMMENT '封面图',
    category VARCHAR(100) COMMENT '分类',
    tags VARCHAR(500) COMMENT '标签(逗号分隔)',
    created_at DATETIME COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间',
    view_count INT DEFAULT 0 COMMENT '浏览量',
    status INT DEFAULT 1 COMMENT '状态: 0-草稿, 1-已发布'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='博客文章表';

-- 项目表
CREATE TABLE IF NOT EXISTS project (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL COMMENT '项目名称',
    description TEXT COMMENT '项目描述',
    cover_image VARCHAR(500) COMMENT '封面图',
    tech_stack VARCHAR(500) COMMENT '技术栈',
    demo_url VARCHAR(500) COMMENT '演示链接',
    github_url VARCHAR(500) COMMENT 'GitHub链接',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_at DATETIME COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间',
    status INT DEFAULT 1 COMMENT '状态: 0-隐藏, 1-可见',
    code_lines BIGINT DEFAULT 0 COMMENT '代码行数',
    featured TINYINT(1) DEFAULT 0 COMMENT '是否精选: 0-否, 1-是'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目表';

-- 留言表
CREATE TABLE IF NOT EXISTS contact (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '姓名',
    email VARCHAR(200) NOT NULL COMMENT '邮箱',
    message TEXT NOT NULL COMMENT '留言内容',
    is_read INT DEFAULT 0 COMMENT '是否已读: 0-未读, 1-已读',
    created_at DATETIME COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='留言表';

-- 管理员用户表
CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    nickname VARCHAR(100) COMMENT '昵称',
    avatar VARCHAR(500) COMMENT '头像URL',
    email VARCHAR(200) COMMENT '邮箱',
    bio TEXT COMMENT '个人简介',
    social_links TEXT COMMENT '社交链接(JSON格式)',
    created_at DATETIME COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员用户表';

-- 插入默认管理员 (密码: admin123, BCrypt加密)
INSERT INTO user (username, password, nickname, bio, created_at) VALUES
('admin', '$2a$12$4bmsSPJi1pY8vw/4h6ORdeZfm6201Az/r9QaUk0MPlfAxbec5jL/2', '管理员', '个人主页管理员', NOW());