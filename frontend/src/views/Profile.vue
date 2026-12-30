<template>
  <div>
    <el-card>
      <template #header><span>个人信息（敏感字段按角色脱敏展示）</span></template>
      <el-alert type="info" :closable="false" style="margin-bottom:20px"
                title="说明：手机号、学号属于敏感字段。普通用户仅可见掩码值，管理员可见完整信息。" />
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户名">{{ user?.username }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ user?.realName }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ roleName() }}</el-descriptions-item>
        <el-descriptions-item label="学号">{{ user?.studentNo }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ user?.phone }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ user?.status === 1 ? '正常' : '禁用' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card style="margin-top:20px">
      <template #header><span>修改密码</span></template>
      <el-form :model="pwdForm" label-width="96px" style="max-width: 440px">
        <el-form-item label="原密码">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="确认新密码">
          <el-input v-model="pwdForm.confirm" type="password" show-password placeholder="再输入一次新密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="pwdLoading" @click="changePwd">保存新密码</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top:20px" v-if="store.isAdmin()">
      <template #header><span>全部用户列表（管理员视图，可见完整敏感字段）</span></template>
      <el-table :data="users" border style="width:100%">
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="姓名" />
        <el-table-column prop="roleCode" label="角色" />
        <el-table-column prop="studentNo" label="学号" />
        <el-table-column prop="phone" label="手机号" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store/user'
import { userApi } from '../api'

const store = useUserStore()
const user = ref(store.user)
const users = ref([])
const roleName = () => store.roleName()
onMounted(async () => { if (store.isAdmin()) users.value = await userApi.list() })

const pwdForm = reactive({ oldPassword: '', newPassword: '', confirm: '' })
const pwdLoading = ref(false)
async function changePwd() {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) {
    ElMessage.warning('请填写原密码和新密码')
    return
  }
  if (pwdForm.newPassword.length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  if (pwdForm.newPassword !== pwdForm.confirm) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  pwdLoading.value = true
  try {
    await userApi.changePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码修改成功，下次登录请使用新密码')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirm = ''
  } finally {
    pwdLoading.value = false
  }
}
</script>
