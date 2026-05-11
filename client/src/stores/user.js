import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, logout, getCurrentUser } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  
  const isLoggedIn = computed(() => !!token.value)
  
  // 角色判断 - 与数据库中的 role_code 匹配
  const isAdmin = computed(() => {
    return userInfo.value.role === 'SUPER_ADMIN' || userInfo.value.role === 'ADMIN_STAFF'
  })
  
  const isHandler = computed(() => {
    const handlerRoles = ['IT_STAFF', 'LOGISTICS_STAFF', 'ADMIN_STAFF', 'SUPER_ADMIN']
    return handlerRoles.includes(userInfo.value.role)
  })
  
  const isStudent = computed(() => userInfo.value.role === 'STUDENT')
  const isTeacher = computed(() => userInfo.value.role === 'TEACHER')
  
  // 登录
  async function loginAction(loginData) {
    const res = await login(loginData)
    const data = res.data
    
    token.value = data.token
    userInfo.value = {
      id: data.userId,
      username: data.username,
      realName: data.realName,
      avatar: data.avatar,
      role: data.role || data.roleCode,
      roleName: data.roleName
    }
    
    localStorage.setItem('token', data.token)
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    
    return res
  }
  
  // 获取用户信息
  async function fetchUserInfo() {
    if (!token.value) return null
    try {
      const res = await getCurrentUser()
      userInfo.value = res.data
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      return res.data
    } catch (error) {
      logoutAction()
      return null
    }
  }
  
  // 登出
  async function logoutAction() {
    try {
      await logout()
    } catch (e) {
      // 忽略错误
    } finally {
      token.value = ''
      userInfo.value = {}
      localStorage.removeItem('token')
      localStorage.removeItem('refreshToken')
      localStorage.removeItem('userInfo')
    }
  }
  
  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    isHandler,
    isStudent,
    isTeacher,
    loginAction,
    fetchUserInfo,
    logoutAction
  }
})
