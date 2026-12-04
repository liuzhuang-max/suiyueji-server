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