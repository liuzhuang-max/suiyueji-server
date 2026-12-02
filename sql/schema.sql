CREATE TABLE IF NOT EXISTS `user` (
  `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'primary key',
  `phone`      VARCHAR(20) NOT NULL COMMENT 'phone number, used to log in',
  `nickname`   VARCHAR(50) DEFAULT NULL COMMENT 'display name',
  `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;