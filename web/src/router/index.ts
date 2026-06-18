import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/pages/login/LoginPage.vue'),
      meta: { requiresAuth: false },
    },
    {
      path: '/',
      component: () => import('@/layouts/DefaultLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        { path: '', redirect: '/dashboard' },
        { path: 'dashboard', name: 'Dashboard', component: () => import('@/pages/dashboard/DashboardPage.vue') },
        { path: 'ledger', name: 'Ledger', component: () => import('@/pages/ledger/LedgerPage.vue') },
        { path: 'import', name: 'Import', component: () => import('@/pages/import/ImportPage.vue') },
        { path: 'categories', name: 'Categories', component: () => import('@/pages/categories/CategoriesPage.vue') },
        { path: 'budgets', name: 'Budgets', component: () => import('@/pages/budgets/BudgetsPage.vue') },
        { path: 'debts', name: 'Debts', component: () => import('@/pages/debts/DebtsPage.vue') },
        { path: 'agent', name: 'Agent', component: () => import('@/pages/agent/AgentPage.vue') },
      ],
    },
  ],
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth !== false && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
