import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import DashboardView from '../views/DashboardView.vue'
import PlaygroundView from '../views/PlaygroundView.vue'
import AdminView from '../views/AdminView.vue'
import AnalyticsView from '../views/AnalyticsView.vue'
import PortalHomeView from '../views/PortalHomeView.vue'
import PortalKeysView from '../views/PortalKeysView.vue'
import PortalPlaygroundView from '../views/PortalPlaygroundView.vue'
import PortalUsageView from '../views/PortalUsageView.vue'
import AdminUsersView from '../views/AdminUsersView.vue'
import { auth } from '../stores/auth'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: LoginView },
    { path: '/', component: DashboardView },
    { path: '/playground', component: PlaygroundView },
    { path: '/admin', component: AdminView },
    { path: '/analytics', component: AnalyticsView },
    { path: '/admin/users', component: AdminUsersView },
    { path: '/portal', component: PortalHomeView },
    { path: '/portal/keys', component: PortalKeysView },
    { path: '/portal/playground', component: PortalPlaygroundView },
    { path: '/portal/usage', component: PortalUsageView },
  ],
})

router.beforeEach((to) => {
  if (to.path !== '/login' && !auth.token.value) return '/login'
  if (to.path === '/login' && auth.token.value) return '/'
  return true
})

export default router
