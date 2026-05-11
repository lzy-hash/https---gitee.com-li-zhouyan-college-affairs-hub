package com.college.affairs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.college.affairs.entity.FormType;
import java.util.List;

/**
 * 表单类型服务接口
 */
public interface FormTypeService extends IService<FormType> {

    /**
     * 获取所有启用的表单类型
     */
    List<FormType> listEnabled();

    /**
     * 创建表单类型
     */
    void createFormType(FormType formType);

    /**
     * 更新表单类型
     */
    void updateFormType(FormType formType);

    /**
     * 删除表单类型
     */
    void deleteFormType(Long id);
}
