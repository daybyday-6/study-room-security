<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card class="welcome-card">
          <h2>欢迎回来，{{ store.user?.realName }} 👋</h2>
          <p>当前角色：<el-tag :type="roleTagType" size="small">{{ store.roleName() }}</el-tag>
            &nbsp; 本页面为校园自习室信息安全访问控制系统，提供预约与数据安全管控一体化服务。</p>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="6" v-for="card in featureCards" :key="card.title">
        <el-card class="feature-card" shadow="hover">
          <div class="feature-icon" :style="{background: card.color}"><el-icon :size="24"><component :is="card.icon" /></el-icon></div>
          <h3>{{ card.title }}</h3>
          <p>{{ card.desc }}</p>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top:20px" v-if="store.isAdmin()">
      <el-col :span="24">
        <el-card>
          <template #header><span>安全态势概览</span></template>
          <el-row :gutter="20">
            <el-col :span="6" v-for="stat in stats" :key="stat.label">
              <div class="stat-block">
                <div class="stat-value">{{ stat.value }}</div>
                <div class="stat-label">{{ stat.label }}</div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../store/user'
import { securityApi } from '../api'
import { Key, Search, UserFilled, View, EditPen, Warning } from '@element-plus/icons-vue'

const store = useUserStore()
const roleTagType = computed(() => ({ ADMIN: 'danger', TEACHER: 'warning', STUDENT: 'success' }[store.user?.roleCode] || 'info'))
const stats = ref([])

const featureCards = [
  { title: '目录资源权限', desc: '按角色管控可访问目录与资源，拦截越权访问', icon: Key, color: '#409eff' },
  { title: 'SQL注入拦截', desc: '检测危险字符与注入模式，命中即拦截并记录', icon: Search, color: '#f56c6c' },
  { title: '角色访问控制', desc: '学生/教师/管理员三角色，菜单与接口分级授权', icon: UserFilled, color: '#e6a23c' },
  { title: '敏感字段脱敏', desc: '手机号、学号按角色掩码展示，管理员见完整值', icon: View, color: '#67c23a' },
  { title: '操作审计日志', desc: '记录关键操作的时间、用户、IP与类型，可检索', icon: EditPen, color: '#909399' },
  { title: '异常行为检测', desc: '频繁取消、同IP多账号等规则命中自动生成告警', icon: Warning, color: '#f56c6c' }
]

onMounted(async () => {
  if (store.isAdmin()) {
    try {
      const data = await securityApi.overview()
      stats.value = [
        { label: '攻击拦截数', value: data.attackCount },
        { label: '异常告警数', value: data.alertCount },
        { label: '资源权限规则', value: data.accessRuleCount },
        { label: '检测规则数', value: data.detectRuleCount }
      ]
    } catch (e) { /* ignore */ }
  }
})
</script>

<style scoped>
.welcome-card h2 { margin-bottom: 10px; color: #303133; }
.welcome-card p { color: #606266; line-height: 1.8; }
.feature-card { text-align: center; }
.feature-icon { width: 48px; height: 48px; border-radius: 12px; display: flex; align-items: center; justify-content: center; color: #fff; margin: 0 auto 12px; }
.feature-card h3 { font-size: 16px; margin-bottom: 8px; }
.feature-card p { font-size: 13px; color: #909399; line-height: 1.6; }
.stat-block { text-align: center; padding: 16px; }
.stat-value { font-size: 32px; font-weight: bold; color: #1e3c72; }
.stat-label { font-size: 13px; color: #909399; margin-top: 8px; }
</style>
