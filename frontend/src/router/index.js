import { createRouter, createWebHashHistory } from 'vue-router'
import MainLayout from '../layout/MainLayout.vue'

const routes = [
  {
    path: '/login',
    component: () => import('../views/Login.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/',
    component: MainLayout,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '数据概览' } },
      { path: 'book', component: () => import('../views/BookManage.vue'), meta: { title: '图书管理' } },
      { path: 'reader', component: () => import('../views/ReaderManage.vue'), meta: { title: '读者管理', admin: true } },
      { path: 'borrow', component: () => import('../views/BorrowReturn.vue'), meta: { title: '借书还书', admin: true } },
      { path: 'record', component: () => import('../views/RecordQuery.vue'), meta: { title: '借阅记录' } },
      { path: 'log', component: () => import('../views/OperationLog.vue'), meta: { title: '操作日志', admin: true } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  // 用 hash 模式：打包后直接双击 index.html 也不会 404
  history: createWebHashHistory(),
  routes
})

// 前端路由守卫：没有 token 只能进登录页；管理员专属页面普通用户不可访问
router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (!to.meta.public && !token) {
    return '/login'
  }
  if (to.path === '/login' && token) {
    return '/dashboard'
  }
  const role = localStorage.getItem('role') || 'ADMIN'
  if (to.meta.admin && role !== 'ADMIN') {
    return '/dashboard'
  }
  return true
})

export default router
