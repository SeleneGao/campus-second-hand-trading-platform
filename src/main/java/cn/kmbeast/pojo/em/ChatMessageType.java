package cn.kmbeast.pojo.em;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 聊天消息类型枚举
 */
@AllArgsConstructor
@Getter
public enum ChatMessageType {

    TEXT(1, "文字消息"),
    IMAGE(2, "图片消息"),
    PRODUCT_LINK(3, "商品链接");

    /**
     * 消息类型
     */
    private final Integer type;

    /**
     * 消息类型的备注
     */
    private final String detail;

    public static ChatMessageType getByType(Integer type) {
        for (ChatMessageType value : values()) {
            if (value.getType().equals(type)) {
                return value;
            }
        }
        return null;
    }
}
