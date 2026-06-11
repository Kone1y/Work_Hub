import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: () => import('@/layouts/AppLayout.vue'),
      children: [
        { path: '', component: () => import('@/views/DashboardView.vue') },
        { path: 'bookmarks', component: () => import('@/views/bookmarks/BookmarkView.vue') },
        { path: 'notes', component: () => import('@/views/notes/NoteView.vue') },
        { path: 'notes/:id', component: () => import('@/views/notes/NoteEditView.vue') },
        { path: 'pomodoro', component: () => import('@/views/pomodoro/PomodoroView.vue') },
        { path: 'scraper', component: () => import('@/views/scraper/ScraperView.vue') },
      ],
    },
  ],
})

export default router
