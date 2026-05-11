package com.college.affairs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.college.affairs.common.PageResult;
import com.college.affairs.entity.Announcement;
import com.college.affairs.mapper.AnnouncementMapper;
import com.college.affairs.service.AnnouncementService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 公告服务实现
 */
@Service
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement> implements AnnouncementService {

    @Override
    public List<Announcement> listPublished(Integer type, Integer limit) {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getStatus, 1)
               .eq(type != null, Announcement::getType, type)
               .orderByDesc(Announcement::getIsTop)
               .orderByDesc(Announcement::getPublishTime)
               .last("LIMIT " + limit);
        return this.list(wrapper);
    }

    @Override
    public PageResult<Announcement> pageAnnouncements(String keyword, Integer type, Integer status,
                                                       Integer pageNum, Integer pageSize) {
        Page<Announcement> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(keyword), Announcement::getTitle, keyword)
               .eq(type != null, Announcement::getType, type)
               .eq(status != null, Announcement::getStatus, status)
               .orderByDesc(Announcement::getIsTop)
               .orderByDesc(Announcement::getCreateTime);

        Page<Announcement> result = this.page(page, wrapper);
        return PageResult.of(result);
    }

    @Override
    public void createAnnouncement(Announcement announcement) {
        this.save(announcement);
    }

    @Override
    public void updateAnnouncement(Announcement announcement) {
        this.updateById(announcement);
    }

    @Override
    public void deleteAnnouncement(Long id) {
        this.removeById(id);
    }

    @Override
    public void incrementViewCount(Long id) {
        Announcement announcement = this.getById(id);
        if (announcement != null) {
            announcement.setViewCount(announcement.getViewCount() + 1);
            this.updateById(announcement);
        }
    }

    @Override
    public void publish(Long id) {
        Announcement announcement = this.getById(id);
        if (announcement != null) {
            announcement.setStatus(1);
            announcement.setPublishTime(LocalDateTime.now());
            this.updateById(announcement);
        }
    }
}
