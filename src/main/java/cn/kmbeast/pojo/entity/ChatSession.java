package cn.kmbeast.pojo.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 聊天会话实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatSession {
    /**
     * 会话ID
     */
    private Integer id;
    /**
     * 用户1ID（发起者）
     */
    private Integer user1Id;
    /**
     * 用户2ID（接收者）
     */
    private Integer user2Id;
    /**
     * 关联商品ID
     */
    private Integer productId;
    /**
     * 最后一条消息内容
     */
    private String lastMessage;
    /**
     * 最后消息时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastMessageTime;
    /**
     * 用户1未读消息数
     */
    private Integer user1Unread;
    /**
     * 用户2未读消息数
     */
    private Integer user2Unread;
    /**
     * 创建时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
