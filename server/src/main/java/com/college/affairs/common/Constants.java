package com.college.affairs.common;

/**
 * 通用常量
 */
public class Constants {

    /**
     * JWT Token相关
     */
    public static class JWT {
        public static final String TOKEN_PREFIX = "Bearer ";
        public static final String TOKEN_HEADER = "Authorization";
        public static final String TOKEN_CLAIM_KEY = "userId";
    }

    /**
     * Redis缓存Key前缀
     */
    public static class CacheKey {
        public static final String PREFIX = "affairs:";
        public static final String USER_INFO = PREFIX + "user:info:";
        public static final String USER_PERMISSIONS = PREFIX + "user:permissions:";
        public static final String TOKEN = PREFIX + "token:";
        public static final String CAPTCHA = PREFIX + "captcha:";
        public static final String DEPT_TREE = PREFIX + "dept:tree:";
        public static final String FORM_TYPE_LIST = PREFIX + "form:type:list:";
        public static final String WORK_ORDER_NO = PREFIX + "work_order:no:";
    }

    /**
     * 工单状态
     */
    public static class WorkOrderStatus {
        public static final Integer PENDING = 1;      // 待受理
        public static final Integer PROCESSING = 2;  // 处理中
        public static final Integer PENDING_CONFIRM = 3; // 待确认
        public static final Integer FINISHED = 4;     // 已完成
        public static final Integer CANCELLED = 5;    // 已取消
    }

    /**
     * 处理动作
     */
    public static class HandleAction {
        public static final String CREATE = "create";      // 创建
        public static final String ACCEPT = "accept";       // 受理
        public static final String REJECT = "reject";        // 拒绝
        public static final String PROCESS = "process";     // 处理
        public static final String COMPLETE = "complete";   // 完成
        public static final String CANCEL = "cancel";       // 取消
        public static final String TRANSFER = "transfer";   // 转交
    }

    /**
     * 角色编码
     */
    public static class RoleCode {
        public static final String SUPER_ADMIN = "SUPER_ADMIN";
        public static final String ADMIN_STAFF = "ADMIN_STAFF";
        public static final String IT_STAFF = "IT_STAFF";
        public static final String LOGISTICS_STAFF = "LOGISTICS_STAFF";
        public static final String TEACHER = "TEACHER";
        public static final String STUDENT = "STUDENT";
    }

    /**
     * 用户状态
     */
    public static class UserStatus {
        public static final Integer NORMAL = 1;    // 正常
        public static final Integer DISABLED = 0;   // 停用
    }

    /**
     * 消息类型
     */
    public static class MessageType {
        public static final String SYSTEM = "system";
        public static final String WORK_ORDER = "work_order";
        public static final String ANNOUNCEMENT = "announcement";
    }

    /**
     * 公告类型
     */
    public static class AnnouncementType {
        public static final Integer NOTICE = 1;    // 通知
        public static final Integer ANNOUNCEMENT = 2; // 公告
        public static final Integer NEWS = 3;      // 动态
    }
}
