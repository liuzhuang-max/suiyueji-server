CREATE TABLE IF NOT EXISTS `user` (
  `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'primary key',
  `phone`      VARCHAR(20) NOT NULL COMMENT 'phone number, used to log in',
  `nickname`   VARCHAR(50) DEFAULT NULL COMMENT 'display name',
  `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `login_token` (
  `id`         BIGINT   NOT NULL AUTO_INCREMENT,
  `user_id`    BIGINT   NOT NULL COMMENT 'owner of the token',
  `token_hash` CHAR(64) NOT NULL COMMENT 'SHA-256 hex of the token',
  `expires_at` DATETIME NOT NULL COMMENT 'UTC',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_login_token_hash` (`token_hash`),
  KEY `idx_login_token_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `story` (
  `id`         BIGINT        NOT NULL AUTO_INCREMENT,
  `user_id`    BIGINT        NOT NULL COMMENT 'author',
  `title`      VARCHAR(100)  NOT NULL,
  `content`    TEXT          NOT NULL,
  `story_type` VARCHAR(20)   NOT NULL COMMENT 'LIFE, CAREER or TRAVEL',
  `visibility` VARCHAR(10)   NOT NULL DEFAULT 'PUBLIC' COMMENT 'PUBLIC or PRIVATE',
  `place_name` VARCHAR(100)  NULL COMMENT 'chosen place',
  `latitude`   DECIMAL(9,6)  NULL,
  `longitude`  DECIMAL(9,6)  NULL,
  `province`   VARCHAR(30)   NULL,
  `city`       VARCHAR(30)   NULL,
  `created_at` DATETIME      NOT NULL COMMENT 'UTC',
  `updated_at` DATETIME      NOT NULL COMMENT 'UTC',
  PRIMARY KEY (`id`),
  KEY `idx_story_user` (`user_id`, `id`),
  KEY `idx_story_visibility` (`visibility`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `story_photo` (
  `id`         BIGINT      NOT NULL AUTO_INCREMENT,
  `story_id`   BIGINT      NOT NULL,
  `user_id`    BIGINT      NOT NULL COMMENT 'owner of the story',
  `file_name`  VARCHAR(64) NOT NULL COMMENT 'random name of the file in the photo folder',
  `width`      INT         NOT NULL,
  `height`     INT         NOT NULL,
  `size_bytes` INT         NOT NULL,
  `created_at` DATETIME    NOT NULL COMMENT 'UTC',
  PRIMARY KEY (`id`),
  KEY `idx_photo_story` (`story_id`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;