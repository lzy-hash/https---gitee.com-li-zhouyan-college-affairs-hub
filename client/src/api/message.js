import request from '@/utils/request'

// 获取消息列表
export function getMessages(params) {
  return request({
    url: '/message/list',
    method: 'get',
    params
  })
}

// 标记消息已读
export function markRead(id) {
  return request({
    url: `/message/read/${id}`,
    method: 'put'
  })
}

// 全部标记已读
export function markAllRead() {
  return request({
    url: '/message/read-all',
    method: 'put'
  })
}

// 获取未读消息数量
export function getUnreadCount() {
  return request({
    url: '/message/unread-count',
    method: 'get'
  })
}
