<template>
  <div>
    <el-card>
      <template #header><span>自习室预约</span></template>
      <el-form :inline="true" :model="query">
        <el-form-item label="自习室">
          <el-select v-model="query.roomId" placeholder="请选择自习室" style="width:220px" @change="loadSeats">
            <el-option v-for="r in rooms" :key="r.id" :label="r.roomName + ' (' + r.location + ')'" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="预约日期">
          <el-date-picker v-model="query.date" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="时间段">
          <el-select v-model="query.slot" placeholder="选择时间段" style="width:150px">
            <el-option v-for="s in slots" :key="s" :label="s" :value="s" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadAvailable">查询可用座位</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top:20px" v-if="seats.length">
      <template #header><span>可选座位（点击预约）</span></template>
      <div class="seat-grid">
        <el-button v-for="s in seats" :key="s.id" type="success" plain class="seat-btn"
                   @click="doReserve(s)">{{ s.seatNo }}</el-button>
      </div>
      <el-empty v-if="!seats.length" description="暂无可用座位" />
    </el-card>

    <el-card style="margin-top:20px" v-else-if="query.roomId">
      <el-empty description="请先选择日期和时间段查询可用座位" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { roomApi, reservationApi } from '../api'

const rooms = ref([])
const seats = ref([])
const slots = ['08:00-10:00', '10:00-12:00', '14:00-16:00', '16:00-18:00', '19:00-21:00']
const query = reactive({ roomId: null, date: '', slot: '' })

onMounted(async () => {
  rooms.value = await roomApi.list()
  if (rooms.value.length) query.roomId = rooms.value[0].id
})

async function loadSeats() { seats.value = await roomApi.seats(query.roomId) }

async function loadAvailable() {
  if (!query.roomId || !query.date || !query.slot) {
    ElMessage.warning('请填写完整的自习室、日期和时间段')
    return
  }
  seats.value = await roomApi.available(query.roomId, query.date, query.slot)
}

async function doReserve(seat) {
  try {
    await ElMessageBox.confirm(`确定预约座位 ${seat.seatNo}？`, '预约确认', { type: 'info' })
    await reservationApi.book({ seatId: seat.id, reserveDate: query.date, timeSlot: query.slot })
    ElMessage.success('预约成功')
    await loadAvailable()
  } catch (e) {
    if (e !== 'cancel') { /* 错误已由拦截器处理 */ }
  }
}
</script>

<style scoped>
.seat-grid { display: flex; flex-wrap: wrap; gap: 12px; }
.seat-btn { width: 70px; height: 40px; }
</style>
