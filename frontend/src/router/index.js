import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth.js'

import HomeView          from '../views/HomeView.vue'
import LoginView         from '../views/LoginView.vue'
import RegisterView      from '../views/RegisterView.vue'
import MoviesView        from '../views/MoviesView.vue'
import MovieDetailView   from '../views/MovieDetailView.vue'
import BookingView       from '../views/BookingView.vue'
import MyReservations    from '../views/MyReservations.vue'

const routes = [
  { path: '/',                   component: HomeView },
  { path: '/login',              component: LoginView },
  { path: '/register',           component: RegisterView },
  { path: '/movies',             component: MoviesView },
  { path: '/movies/:id',         component: MovieDetailView },
  { path: '/booking/:showtimeId', component: BookingView,      meta: { requiresAuth: true } },
  { path: '/my-reservations',    component: MyReservations,   meta: { requiresAuth: true } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isAuthenticated) {
    return '/login'
  }
})

export default router
