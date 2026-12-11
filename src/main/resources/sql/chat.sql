-- 聊天会话表
CREATE TABLE IF NOT EXISTS `chat_session` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '会话ID',
  `user1_id` INT NOT NULL COMMENT '用户1ID（发起者）',
  `user2_id` INT NOT NULL COMMENT '用户2ID（接收者）',
  `product_id` INT DEFAULT NULL COMMENT '关联商品ID',
  `last_message` VARCHAR(500) DEFAULT NULL COMMENT '最后一条消息内容',
  `last_message_time` DATETIME DEFAULT NULL COMMENT '最后消息时间',
  `user1_unread` INT DEFAULT 0 COMMENT '用户1未读消息数',
  `user2_unread` INT DEFAULT 0 COMMENT '用户2未读消息数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users` (`user1_id`, `user2_id`),
  KEY `idx_user1` (`user1_id`),
  KEY `idx_user2` (`user2_id`),
  KEY `idx_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天会话表';

-- 聊天消息表
CREATE TABLE IF NOT EXISTS `chat_message` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `session_id` INT NOT NULL COMMENT '会话ID',
  `sender_id` INT NOT NULL COMMENT '发送者ID',
  `receiver_id` INT NOT NULL COMMENT '接收者ID',
  `message_type` TINYINT NOT NULL DEFAULT 1 COMMENT '消息类型：1-文字 2-图片 3-商品链接',
  `content` TEXT NOT NULL COMMENT '消息内容',
  `product_id` INT DEFAULT NULL COMMENT '关联商品ID（消息类型为商品链接时）',
  `is_read` TINYINT DEFAULT 0 COMMENT '是否已读：0-未读 1-已读',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_session` (`session_id`),
  KEY `idx_sender` (`sender_id`),
  KEY `idx_receiver` (`receiver_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';
