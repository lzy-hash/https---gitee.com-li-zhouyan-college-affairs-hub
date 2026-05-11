package com.college.affairs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.college.affairs.common.*;
import com.college.affairs.entity.SysDepartment;
import com.college.affairs.entity.SysRole;
import com.college.affairs.entity.SysUser;
import com.college.affairs.mapper.SysDepartmentMapper;
import com.college.affairs.mapper.SysRoleMapper;
import com.college.affairs.mapper.SysUserMapper;
import com.college.affairs.security.JwtTokenProvider;
import com.college.affairs.security.LoginUser;
import com.college.affairs.service.SysUserService;
import com.college.affairs.vo.LoginVO;
import com.college.affairs.vo.UserInfoVO;
import com.college.affairs.dto.LoginDTO;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 用户服务实现
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final JwtTokenProvider jwtTokenProvider;
    private final SysRoleMapper roleMapper;
    private final SysDepartmentMapper departmentMapper;
    private final PasswordEncoder passwordEncoder;

    public SysUserServiceImpl(JwtTokenProvider jwtTokenProvider,
                              SysRoleMapper roleMapper,
                              SysDepartmentMapper departmentMapper,
                              PasswordEncoder passwordEncoder) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.roleMapper = roleMapper;
        this.departmentMapper = departmentMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        // 查询用户
        SysUser user = this.lambdaQuery()
                .eq(SysUser::getUsername, loginDTO.getUsername())
                .one();

        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }

        // 检查用户状态
        if (user.getStatus() != 1) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 生成Token
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());

        // 更新登录时间
        user.setLastLoginTime(LocalDateTime.now());
        this.updateById(user);

        // 获取角色信息
        SysRole role = roleMapper.selectById(user.getRoleId());

        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setTokenType("Bearer");
        loginVO.setExpiresIn(jwtTokenProvider.getExpiration() / 1000);
        loginVO.setUserId(user.getId());
        loginVO.setUsername(user.getUsername());
        loginVO.setRealName(user.getRealName());
        loginVO.setAvatar(user.getAvatar());
        loginVO.setRoleName(role != null ? role.getName() : "");
        loginVO.setRoleCode(role != null ? role.getCode() : "");
        loginVO.setRole(role != null ? role.getCode() : "");

        return loginVO;
    }

    @Override
    public UserInfoVO getCurrentUserInfo() {
        LoginUser loginUser = getLoginUser();
        SysUser user = this.getById(loginUser.getId());
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        SysRole role = roleMapper.selectById(user.getRoleId());
        SysDepartment dept = departmentMapper.selectById(user.getDepartmentId());

        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setAvatar(user.getAvatar());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setGender(user.getGender());
        vo.setStudentNo(user.getStudentNo());
        vo.setRoleName(role != null ? role.getName() : "");
        vo.setRoleCode(role != null ? role.getCode() : "");
        vo.setRole(role != null ? role.getCode() : "");
        vo.setDepartmentName(dept != null ? dept.getName() : "");

        return vo;
    }

    @Override
    public void changePassword(String oldPassword, String newPassword) {
        LoginUser loginUser = getLoginUser();
        SysUser user = this.getById(loginUser.getId());

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "原密码错误");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        this.updateById(user);
    }

    @Override
    public void updateProfile(String realName, String phone, String email) {
        LoginUser loginUser = getLoginUser();
        SysUser user = this.getById(loginUser.getId());

        if (StringUtils.hasText(realName)) user.setRealName(realName);
        if (StringUtils.hasText(phone)) user.setPhone(phone);
        if (StringUtils.hasText(email)) user.setEmail(email);

        this.updateById(user);
    }

    @Override
    public PageResult<SysUser> pageUser(String keyword, Long roleId, Long departmentId, 
                                        Integer status, Integer pageNum, Integer pageSize) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(keyword), SysUser::getUsername, keyword)
               .or(StringUtils.hasText(keyword))
               .like(StringUtils.hasText(keyword), SysUser::getRealName, keyword)
               .eq(roleId != null, SysUser::getRoleId, roleId)
               .eq(departmentId != null, SysUser::getDepartmentId, departmentId)
               .eq(status != null, SysUser::getStatus, status)
               .orderByDesc(SysUser::getCreateTime);

        Page<SysUser> result = this.page(page, wrapper);
        return PageResult.of(result);
    }

    @Override
    public void createUser(SysUser user) {
        // 检查用户名唯一性
        if (this.lambdaQuery().eq(SysUser::getUsername, user.getUsername()).count() > 0) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }

        user.setPassword(passwordEncoder.encode("123456")); // 默认密码
        this.save(user);
    }

    @Override
    public void updateUser(SysUser user) {
        if (user.getId() == null) {
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        this.updateById(user);
    }

    @Override
    public void resetPassword(Long userId) {
        SysUser user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        user.setPassword(passwordEncoder.encode("123456"));
        this.updateById(user);
    }

    @Override
    public void deleteUser(Long userId) {
        if (userId.equals(1L)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "不能删除超级管理员");
        }
        this.removeById(userId);
    }

    @Override
    public void toggleStatus(Long userId, Integer status) {
        if (userId.equals(1L)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "不能禁用超级管理员");
        }
        SysUser user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        user.setStatus(status);
        this.updateById(user);
    }

    /**
     * 获取当前登录用户
     */
    public LoginUser getLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
            return (LoginUser) authentication.getPrincipal();
        }
        throw new BusinessException(ResultCode.UNAUTHORIZED);
    }
}
