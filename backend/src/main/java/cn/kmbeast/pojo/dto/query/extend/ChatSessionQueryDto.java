package cn.kmbeast.pojo.dto.query.extend;

import cn.kmbeast.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 聊天会话查询DTO
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ChatSessionQueryDto extends QueryDto {
    /**
     * 当前用户ID
     */
    private Integer userId;
    /**
     * 对方用户ID
     */
    private Integer otherUserId;
}
