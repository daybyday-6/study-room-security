<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="6" v-for="s in overview" :key="s.label">
        <el-card class="stat-card"><div class="stat-value">{{ s.value }}</div><div class="stat-label">{{ s.label }}</div></el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top:20px">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="SQL注入攻击日志" name="attacks">
          <el-table :data="attacks" border style="width:100%">
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="username" label="用户" width="90" />
            <el-table-column prop="ip" label="IP" width="130" />
            <el-table-column prop="uri" label="请求路径" />
            <el-table-column prop="paramName" label="参数名" width="100" />
            <el-table-column prop="paramValue" label="参数值" />
            <el-table-column prop="pattern" label="命中特征" />
            <el-table-column prop="action" label="处置" width="90">
              <template #default="{ row }"><el-tag type="danger" size="small">{{ row.action }}</el-tag></template>
            </el-table-column>
            <el-table-column prop="createTime" label="时间" width="170" />
          </el-table>
          <el-empty v-if="!attacks.length" description="暂无攻击记录" />
        </el-tab-pane>

        <el-tab-pane label="异常行为告警" name="alerts">
          <el-table :data="alerts" border style="width:100%">
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="ruleName" label="规则" />
            <el-table-column prop="username" label="用户" width="100" />
            <el-table-column prop="ip" label="IP" width="130" />
            <el-table-column prop="detail" label="详情" />
            <el-table-column prop="level" label="级别" width="90">
              <template #default="{ row }"><el-tag type="warning" size="small">{{ row.level }}</el-tag></template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }"><el-tag :type="row.status==='PENDING'?'danger':'success'" size="small">{{ row.status }}</el-tag></template>
            </el-table-column>
            <el-table-column prop="createTime" label="时间" width="170" />
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button v-if="row.status==='PENDING'" type="primary" link size="small" @click="resolve(row)">标记处理</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!alerts.length" description="暂无告警" />
        </el-tab-pane>

        <el-tab-pane label="目录与资源权限" name="rules">
          <el-table :data="rules" border style="width:100%">
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="roleCode" label="角色" width="110" />
            <el-table-column prop="resourceKey" label="资源标识" />
            <el-table-column prop="resourceName" label="资源名称" />
            <el-table-column prop="allowed" label="权限" width="90">
              <template #default="{ row }">
                <el-tag :type="row.allowed === 1 ? 'success' : 'danger'" size="small">{{ row.allowed === 1 ? '允许' : '拒绝' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="说明" />
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="检测规则" name="detect">
          <el-table :data="detectRules" border style="width:100%">
            <el-table-column prop="ruleCode" label="规则编码" />
            <el-table-column prop="ruleName" label="规则名称" />
            <el-table-column prop="ruleType" label="类型" />
            <el-table-column prop="threshold" label="阈值" width="80" />
            <el-table-column prop="windowMinutes" label="时间窗口(分)" width="120" />
            <el-table-column prop="description" label="说明" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { securityApi } from '../api'

const activeTab = ref('attacks')
const overview = ref([])
const attacks = ref([])
const alerts = ref([])
const rules = ref([])
const detectRules = ref([])

async function load() {
  const o = await securityApi.overview()
  overview.value = [
    { label: '攻击拦截数', value: o.attackCount },
    { label: '异常告警数', value: o.alertCount },
    { label: '资源权限规则', value: o.accessRuleCount },
    { label: '检测规则数', value: o.detectRuleCount }
  ]
  attacks.value = (await securityApi.attacks({ pageNum: 1, pageSize: 100 })).list
  alerts.value = (await securityApi.alerts({ pageNum: 1, pageSize: 100 })).list
  rules.value = await securityApi.rules()
  detectRules.value = await securityApi.detectRules()
}

async function resolve(row) {
  await securityApi.resolveAlert(row.id)
  ElMessage.success('已标记为处理')
  load()
}
onMounted(load)
</script>

<style scoped>
.stat-card { text-align: center; }
.stat-value { font-size: 30px; font-weight: bold; color: #1e3c72; }
.stat-label { color: #909399; font-size: 13px; margin-top: 6px; }
</style>
