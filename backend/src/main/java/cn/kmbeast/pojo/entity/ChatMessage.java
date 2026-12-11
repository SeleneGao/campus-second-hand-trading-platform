package cn.kmbeast.pojo.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 聊天消息实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatMessage {
    /**
     * 消息ID
     */
    private Integer id;
    /**
     * 会话ID
     */
    private Integer sessionId;
    /**
     * 发送者ID
     */
    private Integer senderId;
    /**
     * 接收者ID
     */
    private Integer receiverId;
    /**
     * 消息类型：1-文字 2-图片 3-商品链接
     */
    private Integer messageType;
    /**
     * 消息内容
     */
    private String content;
    /**
     * 关联商品ID（消息类型为商品链接时）
     */
    private Integer productId;
    /**
     * 是否已读：false-未读 true-已读
     */
    private Boolean isRead;
    /**
     * 创建时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
