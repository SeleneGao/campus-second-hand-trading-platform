package cn.kmbeast.pojo.vo;

import cn.kmbeast.pojo.entity.ChatMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 聊天消息VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ChatMessageVO extends ChatMessage {
    /**
     * 发送者用户名
     */
    private String senderName;
    /**
     * 发送者头像
     */
    private String senderAvatar;
    /**
     * 关联商品名称（消息类型为商品链接时）
     */
    private String productName;
    /**
     * 关联商品封面（消息类型为商品链接时）
     */
    private String productCover;
    /**
     * 关联商品价格（消息类型为商品链接时）
     */
    private String productPrice;
}
