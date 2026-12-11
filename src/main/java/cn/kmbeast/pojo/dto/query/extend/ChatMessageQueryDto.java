package cn.kmbeast.pojo.dto.query.extend;

import cn.kmbeast.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 聊天消息查询DTO
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ChatMessageQueryDto extends QueryDto {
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
}
