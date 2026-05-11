// 工单状态
export const WORK_ORDER_STATUS = {
  1: { name: '待受理', color: '#E6A23C' },
  2: { name: '处理中', color: '#409EFF' },
  3: { name: '已完成', color: '#67C23A' },
  4: { name: '已评价', color: '#909399' },
  5: { name: '已关闭', color: '#909399' },
  6: { name: '已拒绝', color: '#F56C6C' }
}

// 紧急程度
export const URGENCY_LEVEL = {
  1: { name: '一般', color: '#909399' },
  2: { name: '紧急', color: '#E6A23C' },
  3: { name: '非常紧急', color: '#F56C6C' }
}

// 消息类型
export const MESSAGE_TYPE = {
  1: { name: '工单提醒', icon: 'Bell' },
  2: { name: '状态变更', icon: 'Refresh' },
  3: { name: '系统通知', icon: 'InfoFilled' }
}

// 处理动作
export const HANDLE_ACTION = {
  create: { name: '提交', color: '#409EFF' },
  accept: { name: '受理', color: '#409EFF' },
  reject: { name: '拒绝', color: '#F56C6C' },
  process: { name: '处理中', color: '#E6A23C' },
  complete: { name: '完成', color: '#67C23A' },
  cancel: { name: '取消', color: '#909399' },
  transfer: { name: '转交', color: '#909399' },
  review: { name: '评价', color: '#67C23A' }
}

// 角色编码
export const ROLE_CODE = {
  student: { name: '学生', category: 'user' },
  teacher: { name: '教师', category: 'user' },
  admin_staff: { name: '行政人员', category: 'handler' },
  handler_it: { name: 'IT运维', category: 'handler' },
  handler_logistics: { name: '后勤', category: 'handler' },
  admin_super: { name: '超级管理员', category: 'admin' }
}

// 用户状态
export const USER_STATUS = {
  0: { name: '禁用', color: '#F56C6C' },
  1: { name: '启用', color: '#67C23A' }
}
