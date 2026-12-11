import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import LandingView from '../views/LandingView.vue'
import DashboardView from '../views/DashboardView.vue'
import PlaygroundView from '../views/PlaygroundView.vue'
import AdminView from '../views/AdminView.vue'
import AnalyticsView from '../views/AnalyticsView.vue'
import AdminLayout from '../views/AdminLayout.vue'
import PortalLayout from '../views/PortalLayout.vue'
import PortalHomeView from '../views/PortalHomeView.vue'
import PortalKeysView from '../views/PortalKeysView.vue'
import PortalPlaygroundView from '../views/PortalPlaygroundView.vue'
import PortalUsageView from '../views/PortalUsageView.vue'
import PortalModelsView from '../views/PortalModelsView.vue'
import AdminUsersView from '../views/AdminUsersView.vue'
import UserDetailView from '../views/UserDetailView.vue'
import { auth } from '../stores/auth'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: LandingView },
    { path: '/login', component: LoginView },
    { path: '/register', component: RegisterView },
    {
      path: '/portal',
      component: PortalLayout,
      children: [
        { path: '', component: PortalHomeView },
        { path: 'keys', component: PortalKeysView },
        { path: 'models', component: PortalModelsView },
        { path: 'playground', component: PortalPlaygroundView },
        { path: 'usage', component: PortalUsageView },
      ],
    },
    {
      path: '/admin',
      component: AdminLayout,
      children: [
        { path: '', component: DashboardView },
        { path: 'playground', component: PlaygroundView },
        { path: 'config', component: AdminView },
        { path: 'analytics', component: AnalyticsView },
        { path: 'users', component: AdminUsersView },
        { path: 'users/:id', component: UserDetailView },
      ],
    },
  ],
})

router.beforeEach((to) => {
  const publicPages = ['/', '/login', '/register']
  if (publicPages.includes(to.path)) return true
  if (!auth.token.value) return '/login'
  return true
})

export default router
