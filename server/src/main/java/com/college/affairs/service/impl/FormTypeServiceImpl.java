package com.college.affairs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.college.affairs.entity.FormType;
import com.college.affairs.mapper.FormTypeMapper;
import com.college.affairs.service.FormTypeService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 表单类型服务实现
 */
@Service
public class FormTypeServiceImpl extends ServiceImpl<FormTypeMapper, FormType> implements FormTypeService {

    @Override
    public List<FormType> listEnabled() {
        LambdaQueryWrapper<FormType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FormType::getStatus, 1)
               .orderByAsc(FormType::getSort);
        return this.list(wrapper);
    }

    @Override
    public void createFormType(FormType formType) {
        this.save(formType);
    }

    @Override
    public void updateFormType(FormType formType) {
        this.updateById(formType);
    }

    @Override
    public void deleteFormType(Long id) {
        this.removeById(id);
    }
}
