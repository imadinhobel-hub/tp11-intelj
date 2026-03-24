<template>
  <div v-if="movie">
    <div class="movie-header">
      <img class="poster" :src="movie.imageUrl || '/placeholder.jpg'" :alt="movie.title" />
      <div class="movie-meta">
        <h1>{{ movie.title }}</h1>
        <p class="genre-tag">{{ movie.genre }}</p>
        <p class="director">Réalisé par <strong>{{ movie.director }}</strong></p>
        <p class="rating">★ {{ movie.rating }} / 10</p>
        <p class="duration">{{ movie.durationMinutes }} minutes</p>
        <p class="description">{{ movie.description }}</p>
      </div>
    </div>

    <section class="showtimes">
      <h2>Séances disponibles</h2>
      <div v-if="showtimes.length === 0" class="empty">Aucune séance disponible.</div>
      <div v-else class="showtimes-list">
        <div v-for="st in showtimes" :key="st.id" class="showtime-card">
          <div class="showtime-info">
            <span class="showtime-date">{{ formatDate(st.startTime) }}</span>
            <span class="showtime-room">{{ st.room }}</span>
            <span class="showtime-seats">{{ st.availableSeats }} places dispo</span>
            <span class="showtime-price">{{ st.price }} €</span>
          </div>
          <router-link
            v-if="st.availableSeats > 0"
            :to="`/booking/${st.id}`"
            class="btn-book"
          >
            Réserver
          </router-link>
          <span v-else class="complet">Complet</span>
        </div>
      </div>
    </section>
  </div>

  <div v-else-if="loading" class="loading">Chargement...</div>
  <div v-else class="empty">Film introuvable.</div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import axios from 'axios'

const route     = useRoute()
const movie     = ref(null)
const showtimes = ref([])
const loading   = ref(true)

onMounted(async () => {
  try {
    const [movieRes, stRes] = await Promise.all([
      axios.get(`/api/movies/${route.params.id}`),
      axios.get(`/api/showtimes/movie/${route.params.id}`)
    ])
    movie.value     = movieRes.data
    showtimes.value = stRes.data
  } finally {
    loading.value = false
  }
})

function formatDate(dt) {
  return new Date(dt).toLocaleString('fr-FR', {
    weekday: 'short', day: '2-digit', month: 'short',
    hour: '2-digit', minute: '2-digit'
  })
}
</script>

<style scoped>
.movie-header {
  display: flex;
  gap: 2rem;
  margin-bottom: 3rem;
}
.poster {
  width: 200px;
  height: 280px;
  object-fit: cover;
  border-radius: 8px;
  flex-shrink: 0;
}
.movie-meta h1 { font-size: 2rem; margin-bottom: 0.5rem; }
.genre-tag { color: #e94560; margin-bottom: 0.5rem; }
.director, .rating, .duration { color: #aaa; margin-bottom: 0.4rem; font-size: 0.95rem; }
.rating { color: #f5a623; }
.description { margin-top: 1rem; line-height: 1.6; color: #ccc; }
.showtimes h2 { margin-bottom: 1.2rem; font-size: 1.4rem; }
.showtime-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #1a1a2e;
  border: 1px solid #2a2a4a;
  border-radius: 8px;
  padding: 1rem 1.5rem;
  margin-bottom: 0.8rem;
}
.showtime-info { display: flex; gap: 2rem; align-items: center; flex-wrap: wrap; }
.showtime-date { font-weight: 600; }
.showtime-room, .showtime-seats { color: #aaa; font-size: 0.9rem; }
.showtime-price { color: #e94560; font-weight: 700; }
.btn-book {
  background: #e94560;
  color: white;
  padding: 0.5rem 1.2rem;
  border-radius: 6px;
  text-decoration: none;
  font-weight: 600;
  transition: background 0.2s;
}
.btn-book:hover { background: #c73652; }
.complet { color: #666; font-style: italic; }
.loading, .empty { text-align: center; padding: 3rem; color: #aaa; }
</style>
