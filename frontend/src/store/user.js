import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  function setLogin(data) {
    token.value = data.token
    user.value = data.user
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify(data.user))
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  const isAdmin = () => user.value?.roleCode === 'ADMIN'
  const roleName = () => ({ STUDENT: '学生', TEACHER: '教师', ADMIN: '管理员' }[user.value?.roleCode] || '')

  return { token, user, setLogin, logout, isAdmin, roleName }
})
