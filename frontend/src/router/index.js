import { createRouter, createWebHistory } from 'vue-router'
import Login from '@/views/Login.vue'
import Register from '@/views/Register.vue'

const routes = [
    { path: '/login', component: Login, meta: { guest: true } },
    { path: '/register', component: Register, meta: { guest: true } },
    {
        path: '/',
        component: () => import('@/views/student/Layout.vue'),
        meta: { requiresAuth: true },
        children: [
            { path: '', redirect: '/dashboard' },
            { path: 'dashboard', component: () => import('@/views/student/Dashboard.vue') },
            { path: 'rooms/:id', component: () => import('@/views/student/RoomDetail.vue') },
            { path: 'my-reservations', component: () => import('@/views/student/MyReservations.vue') },
            { path: 'scan', component: () => import('@/views/student/ScanQr.vue') },
            { path: 'profile', component: () => import('@/views/student/Profile.vue') }
        ]
    },
    {
        path: '/admin',
        component: () => import('@/views/admin/AdminLayout.vue'),
        meta: { requiresAuth: true, requiresAdmin: true },
        children: [
            { path: '', redirect: '/admin/dashboard' },
            { path: 'dashboard', component: () => import('@/views/admin/AdminDashboard.vue') },
            { path: 'rooms', component: () => import('@/views/admin/RoomManage.vue') },
            { path: 'seats', component: () => import('@/views/admin/SeatManage.vue') },
            { path: 'reservations', component: () => import('@/views/admin/ReservationManage.vue') },
            { path: 'users', component: () => import('@/views/admin/UserManage.vue') }
        ]
    }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token')
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')

    if (to.meta.requiresAuth && !token) {
        return next('/login')
    }
    if (to.meta.guest && token) {
        return next('/dashboard')
    }
    if (to.meta.requiresAdmin && (!userInfo || userInfo.role !== 1)) {
        return next('/dashboard')
    }
    next()
})

export default router
