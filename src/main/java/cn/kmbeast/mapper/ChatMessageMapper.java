package cn.kmbeast.mapper;

import cn.kmbeast.pojo.dto.query.extend.ChatMessageQueryDto;
import cn.kmbeast.pojo.entity.ChatMessage;
import cn.kmbeast.pojo.vo.ChatMessageVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 聊天消息持久化接口
 */
public interface ChatMessageMapper {

    /**
     * 新增消息
     *
     * @param chatMessage 消息实体
     * @return int 受影响行数
     */
    int save(ChatMessage chatMessage);

    /**
     * 查询会话消息列表
     *
     * @param queryDto 查询参数
     * @return List<ChatMessageVO>
     */
    List<ChatMessageVO> queryBySessionId(ChatMessageQueryDto queryDto);

    /**
     * 查询消息总数
     *
     * @param queryDto 查询参数
     * @return int
     */
    int queryCount(ChatMessageQueryDto queryDto);

    /**
     * 标记消息已读
     *
     * @param sessionId 会话ID
     * @param receiverId 接收者ID
     * @return int
     */
    int markAsRead(@Param("sessionId") Integer sessionId, @Param("receiverId") Integer receiverId);

    /**
     * 查询未读消息数
     *
     * @param userId 用户ID
     * @return int
     */
    int queryUnreadCount(@Param("userId") Integer userId);

    /**
     * 根据ID查询消息
     *
     * @param id 消息ID
     * @return ChatMessageVO
     */
    ChatMessageVO queryById(@Param("id") Integer id);
}
