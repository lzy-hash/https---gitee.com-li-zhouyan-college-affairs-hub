package com.college.affairs.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.college.affairs.common.PageResult;
import com.college.affairs.common.Result;
import com.college.affairs.common.ResultCode;
import com.college.affairs.entity.Announcement;
import com.college.affairs.entity.FormType;
import com.college.affairs.service.AnnouncementService;
import com.college.affairs.service.FormTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 公共接口控制器
 */
@Slf4j
@RestController
@RequestMapping("/common")
@Tag(name = "公共接口", description = "文件上传、表单类型、公告等公共接口")
public class CommonController {

    private final FormTypeService formTypeService;
    private final AnnouncementService announcementService;

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    public CommonController(FormTypeService formTypeService, AnnouncementService announcementService) {
        this.formTypeService = formTypeService;
        this.announcementService = announcementService;
    }

    @GetMapping("/form-types")
    @Operation(summary = "获取表单类型列表", description = "获取所有启用的表单类型")
    public Result<List<FormType>> getFormTypes() {
        List<FormType> list = formTypeService.listEnabled();
        return Result.success(list);
    }

    @GetMapping("/announcements")
    @Operation(summary = "获取公告列表", description = "获取已发布的公告列表")
    public Result<PageResult<Announcement>> getAnnouncements(
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        PageResult<Announcement> page = announcementService.pageAnnouncements(keyword, type, 1, current, size);
        return Result.success(page);
    }

    @GetMapping("/announcements/{id}")
    @Operation(summary = "获取公告详情", description = "获取公告详情并增加浏览次数")
    public Result<Announcement> getAnnouncement(@PathVariable Long id) {
        Announcement announcement = announcementService.getById(id);
        if (announcement != null) {
            announcementService.incrementViewCount(id);
        }
        return Result.success(announcement);
    }

    @GetMapping("/form-types/{id}/config")
    @Operation(summary = "获取表单类型配置", description = "获取指定表单类型的详细配置")
    public Result<FormType> getFormTypeConfig(@PathVariable Long id) {
        FormType formType = formTypeService.getById(id);
        return Result.success(formType);
    }

    @PostMapping("/upload")
    @Operation(summary = "文件上传", description = "上传图片或其他文件")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error(ResultCode.PARAM_ERROR, "请选择要上传的文件");
        }

        // 限制文件大小 10MB
        if (file.getSize() > 10 * 1024 * 1024) {
            return Result.error("文件大小不能超过10MB");
        }

        // 限制文件类型
        String[] allowedTypes = {".jpg", ".jpeg", ".png", ".gif", ".pdf", ".doc", ".docx", ".xls", ".xlsx"};
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase() : "";
        
        boolean isAllowed = Arrays.stream(allowedTypes).anyMatch(t -> t.equalsIgnoreCase(suffix));
        if (!isAllowed) {
            return Result.error("不支持的文件类型");
        }

        try {
            // 创建上传目录
            String uploadDir = System.getProperty("user.dir") + "/uploads";
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 生成文件名
            String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String newFileName = dateStr + "_" + UUID.randomUUID().toString().substring(0, 8) + suffix;
            
            // 保存文件
            Path filePath = uploadPath.resolve(newFileName);
            Files.copy(file.getInputStream(), filePath);

            // 返回访问URL
            String fileUrl = "/api/upload/" + newFileName;
            
            Map<String, String> result = new HashMap<>();
            result.put("url", fileUrl);
            result.put("fileName", newFileName);
            result.put("originalName", originalFilename);
            result.put("fileSize", String.valueOf(file.getSize()));
            
            return Result.success(result, "上传成功");
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return Result.error(ResultCode.UPLOAD_ERROR);
        }
    }

    @GetMapping("/dict/{type}")
    @Operation(summary = "获取字典数据", description = "根据类型获取字典数据")
    public Result<List<Map<String, Object>>> getDict(@PathVariable String type) {
        List<Map<String, Object>> dicts = new ArrayList<>();
        
        switch (type) {
            case "gender":
                dicts.add(createDictItem("0", "未知"));
                dicts.add(createDictItem("1", "男"));
                dicts.add(createDictItem("2", "女"));
                break;
            case "priority":
                dicts.add(createDictItem("1", "低"));
                dicts.add(createDictItem("2", "中"));
                dicts.add(createDictItem("3", "高"));
                break;
            case "workOrderStatus":
                dicts.add(createDictItem("1", "待受理"));
                dicts.add(createDictItem("2", "处理中"));
                dicts.add(createDictItem("3", "待确认"));
                dicts.add(createDictItem("4", "已完成"));
                dicts.add(createDictItem("5", "已取消"));
                break;
            case "announcementType":
                dicts.add(createDictItem("1", "通知"));
                dicts.add(createDictItem("2", "公告"));
                dicts.add(createDictItem("3", "动态"));
                break;
            default:
                return Result.error("未知的字典类型");
        }
        
        return Result.success(dicts);
    }

    private Map<String, Object> createDictItem(String value, String label) {
        Map<String, Object> item = new HashMap<>();
        item.put("value", value);
        item.put("label", label);
        return item;
    }
}
