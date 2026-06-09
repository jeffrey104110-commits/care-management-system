import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import AdminBedsView from '../views/AdminBedsView.vue'
import FamilyDashboardView from '../views/FamilyDashboardView.vue' // ✨ 1. 引入新視角

const routes = [
    {
        path: '/',
        redirect: '/login'
    },
    {
        path: '/login',
        name: 'login',
        component: LoginView
    },
    {
        path: '/admin/beds',
        name: 'admin-beds',
        component: AdminBedsView
    },
    {
        path: '/family/dashboard', // ✨ 2. 設定家屬後台路線
        name: 'family-dashboard',
        component: FamilyDashboardView
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

export default router

