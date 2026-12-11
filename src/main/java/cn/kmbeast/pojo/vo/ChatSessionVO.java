package cn.kmbeast.pojo.vo;

import cn.kmbeast.pojo.entity.ChatSession;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 聊天会话VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ChatSessionVO extends ChatSession {
    /**
     * 对方用户ID
     */
    private Integer otherUserId;
    /**
     * 对方用户名
     */
    private String otherUserName;
    /**
     * 对方用户头像
     */
    private String otherUserAvatar;
    /**
     * 当前用户未读消息数
     */
    private Integer unreadCount;
    /**
     * 关联商品名称
     */
    private String productName;
    /**
     * 关联商品封面
     */
    private String productCover;
}
