package cn.kmbeast.service.impl;

import cn.kmbeast.mapper.ChatMessageMapper;
import cn.kmbeast.mapper.ChatSessionMapper;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.dto.query.extend.ChatMessageQueryDto;
import cn.kmbeast.pojo.dto.query.extend.ChatSessionQueryDto;
import cn.kmbeast.pojo.dto.update.ChatMessageDTO;
import cn.kmbeast.pojo.entity.ChatMessage;
import cn.kmbeast.pojo.entity.ChatSession;
import cn.kmbeast.pojo.vo.ChatMessageVO;
import cn.kmbeast.pojo.vo.ChatSessionVO;
import cn.kmbeast.service.ChatService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatServiceImpl implements ChatService {

    @Resource
    private ChatSessionMapper chatSessionMapper;

    @Resource
    private ChatMessageMapper chatMessageMapper;

    @Override
    @Transactional
    public ApiResult<ChatSessionVO> getOrCreateSession(Integer userId, Integer otherUserId, Integer productId) {
        ChatSession existSession = chatSessionMapper.queryByUserIds(userId, otherUserId);
        if (existSession != null) {
            ChatSessionVO sessionVO = chatSessionMapper.queryById(existSession.getId(), userId);
            return ApiResult.success(sessionVO);
        }
        ChatSession newSession = ChatSession.builder()
                .user1Id(userId)
                .user2Id(otherUserId)
                .productId(productId)
                .user1Unread(0)
                .user2Unread(0)
                .createTime(LocalDateTime.now())
                .build();
        chatSessionMapper.save(newSession);
        ChatSessionVO sessionVO = chatSessionMapper.queryById(newSession.getId(), userId);
        return ApiResult.success(sessionVO);
    }

    @Override
    @Transactional
    public ApiResult<ChatMessageVO> sendMessage(Integer senderId, ChatMessageDTO messageDTO) {
        ChatSession session;
        if (messageDTO.getSessionId() != null) {
            ChatSessionVO existSessionVO = chatSessionMapper.queryById(messageDTO.getSessionId(), senderId);
            if (existSessionVO == null) {
                return ApiResult.error("会话不存在");
            }
            session = new ChatSession();
            session.setId(existSessionVO.getId());
            session.setUser1Id(existSessionVO.getUser1Id());
            session.setUser2Id(existSessionVO.getUser2Id());
            session.setProductId(existSessionVO.getProductId());
        } else {
            if (messageDTO.getReceiverId() == null) {
                return ApiResult.error("接收者ID不能为空");
            }
            ChatSession existSession = chatSessionMapper.queryByUserIds(senderId, messageDTO.getReceiverId());
            if (existSession != null) {
                session = existSession;
            } else {
                ChatSession newSession = ChatSession.builder()
                        .user1Id(senderId)
                        .user2Id(messageDTO.getReceiverId())
                        .productId(messageDTO.getProductId())
                        .user1Unread(0)
                        .user2Unread(0)
                        .createTime(LocalDateTime.now())
                        .build();
                chatSessionMapper.save(newSession);
                session = newSession;
            }
        }
        Integer receiverId = session.getUser1Id().equals(senderId) ? session.getUser2Id() : session.getUser1Id();
        ChatMessage chatMessage = ChatMessage.builder()
                .sessionId(session.getId())
                .senderId(senderId)
                .receiverId(receiverId)
                .messageType(messageDTO.getMessageType())
                .content(messageDTO.getContent())
                .productId(messageDTO.getProductId())
                .isRead(false)
                .createTime(LocalDateTime.now())
                .build();
        chatMessageMapper.save(chatMessage);
        String displayContent = messageDTO.getContent();
        if (messageDTO.getMessageType() == 2) {
            displayContent = "[图片]";
        } else if (messageDTO.getMessageType() == 3) {
            displayContent = "[商品链接]";
        }
        session.setLastMessage(displayContent);
        session.setLastMessageTime(LocalDateTime.now());
        session.setUpdateTime(LocalDateTime.now());
        chatSessionMapper.update(session);
        boolean isUser1 = session.getUser1Id().equals(receiverId);
        chatSessionMapper.updateUnreadCount(session.getId(), isUser1, 1);
        ChatMessageVO messageVO = chatMessageMapper.queryById(chatMessage.getId());
        return ApiResult.success(messageVO);
    }

    @Override
    public ApiResult<List<ChatSessionVO>> getSessionList(ChatSessionQueryDto queryDto) {
        int totalCount = chatSessionMapper.queryCount(queryDto);
        List<ChatSessionVO> sessionList = chatSessionMapper.queryByUserId(queryDto);
        return ApiResult.success(sessionList, totalCount);
    }

    @Override
    public ApiResult<List<ChatMessageVO>> getMessageList(ChatMessageQueryDto queryDto) {
        int totalCount = chatMessageMapper.queryCount(queryDto);
        List<ChatMessageVO> messageList = chatMessageMapper.queryBySessionId(queryDto);
        return ApiResult.success(messageList, totalCount);
    }

    @Override
    @Transactional
    public ApiResult<String> markAsRead(Integer sessionId, Integer userId) {
        ChatSessionVO session = chatSessionMapper.queryById(sessionId, userId);
        if (session == null) {
            return ApiResult.error("会话不存在");
        }
        chatMessageMapper.markAsRead(sessionId, userId);
        boolean isUser1 = session.getUser1Id().equals(userId);
        chatSessionMapper.clearUnreadCount(sessionId, isUser1);
        return ApiResult.success("已标记为已读");
    }

    @Override
    public ApiResult<Integer> getUnreadCount(Integer userId) {
        int count = chatMessageMapper.queryUnreadCount(userId);
        return ApiResult.success(count);
    }
}
