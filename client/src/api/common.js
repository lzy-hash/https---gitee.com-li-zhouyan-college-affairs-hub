import request from '@/utils/request'

export function getFormTypes() {
  return request({
    url: '/common/form-types',
    method: 'get'
  })
}

export function getFormTypeConfig(id) {
  return request({
    url: `/common/form-types/${id}/config`,
    method: 'get'
  })
}

export function getAnnouncements(params) {
  return request({
    url: '/common/announcements',
    method: 'get',
    params
  })
}

export function getAnnouncementDetail(id) {
  return request({
    url: `/common/announcements/${id}`,
    method: 'get'
  })
}

export function uploadFile(formData) {
  return request({
    url: '/common/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
