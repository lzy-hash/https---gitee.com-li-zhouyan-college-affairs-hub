import request from '@/utils/request'

// 创建工单
export function createOrder(data) {
  return request({
    url: '/work-order/create',
    method: 'post',
    data
  })
}

// 我的申请列表
export function getMyOrders(params) {
  return request({
    url: '/work-order/my-list',
    method: 'get',
    params
  })
}

// 工单详情
export function getOrderDetail(id) {
  return request({
    url: `/work-order/${id}`,
    method: 'get'
  })
}

// 取消工单
export function cancelOrder(data) {
  return request({
    url: '/work-order/cancel',
    method: 'put',
    data
  })
}

// 评价工单
export function reviewOrder(data) {
  return request({
    url: '/work-order/review',
    method: 'put',
    data
  })
}

// 处理端 - 待处理工单列表
export function getHandlerOrders(params) {
  return request({
    url: '/handle/pending',
    method: 'get',
    params
  })
}

// 处理端 - 已完成工单列表
export function getCompletedOrders(params) {
  return request({
    url: '/handle/handled',
    method: 'get',
    params
  })
}

// 处理端 - 受理工单
export function acceptOrder(data) {
  return request({
    url: '/handle/accept',
    method: 'put',
    data
  })
}

// 处理端 - 拒绝工单
export function rejectOrder(data) {
  return request({
    url: '/handle/reject',
    method: 'put',
    data
  })
}

// 处理端 - 更新处理进度
export function processOrder(data) {
  return request({
    url: '/handle/process',
    method: 'put',
    data
  })
}

// 处理端 - 完成工单
export function completeOrder(data) {
  return request({
    url: '/handle/complete',
    method: 'put',
    data
  })
}

// 处理端 - 转交工单
export function transferOrder(data) {
  return request({
    url: '/handle/transfer',
    method: 'put',
    data
  })
}
