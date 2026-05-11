import api from './index'

export const login = (data) => api.post('/auth/login', data)
export const register = (data) => api.post('/auth/register', data)
export const getProfile = () => api.get('/user/profile')
export const updateProfile = (data) => api.put('/user/profile', data)
export const changePassword = (data) => api.put('/user/password', data)

export const getRooms = () => api.get('/rooms')
export const getRoomSeats = (roomId) => api.get(`/rooms/${roomId}/seats`)
export const getAvailableSeats = (roomId, date, startHour, endHour) =>
    api.get(`/rooms/${roomId}/available`, { params: { date, startHour, endHour } })

export const createReservation = (data) => api.post('/reservations', data)
export const getMyReservations = () => api.get('/reservations')
export const cancelReservation = (id) => api.post(`/reservations/${id}/cancel`)
export const checkIn = (id) => api.post(`/reservations/${id}/checkin`)

export const getSeatQrCode = (seatId) => api.get(`/qrcode/seat/${seatId}`)

export const getNotices = () => api.get('/notices')

export const adminGetUsers = () => api.get('/admin/users')
export const adminToggleUserStatus = (id, status) => api.put(`/admin/users/${id}/status`, null, { params: { status } })
export const adminResetViolation = (id) => api.put(`/admin/users/${id}/reset-violation`)
export const adminCreateAdmin = (data) => api.post('/admin/users/admin', data)
export const adminToggleRoomStatus = (id, status) => api.put(`/admin/rooms/${id}/status`, null, { params: { status } })
export const adminCreateRoom = (data) => api.post('/admin/rooms', data)
export const adminUpdateRoom = (data) => api.put('/admin/rooms', data)
export const adminDeleteRoom = (id) => api.delete(`/admin/rooms/${id}`)
export const adminCreateSeat = (data) => api.post('/admin/seats', data)
export const adminUpdateSeat = (data) => api.put('/admin/seats', data)
export const adminDeleteSeat = (id) => api.delete(`/admin/seats/${id}`)
export const adminToggleSeatStatus = (id, status) => api.put(`/admin/seats/${id}/status`, null, { params: { status } })
export const adminGetReservations = () => api.get('/admin/reservations')
