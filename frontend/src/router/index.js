import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', name: 'Login', component: () => import('../views/LoginView.vue'), meta: { guest: true } },
  { path: '/student', name: 'Student', component: () => import('../views/StudentView.vue') },
  { path: '/merchant', name: 'Merchant', component: () => import('../views/MerchantView.vue') },
  { path: '/rider', name: 'Rider', component: () => import('../views/RiderView.vue') },
  { path: '/messages', name: 'Messages', component: () => import('../views/MessagesView.vue') },
]

const router = createRouter({ history: createWebHashHistory(), routes })

router.beforeEach((to, from, next) => {
  const user = localStorage.getItem('user')

  if (to.meta.guest) {
    // 已登录用户访问登录页 → 直接跳转对应角色页
    if (user) {
      const role = JSON.parse(user).role
      return next(role === 'MERCHANT' ? '/merchant' : role === 'RIDER' ? '/rider' : '/student')
    }
    return next()
  }

  if (!user) return next('/login')
  next()
})

export default router
