package com.college.affairs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.college.affairs.common.*;
import com.college.affairs.entity.*;
import com.college.affairs.mapper.*;
import com.college.affairs.service.WorkOrderService;
import com.college.affairs.service.AnnouncementService;
import com.college.affairs.dto.WorkOrderCreateDTO;
import com.college.affairs.vo.DashboardVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 工单服务实现
 */
@Slf4j
@Service
public class WorkOrderServiceImpl extends ServiceImpl<WorkOrderMapper, WorkOrder> implements WorkOrderService {

    private final HandleRecordMapper handleRecordMapper;
    private final ReviewMapper reviewMapper;
    private final MessageMapper messageMapper;
    private final SysUserMapper userMapper;
    private final SysDepartmentMapper departmentMapper;
    private final FormTypeMapper formTypeMapper;
    private final DispatchRuleMapper dispatchRuleMapper;
    private final AnnouncementService announcementService;

    public WorkOrderServiceImpl(HandleRecordMapper handleRecordMapper,
                                ReviewMapper reviewMapper,
                                MessageMapper messageMapper,
                                SysUserMapper userMapper,
                                SysDepartmentMapper departmentMapper,
                                FormTypeMapper formTypeMapper,
                                DispatchRuleMapper dispatchRuleMapper,
                                AnnouncementService announcementService) {
        this.handleRecordMapper = handleRecordMapper;
        this.reviewMapper = reviewMapper;
        this.messageMapper = messageMapper;
        this.userMapper = userMapper;
        this.departmentMapper = departmentMapper;
        this.formTypeMapper = formTypeMapper;
        this.dispatchRuleMapper = dispatchRuleMapper;
        this.announcementService = announcementService;
    }

    @Override
    @Transactional
    public WorkOrder createOrder(WorkOrderCreateDTO dto, Long creatorId) {
        SysUser creator = userMapper.selectById(creatorId);
        if (creator == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 生成工单编号
        String orderNo = generateOrderNo();

        // 获取创建人部门名称
        String departmentName = "";
        if (creator.getDepartmentId() != null) {
            SysDepartment dept = departmentMapper.selectById(creator.getDepartmentId());
            if (dept != null) {
                departmentName = dept.getName();
            }
        }

        // 获取表单类型计算截止时间
        FormType formType = formTypeMapper.selectById(dto.getFormTypeId());
        LocalDateTime deadline = LocalDateTime.now().plusHours(formType != null ? formType.getEstimatedHours() : 24);

        // 创建工单
        WorkOrder order = new WorkOrder();
        order.setOrderNo(orderNo);
        order.setTitle(dto.getTitle());
        order.setContent(dto.getContent());
        order.setFormTypeId(dto.getFormTypeId());
        order.setCreatorId(creatorId);
        order.setCreatorName(creator.getRealName());
        order.setCreatorDepartment(departmentName);
        order.setStatus(Constants.WorkOrderStatus.PENDING);
        order.setPriority(dto.getPriority() != null ? dto.getPriority() : 1);
        order.setAttachments(toJson(dto.getAttachments()));
        order.setDeadline(deadline);
        // 手动设置创建和更新时间，确保数据库字段不为空
        LocalDateTime now = LocalDateTime.now();
        order.setCreateTime(now);
        order.setUpdateTime(now);
        this.save(order);

        // 自动派发
        dispatchOrder(order, creator);

        // 记录创建操作
        createHandleRecord(order.getId(), creatorId, creator.getRealName(), departmentName, 
                          Constants.HandleAction.CREATE, "提交工单");

        return order;
    }

    @Override
    public PageResult<WorkOrder> listMyOrders(Long userId, String keyword, Long formTypeId, Integer status,
                                               Integer priority, Integer pageNum, Integer pageSize) {
        
        Page<WorkOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkOrder::getCreatorId, userId)
               .like(StringUtils.hasText(keyword), WorkOrder::getTitle, keyword)
               .eq(formTypeId != null, WorkOrder::getFormTypeId, formTypeId)
               .eq(status != null, WorkOrder::getStatus, status)
               .eq(priority != null, WorkOrder::getPriority, priority)
               .orderByDesc(WorkOrder::getCreateTime);

        Page<WorkOrder> result = this.page(page, wrapper);
        enrichOrders(result.getRecords());
        return PageResult.of(result);
    }

    @Override
    public PageResult<WorkOrder> listAllOrders(String keyword, Long formTypeId, Integer status,
                                               Integer priority, Long departmentId, Integer pageNum, Integer pageSize) {
        
        Page<WorkOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(keyword), WorkOrder::getTitle, keyword)
               .eq(formTypeId != null, WorkOrder::getFormTypeId, formTypeId)
               .eq(status != null, WorkOrder::getStatus, status)
               .eq(priority != null, WorkOrder::getPriority, priority);
        
        // 根据部门筛选
        if (departmentId != null) {
            List<Long> userIds = userMapper.selectList(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getDepartmentId, departmentId))
                .stream().map(SysUser::getId).collect(Collectors.toList());
            wrapper.in(!userIds.isEmpty(), WorkOrder::getCreatorId, userIds);
        }
        
        wrapper.orderByDesc(WorkOrder::getCreateTime);

        Page<WorkOrder> result = this.page(page, wrapper);
        enrichOrders(result.getRecords());
        return PageResult.of(result);
    }

    @Override
    public WorkOrder getOrderDetail(Long id) {
        WorkOrder order = this.getById(id);
        if (order == null) {
            throw new BusinessException(ResultCode.WORK_ORDER_NOT_FOUND);
        }

        // 获取处理记录
        List<HandleRecord> records = handleRecordMapper.selectList(
            new LambdaQueryWrapper<HandleRecord>().eq(HandleRecord::getWorkOrderId, id)
                                                   .orderByAsc(HandleRecord::getCreateTime));
        order.setHandleRecords(records);
        
        // 填充前端需要的字段
        enrichOrders(java.util.Collections.singletonList(order));

        return order;
    }

    @Override
    @Transactional
    public void acceptOrder(Long orderId, Long handlerId) {
        WorkOrder order = this.getById(orderId);
        validateOrderStatus(order, Constants.WorkOrderStatus.PENDING);

        SysUser handler = userMapper.selectById(handlerId);
        String deptName = getDepartmentName(handler);

        order.setStatus(Constants.WorkOrderStatus.PROCESSING);
        order.setCurrentHandlerId(handlerId);
        order.setCurrentHandlerName(handler.getRealName());
        order.setCurrentHandlerDepartment(deptName);
        order.setStartTime(LocalDateTime.now());
        this.updateById(order);

        createHandleRecord(orderId, handlerId, handler.getRealName(), deptName, 
                          Constants.HandleAction.ACCEPT, "受理工单");

        // 发送消息给创建者
        sendMessage(order.getCreatorId(), "工单已受理", 
                  "您提交的工单【" + order.getTitle() + "】已被" + handler.getRealName() + "受理", 
                  Constants.MessageType.WORK_ORDER, orderId);
    }

    @Override
    @Transactional
    public void rejectOrder(Long orderId, String reason, Long handlerId) {
        WorkOrder order = this.getById(orderId);
        validateOrderStatus(order, Constants.WorkOrderStatus.PENDING);

        SysUser handler = userMapper.selectById(handlerId);
        String deptName = getDepartmentName(handler);

        order.setStatus(Constants.WorkOrderStatus.CANCELLED);
        this.updateById(order);

        createHandleRecord(orderId, handlerId, handler.getRealName(), deptName, 
                          Constants.HandleAction.REJECT, reason);

        // 发送消息
        sendMessage(order.getCreatorId(), "工单被退回", 
                   "您提交的工单【" + order.getTitle() + "】已被退回，原因：" + reason, 
                   Constants.MessageType.WORK_ORDER, orderId);
    }

    @Override
    @Transactional
    public void processOrder(Long orderId, String content, Long handlerId) {
        WorkOrder order = this.getById(orderId);
        validateOrderStatus(order, Constants.WorkOrderStatus.PROCESSING);

        SysUser handler = userMapper.selectById(handlerId);
        String deptName = getDepartmentName(handler);

        // 更新进度不改变状态，只是添加处理记录
        createHandleRecord(orderId, handlerId, handler.getRealName(), deptName, 
                          Constants.HandleAction.PROCESS, content);

        // 发送消息给创建者
        sendMessage(order.getCreatorId(), "工单进度更新", 
                  "您提交的工单【" + order.getTitle() + "】处理进度已更新", 
                  Constants.MessageType.WORK_ORDER, orderId);
    }

    @Override
    @Transactional
    public void completeOrder(Long orderId, Long handlerId) {
        WorkOrder order = this.getById(orderId);
        
        // 允许从待确认或处理中状态完成
        if (order.getStatus() != Constants.WorkOrderStatus.PENDING_CONFIRM 
            && order.getStatus() != Constants.WorkOrderStatus.PROCESSING) {
            throw new BusinessException(ResultCode.WORK_ORDER_CANNOT_HANDLE);
        }

        SysUser handler = userMapper.selectById(handlerId);
        String deptName = getDepartmentName(handler);

        order.setStatus(Constants.WorkOrderStatus.FINISHED);
        order.setFinishTime(LocalDateTime.now());
        this.updateById(order);

        createHandleRecord(orderId, handlerId, handler.getRealName(), deptName, 
                          Constants.HandleAction.COMPLETE, "工单完成");

        // 发送消息给创建者
        sendMessage(order.getCreatorId(), "工单已完成", 
                  "您提交的工单【" + order.getTitle() + "】已完成处理，感谢您的使用", 
                  Constants.MessageType.WORK_ORDER, orderId);
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId, String reason, Long creatorId) {
        WorkOrder order = this.getById(orderId);
        
        if (!order.getCreatorId().equals(creatorId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能取消自己创建的工单");
        }

        if (order.getStatus() == Constants.WorkOrderStatus.FINISHED 
            || order.getStatus() == Constants.WorkOrderStatus.CANCELLED) {
            throw new BusinessException(ResultCode.WORK_ORDER_CANNOT_CANCEL);
        }

        order.setStatus(Constants.WorkOrderStatus.CANCELLED);
        this.updateById(order);

        SysUser creator = userMapper.selectById(creatorId);
        createHandleRecord(orderId, creatorId, creator.getRealName(), 
                          order.getCreatorDepartment(), Constants.HandleAction.CANCEL, reason);
    }

    @Override
    @Transactional
    public void transferOrder(Long orderId, Long toHandlerId, String reason, Long fromHandlerId) {
        WorkOrder order = this.getById(orderId);
        
        if (order.getStatus() == Constants.WorkOrderStatus.FINISHED 
            || order.getStatus() == Constants.WorkOrderStatus.CANCELLED) {
            throw new BusinessException(ResultCode.WORK_ORDER_CANNOT_HANDLE);
        }

        SysUser fromHandler = userMapper.selectById(fromHandlerId);
        SysUser toHandler = userMapper.selectById(toHandlerId);
        String fromDeptName = getDepartmentName(fromHandler);
        String toDeptName = getDepartmentName(toHandler);

        order.setCurrentHandlerId(toHandlerId);
        order.setCurrentHandlerName(toHandler.getRealName());
        order.setCurrentHandlerDepartment(toDeptName);
        this.updateById(order);

        // 记录转交
        HandleRecord record = new HandleRecord();
        record.setWorkOrderId(orderId);
        record.setOperatorId(fromHandlerId);
        record.setOperatorName(fromHandler.getRealName());
        record.setOperatorDepartment(fromDeptName);
        record.setAction(Constants.HandleAction.TRANSFER);
        record.setContent(reason);
        record.setFromHandlerId(fromHandlerId);
        record.setToHandlerId(toHandlerId);
        handleRecordMapper.insert(record);

        // 发送消息给新的处理人
        sendMessage(toHandlerId, "新的转交工单", 
                  "您收到一条转交工单【" + order.getTitle() + "】，来自" + fromHandler.getRealName(), 
                  Constants.MessageType.WORK_ORDER, orderId);
    }

    @Override
    @Transactional
    public void reviewOrder(Long orderId, Integer score, String content, Long reviewerId) {
        WorkOrder order = this.getById(orderId);
        
        if (order.getStatus() != Constants.WorkOrderStatus.FINISHED) {
            throw new BusinessException(ResultCode.WORK_ORDER_CANNOT_HANDLE);
        }

        if (order.getCreatorId() != reviewerId) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能评价自己创建的工单");
        }

        // 检查是否已评价
        Long existingReview = reviewMapper.selectCount(
            new LambdaQueryWrapper<Review>().eq(Review::getWorkOrderId, orderId));
        if (existingReview > 0) {
            throw new BusinessException(ResultCode.ALREADY_REVIEWED);
        }

        // 创建评价
        Review review = new Review();
        review.setWorkOrderId(orderId);
        review.setReviewerId(reviewerId);
        review.setScore(score);
        review.setContent(content);
        review.setCreateTime(LocalDateTime.now());
        reviewMapper.insert(review);

        // 更新工单评分
        order.setScore(score);
        this.updateById(order);
    }

    @Override
    public PageResult<WorkOrder> listReviews(Integer rating, Integer pageNum, Integer pageSize) {
        Page<WorkOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(WorkOrder::getScore)
               .orderByDesc(WorkOrder::getUpdateTime);
        
        if (rating != null) {
            wrapper.eq(WorkOrder::getScore, rating);
        }

        Page<WorkOrder> result = this.page(page, wrapper);
        
        // 获取评价详情
        for (WorkOrder order : result.getRecords()) {
            Review review = reviewMapper.selectOne(
                new LambdaQueryWrapper<Review>().eq(Review::getWorkOrderId, order.getId()));
            if (review != null) {
                order.setEvaluation(review.getContent());
                order.setEvaluationTime(review.getCreateTime());
            }
        }
        
        enrichOrders(result.getRecords());
        return PageResult.of(result);
    }

    @Override
    public PageResult<WorkOrder> listPendingOrders(Long handlerId, Integer pageNum, Integer pageSize) {
        Page<WorkOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkOrder::getCurrentHandlerId, handlerId)
               .ne(WorkOrder::getStatus, Constants.WorkOrderStatus.FINISHED)
               .ne(WorkOrder::getStatus, Constants.WorkOrderStatus.CANCELLED)
               .orderByAsc(WorkOrder::getPriority)
               .orderByDesc(WorkOrder::getCreateTime);

        Page<WorkOrder> result = this.page(page, wrapper);
        enrichOrders(result.getRecords());
        return PageResult.of(result);
    }

    @Override
    public PageResult<WorkOrder> listHandledOrders(Long handlerId, Integer pageNum, Integer pageSize) {
        // 查询当前处理人是该用户的已完成工单
        Page<WorkOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkOrder::getCurrentHandlerId, handlerId)
               .eq(WorkOrder::getStatus, Constants.WorkOrderStatus.FINISHED)
               .orderByDesc(WorkOrder::getFinishTime);

        Page<WorkOrder> result = this.page(page, wrapper);
        enrichOrders(result.getRecords());
        return PageResult.of(result);
    }

    @Override
    public DashboardVO getDashboardData(Long userId, String roleCode) {
        DashboardVO dashboard = new DashboardVO();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        if (Constants.RoleCode.SUPER_ADMIN.equals(roleCode) 
            || Constants.RoleCode.ADMIN_STAFF.equals(roleCode)) {
            // 管理员仪表盘
            DashboardVO.Statistics stats = new DashboardVO.Statistics();
            stats.setTotal(this.count());
            stats.setToday(this.countTodayCreated());
            stats.setWeek(this.countWeekCreated());
            stats.setPending(this.countPending());
            stats.setUrgent(this.countUrgent());
            stats.setAvgHandleHours(this.calculateAvgHandleHours());
            dashboard.setStatistics(stats);
            
            // 获取待处理工单列表
            dashboard.setPendingOrders(this.getPendingOrdersList(10));
        } else if (Constants.RoleCode.IT_STAFF.equals(roleCode) 
                   || Constants.RoleCode.LOGISTICS_STAFF.equals(roleCode)) {
            // 处理人员仪表盘
            DashboardVO.MyTasks tasks = new DashboardVO.MyTasks();
            tasks.setPending(this.countPendingByHandler(userId));
            tasks.setProcessing(this.countProcessingByHandler(userId));
            tasks.setUrgent(this.countUrgentByHandler(userId));
            dashboard.setMyTasks(tasks);
            dashboard.setTodayCompleted(this.countTodayFinishedByHandler(userId));
            dashboard.setWeekCompleted(this.countWeekFinishedByHandler(userId));
            
            // 获取待处理工单列表
            dashboard.setPendingOrders(this.getHandlerPendingOrdersList(userId, 10));
        } else {
            // 普通用户/学生/教师仪表盘
            DashboardVO.MyOrders orders = new DashboardVO.MyOrders();
            orders.setTotal(this.countMyOrders(userId));
            orders.setPending(this.countMyPendingOrders(userId));
            orders.setProcessing(this.countMyProcessingOrders(userId));
            orders.setCompleted(this.countMyCompletedOrders(userId));
            dashboard.setMyOrders(orders);
            
            // 获取我的最新工单
            dashboard.setPendingOrders(this.getMyRecentOrdersList(userId, 5));
        }

        // 获取最新公告
        dashboard.setRecentAnnouncements(this.getRecentAnnouncements(5));

        return dashboard;
    }

    @Override
    public Map<String, Object> getStatistics(Long departmentId, String startDate, String endDate) {
        Map<String, Object> result = new HashMap<>();

        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();
        if (departmentId != null) {
            List<Long> userIds = userMapper.selectList(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getDepartmentId, departmentId))
                .stream().map(SysUser::getId).collect(Collectors.toList());
            wrapper.in(!userIds.isEmpty(), WorkOrder::getCurrentHandlerId, userIds);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(WorkOrder::getCreateTime, LocalDateTime.parse(startDate + " 00:00:00"));
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(WorkOrder::getCreateTime, LocalDateTime.parse(endDate + " 23:59:59"));
        }

        // 摘要统计
        Map<String, Object> summary = new HashMap<>();
        summary.put("total", this.count(wrapper.clone()));
        summary.put("pending", this.count(wrapper.clone().eq(WorkOrder::getStatus, Constants.WorkOrderStatus.PENDING)));
        summary.put("urgent", this.count(wrapper.clone().ge(WorkOrder::getPriority, 2)));
        summary.put("avgHandleHours", this.calculateAvgHandleHours());
        result.put("summary", summary);

        // 趋势数据（最近7天）
        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.toString());
            dayData.put("count", this.count(wrapper.clone()
                .ge(WorkOrder::getCreateTime, date.atStartOfDay())
                .lt(WorkOrder::getCreateTime, date.plusDays(1).atStartOfDay())));
            trend.add(dayData);
        }
        result.put("trend", trend);

        // 类型分布
        List<Map<String, Object>> byType = new ArrayList<>();
        List<FormType> formTypes = formTypeMapper.selectList(new LambdaQueryWrapper<>());
        for (FormType ft : formTypes) {
            Map<String, Object> typeData = new HashMap<>();
            typeData.put("name", ft.getName());
            typeData.put("value", this.count(wrapper.clone().eq(WorkOrder::getFormTypeId, ft.getId())));
            byType.add(typeData);
        }
        result.put("byType", byType);

        // 状态分布
        List<Map<String, Object>> byStatus = new ArrayList<>();
        byStatus.add(createStatusData("待受理", Constants.WorkOrderStatus.PENDING, "#E6A23C", wrapper));
        byStatus.add(createStatusData("处理中", Constants.WorkOrderStatus.PROCESSING, "#409EFF", wrapper));
        byStatus.add(createStatusData("待确认", Constants.WorkOrderStatus.PENDING_CONFIRM, "#67C23A", wrapper));
        byStatus.add(createStatusData("已完成", Constants.WorkOrderStatus.FINISHED, "#67C23A", wrapper));
        byStatus.add(createStatusData("已取消", Constants.WorkOrderStatus.CANCELLED, "#909399", wrapper));
        result.put("byStatus", byStatus);

        // 处理人排行
        List<Map<String, Object>> handlerRanking = new ArrayList<>();
        List<SysUser> handlers = userMapper.selectList(new LambdaQueryWrapper<SysUser>()
            .in(SysUser::getRoleId, 2L, 3L, 4L));
        for (SysUser user : handlers) {
            Map<String, Object> handlerData = new HashMap<>();
            handlerData.put("handlerName", user.getRealName());
            handlerData.put("completedCount", this.count(wrapper.clone()
                .eq(WorkOrder::getCurrentHandlerId, user.getId())
                .eq(WorkOrder::getStatus, Constants.WorkOrderStatus.FINISHED)));
            handlerData.put("avgHours", 0);
            handlerRanking.add(handlerData);
        }
        handlerRanking.sort((a, b) -> Long.compare((Long) b.get("completedCount"), (Long) a.get("completedCount")));
        result.put("handlerRanking", handlerRanking);

        return result;
    }

    private Map<String, Object> createStatusData(String name, Integer status, String color, LambdaQueryWrapper<WorkOrder> wrapper) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("value", this.count(wrapper.clone().eq(WorkOrder::getStatus, status)));
        data.put("color", color);
        return data;
    }

    @Override
    public List<WorkOrder> exportOrders(Long departmentId, String startDate, String endDate) {
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();
        if (departmentId != null) {
            List<Long> userIds = userMapper.selectList(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getDepartmentId, departmentId))
                .stream().map(SysUser::getId).collect(Collectors.toList());
            wrapper.in(!userIds.isEmpty(), WorkOrder::getCurrentHandlerId, userIds);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(WorkOrder::getCreateTime, LocalDateTime.parse(startDate + " 00:00:00"));
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(WorkOrder::getCreateTime, LocalDateTime.parse(endDate + " 23:59:59"));
        }
        wrapper.orderByDesc(WorkOrder::getCreateTime);

        List<WorkOrder> orders = this.list(wrapper);
        enrichOrders(orders);
        return orders;
    }

    // ==================== 私有方法 ====================

    private String generateOrderNo() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(WorkOrder::getOrderNo, today);
        Long count = this.count(wrapper);
        return today + String.format("%06d", count + 1);
    }

    private void dispatchOrder(WorkOrder order, SysUser creator) {
        Long handlerId = null;
        SysUser handler = null;

        // 1. 根据表单类型查找分发规则
        DispatchRule rule = dispatchRuleMapper.selectOne(
            new LambdaQueryWrapper<DispatchRule>()
                .eq(DispatchRule::getFormTypeId, order.getFormTypeId())
                .eq(DispatchRule::getStatus, 1)
                .orderByAsc(DispatchRule::getPriority)
                .last("LIMIT 1"));

        if (rule != null) {
            handlerId = rule.getHandlerId();
            if (handlerId == null && rule.getDepartmentId() != null) {
                // 查找部门下第一个处理人员
                handler = userMapper.selectOne(
                    new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getDepartmentId, rule.getDepartmentId())
                        .eq(SysUser::getStatus, 1)
                        .last("LIMIT 1"));
                if (handler != null) {
                    handlerId = handler.getId();
                }
            }
        }

        // 2. 如果没有找到处理人，使用兜底逻辑：根据表单类型选择默认处理人
        if (handlerId == null) {
            Long defaultHandlerId = getDefaultHandlerId(order.getFormTypeId());
            handler = userMapper.selectById(defaultHandlerId);
            if (handler != null) {
                handlerId = defaultHandlerId;
            }
        }

        // 3. 设置处理人信息
        if (handlerId != null) {
            if (handler == null) {
                handler = userMapper.selectById(handlerId);
            }
            if (handler != null) {
                order.setCurrentHandlerId(handlerId);
                order.setCurrentHandlerName(handler.getRealName());
                order.setCurrentHandlerDepartment(getDepartmentName(handler));
                this.updateById(order);

                // 发送派发通知
                sendMessage(handlerId, "新的工单待处理", 
                          "您有一条新的工单【" + order.getTitle() + "】待处理", 
                          Constants.MessageType.WORK_ORDER, order.getId());
            }
        }
    }

    /**
     * 获取默认处理人ID（兜底逻辑）
     */
    private Long getDefaultHandlerId(Long formTypeId) {
        if (formTypeId == null) return 2L;
        
        switch (formTypeId.intValue()) {
            case 1: // 设备报修 -> 李伟(ID:3)
                return 3L;
            case 2: // 会议室申请 -> 张明华(ID:2)
                return 2L;
            case 3: // 用印申请 -> 张明华(ID:2)
                return 2L;
            case 4: // 网络问题 -> 周杰(ID:5)
                return 5L;
            case 5: // 物业报修 -> 郑海(ID:6)
                return 6L;
            case 6: // 其他咨询 -> 张明华(ID:2)
            default:
                return 2L;
        }
    }

    private void validateOrderStatus(WorkOrder order, Integer expectedStatus) {
        if (order == null) {
            throw new BusinessException(ResultCode.WORK_ORDER_NOT_FOUND);
        }
        if (!expectedStatus.equals(order.getStatus())) {
            throw new BusinessException(ResultCode.WORK_ORDER_CANNOT_HANDLE);
        }
    }

    private void createHandleRecord(Long orderId, Long operatorId, String operatorName, 
                                   String department, String action, String content) {
        HandleRecord record = new HandleRecord();
        record.setWorkOrderId(orderId);
        record.setOperatorId(operatorId);
        record.setOperatorName(operatorName);
        record.setOperatorDepartment(department);
        record.setAction(action);
        record.setContent(content);
        handleRecordMapper.insert(record);
    }

    private void sendMessage(Long userId, String title, String content, String type, Long relatedId) {
        Message message = new Message();
        message.setUserId(userId);
        message.setTitle(title);
        message.setContent(content);
        message.setType(type);
        message.setRelatedId(relatedId);
        messageMapper.insert(message);
    }

    private String getDepartmentName(SysUser user) {
        if (user != null && user.getDepartmentId() != null) {
            SysDepartment dept = departmentMapper.selectById(user.getDepartmentId());
            return dept != null ? dept.getName() : "";
        }
        return "";
    }

    private void enrichOrders(List<WorkOrder> orders) {
        for (WorkOrder order : orders) {
            // 设置表单类型信息
            FormType formType = formTypeMapper.selectById(order.getFormTypeId());
            order.setFormType(formType);
            
            // 额外设置前端需要的字段（向后兼容）
            if (formType != null) {
                order.setFormTypeName(formType.getName());
            }
            
            // 设置紧急程度名称
            if (order.getPriority() != null) {
                switch (order.getPriority()) {
                    case 1:
                        order.setUrgencyName("一般");
                        order.setUrgency(1);
                        break;
                    case 2:
                        order.setUrgencyName("紧急");
                        order.setUrgency(2);
                        break;
                    case 3:
                        order.setUrgencyName("非常紧急");
                        order.setUrgency(3);
                        break;
                }
            }
            
            // 设置状态名称
            if (order.getStatus() != null) {
                switch (order.getStatus()) {
                    case 1:
                        order.setStatusName("待受理");
                        break;
                    case 2:
                        order.setStatusName("处理中");
                        break;
                    case 3:
                        order.setStatusName("待确认");
                        break;
                    case 4:
                        order.setStatusName("已完成");
                        break;
                    case 5:
                        order.setStatusName("已取消");
                        break;
                }
            }
            
            // 设置处理部门名称
            if (order.getCurrentHandlerDepartment() != null) {
                order.setHandlerDeptName(order.getCurrentHandlerDepartment());
            }
        }
    }

    private String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(obj);
        } catch (Exception e) {
            return null;
        }
    }

    // 统计方法
    private Long countPending() {
        return this.count(new LambdaQueryWrapper<WorkOrder>()
            .in(WorkOrder::getStatus, Constants.WorkOrderStatus.PENDING, Constants.WorkOrderStatus.PROCESSING));
    }

    private Long countTodayCreated() {
        return this.count(new LambdaQueryWrapper<WorkOrder>()
            .ge(WorkOrder::getCreateTime, LocalDate.now().atStartOfDay()));
    }

    private Long countTodayFinished() {
        return this.count(new LambdaQueryWrapper<WorkOrder>()
            .ge(WorkOrder::getFinishTime, LocalDate.now().atStartOfDay())
            .eq(WorkOrder::getStatus, Constants.WorkOrderStatus.FINISHED));
    }

    private Long countWeekCreated() {
        return this.count(new LambdaQueryWrapper<WorkOrder>()
            .ge(WorkOrder::getCreateTime, LocalDate.now().minusDays(7).atStartOfDay()));
    }

    private Long countWeekFinished() {
        return this.count(new LambdaQueryWrapper<WorkOrder>()
            .ge(WorkOrder::getFinishTime, LocalDate.now().minusDays(7).atStartOfDay())
            .eq(WorkOrder::getStatus, Constants.WorkOrderStatus.FINISHED));
    }

    private Long countPendingByHandler(Long handlerId) {
        return this.count(new LambdaQueryWrapper<WorkOrder>()
            .eq(WorkOrder::getCurrentHandlerId, handlerId)
            .ne(WorkOrder::getStatus, Constants.WorkOrderStatus.FINISHED)
            .ne(WorkOrder::getStatus, Constants.WorkOrderStatus.CANCELLED));
    }

    private Long countTodayFinishedByHandler(Long handlerId) {
        return this.count(new LambdaQueryWrapper<WorkOrder>()
            .eq(WorkOrder::getCurrentHandlerId, handlerId)
            .eq(WorkOrder::getStatus, Constants.WorkOrderStatus.FINISHED)
            .ge(WorkOrder::getFinishTime, LocalDate.now().atStartOfDay()));
    }

    private Long countFinishedByHandler(Long handlerId) {
        return this.count(new LambdaQueryWrapper<WorkOrder>()
            .eq(WorkOrder::getCurrentHandlerId, handlerId)
            .eq(WorkOrder::getStatus, Constants.WorkOrderStatus.FINISHED));
    }

    private Map<String, Long> getStatusDistribution() {
        Map<String, Long> dist = new HashMap<>();
        dist.put("pending", this.count(new LambdaQueryWrapper<WorkOrder>().eq(WorkOrder::getStatus, 1)));
        dist.put("processing", this.count(new LambdaQueryWrapper<WorkOrder>().eq(WorkOrder::getStatus, 2)));
        dist.put("pendingConfirm", this.count(new LambdaQueryWrapper<WorkOrder>().eq(WorkOrder::getStatus, 3)));
        dist.put("finished", this.count(new LambdaQueryWrapper<WorkOrder>().eq(WorkOrder::getStatus, 4)));
        dist.put("cancelled", this.count(new LambdaQueryWrapper<WorkOrder>().eq(WorkOrder::getStatus, 5)));
        return dist;
    }

    private Double getAverageScore(LambdaQueryWrapper<WorkOrder> wrapper) {
        List<WorkOrder> orders = this.list(wrapper.clone().isNotNull(WorkOrder::getScore));
        if (orders.isEmpty()) return 0.0;
        return orders.stream().mapToInt(WorkOrder::getScore).average().orElse(0.0);
    }

    private Double getOnTimeRate(LambdaQueryWrapper<WorkOrder> wrapper) {
        List<WorkOrder> finished = this.list(wrapper.clone()
            .eq(WorkOrder::getStatus, Constants.WorkOrderStatus.FINISHED)
            .isNotNull(WorkOrder::getFinishTime));
        if (finished.isEmpty()) return 100.0;
        long onTime = finished.stream().filter(o -> 
            o.getFinishTime().isBefore(o.getDeadline()) || o.getFinishTime().isEqual(o.getDeadline())).count();
        return (double) onTime / finished.size() * 100;
    }

    // 新添加的统计方法
    private Long countUrgent() {
        return this.count(new LambdaQueryWrapper<WorkOrder>()
            .ge(WorkOrder::getPriority, 2)
            .in(WorkOrder::getStatus, Constants.WorkOrderStatus.PENDING, Constants.WorkOrderStatus.PROCESSING));
    }

    private Long countProcessingByHandler(Long handlerId) {
        return this.count(new LambdaQueryWrapper<WorkOrder>()
            .eq(WorkOrder::getCurrentHandlerId, handlerId)
            .eq(WorkOrder::getStatus, Constants.WorkOrderStatus.PROCESSING));
    }

    private Long countUrgentByHandler(Long handlerId) {
        return this.count(new LambdaQueryWrapper<WorkOrder>()
            .eq(WorkOrder::getCurrentHandlerId, handlerId)
            .ge(WorkOrder::getPriority, 2)
            .in(WorkOrder::getStatus, Constants.WorkOrderStatus.PENDING, Constants.WorkOrderStatus.PROCESSING));
    }

    private Long countWeekFinishedByHandler(Long handlerId) {
        return this.count(new LambdaQueryWrapper<WorkOrder>()
            .eq(WorkOrder::getCurrentHandlerId, handlerId)
            .eq(WorkOrder::getStatus, Constants.WorkOrderStatus.FINISHED)
            .ge(WorkOrder::getFinishTime, LocalDate.now().minusDays(7).atStartOfDay()));
    }

    private Long countMyOrders(Long userId) {
        return this.count(new LambdaQueryWrapper<WorkOrder>()
            .eq(WorkOrder::getCreatorId, userId));
    }

    private Long countMyPendingOrders(Long userId) {
        return this.count(new LambdaQueryWrapper<WorkOrder>()
            .eq(WorkOrder::getCreatorId, userId)
            .eq(WorkOrder::getStatus, Constants.WorkOrderStatus.PENDING));
    }

    private Long countMyProcessingOrders(Long userId) {
        return this.count(new LambdaQueryWrapper<WorkOrder>()
            .eq(WorkOrder::getCreatorId, userId)
            .eq(WorkOrder::getStatus, Constants.WorkOrderStatus.PROCESSING));
    }

    private Long countMyCompletedOrders(Long userId) {
        return this.count(new LambdaQueryWrapper<WorkOrder>()
            .eq(WorkOrder::getCreatorId, userId)
            .eq(WorkOrder::getStatus, Constants.WorkOrderStatus.FINISHED));
    }

    private Double calculateAvgHandleHours() {
        List<WorkOrder> finished = this.list(new LambdaQueryWrapper<WorkOrder>()
            .eq(WorkOrder::getStatus, Constants.WorkOrderStatus.FINISHED)
            .isNotNull(WorkOrder::getStartTime)
            .isNotNull(WorkOrder::getFinishTime));
        
        if (finished.isEmpty()) return 0.0;
        
        double totalHours = finished.stream()
            .mapToDouble(o -> ChronoUnit.HOURS.between(o.getStartTime(), o.getFinishTime()))
            .average()
            .orElse(0.0);
        
        return Math.round(totalHours * 10.0) / 10.0;
    }

    private List<DashboardVO.WorkOrderSimpleVO> getPendingOrdersList(int limit) {
        List<WorkOrder> orders = this.list(new LambdaQueryWrapper<WorkOrder>()
            .in(WorkOrder::getStatus, Constants.WorkOrderStatus.PENDING, Constants.WorkOrderStatus.PROCESSING)
            .orderByDesc(WorkOrder::getPriority)
            .orderByDesc(WorkOrder::getCreateTime)
            .last("LIMIT " + limit));
        return convertToSimpleVOList(orders);
    }

    private List<DashboardVO.WorkOrderSimpleVO> getHandlerPendingOrdersList(Long handlerId, int limit) {
        List<WorkOrder> orders = this.list(new LambdaQueryWrapper<WorkOrder>()
            .eq(WorkOrder::getCurrentHandlerId, handlerId)
            .in(WorkOrder::getStatus, Constants.WorkOrderStatus.PENDING, Constants.WorkOrderStatus.PROCESSING)
            .orderByDesc(WorkOrder::getPriority)
            .orderByDesc(WorkOrder::getCreateTime)
            .last("LIMIT " + limit));
        return convertToSimpleVOList(orders);
    }

    private List<DashboardVO.WorkOrderSimpleVO> getMyRecentOrdersList(Long userId, int limit) {
        List<WorkOrder> orders = this.list(new LambdaQueryWrapper<WorkOrder>()
            .eq(WorkOrder::getCreatorId, userId)
            .orderByDesc(WorkOrder::getCreateTime)
            .last("LIMIT " + limit));
        return convertToSimpleVOList(orders);
    }

    private List<DashboardVO.WorkOrderSimpleVO> convertToSimpleVOList(List<WorkOrder> orders) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return orders.stream().map(order -> {
            DashboardVO.WorkOrderSimpleVO vo = new DashboardVO.WorkOrderSimpleVO();
            vo.setId(order.getId());
            vo.setOrderNo(order.getOrderNo());
            vo.setTitle(order.getTitle());
            vo.setStatus(order.getStatus());
            vo.setPriority(order.getPriority());
            vo.setCreateTime(order.getCreateTime() != null ? order.getCreateTime().format(formatter) : null);
            vo.setCreatorId(order.getCreatorId());
            
            FormType formType = formTypeMapper.selectById(order.getFormTypeId());
            if (formType != null) {
                vo.setFormTypeName(formType.getName());
            }
            
            return vo;
        }).collect(Collectors.toList());
    }

    private List<DashboardVO.AnnouncementSimpleVO> getRecentAnnouncements(int limit) {
        List<Announcement> announcements = announcementService.listPublished(null, limit);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        return announcements.stream().map(announcement -> {
            DashboardVO.AnnouncementSimpleVO vo = new DashboardVO.AnnouncementSimpleVO();
            vo.setId(announcement.getId());
            vo.setTitle(announcement.getTitle());
            vo.setPublishTime(announcement.getPublishTime() != null ? announcement.getPublishTime().format(formatter) : null);
            return vo;
        }).collect(Collectors.toList());
    }
}
