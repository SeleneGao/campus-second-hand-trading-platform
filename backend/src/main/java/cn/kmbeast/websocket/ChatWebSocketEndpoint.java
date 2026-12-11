package cn.kmbeast.websocket;

import cn.kmbeast.pojo.dto.update.ChatMessageDTO;
import cn.kmbeast.pojo.vo.ChatMessageVO;
import cn.kmbeast.service.ChatService;
import com.alibaba.fastjson2.JSON;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket聊天服务端点
 */
@Component
@ServerEndpoint("/ws/chat/{userId}")
public class ChatWebSocketEndpoint {

    private static ChatService chatService;

    private static final Map<Integer, Session> SESSION_MAP = new ConcurrentHashMap<>();

    @Resource
    public void setChatService(ChatService chatService) {
        ChatWebSocketEndpoint.chatService = chatService;
    }

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") Integer userId) {
        SESSION_MAP.put(userId, session);
    }

    @OnClose
    public void onClose(@PathParam("userId") Integer userId) {
        SESSION_MAP.remove(userId);
    }

    @OnMessage
    public void onMessage(String message, @PathParam("userId") Integer userId) {
        try {
            ChatMessageDTO messageDTO = JSON.parseObject(message, ChatMessageDTO.class);
            ChatMessageVO chatMessageVO = chatService.sendMessage(userId, messageDTO).getData();
            if (chatMessageVO != null) {
                sendMessage(chatMessageVO.getReceiverId(), JSON.toJSONString(chatMessageVO));
                sendMessage(userId, JSON.toJSONString(chatMessageVO));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        error.printStackTrace();
    }

    public static void sendMessage(Integer userId, String message) {
        Session session = SESSION_MAP.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static boolean isOnline(Integer userId) {
        return SESSION_MAP.containsKey(userId);
    }
}
