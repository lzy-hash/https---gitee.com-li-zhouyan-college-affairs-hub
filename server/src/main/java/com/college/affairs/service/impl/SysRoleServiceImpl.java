package com.college.affairs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.college.affairs.entity.SysRole;
import com.college.affairs.mapper.SysRoleMapper;
import com.college.affairs.service.SysRoleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 角色服务实现
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public List<SysRole> listEnabled() {
        return this.lambdaQuery()
                .eq(SysRole::getStatus, 1)
                .orderByAsc(SysRole::getSort)
                .list();
    }

    @Override
    public void createRole(SysRole role) {
        this.save(role);
    }

    @Override
    public void updateRole(SysRole role) {
        this.updateById(role);
    }

    @Override
    public void deleteRole(Long id) {
        this.removeById(id);
    }

    @Override
    public void updatePermissions(Long id, List<String> permissions) {
        SysRole role = this.getById(id);
        if (role != null) {
            try {
                role.setPermissions(objectMapper.writeValueAsString(permissions));
                this.updateById(role);
            } catch (Exception e) {
                throw new RuntimeException("权限配置失败");
            }
        }
    }
}
