import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/admin/users' },
    { path: '/login', component: () => import('@/pages/LoginPage.vue') },
    {
      path: '/admin',
      component: () => import('@/layouts/AdminLayout.vue'),
      children: [
        { path: 'users', component: () => import('@/pages/admin/UsersPage.vue') },
        { path: 'users/new', component: () => import('@/pages/admin/UserFormPage.vue') },
        { path: 'users/:id/edit', component: () => import('@/pages/admin/UserFormPage.vue') },
        { path: 'skills', component: () => import('@/pages/admin/SkillsPage.vue') },
        { path: 'skills/new', component: () => import('@/pages/admin/SkillFormPage.vue') },
        { path: 'skills/:id/edit', component: () => import('@/pages/admin/SkillFormPage.vue') },
        { path: 'tournaments', component: () => import('@/pages/admin/TournamentsPage.vue') },
        { path: 'tournaments/new', component: () => import('@/pages/admin/TournamentFormPage.vue') },
        { path: 'tournaments/:id/edit', component: () => import('@/pages/admin/TournamentFormPage.vue') },
        { path: 'tournaments/:id/bracket', component: () => import('@/pages/admin/BracketViewPage.vue') },
        { path: 'records', component: () => import('@/pages/admin/RecordsPage.vue') },
        { path: 'languages', component: () => import('@/pages/admin/LanguagesPage.vue') },
        { path: 'translations', component: () => import('@/pages/admin/TranslationsPage.vue') },
      ],
    },
  ],
})

export default router
