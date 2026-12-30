<template>
  <div>
    <el-card>
      <template #header><span>操作审计日志</span></template>
      <el-form :inline="true" :model="query">
        <el-form-item label="用户名"><el-input v-model="query.username" placeholder="用户名" clearable /></el-form-item>
        <el-form-item label="开始时间"><el-date-picker v-model="query.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="开始时间" /></el-form-item>
        <el-form-item label="结束时间"><el-date-picker v-model="query.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="结束时间" /></el-form-item>
        <el-form-item><el-button type="primary" @click="load">查询</el-button></el-form-item>
      </el-form>
      <el-table :data="list" border v-loading="loading" style="width:100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户" width="110" />
        <el-table-column prop="operation" label="操作类型" width="130">
          <template #default="{ row }"><el-tag size="small">{{ row.operation }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="module" label="模块" width="120" />
        <el-table-column prop="detail" label="详情" />
        <el-table-column prop="ip" label="IP" width="140" />
        <el-table-column prop="status" label="结果" width="90" />
        <el-table-column prop="createTime" label="时间" width="170" />
      </el-table>
      <div class="pagination">
        <el-pagination background layout="total, prev, pager, next" :total="total"
                       :page-size="pageSize" v-model:current-page="pageNum" @current-change="load" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { auditApi } from '../api'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 20
const loading = ref(false)
const query = reactive({ username: '', startTime: '', endTime: '' })

async function load() {
  loading.value = true
  try {
    const data = await auditApi.list({ ...query, pageNum: pageNum.value, pageSize })
    list.value = data.list
    total.value = data.total
  } finally { loading.value = false }
}
onMounted(load)
</script>

<style scoped>
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
