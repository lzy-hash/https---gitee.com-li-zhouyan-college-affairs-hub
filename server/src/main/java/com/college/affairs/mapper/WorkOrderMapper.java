package com.college.affairs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.college.affairs.entity.WorkOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工单Mapper
 */
@Mapper
public interface WorkOrderMapper extends BaseMapper<WorkOrder> {
}
