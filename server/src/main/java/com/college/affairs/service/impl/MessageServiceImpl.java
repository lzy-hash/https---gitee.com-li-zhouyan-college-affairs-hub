package com.college.affairs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.college.affairs.common.BusinessException;
import com.college.affairs.common.PageResult;
import com.college.affairs.common.ResultCode;
import com.college.affairs.entity.Message;
import com.college.affairs.mapper.MessageMapper;
import com.college.affairs.service.MessageService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 消息服务实现
 */
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    @Override
    public PageResult<Message> listMessages(Long userId, Integer isRead, Integer pageNum, Integer pageSize) {
        Page<Message> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getUserId, userId)
               .eq(isRead != null, Message::getIsRead, isRead)
               .orderByDesc(Message::getCreateTime);

        Page<Message> result = this.page(page, wrapper);
        return PageResult.of(result);
    }

    @Override
    public Long getUnreadCount(Long userId) {
        return this.count(new LambdaQueryWrapper<Message>()
                .eq(Message::getUserId, userId)
                .eq(Message::getIsRead, 0));
    }

    @Override
    public void markAsRead(Long messageId, Long userId) {
        Message message = this.getById(messageId);
        if (message == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        if (!message.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        message.setIsRead(1);
        message.setReadTime(LocalDateTime.now());
        this.updateById(message);
    }

    @Override
    public void markAllAsRead(Long userId) {
        Message message = new Message();
        message.setIsRead(1);
        message.setReadTime(LocalDateTime.now());
        this.update(message, new LambdaQueryWrapper<Message>()
                .eq(Message::getUserId, userId)
                .eq(Message::getIsRead, 0));
    }

    @Override
    public void deleteMessage(Long messageId, Long userId) {
        Message message = this.getById(messageId);
        if (message == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        if (!message.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        this.removeById(messageId);
    }
}
