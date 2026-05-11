package com.college.affairs.controller;

import com.college.affairs.common.Result;
import com.college.affairs.entity.Message;
import com.college.affairs.security.LoginUser;
import com.college.affairs.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 消息控制器
 */
@Slf4j
@RestController
@RequestMapping("/message")
@Tag(name = "消息管理", description = "站内消息查询、已读等")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping("/list")
    @Operation(summary = "消息列表", description = "获取当前用户的消息列表")
    public Result<?> getMessages(
            @Parameter(description = "是否已读") @RequestParam(required = false) Integer isRead,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @AuthenticationPrincipal LoginUser loginUser) {
        return Result.success(messageService.listMessages(loginUser.getId(), isRead, pageNum, pageSize));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "未读消息数", description = "获取当前用户的未读消息数量")
    public Result<Map<String, Long>> getUnreadCount(@AuthenticationPrincipal LoginUser loginUser) {
        Long count = messageService.getUnreadCount(loginUser.getId());
        Map<String, Long> result = new HashMap<>();
        result.put("unreadCount", count);
        return Result.success(result);
    }

    @PutMapping("/read/{id}")
    @Operation(summary = "标记已读", description = "标记指定消息为已读")
    public Result<Void> markAsRead(
            @PathVariable Long id,
            @AuthenticationPrincipal LoginUser loginUser) {
        messageService.markAsRead(id, loginUser.getId());
        return Result.success("已标记为已读");
    }

    @PutMapping("/read-all")
    @Operation(summary = "全部标记已读", description = "将所有消息标记为已读")
    public Result<Void> markAllAsRead(@AuthenticationPrincipal LoginUser loginUser) {
        messageService.markAllAsRead(loginUser.getId());
        return Result.success("已全部标记为已读");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除消息", description = "删除指定消息")
    public Result<Void> deleteMessage(
            @PathVariable Long id,
            @AuthenticationPrincipal LoginUser loginUser) {
        messageService.deleteMessage(id, loginUser.getId());
        return Result.success("消息已删除");
    }
}
