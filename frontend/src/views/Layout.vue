<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo">
        <el-icon size="24"><Reading /></el-icon>
        <span>自习室安全系统</span>
      </div>
      <el-menu :default-active="route.path" router background-color="#1e3c72" text-color="#bfcbd9"
               active-text-color="#ffd04b">
        <el-menu-item index="/dashboard"><el-icon><DataBoard /></el-icon><span>首页概览</span></el-menu-item>
        <el-menu-item index="/reserve"><el-icon><Calendar /></el-icon><span>自习室预约</span></el-menu-item>
        <el-menu-item index="/my-reservation"><el-icon><Tickets /></el-icon><span>我的预约</span></el-menu-item>
        <el-menu-item index="/profile"><el-icon><User /></el-icon><span>个人信息</span></el-menu-item>
        <el-menu-item v-if="store.isAdmin()" index="/audit"><el-icon><Document /></el-icon><span>操作审计日志</span></el-menu-item>
        <el-menu-item v-if="store.isAdmin()" index="/security"><el-icon><Lock /></el-icon><span>安全中心</span></el-menu-item>
      </el-menu>
      <div class="aside-footer">v1.0 · 安全增强版</div>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="breadcrumb">{{ route.meta.title || '首页' }}</div>
        <div class="user-info">
          <el-tag :type="roleTagType" size="small">{{ store.roleName() }}</el-tag>
          <span class="username">{{ store.user?.realName || store.user?.username }}</span>
          <el-button type="text" @click="logout">退出</el-button>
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
import { useUserStore } from '../store/user'
import { Reading, DataBoard, Calendar, Tickets, User, Document, Lock } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const roleTagType = computed(() => ({ ADMIN: 'danger', TEACHER: 'warning', STUDENT: 'success' }[store.user?.roleCode] || 'info'))

function logout() {
  store.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout { height: 100vh; }
.aside { background: #1e3c72; display: flex; flex-direction: column; }
.logo { height: 60px; display: flex; align-items: center; gap: 10px; padding: 0 20px; color: #fff; font-size: 16px; font-weight: bold; border-bottom: 1px solid rgba(255,255,255,.1); }
.el-menu { border-right: none; flex: 1; }
.aside-footer { padding: 16px; color: rgba(255,255,255,.4); font-size: 12px; text-align: center; }
.header { background: #fff; border-bottom: 1px solid #e4e7ed; display: flex; align-items: center; justify-content: space-between; padding: 0 24px; }
.breadcrumb { font-size: 16px; font-weight: 500; color: #303133; }
.user-info { display: flex; align-items: center; gap: 12px; }
.username { color: #606266; }
.main { background: #f0f2f5; padding: 20px; overflow-y: auto; }
</style>
