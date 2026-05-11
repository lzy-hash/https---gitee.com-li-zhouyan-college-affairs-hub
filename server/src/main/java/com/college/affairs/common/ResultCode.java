package com.college.affairs.common;

/**
 * 响应码枚举
 */
public enum ResultCode {

    /* 成功 */
    SUCCESS(200, "操作成功"),
    
    /* 参数错误 */
    PARAM_ERROR(400, "参数错误"),
    PARAM_MISSING(400, "缺少必要参数"),
    
    /* 认证错误 */
    UNAUTHORIZED(401, "未登录或登录已过期"),
    TOKEN_INVALID(401, "Token无效"),
    TOKEN_EXPIRED(401, "Token已过期"),
    PASSWORD_ERROR(401, "密码错误"),
    
    /* 权限错误 */
    FORBIDDEN(403, "没有权限访问该资源"),
    ROLE_NO_PERMISSION(403, "没有该操作权限"),
    
    /* 资源错误 */
    NOT_FOUND(404, "资源不存在"),
    USER_NOT_FOUND(404, "用户不存在"),
    DEPT_NOT_FOUND(404, "部门不存在"),
    ROLE_NOT_FOUND(404, "角色不存在"),
    WORK_ORDER_NOT_FOUND(404, "工单不存在"),
    FORM_TYPE_NOT_FOUND(404, "表单类型不存在"),
    
    /* 业务错误 */
    USERNAME_EXISTS(409, "用户名已存在"),
    PHONE_EXISTS(409, "手机号已存在"),
    EMAIL_EXISTS(409, "邮箱已存在"),
    WORK_ORDER_CANNOT_CANCEL(400, "工单当前状态不允许取消"),
    WORK_ORDER_CANNOT_HANDLE(400, "工单当前状态不允许处理"),
    WORK_ORDER_ALREADY_FINISHED(400, "工单已完成，不能重复操作"),
    ALREADY_REVIEWED(400, "该工单已评价"),
    
    /* 服务端错误 */
    INTERNAL_ERROR(500, "服务器内部错误"),
    DB_ERROR(500, "数据库操作失败"),
    UPLOAD_ERROR(500, "文件上传失败"),
    
    /* 系统错误 */
    SYSTEM_BUSY(503, "系统繁忙，请稍后重试"),
    SYSTEM_ERROR(500, "系统错误");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
