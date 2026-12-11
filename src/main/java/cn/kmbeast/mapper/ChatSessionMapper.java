package cn.kmbeast.mapper;

import cn.kmbeast.pojo.dto.query.extend.ChatSessionQueryDto;
import cn.kmbeast.pojo.entity.ChatSession;
import cn.kmbeast.pojo.vo.ChatSessionVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 聊天会话持久化接口
 */
public interface ChatSessionMapper {

    /**
     * 新增会话
     *
     * @param chatSession 会话实体
     * @return int 受影响行数
     */
    int save(ChatSession chatSession);

    /**
     * 更新会话
     *
     * @param chatSession 会话实体
     * @return int 受影响行数
     */
    int update(ChatSession chatSession);

    /**
     * 根据用户ID查询会话
     *
     * @param queryDto 查询参数
     * @return List<ChatSessionVO>
     */
    List<ChatSessionVO> queryByUserId(ChatSessionQueryDto queryDto);

    /**
     * 查询会话总数
     *
     * @param queryDto 查询参数
     * @return int
     */
    int queryCount(ChatSessionQueryDto queryDto);

    /**
     * 根据两个用户ID查询会话
     *
     * @param user1Id 用户1ID
     * @param user2Id 用户2ID
     * @return ChatSession
     */
    ChatSession queryByUserIds(@Param("user1Id") Integer user1Id, @Param("user2Id") Integer user2Id);

    /**
     * 根据ID查询会话
     *
     * @param id 会话ID
     * @param userId 当前用户ID
     * @return ChatSessionVO
     */
    ChatSessionVO queryById(@Param("id") Integer id, @Param("userId") Integer userId);

    /**
     * 更新未读消息数
     *
     * @param sessionId 会话ID
     * @param isUser1   是否是用户1
     * @param increment 增量
     * @return int
     */
    int updateUnreadCount(@Param("sessionId") Integer sessionId, @Param("isUser1") boolean isUser1, @Param("increment") int increment);

    /**
     * 清除未读消息数
     *
     * @param sessionId 会话ID
     * @param isUser1   是否是用户1
     * @return int
     */
    int clearUnreadCount(@Param("sessionId") Integer sessionId, @Param("isUser1") boolean isUser1);
}
