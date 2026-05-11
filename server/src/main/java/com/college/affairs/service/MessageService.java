package com.college.affairs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.college.affairs.common.PageResult;
import com.college.affairs.entity.Message;

/**
 * 消息服务接口
 */
public interface MessageService extends IService<Message> {

    /**
     * 获取消息列表
     */
    PageResult<Message> listMessages(Long userId, Integer isRead, Integer pageNum, Integer pageSize);

    /**
     * 获取未读消息数
     */
    Long getUnreadCount(Long userId);

    /**
     * 标记已读
     */
    void markAsRead(Long messageId, Long userId);

    /**
     * 全部标记已读
     */
    void markAllAsRead(Long userId);

    /**
     * 删除消息
     */
    void deleteMessage(Long messageId, Long userId);
}
