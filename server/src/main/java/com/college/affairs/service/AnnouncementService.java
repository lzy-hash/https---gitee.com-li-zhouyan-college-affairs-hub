package com.college.affairs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.college.affairs.common.PageResult;
import com.college.affairs.entity.Announcement;

import java.util.List;

/**
 * 公告服务接口
 */
public interface AnnouncementService extends IService<Announcement> {

    /**
     * 获取已发布的公告列表
     */
    List<Announcement> listPublished(Integer type, Integer limit);

    /**
     * 分页查询公告
     */
    PageResult<Announcement> pageAnnouncements(String keyword, Integer type, Integer status, 
                                              Integer pageNum, Integer pageSize);

    /**
     * 创建公告
     */
    void createAnnouncement(Announcement announcement);

    /**
     * 更新公告
     */
    void updateAnnouncement(Announcement announcement);

    /**
     * 删除公告
     */
    void deleteAnnouncement(Long id);

    /**
     * 增加浏览次数
     */
    void incrementViewCount(Long id);

    /**
     * 发布公告
     */
    void publish(Long id);
}
