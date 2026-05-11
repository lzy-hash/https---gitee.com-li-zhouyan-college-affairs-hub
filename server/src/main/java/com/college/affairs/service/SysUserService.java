package com.college.affairs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.college.affairs.common.PageResult;
import com.college.affairs.entity.SysUser;
import com.college.affairs.dto.LoginDTO;
import com.college.affairs.vo.LoginVO;
import com.college.affairs.vo.UserInfoVO;

/**
 * 用户服务接口
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 用户登录
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 获取当前用户信息
     */
    UserInfoVO getCurrentUserInfo();

    /**
     * 修改密码
     */
    void changePassword(String oldPassword, String newPassword);

    /**
     * 更新个人信息
     */
    void updateProfile(String realName, String phone, String email);

    /**
     * 分页查询用户
     */
    PageResult<SysUser> pageUser(String keyword, Long roleId, Long departmentId, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 创建用户
     */
    void createUser(SysUser user);

    /**
     * 更新用户
     */
    void updateUser(SysUser user);

    /**
     * 重置密码
     */
    void resetPassword(Long userId);

    /**
     * 删除用户
     */
    void deleteUser(Long userId);

    /**
     * 启用/禁用用户
     */
    void toggleStatus(Long userId, Integer status);
}
