package com.college.affairs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.college.affairs.entity.DispatchRule;
import java.util.List;

/**
 * 分发规则服务接口
 */
public interface DispatchRuleService extends IService<DispatchRule> {

    /**
     * 根据表单类型获取规则
     */
    List<DispatchRule> listByFormType(Long formTypeId);

    /**
     * 创建规则
     */
    void createRule(DispatchRule rule);

    /**
     * 更新规则
     */
    void updateRule(DispatchRule rule);

    /**
     * 删除规则
     */
    void deleteRule(Long id);
}
