-- ============================================================
-- 博客系统建表脚本（与 Java 实体 com.example.usermanagement.blog.entity.* 一一对应）
-- 用户表复用 users（由 JPA 自动创建），本脚本只负责 blog_* 表
-- 执行方式（PowerShell）：
-- & "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -p user_management -e "source D:/git/AgentDemo/fullstack/main/src/main/resources/sql/blog_schema.sql"
-- ============================================================

CREATE TABLE IF NOT EXISTS blog_category (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name          VARCHAR(50)  NOT NULL COMMENT '分类名称',
    slug          VARCHAR(80)  NOT NULL COMMENT 'URL 别名',
    description   VARCHAR(255) NOT NULL DEFAULT '' COMMENT '分类描述',
    parent_id     BIGINT       NOT NULL DEFAULT 0 COMMENT '父分类ID，0为顶级',
    sort_order    INT          NOT NULL DEFAULT 0 COMMENT '排序值，越小越前',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_category_slug (slug),
    KEY idx_category_parent (parent_id),
    KEY idx_category_status_sort (status, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='博客分类';

CREATE TABLE IF NOT EXISTS blog_tag (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name          VARCHAR(50)  NOT NULL COMMENT '标签名称',
    slug          VARCHAR(80)  NOT NULL COMMENT 'URL 别名',
    color         VARCHAR(20)  NOT NULL DEFAULT '' COMMENT '展示颜色',
    article_count INT          NOT NULL DEFAULT 0 COMMENT '冗余：关联文章数',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_tag_name (name),
    UNIQUE KEY uk_tag_slug (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='博客标签';

CREATE TABLE IF NOT EXISTS blog_series (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name          VARCHAR(100) NOT NULL COMMENT '专栏名称',
    slug          VARCHAR(100) NOT NULL COMMENT 'URL 别名',
    description   VARCHAR(500) NOT NULL DEFAULT '' COMMENT '专栏简介',
    cover_image   VARCHAR(500) NOT NULL DEFAULT '' COMMENT '封面图 URL',
    author_id     BIGINT       NOT NULL COMMENT '作者ID，关联 users.id',
    sort_order    INT          NOT NULL DEFAULT 0 COMMENT '排序',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_series_slug (slug),
    KEY idx_series_author (author_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='博客专栏/合集';

CREATE TABLE IF NOT EXISTS blog_article (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    title          VARCHAR(200) NOT NULL COMMENT '标题',
    slug           VARCHAR(200) NOT NULL COMMENT 'URL 别名',
    summary        VARCHAR(500) NOT NULL DEFAULT '' COMMENT '摘要',
    content        LONGTEXT     NOT NULL COMMENT '正文内容',
    content_format VARCHAR(20)  NOT NULL DEFAULT 'markdown' COMMENT '正文格式 markdown/html',
    cover_image    VARCHAR(500) NOT NULL DEFAULT '' COMMENT '封面图 URL',
    category_id    BIGINT       DEFAULT NULL COMMENT '分类ID',
    series_id      BIGINT       DEFAULT NULL COMMENT '专栏ID',
    author_id      BIGINT       NOT NULL COMMENT '作者ID，关联 users.id',
    status         TINYINT      NOT NULL DEFAULT 0 COMMENT '0草稿 1已发布 2定时发布 3已归档',
    is_top         TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否置顶',
    is_featured    TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否推荐到首页',
    allow_comment  TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否允许评论',
    view_count     INT          NOT NULL DEFAULT 0 COMMENT '阅读量',
    like_count     INT          NOT NULL DEFAULT 0 COMMENT '点赞数',
    collect_count  INT          NOT NULL DEFAULT 0 COMMENT '收藏数',
    comment_count  INT          NOT NULL DEFAULT 0 COMMENT '评论数',
    reading_time   INT          NOT NULL DEFAULT 0 COMMENT '预计阅读分钟数',
    publish_time   DATETIME     DEFAULT NULL COMMENT '发布时间',
    deleted_at     DATETIME     DEFAULT NULL COMMENT '软删除时间',
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_article_slug (slug),
    KEY idx_article_author (author_id),
    KEY idx_article_category (category_id),
    KEY idx_article_series (series_id),
    KEY idx_article_status_publish (status, publish_time),
    KEY idx_article_deleted (deleted_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='博客文章';

CREATE TABLE IF NOT EXISTS blog_article_tag (
    article_id BIGINT   NOT NULL COMMENT '文章ID',
    tag_id     BIGINT   NOT NULL COMMENT '标签ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (article_id, tag_id),
    KEY idx_article_tag_tag (tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章-标签关联';

CREATE TABLE IF NOT EXISTS blog_comment (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    article_id       BIGINT       NOT NULL COMMENT '文章ID',
    user_id          BIGINT       DEFAULT NULL COMMENT '评论用户ID，游客可空',
    parent_id        BIGINT       NOT NULL DEFAULT 0 COMMENT '直接回复的评论ID，0为顶级',
    root_id          BIGINT       NOT NULL DEFAULT 0 COMMENT '根评论ID',
    reply_to_user_id BIGINT       DEFAULT NULL COMMENT '回复目标用户ID',
    content          TEXT         NOT NULL COMMENT '评论内容',
    status           TINYINT      NOT NULL DEFAULT 0 COMMENT '0待审核 1已通过 2已拒绝 3垃圾',
    like_count       INT          NOT NULL DEFAULT 0 COMMENT '点赞数',
    ip               VARCHAR(45)  NOT NULL DEFAULT '' COMMENT '评论IP',
    user_agent       VARCHAR(500) NOT NULL DEFAULT '' COMMENT '浏览器UA',
    deleted_at       DATETIME     DEFAULT NULL COMMENT '软删除时间',
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_comment_article (article_id, status, created_at),
    KEY idx_comment_parent (parent_id),
    KEY idx_comment_root (root_id),
    KEY idx_comment_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='博客评论';

CREATE TABLE IF NOT EXISTS blog_article_like (
    id         BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    article_id BIGINT   NOT NULL COMMENT '文章ID',
    user_id    BIGINT   NOT NULL COMMENT '用户ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_like_article_user (article_id, user_id),
    KEY idx_like_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章点赞';

CREATE TABLE IF NOT EXISTS blog_article_collect (
    id         BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    article_id BIGINT   NOT NULL COMMENT '文章ID',
    user_id    BIGINT   NOT NULL COMMENT '用户ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_collect_article_user (article_id, user_id),
    KEY idx_collect_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章收藏';

CREATE TABLE IF NOT EXISTS blog_user_profile (
    user_id         BIGINT       NOT NULL COMMENT '用户ID，关联 users.id',
    bio             VARCHAR(500) NOT NULL DEFAULT '' COMMENT '个人简介',
    avatar          VARCHAR(500) NOT NULL DEFAULT '' COMMENT '头像URL',
    website         VARCHAR(255) NOT NULL DEFAULT '' COMMENT '个人网站',
    github          VARCHAR(255) NOT NULL DEFAULT '' COMMENT 'GitHub',
    article_count   INT          NOT NULL DEFAULT 0 COMMENT '文章数',
    follower_count  INT          NOT NULL DEFAULT 0 COMMENT '粉丝数',
    following_count INT          NOT NULL DEFAULT 0 COMMENT '关注数',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='博客作者资料扩展';

CREATE TABLE IF NOT EXISTS blog_user_follow (
    follower_id  BIGINT   NOT NULL COMMENT '关注者用户ID',
    following_id BIGINT   NOT NULL COMMENT '被关注者用户ID',
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (follower_id, following_id),
    KEY idx_follow_following (following_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户关注关系';

CREATE TABLE IF NOT EXISTS blog_article_view (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    article_id BIGINT       NOT NULL COMMENT '文章ID',
    user_id    BIGINT       DEFAULT NULL COMMENT '用户ID，游客可空',
    ip         VARCHAR(45)  NOT NULL DEFAULT '' COMMENT '访问IP',
    user_agent VARCHAR(500) NOT NULL DEFAULT '' COMMENT '浏览器UA',
    viewed_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '浏览时间',
    PRIMARY KEY (id),
    KEY idx_view_article_time (article_id, viewed_at),
    KEY idx_view_user_time (user_id, viewed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章浏览记录';

CREATE TABLE IF NOT EXISTS blog_notification (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id    BIGINT       NOT NULL COMMENT '接收人用户ID',
    sender_id  BIGINT       DEFAULT NULL COMMENT '触发人用户ID',
    type       VARCHAR(20)  NOT NULL COMMENT 'comment/reply/like/collect/system',
    title      VARCHAR(100) NOT NULL DEFAULT '' COMMENT '通知标题',
    content    VARCHAR(500) NOT NULL DEFAULT '' COMMENT '通知内容',
    link       VARCHAR(255) NOT NULL DEFAULT '' COMMENT '跳转链接',
    article_id BIGINT       DEFAULT NULL COMMENT '相关文章ID',
    is_read    TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否已读',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_notification_user_read (user_id, is_read, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='站内通知';

CREATE TABLE IF NOT EXISTS blog_friend_link (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(50)  NOT NULL COMMENT '站点名称',
    url         VARCHAR(255) NOT NULL COMMENT '站点地址',
    logo        VARCHAR(500) NOT NULL DEFAULT '' COMMENT '站点Logo',
    description VARCHAR(255) NOT NULL DEFAULT '' COMMENT '站点简介',
    sort_order  INT          NOT NULL DEFAULT 0 COMMENT '排序',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1显示 0隐藏',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_friend_link_status_sort (status, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='友情链接';

CREATE TABLE IF NOT EXISTS blog_setting (
    setting_key   VARCHAR(100) NOT NULL COMMENT '配置键',
    setting_value TEXT         NOT NULL COMMENT '配置值',
    description   VARCHAR(255) NOT NULL DEFAULT '' COMMENT '配置说明',
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (setting_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='站点配置';

CREATE TABLE IF NOT EXISTS blog_attachment (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id    BIGINT       NOT NULL COMMENT '上传用户ID',
    file_name  VARCHAR(255) NOT NULL COMMENT '原始文件名',
    file_url   VARCHAR(500) NOT NULL COMMENT '访问地址',
    file_size  BIGINT       NOT NULL DEFAULT 0 COMMENT '文件大小(字节)',
    mime_type  VARCHAR(100) NOT NULL DEFAULT '' COMMENT '文件类型',
    storage    VARCHAR(20)  NOT NULL DEFAULT 'local' COMMENT 'local/oss/s3',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_attachment_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='附件/媒体';

CREATE TABLE IF NOT EXISTS blog_article_version (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    article_id BIGINT       NOT NULL COMMENT '文章ID',
    version_no INT          NOT NULL COMMENT '版本号，从1递增',
    title      VARCHAR(200) NOT NULL COMMENT '当时的标题',
    content    LONGTEXT     NOT NULL COMMENT '当时的内容',
    editor_id  BIGINT       NOT NULL COMMENT '编辑人用户ID',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_version_article_no (article_id, version_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章历史版本';

-- 站点初始配置
INSERT INTO blog_setting (setting_key, setting_value, description, updated_at) VALUES
('site_name',   '我的博客',              '站点名称', NOW()),
('site_desc',   '记录学习与生活',         '站点描述', NOW()),
('site_logo',   '',                     '站点Logo URL', NOW()),
('site_icp',    '',                     'ICP备案号', NOW()),
('comment_audit', '1',                  '评论是否需要审核 1是 0否', NOW())
ON DUPLICATE KEY UPDATE setting_key = setting_key;
