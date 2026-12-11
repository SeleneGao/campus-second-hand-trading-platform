package cn.kmbeast.service;

import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.dto.query.extend.ChatMessageQueryDto;
import cn.kmbeast.pojo.dto.query.extend.ChatSessionQueryDto;
import cn.kmbeast.pojo.dto.update.ChatMessageDTO;
import cn.kmbeast.pojo.vo.ChatMessageVO;
import cn.kmbeast.pojo.vo.ChatSessionVO;

import java.util.List;

/**
 * 聊天服务接口
 */
public interface ChatService {

    /**
     * 获取或创建会话
     *
     * @param userId    当前用户ID
     * @param otherUserId 对方用户ID
     * @param productId 关联商品ID（可选）
     * @return ApiResult<ChatSessionVO>
     */
    ApiResult<ChatSessionVO> getOrCreateSession(Integer userId, Integer otherUserId, Integer productId);

    /**
     * 发送消息
     *
     * @param senderId 发送者ID
     * @param messageDTO 消息DTO
     * @return ApiResult<ChatMessageVO>
     */
    ApiResult<ChatMessageVO> sendMessage(Integer senderId, ChatMessageDTO messageDTO);

    /**
     * 获取会话列表
     *
     * @param queryDto 查询参数
     * @return ApiResult<List<ChatSessionVO>>
     */
    ApiResult<List<ChatSessionVO>> getSessionList(ChatSessionQueryDto queryDto);

    /**
     * 获取会话消息列表
     *
     * @param queryDto 查询参数
     * @return ApiResult<List<ChatMessageVO>>
     */
    ApiResult<List<ChatMessageVO>> getMessageList(ChatMessageQueryDto queryDto);

    /**
     * 标记消息已读
     *
     * @param sessionId 会话ID
     * @param userId    当前用户ID
     * @return ApiResult<String>
     */
    ApiResult<String> markAsRead(Integer sessionId, Integer userId);

    /**
     * 获取未读消息数
     *
     * @param userId 用户ID
     * @return ApiResult<Integer>
     */
    ApiResult<Integer> getUnreadCount(Integer userId);
}
