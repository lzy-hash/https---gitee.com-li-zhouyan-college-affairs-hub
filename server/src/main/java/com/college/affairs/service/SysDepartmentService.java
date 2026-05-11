package com.college.affairs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.college.affairs.entity.SysDepartment;
import java.util.List;

/**
 * 部门服务接口
 */
public interface SysDepartmentService extends IService<SysDepartment> {

    /**
     * 获取部门树形结构
     */
    List<SysDepartment> getDepartmentTree();

    /**
     * 根据父ID获取子部门
     */
    List<SysDepartment> listByParentId(Long parentId);

    /**
     * 创建部门
     */
    void createDepartment(SysDepartment department);

    /**
     * 更新部门
     */
    void updateDepartment(SysDepartment department);

    /**
     * 删除部门
     */
    void deleteDepartment(Long id);
}
