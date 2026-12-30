import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '首页概览' } },
      { path: 'reserve', name: 'Reserve', component: () => import('../views/Reserve.vue'), meta: { title: '自习室预约' } },
      { path: 'my-reservation', name: 'MyReservation', component: () => import('../views/MyReservation.vue'), meta: { title: '我的预约' } },
      { path: 'profile', name: 'Profile', component: () => import('../views/Profile.vue'), meta: { title: '个人信息' } },
      { path: 'audit', name: 'Audit', component: () => import('../views/Audit.vue'), meta: { title: '操作审计日志', admin: true } },
      { path: 'security', name: 'Security', component: () => import('../views/Security.vue'), meta: { title: '安全中心', admin: true } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：未登录跳转登录页；管理员页面校验角色
router.beforeEach((to, from, next) => {
  const store = useUserStore()
  if (!to.meta.public && !store.token) {
    next('/login')
    return
  }
  if (to.meta.admin && !store.isAdmin()) {
    next('/dashboard')
    return
  }
  next()
})

export default router
