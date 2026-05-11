import request from '@/utils/request'

// ============ 用户管理 ============
export function getUsers(params) {
  return request({
    url: '/admin/user/list',
    method: 'get',
    params
  })
}

export function createUser(data) {
  return request({
    url: '/admin/user/create',
    method: 'post',
    data
  })
}

export function updateUser(data) {
  return request({
    url: '/admin/user/update',
    method: 'put',
    data
  })
}

export function deleteUser(id) {
  return request({
    url: `/admin/user/${id}`,
    method: 'delete'
  })
}

export function resetPassword(id) {
  return request({
    url: `/admin/user/reset-password/${id}`,
    method: 'put'
  })
}

// ============ 部门管理 ============
export function getDepartments() {
  return request({
    url: '/admin/department/tree',
    method: 'get'
  })
}

export function createDepartment(data) {
  return request({
    url: '/admin/department/create',
    method: 'post',
    data
  })
}

export function updateDepartment(data) {
  return request({
    url: '/admin/department/update',
    method: 'put',
    data
  })
}

export function deleteDepartment(id) {
  return request({
    url: `/admin/department/${id}`,
    method: 'delete'
  })
}

// ============ 角色管理 ============
export function getRoles() {
  return request({
    url: '/admin/role/list',
    method: 'get'
  })
}

export function getRoleDetail(id) {
  return request({
    url: `/admin/role/${id}`,
    method: 'get'
  })
}

export function updateRolePermissions(id, data) {
  return request({
    url: `/admin/role/permissions/${id}`,
    method: 'put',
    data
  })
}

// ============ 表单类型管理 ============
export function getAdminFormTypes() {
  return request({
    url: '/admin/form-type/list',
    method: 'get'
  })
}

export function createFormType(data) {
  return request({
    url: '/admin/form-type/create',
    method: 'post',
    data
  })
}

export function updateFormType(data) {
  return request({
    url: '/admin/form-type/update',
    method: 'put',
    data
  })
}

export function deleteFormType(id) {
  return request({
    url: `/admin/form-type/${id}`,
    method: 'delete'
  })
}

// ============ 工单管理 ============
export function getAdminOrders(params) {
  return request({
    url: '/admin/work-order/list',
    method: 'get',
    params
  })
}

export function getStatistics(params) {
  return request({
    url: '/admin/work-order/statistics',
    method: 'get',
    params
  })
}

export function exportOrders(params) {
  return request({
    url: '/admin/work-order/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// ============ 公告管理 ============
export function getAdminAnnouncements(params) {
  return request({
    url: '/admin/announcement/list',
    method: 'get',
    params
  })
}

export function createAnnouncement(data) {
  return request({
    url: '/admin/announcement/create',
    method: 'post',
    data
  })
}

export function updateAnnouncement(data) {
  return request({
    url: '/admin/announcement/update',
    method: 'put',
    data
  })
}

export function deleteAnnouncement(id) {
  return request({
    url: `/admin/announcement/${id}`,
    method: 'delete'
  })
}

// ============ 评价管理 ============
export function getReviews(params) {
  return request({
    url: '/admin/work-order/reviews',
    method: 'get',
    params
  })
}

// ============ 首页数据 ============
export function getHomeData() {
  return request({
    url: '/dashboard/data',
    method: 'get'
  })
}
