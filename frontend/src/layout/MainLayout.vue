<template>
  <el-container class="layout">
    <el-aside width="210px" class="aside">
      <div class="logo">
        <el-icon :size="22"><Reading /></el-icon>
        <span>图书借阅管理</span>
      </div>
      <el-menu :default-active="route.path" router class="menu" background-color="#1e3c72" text-color="#c9d6ea"
               active-text-color="#ffffff">
        <el-menu-item index="/dashboard">
          <el-icon><DataLine /></el-icon><span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/book">
          <el-icon><Notebook /></el-icon><span>图书管理</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/reader">
          <el-icon><User /></el-icon><span>读者管理</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/borrow">
          <el-icon><Switch /></el-icon><span>借书还书</span>
        </el-menu-item>
        <el-menu-item index="/record">
          <el-icon><Tickets /></el-icon><span>借阅记录</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/log">
          <el-icon><Document /></el-icon><span>操作日志</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-title">{{ route.meta.title }}</div>
        <div class="header-right">
          <span class="user-name">
            <el-icon><UserFilled /></el-icon>
            {{ realName }}（{{ roleText }}）
          </span>
          <el-button link type="primary" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { logout } from '../api'

const route = useRoute()
const router = useRouter()
const realName = computed(() => localStorage.getItem('realName') || '管理员')
const role = computed(() => localStorage.getItem('role') || 'ADMIN')
const isAdmin = computed(() => role.value === 'ADMIN')
const roleText = computed(() => isAdmin.value ? '管理员' : '普通用户')

const handleLogout = async () => {
  await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
  try {
    await logout()
  } catch (e) {
    // 即使后端调用失败也允许退出本地登录态
  }
  localStorage.removeItem('token')
  localStorage.removeItem('realName')
  localStorage.removeItem('role')
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.layout {
  height: 100vh;
}

.aside {
  background: #1e3c72;
  overflow-x: hidden;
}

.logo {
  height: 58px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 18px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  border-bottom: 1px solid rgba(255, 255, 255, 0.12);
}

.menu {
  border-right: none;
}

.menu .el-menu-item.is-active {
  background: #2a5298 !important;
}

.header {
  height: 58px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  padding: 0 24px;
}

.header-title {
  font-size: 17px;
  font-weight: 600;
  color: #1e3c72;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-name {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #606266;
}

.main {
  padding: 18px;
  overflow-y: auto;
}
</style>
