package com.college.affairs.controller;

import com.college.affairs.common.PageResult;
import com.college.affairs.common.Result;
import com.college.affairs.entity.Announcement;
import com.college.affairs.service.AnnouncementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 管理-公告控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/announcement")
@Tag(name = "管理-公告管理", description = "公告CRUD管理")
public class AdminAnnouncementController {

    private final AnnouncementService announcementService;

    public AdminAnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping("/list")
    @Operation(summary = "公告列表", description = "分页查询公告列表")
    public Result<PageResult<Announcement>> getAnnouncementList(
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "类型") @RequestParam(required = false) Integer type,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(announcementService.pageAnnouncements(keyword, type, status, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    @Operation(summary = "公告详情", description = "获取公告详细信息")
    public Result<Announcement> getAnnouncementDetail(@PathVariable Long id) {
        Announcement announcement = announcementService.getById(id);
        return Result.success(announcement);
    }

    @PostMapping("/create")
    @Operation(summary = "创建公告", description = "创建新公告")
    public Result<Void> createAnnouncement(@RequestBody Announcement announcement) {
        announcementService.createAnnouncement(announcement);
        return Result.success("公告创建成功");
    }

    @PutMapping("/update")
    @Operation(summary = "更新公告", description = "更新公告信息")
    public Result<Void> updateAnnouncement(@RequestBody Announcement announcement) {
        announcementService.updateAnnouncement(announcement);
        return Result.success("公告更新成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除公告", description = "删除公告")
    public Result<Void> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return Result.success("公告删除成功");
    }

    @PutMapping("/publish/{id}")
    @Operation(summary = "发布公告", description = "发布公告")
    public Result<Void> publishAnnouncement(@PathVariable Long id) {
        announcementService.publish(id);
        return Result.success("公告发布成功");
    }
}
