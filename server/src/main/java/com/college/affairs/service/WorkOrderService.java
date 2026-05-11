package com.college.affairs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.college.affairs.common.PageResult;
import com.college.affairs.entity.WorkOrder;
import com.college.affairs.dto.WorkOrderCreateDTO;
import com.college.affairs.dto.WorkOrderHandleDTO;
import com.college.affairs.vo.DashboardVO;

import java.util.List;
import java.util.Map;

/**
 * 工单服务接口
 */
public interface WorkOrderService extends IService<WorkOrder> {

    /**
     * 创建工单
     */
    WorkOrder createOrder(WorkOrderCreateDTO dto, Long creatorId);

    /**
     * 获取我的工单列表
     */
    PageResult<WorkOrder> listMyOrders(Long userId, String keyword, Long formTypeId, Integer status, 
                                       Integer priority, Integer pageNum, Integer pageSize);

    /**
     * 获取所有工单列表（管理员）
     */
    PageResult<WorkOrder> listAllOrders(String keyword, Long formTypeId, Integer status, 
                                       Integer priority, Long departmentId, Integer pageNum, Integer pageSize);

    /**
     * 获取工单详情
     */
    WorkOrder getOrderDetail(Long id);

    /**
     * 受理工单
     */
    void acceptOrder(Long orderId, Long handlerId);

    /**
     * 拒绝工单
     */
    void rejectOrder(Long orderId, String reason, Long handlerId);

    /**
     * 处理工单
     */
    void processOrder(Long orderId, String content, Long handlerId);

    /**
     * 完成工单
     */
    void completeOrder(Long orderId, Long handlerId);

    /**
     * 取消工单
     */
    void cancelOrder(Long orderId, String reason, Long creatorId);

    /**
     * 转交工单
     */
    void transferOrder(Long orderId, Long toHandlerId, String reason, Long fromHandlerId);

    /**
     * 评价工单
     */
    void reviewOrder(Long orderId, Integer score, String content, Long reviewerId);

    /**
     * 获取评价列表（管理员）
     */
    PageResult<WorkOrder> listReviews(Integer rating, Integer pageNum, Integer pageSize);

    /**
     * 获取待办工单
     */
    PageResult<WorkOrder> listPendingOrders(Long handlerId, Integer pageNum, Integer pageSize);

    /**
     * 获取已办工单
     */
    PageResult<WorkOrder> listHandledOrders(Long handlerId, Integer pageNum, Integer pageSize);

    /**
     * 获取仪表盘数据
     */
    DashboardVO getDashboardData(Long userId, String roleCode);

    /**
     * 工单统计
     */
    Map<String, Object> getStatistics(Long departmentId, String startDate, String endDate);

    /**
     * 导出工单
     */
    List<WorkOrder> exportOrders(Long departmentId, String startDate, String endDate);
}
