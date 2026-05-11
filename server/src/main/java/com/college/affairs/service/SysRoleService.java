package com.college.affairs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.college.affairs.entity.SysRole;
import java.util.List;

/**
 * 角色服务接口
 */
public interface SysRoleService extends IService<SysRole> {

    /**
     * 获取所有启用的角色
     */
    List<SysRole> listEnabled();

    /**
     * 创建角色
     */
    void createRole(SysRole role);

    /**
     * 更新角色
     */
    void updateRole(SysRole role);

    /**
     * 删除角色
     */
    void deleteRole(Long id);

    /**
     * 更新角色权限
     */
    void updatePermissions(Long id, List<String> permissions);
}
