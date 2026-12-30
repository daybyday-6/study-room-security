import request from './request'

export const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data)
}

export const roomApi = {
  list: () => request.get('/room/list'),
  seats: (roomId) => request.get(`/room/seats/${roomId}`),
  available: (roomId, date, slot) => request.get('/room/available', { params: { roomId, date, slot } })
}

export const reservationApi = {
  mine: () => request.get('/reservation/mine'),
  all: () => request.get('/reservation/all'),
  book: (data) => request.post('/reservation/book', data),
  cancel: (id) => request.post(`/reservation/cancel/${id}`),
  checkin: (id) => request.post(`/reservation/checkin/${id}`)
}

export const userApi = {
  list: () => request.get('/user/list'),
  other: (id) => request.get(`/user/other/${id}`),
  changePassword: (data) => request.post('/user/change-password', data)
}

export const auditApi = {
  list: (params) => request.get('/audit/list', { params })
}

export const securityApi = {
  overview: () => request.get('/security/overview'),
  rules: () => request.get('/security/rules'),
  addRule: (data) => request.post('/security/rules', data),
  deleteRule: (id) => request.delete(`/security/rules/${id}`),
  attacks: (params) => request.get('/security/attacks', { params }),
  alerts: (params) => request.get('/security/alerts', { params }),
  resolveAlert: (id) => request.post(`/security/alerts/${id}/resolve`),
  detectRules: () => request.get('/security/detect-rules')
}
