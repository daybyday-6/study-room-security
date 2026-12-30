<template>
  <div>
    <el-card>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>我的预约</span>
          <el-button v-if="store.isAdmin() || store.user?.roleCode === 'TEACHER'" @click="switchView">
            {{ viewAll ? '查看我的预约' : '查看全部预约' }}
          </el-button>
        </div>
      </template>
      <el-table :data="list" v-loading="loading" border style="width:100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="预约人" width="110" />
        <el-table-column prop="roomName" label="自习室" />
        <el-table-column prop="seatNo" label="座位" width="80" />
        <el-table-column prop="reserveDate" label="日期" width="120" />
        <el-table-column prop="timeSlot" label="时间段" width="130" />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="预约时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'BOOKED'" type="primary" link size="small" @click="checkin(row)">签到</el-button>
            <el-button v-if="row.status === 'BOOKED'" type="danger" link size="small" @click="cancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!list.length && !loading" description="暂无预约记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { reservationApi } from '../api'
import { useUserStore } from '../store/user'

const store = useUserStore()
const list = ref([])
const loading = ref(false)
const viewAll = ref(false)

async function load() {
  loading.value = true
  try {
    list.value = viewAll.value ? await reservationApi.all() : await reservationApi.mine()
  } finally { loading.value = false }
}

function switchView() { viewAll.value = !viewAll.value; load() }

const statusText = (s) => ({ BOOKED: '已预约', CANCELLED: '已取消', CHECKED_IN: '已签到' }[s] || s)
const statusType = (s) => ({ BOOKED: 'primary', CANCELLED: 'info', CHECKED_IN: 'success' }[s] || 'info')

async function cancel(row) {
  try {
    await ElMessageBox.confirm(`确定取消座位 ${row.seatNo} 的预约？`, '提示', { type: 'warning' })
    await reservationApi.cancel(row.id)
    ElMessage.success('已取消')
    load()
  } catch (e) {}
}
async function checkin(row) {
  try {
    await reservationApi.checkin(row.id)
    ElMessage.success('签到成功')
    load()
  } catch (e) {}
}
onMounted(load)
</script>
