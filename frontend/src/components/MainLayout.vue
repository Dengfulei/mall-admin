<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-title">Mall Admin</div>
        <div class="brand-sub">商品后台管理系统</div>
      </div>
      <el-menu :default-active="route.path" router class="menu">
        <el-menu-item v-for="item in visibleMenus" :key="item.path" :index="item.path">{{ item.label }}</el-menu-item>
      </el-menu>
    </aside>
    <section class="content">
      <header class="topbar">
        <div>
          <div class="topbar-title">运营控制台</div>
          <div class="topbar-sub">统一管理商品、订单、用户与配置</div>
        </div>
        <div class="topbar-user">
          <span>{{ userStore.profile.realName || '未登录' }}</span>
          <el-tag type="success">{{ userStore.profile.role || '-' }}</el-tag>
          <el-button link type="danger" @click="handleLogout">退出</el-button>
        </div>
      </header>
      <main class="main-area">
        <router-view />
      </main>
    </section>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const menus = [
  { path: '/dashboard', label: '数据看板', permission: 'DASHBOARD_VIEW' },
  { path: '/goods', label: '商品管理', permission: 'GOODS_VIEW' },
  { path: '/categories', label: '分类管理', permission: 'CATEGORY_VIEW' },
  { path: '/orders', label: '订单管理', permission: 'ORDER_VIEW' },
  { path: '/users', label: '用户管理', permission: 'USER_VIEW' },
  { path: '/settings', label: '系统设置', permission: 'SYSTEM_CONFIG_VIEW' }
]

const visibleMenus = computed(() => menus.filter((item) => userStore.hasPermission(item.permission)))

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped lang="scss">
.layout {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 260px 1fr;
}

.sidebar {
  padding: 20px 16px;
  background: linear-gradient(180deg, #092f2f 0%, #0f766e 100%);
  color: #fff;
}

.brand {
  padding: 18px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.08);
  margin-bottom: 20px;
}

.brand-title {
  font-size: 28px;
  font-weight: 800;
}

.brand-sub {
  margin-top: 8px;
  opacity: 0.86;
}

.menu {
  border: none;
  background: transparent;
}

:deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.9);
  border-radius: 14px;
  margin-bottom: 8px;
}

:deep(.el-menu-item.is-active) {
  color: #082f2f;
  background: #d7f4ef;
}

.content {
  padding: 24px;
}

.topbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.topbar-title {
  font-size: 28px;
  font-weight: 800;
}

.topbar-sub {
  color: var(--text-sub);
  margin-top: 6px;
}

.topbar-user {
  display: flex;
  align-items: center;
  gap: 12px;
}

@media (max-width: 960px) {
  .layout {
    grid-template-columns: 1fr;
  }

  .sidebar {
    padding-bottom: 0;
  }
}
</style>
