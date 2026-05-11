package com.college.affairs.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.college.affairs.entity.SysDepartment;
import com.college.affairs.mapper.SysDepartmentMapper;
import com.college.affairs.service.SysDepartmentService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 部门服务实现
 */
@Service
public class SysDepartmentServiceImpl extends ServiceImpl<SysDepartmentMapper, SysDepartment> implements SysDepartmentService {

    @Override
    public List<SysDepartment> getDepartmentTree() {
        List<SysDepartment> allDepts = this.lambdaQuery()
                .orderByAsc(SysDepartment::getSort)
                .list();
        return buildTree(allDepts);
    }

    @Override
    public List<SysDepartment> listByParentId(Long parentId) {
        return this.lambdaQuery()
                .eq(parentId != null, SysDepartment::getParentId, parentId)
                .eq(SysDepartment::getStatus, 1)
                .orderByAsc(SysDepartment::getSort)
                .list();
    }

    @Override
    public void createDepartment(SysDepartment department) {
        this.save(department);
    }

    @Override
    public void updateDepartment(SysDepartment department) {
        this.updateById(department);
    }

    @Override
    public void deleteDepartment(Long id) {
        // 检查是否有子部门
        long childCount = this.lambdaQuery()
                .eq(SysDepartment::getParentId, id)
                .count();
        if (childCount > 0) {
            throw new RuntimeException("请先删除子部门");
        }
        this.removeById(id);
    }

    /**
     * 构建树形结构
     */
    private List<SysDepartment> buildTree(List<SysDepartment> all) {
        if (CollectionUtils.isEmpty(all)) {
            return new ArrayList<>();
        }

        // 按parentId分组
        List<SysDepartment> roots = all.stream()
                .filter(d -> d.getParentId() == null || d.getParentId() == 0)
                .collect(Collectors.toList());

        for (SysDepartment root : roots) {
            buildChildren(root, all);
        }

        return roots;
    }

    private void buildChildren(SysDepartment parent, List<SysDepartment> all) {
        List<SysDepartment> children = all.stream()
                .filter(d -> parent.getId().equals(d.getParentId()))
                .collect(Collectors.toList());

        for (SysDepartment child : children) {
            buildChildren(child, all);
        }

        parent.setChildren(children);
    }
}
