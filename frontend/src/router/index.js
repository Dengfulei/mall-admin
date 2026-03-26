import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/login',
    component: () => import('../views/login/LoginView.vue')
  },
  {
    path: '/',
    component: () => import('../components/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', component: () => import('../views/dashboard/DashboardView.vue'), meta: { permission: 'DASHBOARD_VIEW' } },
      { path: 'goods', component: () => import('../views/goods/GoodsView.vue'), meta: { permission: 'GOODS_VIEW' } },
      { path: 'categories', component: () => import('../views/categories/CategoriesView.vue'), meta: { permission: 'CATEGORY_VIEW' } },
      { path: 'orders', component: () => import('../views/orders/OrdersView.vue'), meta: { permission: 'ORDER_VIEW' } },
      { path: 'users', component: () => import('../views/users/UsersView.vue'), meta: { permission: 'USER_VIEW' } },
      { path: 'settings', component: () => import('../views/settings/SettingsView.vue'), meta: { permission: 'SYSTEM_CONFIG_VIEW' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const userStore = useUserStore()
  if (to.path !== '/login' && !userStore.token) {
    return '/login'
  }
  if (to.path === '/login' && userStore.token) {
    return '/dashboard'
  }
  if (to.meta.permission && !userStore.hasPermission(to.meta.permission)) {
    const fallback = routes[1].children.find((item) => userStore.hasPermission(item.meta?.permission))?.path || 'dashboard'
    return `/${fallback}`
  }
})

export default router
