import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/home/index.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'apply',
        name: 'Apply',
        component: () => import('@/views/apply/index.vue'),
        meta: { title: '选择申请类型' }
      },
      {
        path: 'apply/:typeId',
        name: 'ApplyForm',
        component: () => import('@/views/apply/form.vue'),
        meta: { title: '填写申请表单' }
      },
      {
        path: 'my-applications',
        name: 'MyApplications',
        component: () => import('@/views/workorder/my-list.vue'),
        meta: { title: '我的申请' }
      },
      {
        path: 'application/:id',
        name: 'ApplicationDetail',
        component: () => import('@/views/workorder/detail.vue'),
        meta: { title: '申请详情' }
      },
      {
        path: 'workorders',
        name: 'WorkOrders',
        component: () => import('@/views/workorder/handler-list.vue'),
        meta: { title: '工单列表', requiresHandler: true }
      },
      {
        path: 'workorder/:id/handle',
        name: 'WorkOrderHandle',
        component: () => import('@/views/workorder/handle.vue'),
        meta: { title: '工单处理', requiresHandler: true }
      },
      {
        path: 'messages',
        name: 'Messages',
        component: () => import('@/views/message/index.vue'),
        meta: { title: '站内消息' }
      }
    ]
  },
  // 管理端路由
  {
    path: '/admin',
    component: () => import('@/views/layout/index.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/admin/dashboard.vue'),
        meta: { title: '数据看板', requiresAdmin: true }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/users.vue'),
        meta: { title: '用户管理', requiresAdmin: true }
      },
      {
        path: 'departments',
        name: 'AdminDepartments',
        component: () => import('@/views/admin/departments.vue'),
        meta: { title: '部门管理', requiresAdmin: true }
      },
      {
        path: 'roles',
        name: 'AdminRoles',
        component: () => import('@/views/admin/roles.vue'),
        meta: { title: '角色管理', requiresAdmin: true }
      },
      {
        path: 'form-types',
        name: 'AdminFormTypes',
        component: () => import('@/views/admin/form-types.vue'),
        meta: { title: '表单类型管理', requiresAdmin: true }
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('@/views/admin/orders.vue'),
        meta: { title: '工单管理', requiresAdmin: true }
      },
      {
        path: 'announcements',
        name: 'AdminAnnouncements',
        component: () => import('@/views/admin/announcements.vue'),
        meta: { title: '公告管理', requiresAdmin: true }
      },
      {
        path: 'reviews',
        name: 'AdminReviews',
        component: () => import('@/views/admin/reviews.vue'),
        meta: { title: '评价管理', requiresAdmin: true }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 学院事务平台` : '学院事务平台'
  
  const userStore = useUserStore()
  const requiresAuth = to.meta.requiresAuth !== false
  const requiresAdmin = to.meta.requiresAdmin
  const requiresHandler = to.meta.requiresHandler
  
  // 已登录访问登录页，直接跳转首页
  if (to.path === '/login') {
    if (userStore.isLoggedIn) {
      next('/home')
    } else {
      next()
    }
    return
  }
  
  // 需要登录但未登录
  if (requiresAuth && !userStore.isLoggedIn) {
    const token = localStorage.getItem('token')
    if (!token) {
      next('/login')
      return
    }
    // 有 token 但用户信息过期，尝试刷新
    try {
      await userStore.fetchUserInfo()
    } catch (e) {
      next('/login')
      return
    }
  }
  
  // 管理员权限检查
  if (requiresAdmin && !userStore.isAdmin) {
    ElMessage.error('没有权限访问该页面')
    next('/home')
    return
  }
  
  // 处理人员权限检查
  if (requiresHandler && !userStore.isHandler) {
    ElMessage.error('没有权限访问该页面')
    next('/home')
    return
  }
  
  next()
})

export default router
