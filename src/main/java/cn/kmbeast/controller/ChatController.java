package cn.kmbeast.controller;

import cn.kmbeast.aop.Pager;
import cn.kmbeast.context.LocalThreadHolder;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.dto.query.extend.ChatMessageQueryDto;
import cn.kmbeast.pojo.dto.query.extend.ChatSessionQueryDto;
import cn.kmbeast.pojo.dto.update.ChatMessageDTO;
import cn.kmbeast.pojo.vo.ChatMessageVO;
import cn.kmbeast.pojo.vo.ChatSessionVO;
import cn.kmbeast.service.ChatService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/chat")
public class ChatController {

    @Resource
    private ChatService chatService;

    @GetMapping("/session")
    public ApiResult<ChatSessionVO> getOrCreateSession(
            @RequestParam Integer otherUserId,
            @RequestParam(required = false) Integer productId) {
        Integer userId = LocalThreadHolder.getUserId();
        if (userId == null) {
            return ApiResult.error("请先登录");
        }
        return chatService.getOrCreateSession(userId, otherUserId, productId);
    }

    @PostMapping("/send")
    public ApiResult<ChatMessageVO> sendMessage(@RequestBody ChatMessageDTO messageDTO) {
        Integer userId = LocalThreadHolder.getUserId();
        if (userId == null) {
            return ApiResult.error("请先登录");
        }
        return chatService.sendMessage(userId, messageDTO);
    }

    @Pager
    @PostMapping("/sessions")
    public ApiResult<List<ChatSessionVO>> getSessionList(@RequestBody ChatSessionQueryDto queryDto) {
        Integer userId = LocalThreadHolder.getUserId();
        if (userId == null) {
            return ApiResult.error("请先登录");
        }
        queryDto.setUserId(userId);
        return chatService.getSessionList(queryDto);
    }

    @Pager
    @PostMapping("/messages")
    public ApiResult<List<ChatMessageVO>> getMessageList(@RequestBody ChatMessageQueryDto queryDto) {
        return chatService.getMessageList(queryDto);
    }

    @PostMapping("/read/{sessionId}")
    public ApiResult<String> markAsRead(@PathVariable Integer sessionId) {
        Integer userId = LocalThreadHolder.getUserId();
        if (userId == null) {
            return ApiResult.error("请先登录");
        }
        return chatService.markAsRead(sessionId, userId);
    }

    @GetMapping("/unread")
    public ApiResult<Integer> getUnreadCount() {
        Integer userId = LocalThreadHolder.getUserId();
        if (userId == null) {
            return ApiResult.error("请先登录");
        }
        return chatService.getUnreadCount(userId);
    }
}
