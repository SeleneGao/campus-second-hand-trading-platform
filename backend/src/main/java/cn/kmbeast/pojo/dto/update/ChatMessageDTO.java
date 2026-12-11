package cn.kmbeast.pojo.dto.update;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 发送聊天消息DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatMessageDTO {
    /**
     * 会话ID（可选，如果没有则创建新会话）
     */
    private Integer sessionId;
    /**
     * 接收者ID
     */
    private Integer receiverId;
    /**
     * 关联商品ID（可选）
     */
    private Integer productId;
    /**
     * 消息类型：1-文字 2-图片 3-商品链接
     */
    private Integer messageType;
    /**
     * 消息内容
     */
    private String content;
}
