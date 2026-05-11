package com.college.affairs.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.college.affairs.entity.DispatchRule;
import com.college.affairs.mapper.DispatchRuleMapper;
import com.college.affairs.service.DispatchRuleService;
import org.springframework.stereotype.Service;

/**
 * 分发规则服务实现
 */
@Service
public class DispatchRuleServiceImpl extends ServiceImpl<DispatchRuleMapper, DispatchRule> implements DispatchRuleService {

    @Override
    public java.util.List<DispatchRule> listByFormType(Long formTypeId) {
        return this.lambdaQuery()
                .eq(DispatchRule::getFormTypeId, formTypeId)
                .eq(DispatchRule::getStatus, 1)
                .orderByAsc(DispatchRule::getPriority)
                .list();
    }

    @Override
    public void createRule(DispatchRule rule) {
        this.save(rule);
    }

    @Override
    public void updateRule(DispatchRule rule) {
        this.updateById(rule);
    }

    @Override
    public void deleteRule(Long id) {
        this.removeById(id);
    }
}
